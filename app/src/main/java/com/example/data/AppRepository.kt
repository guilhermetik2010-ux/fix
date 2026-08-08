package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppRepository(private val db: AppDatabase) {

    val activeEquipment: Flow<List<EquipmentEntity>> = db.equipmentDao().getActiveEquipment()
    val allEquipment: Flow<List<EquipmentEntity>> = db.equipmentDao().getAllEquipment()
    val totalEquipmentCount: Flow<Int> = db.equipmentDao().getTotalCount()
    val maintenanceCount: Flow<Int> = db.equipmentDao().getMaintenanceCount()
    val awaitingPickupCount: Flow<Int> = db.equipmentDao().getAwaitingPickupCount()
    val repairedCount: Flow<Int> = db.equipmentDao().getRepairedCount()
    val deliveredCount: Flow<Int> = db.equipmentDao().getDeliveredCount()
    val pendingBillingItems: Flow<List<EquipmentEntity>> = db.equipmentDao().getPendingBillingItems()

    val allProducts: Flow<List<ProductEntity>> = db.productDao().getAllProducts()
    val availableProducts: Flow<List<ProductEntity>> = db.productDao().getAvailableProducts()
    val availableProductsCount: Flow<Int> = db.productDao().getAvailableProductsCount()

    val allCharges: Flow<List<ChargeEntity>> = db.chargeDao().getAllCharges()
    val pendingCharges: Flow<List<ChargeEntity>> = db.chargeDao().getPendingCharges()
    val paidCharges: Flow<List<ChargeEntity>> = db.chargeDao().getPaidCharges()
    val totalPendingChargesAmount: Flow<Double?> = db.chargeDao().getTotalPendingAmount()
    val totalPaidChargesAmount: Flow<Double?> = db.chargeDao().getTotalPaidAmount()

    val allHistory: Flow<List<HistoryEntity>> = db.historyDao().getAllHistory()
    val totalRevenue: Flow<Double?> = db.historyDao().getTotalRevenue()

    val allSchedules: Flow<List<ScheduleEntity>> = db.scheduleDao().getAllSchedules()
    val settings: Flow<WorkshopSettingsEntity?> = db.settingsDao().getSettings()

    suspend fun getNextOsNumber(): String {
        val maxId = db.equipmentDao().getMaxId() ?: 0L
        val nextNum = maxId + 1
        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        return String.format("OS-%s-%03d", year, nextNum)
    }

    suspend fun saveEquipment(equipment: EquipmentEntity): Long {
        val isNew = equipment.id == 0L
        val id = db.equipmentDao().insertEquipment(equipment)
        val finalEquipment = if (isNew) equipment.copy(id = id) else equipment

        // Automation check: if marked as "Entregue" directly
        if (finalEquipment.status == "Entregue" || finalEquipment.isDelivered) {
            markAsDeliveredAndArchive(finalEquipment)
        }
        return id
    }

    suspend fun updateEquipmentStatus(equipment: EquipmentEntity, newStatus: String) {
        var updated = equipment.copy(status = newStatus)
        if (newStatus == "Entregue") {
            updated = updated.copy(isDelivered = true)
            db.equipmentDao().updateEquipment(updated)
            markAsDeliveredAndArchive(updated)
        } else {
            db.equipmentDao().updateEquipment(updated)
        }
    }

    suspend fun markAsDeliveredAndArchive(equipment: EquipmentEntity) {
        val updated = equipment.copy(status = "Entregue", isDelivered = true, isPaid = true)
        db.equipmentDao().updateEquipment(updated)

        val currentDateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val historyEntry = HistoryEntity(
            type = "EQUIPMENT",
            referenceId = updated.id,
            osOrCode = updated.osNumber,
            title = updated.clientName,
            subtitle = "${updated.equipmentName} (${updated.brand} ${updated.model})",
            details = "Defeito: ${updated.reportedDefect} | Entregue em $currentDateStr",
            amount = updated.finalAmount,
            completedDate = currentDateStr,
            completedTimestamp = System.currentTimeMillis()
        )
        db.historyDao().insertHistory(historyEntry)
    }

    suspend fun deleteEquipment(id: Long) {
        db.equipmentDao().deleteEquipmentById(id)
    }

    suspend fun saveProduct(product: ProductEntity): Long {
        return db.productDao().insertProduct(product)
    }

    suspend fun sellProduct(product: ProductEntity) {
        val soldProduct = product.copy(status = "Vendido", soldTimestamp = System.currentTimeMillis())
        db.productDao().updateProduct(soldProduct)

        val currentDateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val historyEntry = HistoryEntity(
            type = "PRODUCT",
            referenceId = soldProduct.id,
            osOrCode = soldProduct.code,
            title = "Venda: ${soldProduct.name}",
            subtitle = "${soldProduct.brand} ${soldProduct.model} (${soldProduct.condition})",
            details = "Produto vendido em $currentDateStr",
            amount = soldProduct.price * soldProduct.quantity,
            completedDate = currentDateStr,
            completedTimestamp = System.currentTimeMillis()
        )
        db.historyDao().insertHistory(historyEntry)
    }

    suspend fun deleteProduct(id: Long) {
        db.productDao().deleteProductById(id)
    }

    suspend fun saveCharge(charge: ChargeEntity): Long {
        return db.chargeDao().insertCharge(charge)
    }

    suspend fun payCharge(charge: ChargeEntity) {
        val currentDateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val updatedCharge = charge.copy(
            isPaid = true,
            status = "Pago",
            paidDate = currentDateStr,
            paidTimestamp = System.currentTimeMillis()
        )
        db.chargeDao().updateCharge(updatedCharge)

        val historyEntry = HistoryEntity(
            type = "CHARGE",
            referenceId = updatedCharge.id,
            osOrCode = updatedCharge.osNumber.ifEmpty { "COB-${updatedCharge.id}" },
            title = "Cobrança: ${updatedCharge.clientName}",
            subtitle = updatedCharge.description,
            details = "Cobrança paga via ${updatedCharge.paymentMethod} em $currentDateStr",
            amount = updatedCharge.amount,
            completedDate = currentDateStr,
            completedTimestamp = System.currentTimeMillis()
        )
        db.historyDao().insertHistory(historyEntry)
    }

    suspend fun deleteCharge(id: Long) {
        db.chargeDao().deleteChargeById(id)
    }

    suspend fun saveSchedule(schedule: ScheduleEntity): Long {
        return db.scheduleDao().insertSchedule(schedule)
    }

    suspend fun deleteSchedule(id: Long) {
        db.scheduleDao().deleteScheduleById(id)
    }

    suspend fun saveSettings(settings: WorkshopSettingsEntity) {
        db.settingsDao().saveSettings(settings)
    }

    val allClients: Flow<List<ClientEntity>> = db.clientDao().getAllClients()
    val lowStockProducts: Flow<List<ProductEntity>> = db.productDao().getLowStockProducts()
    val allSales: Flow<List<SaleEntity>> = db.saleDao().getAllSales()
    val totalSalesAmount: Flow<Double?> = db.saleDao().getTotalSalesAmount()
    val openCashRegister: Flow<CashRegisterEntity?> = db.cashRegisterDao().getOpenCashRegister()
    val allCashRegisters: Flow<List<CashRegisterEntity>> = db.cashRegisterDao().getAllCashRegisters()
    val allStockMovements: Flow<List<StockMovementEntity>> = db.stockMovementDao().getAllStockMovements()

    suspend fun saveClient(client: ClientEntity): Long {
        return if (client.id == 0L) {
            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            db.clientDao().insertClient(client.copy(createdDate = dateStr))
        } else {
            db.clientDao().updateClient(client)
            client.id
        }
    }

    suspend fun deleteClient(id: Long) {
        db.clientDao().deleteClientById(id)
    }

    suspend fun openCashRegisterAction(initialAmount: Double): Long {
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val register = CashRegisterEntity(
            openedTimestamp = System.currentTimeMillis(),
            openedDate = dateStr,
            initialAmount = initialAmount,
            status = "Aberto"
        )
        val id = db.cashRegisterDao().insertCashRegister(register)
        if (initialAmount > 0) {
            db.cashRegisterDao().insertCashMovement(
                CashMovementEntity(
                    cashRegisterId = id,
                    type = "Aporte",
                    amount = initialAmount,
                    description = "Fundo de caixa inicial",
                    paymentMethod = "Dinheiro"
                )
            )
        }
        return id
    }

    suspend fun closeCashRegisterAction(reportedTotal: Double, notes: String = "") {
        val openRegister = db.cashRegisterDao().getOpenCashRegisterSync() ?: return
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        
        val expected = openRegister.initialAmount +
                openRegister.totalCash +
                openRegister.totalPix +
                openRegister.totalDebit +
                openRegister.totalCredit +
                openRegister.totalOther -
                openRegister.totalOutflows

        val diff = reportedTotal - expected

        val closed = openRegister.copy(
            closedTimestamp = System.currentTimeMillis(),
            closedDate = dateStr,
            expectedTotal = expected,
            reportedTotal = reportedTotal,
            difference = diff,
            status = "Fechado",
            notes = notes
        )
        db.cashRegisterDao().updateCashRegister(closed)

        // Archive into history
        val historyEntry = HistoryEntity(
            type = "CASH_CLOSE",
            referenceId = closed.id,
            osOrCode = "CAIXA-${closed.id}",
            title = "Fechamento de Caixa",
            subtitle = "Inicial: R$ %.2f | Fechamento: R$ %.2f".format(closed.initialAmount, reportedTotal),
            details = "Diferença: R$ %.2f | Obs: $notes".format(diff),
            amount = reportedTotal,
            completedDate = dateStr,
            completedTimestamp = System.currentTimeMillis()
        )
        db.historyDao().insertHistory(historyEntry)
    }

    suspend fun addCashMovementAction(type: String, amount: Double, description: String, paymentMethod: String = "Dinheiro") {
        val openRegister = db.cashRegisterDao().getOpenCashRegisterSync() ?: return
        db.cashRegisterDao().insertCashMovement(
            CashMovementEntity(
                cashRegisterId = openRegister.id,
                type = type,
                amount = amount,
                description = description,
                paymentMethod = paymentMethod
            )
        )
        
        var updated = openRegister
        if (type == "Saída/Sangria") {
            updated = updated.copy(totalOutflows = updated.totalOutflows + amount)
        } else {
            when (paymentMethod) {
                "Dinheiro" -> updated = updated.copy(totalCash = updated.totalCash + amount)
                "Pix" -> updated = updated.copy(totalPix = updated.totalPix + amount)
                "Cartão de Débito" -> updated = updated.copy(totalDebit = updated.totalDebit + amount)
                "Cartão de Crédito" -> updated = updated.copy(totalCredit = updated.totalCredit + amount)
                else -> updated = updated.copy(totalOther = updated.totalOther + amount)
            }
        }
        db.cashRegisterDao().updateCashRegister(updated)
    }

    suspend fun processPosSale(
        sale: SaleEntity,
        items: List<SaleItemEntity>
    ): Long {
        val openRegister = db.cashRegisterDao().getOpenCashRegisterSync()
        val finalSale = sale.copy(cashRegisterId = openRegister?.id)
        val saleId = db.saleDao().insertSale(finalSale)

        val itemsWithSaleId = items.map { it.copy(saleId = saleId) }
        db.saleDao().insertSaleItems(itemsWithSaleId)

        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        // 1. Lower product stock & record stock movement
        itemsWithSaleId.forEach { item ->
            if (item.productId != null) {
                val prod = db.productDao().getProductById(item.productId)
                if (prod != null) {
                    val newQty = (prod.quantity - item.quantity).coerceAtLeast(0)
                    val updatedProd = prod.copy(
                        quantity = newQty,
                        status = if (newQty == 0) "Vendido" else prod.status
                    )
                    db.productDao().updateProduct(updatedProd)

                    db.stockMovementDao().insertStockMovement(
                        StockMovementEntity(
                            productId = prod.id,
                            productName = prod.name,
                            type = "Venda",
                            quantity = item.quantity,
                            reason = "Venda PDV #${finalSale.saleNumber}",
                            date = dateStr
                        )
                    )
                }
            } else if (item.equipmentId != null) {
                // If this item was an OS Service, update Equipment as Paid and Delivered/Awaiting Pickup
                val eq = db.equipmentDao().getEquipmentById(item.equipmentId)
                if (eq != null) {
                    val updatedEq = eq.copy(
                        isPaid = true,
                        isDelivered = true,
                        status = "Entregue",
                        finalAmount = item.totalPrice
                    )
                    db.equipmentDao().updateEquipment(updatedEq)
                    markAsDeliveredAndArchive(updatedEq)

                    // Also update matching charge if exists
                    val charges = db.chargeDao().getPendingCharges()
                    // In background or sync, mark charge paid
                }
            }
        }

        // 2. Update cash register totals if open
        if (openRegister != null) {
            var updatedReg = openRegister
            when (finalSale.paymentMethod) {
                "Dinheiro" -> updatedReg = updatedReg.copy(totalCash = updatedReg.totalCash + finalSale.finalAmount)
                "Pix" -> updatedReg = updatedReg.copy(totalPix = updatedReg.totalPix + finalSale.finalAmount)
                "Cartão de Débito" -> updatedReg = updatedReg.copy(totalDebit = updatedReg.totalDebit + finalSale.finalAmount)
                "Cartão de Crédito" -> updatedReg = updatedReg.copy(totalCredit = updatedReg.totalCredit + finalSale.finalAmount)
                else -> updatedReg = updatedReg.copy(totalOther = updatedReg.totalOther + finalSale.finalAmount)
            }
            db.cashRegisterDao().updateCashRegister(updatedReg)

            db.cashRegisterDao().insertCashMovement(
                CashMovementEntity(
                    cashRegisterId = openRegister.id,
                    type = "Venda",
                    amount = finalSale.finalAmount,
                    description = "Venda PDV #${finalSale.saleNumber}",
                    paymentMethod = finalSale.paymentMethod
                )
            )
        }

        // 3. Add to History
        val historyEntry = HistoryEntity(
            type = "SALE",
            referenceId = saleId,
            osOrCode = finalSale.saleNumber,
            title = "Venda PDV: ${finalSale.clientName.ifEmpty { "Cliente Avulso" }}",
            subtitle = "${items.size} item(ns) | Pagamento: ${finalSale.paymentMethod}",
            details = "Total: R$ %.2f em %s".format(finalSale.finalAmount, dateStr),
            amount = finalSale.finalAmount,
            completedDate = dateStr,
            completedTimestamp = System.currentTimeMillis()
        )
        db.historyDao().insertHistory(historyEntry)

        return saleId
    }

    suspend fun adjustStock(productId: Long, newQuantity: Int, reason: String) {
        val prod = db.productDao().getProductById(productId) ?: return
        val diff = newQuantity - prod.quantity
        val updated = prod.copy(
            quantity = newQuantity,
            status = if (newQuantity > 0 && prod.status == "Vendido") "Disponível" else prod.status
        )
        db.productDao().updateProduct(updated)

        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        db.stockMovementDao().insertStockMovement(
            StockMovementEntity(
                productId = prod.id,
                productName = prod.name,
                type = if (diff >= 0) "Entrada" else "Saída",
                quantity = kotlin.math.abs(diff),
                reason = reason.ifEmpty { "Ajuste manual de estoque" },
                date = dateStr
            )
        )
    }

    suspend fun getNextSaleNumber(): String {
        val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val randomNum = (1000..9999).random()
        return "VD-$dateStr-$randomNum"
    }

    suspend fun getSettingsSync(): WorkshopSettingsEntity {
        return db.settingsDao().getSettingsSync() ?: WorkshopSettingsEntity()
    }

    // JSON Export / Backup & Restore
    suspend fun exportDatabaseAsJson(): String {
        val json = JSONObject()
        val settings = getSettingsSync()
        val settingsObj = JSONObject().apply {
            put("shopName", settings.shopName)
            put("shopPhone", settings.shopPhone)
            put("shopWhatsapp", settings.shopWhatsapp)
            put("shopAddress", settings.shopAddress)
            put("defaultMessage", settings.defaultMessage)
        }
        json.put("settings", settingsObj)
        json.put("exportedAt", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()))
        return json.toString(2)
    }
}
