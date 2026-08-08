package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment WHERE isDelivered = 0 ORDER BY id DESC")
    fun getActiveEquipment(): Flow<List<EquipmentEntity>>

    @Query("SELECT * FROM equipment ORDER BY id DESC")
    fun getAllEquipment(): Flow<List<EquipmentEntity>>

    @Query("SELECT * FROM equipment WHERE id = :id")
    suspend fun getEquipmentById(id: Long): EquipmentEntity?

    @Query("SELECT COUNT(*) FROM equipment")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM equipment WHERE status = 'Em manutenção' AND isDelivered = 0")
    fun getMaintenanceCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM equipment WHERE status = 'Aguardando retirada' AND isDelivered = 0")
    fun getAwaitingPickupCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM equipment WHERE status = 'Consertado' AND isDelivered = 0")
    fun getRepairedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM equipment WHERE isDelivered = 1")
    fun getDeliveredCount(): Flow<Int>

    @Query("SELECT * FROM equipment WHERE (isPaid = 0 OR status = 'Aguardando retirada') AND isDelivered = 0 ORDER BY id DESC")
    fun getPendingBillingItems(): Flow<List<EquipmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipment(equipment: EquipmentEntity): Long

    @Update
    suspend fun updateEquipment(equipment: EquipmentEntity)

    @Query("DELETE FROM equipment WHERE id = :id")
    suspend fun deleteEquipmentById(id: Long)

    @Query("SELECT MAX(id) FROM equipment")
    suspend fun getMaxId(): Long?
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE status = 'Disponível' ORDER BY id DESC")
    fun getAvailableProducts(): Flow<List<ProductEntity>>

    @Query("SELECT COUNT(*) FROM products WHERE status = 'Disponível'")
    fun getAvailableProductsCount(): Flow<Int>

    @Query("SELECT * FROM products WHERE quantity <= minStock AND status = 'Disponível'")
    fun getLowStockProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE code = :code OR barcode = :code LIMIT 1")
    suspend fun getProductByCodeOrBarcode(code: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Long)
}

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun getAllClients(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getClientById(id: Long): ClientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity): Long

    @Update
    suspend fun updateClient(client: ClientEntity)

    @Query("DELETE FROM clients WHERE id = :id")
    suspend fun deleteClientById(id: Long)
}

@Dao
interface SaleDao {
    @Query("SELECT * FROM sales ORDER BY id DESC")
    fun getAllSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE id = :id")
    suspend fun getSaleById(id: Long): SaleEntity?

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    suspend fun getSaleItems(saleId: Long): List<SaleItemEntity>

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    fun getSaleItemsFlow(saleId: Long): Flow<List<SaleItemEntity>>

    @Query("SELECT SUM(finalAmount) FROM sales")
    fun getTotalSalesAmount(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItemEntity>)

    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun deleteSaleById(id: Long)
}

@Dao
interface CashRegisterDao {
    @Query("SELECT * FROM cash_registers WHERE status = 'Aberto' ORDER BY id DESC LIMIT 1")
    fun getOpenCashRegister(): Flow<CashRegisterEntity?>

    @Query("SELECT * FROM cash_registers WHERE status = 'Aberto' ORDER BY id DESC LIMIT 1")
    suspend fun getOpenCashRegisterSync(): CashRegisterEntity?

    @Query("SELECT * FROM cash_registers ORDER BY id DESC")
    fun getAllCashRegisters(): Flow<List<CashRegisterEntity>>

    @Query("SELECT * FROM cash_movements WHERE cashRegisterId = :registerId ORDER BY id DESC")
    fun getCashMovements(registerId: Long): Flow<List<CashMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashRegister(register: CashRegisterEntity): Long

    @Update
    suspend fun updateCashRegister(register: CashRegisterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashMovement(movement: CashMovementEntity): Long
}

@Dao
interface StockMovementDao {
    @Query("SELECT * FROM stock_movements ORDER BY id DESC")
    fun getAllStockMovements(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY id DESC")
    fun getProductStockMovements(productId: Long): Flow<List<StockMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMovement(movement: StockMovementEntity): Long
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY completedTimestamp DESC")
    fun getAllHistory(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity): Long

    @Query("SELECT SUM(amount) FROM history")
    fun getTotalRevenue(): Flow<Double?>
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule ORDER BY id DESC")
    fun getAllSchedules(): Flow<List<ScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ScheduleEntity): Long

    @Update
    suspend fun updateSchedule(schedule: ScheduleEntity)

    @Query("DELETE FROM schedule WHERE id = :id")
    suspend fun deleteScheduleById(id: Long)
}

@Dao
interface ChargeDao {
    @Query("SELECT * FROM charges ORDER BY id DESC")
    fun getAllCharges(): Flow<List<ChargeEntity>>

    @Query("SELECT * FROM charges WHERE isPaid = 0 ORDER BY id DESC")
    fun getPendingCharges(): Flow<List<ChargeEntity>>

    @Query("SELECT * FROM charges WHERE isPaid = 1 ORDER BY id DESC")
    fun getPaidCharges(): Flow<List<ChargeEntity>>

    @Query("SELECT * FROM charges WHERE id = :id")
    suspend fun getChargeById(id: Long): ChargeEntity?

    @Query("SELECT SUM(amount) FROM charges WHERE isPaid = 0")
    fun getTotalPendingAmount(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM charges WHERE isPaid = 1")
    fun getTotalPaidAmount(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharge(charge: ChargeEntity): Long

    @Update
    suspend fun updateCharge(charge: ChargeEntity)

    @Query("DELETE FROM charges WHERE id = :id")
    suspend fun deleteChargeById(id: Long)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1")
    fun getSettings(): Flow<WorkshopSettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 1")
    suspend fun getSettingsSync(): WorkshopSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: WorkshopSettingsEntity)
}
