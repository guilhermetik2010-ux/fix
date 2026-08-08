package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.PrintReceiptDialog
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.PosCartItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    viewModel: MainViewModel,
    productsList: List<ProductEntity>,
    activeEquipment: List<EquipmentEntity>,
    clientsList: List<ClientEntity>,
    openCashRegister: CashRegisterEntity?,
    cartItems: List<PosCartItem>,
    discountValue: Double,
    discountIsPercent: Boolean,
    selectedClient: ClientEntity?,
    searchQuery: String,
    selectedCategory: String,
    settings: WorkshopSettingsEntity,
    lastSaleForReceipt: Pair<SaleEntity, List<SaleItemEntity>>?,
    showReceiptDialog: Boolean
) {
    var showPaymentDialog by remember { mutableStateOf(false) }
    var showOpenCashDialog by remember { mutableStateOf(false) }
    var showCloseCashDialog by remember { mutableStateOf(false) }
    var showCashMovementDialog by remember { mutableStateOf(false) }

    var paymentMethod by remember { mutableStateOf("Dinheiro") }
    var amountReceivedText by remember { mutableStateOf("") }
    var saleNotes by remember { mutableStateOf("") }

    var openCashAmountText by remember { mutableStateOf("100.00") }
    var closeCashReportedText by remember { mutableStateOf("") }
    var closeCashNotes by remember { mutableStateOf("") }

    var movementType by remember { mutableStateOf("Saída/Sangria") }
    var movementAmountText by remember { mutableStateOf("") }
    var movementDescText by remember { mutableStateOf("") }

    var discountInputText by remember { mutableStateOf(if (discountValue > 0) discountValue.toString() else "") }
    var showDiscountDialog by remember { mutableStateOf(false) }
    var showClientSelectDialog by remember { mutableStateOf(false) }

    // Categories
    val categories = remember(productsList) {
        listOf("Todos", "Serviços OS") + productsList.map { it.category }.distinct().filter { it.isNotBlank() }
    }

    // Filter products
    val filteredProducts = remember(productsList, searchQuery, selectedCategory) {
        productsList.filter { p ->
            val matchSearch = searchQuery.isBlank() ||
                    p.name.contains(searchQuery, ignoreCase = true) ||
                    p.code.contains(searchQuery, ignoreCase = true) ||
                    p.barcode.contains(searchQuery, ignoreCase = true) ||
                    p.brand.contains(searchQuery, ignoreCase = true)
            val matchCategory = selectedCategory == "Todos" || p.category == selectedCategory
            matchSearch && matchCategory && p.quantity > 0
        }
    }

    // Filter equipment for OS service items
    val filteredEquipment = remember(activeEquipment, searchQuery, selectedCategory) {
        if (selectedCategory != "Todos" && selectedCategory != "Serviços OS") emptyList()
        else activeEquipment.filter { eq ->
            (eq.status == "Consertado" || eq.status == "Aguardando retirada" || eq.budgetAmount > 0) &&
                    (searchQuery.isBlank() ||
                            eq.osNumber.contains(searchQuery, ignoreCase = true) ||
                            eq.clientName.contains(searchQuery, ignoreCase = true) ||
                            eq.equipmentName.contains(searchQuery, ignoreCase = true))
        }
    }

    val subtotal = remember(cartItems) { cartItems.sumOf { it.totalPrice } }
    val calculatedDiscount = remember(subtotal, discountValue, discountIsPercent) {
        if (discountIsPercent) (subtotal * (discountValue / 100.0)).coerceAtMost(subtotal)
        else discountValue.coerceAtMost(subtotal)
    }
    val finalTotal = (subtotal - calculatedDiscount).coerceAtLeast(0.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Cash Register Status Bar
        Surface(
            color = if (openCashRegister != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (openCashRegister != null) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (openCashRegister != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (openCashRegister != null) "CAIXA ABERTO" else "CAIXA FECHADO",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (openCashRegister != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                        )
                        if (openCashRegister != null) {
                            val cashInBox = openCashRegister.initialAmount + openCashRegister.totalCash - openCashRegister.totalOutflows
                            Text(
                                text = "Aberto em: ${openCashRegister.openedDate} | Saldo Dinheiro: R$ %.2f".format(cashInBox),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            Text(
                                text = "Abra o caixa para iniciar o registro de vendas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (openCashRegister == null) {
                        Button(
                            onClick = { showOpenCashDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PointOfSale, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Abrir Caixa", fontSize = 12.sp)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showCashMovementDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.SyncAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sangria / Aporte", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val expected = openCashRegister.initialAmount + openCashRegister.totalCash + openCashRegister.totalPix + openCashRegister.totalDebit + openCashRegister.totalCredit + openCashRegister.totalOther - openCashRegister.totalOutflows
                                closeCashReportedText = "%.2f".format(expected)
                                showCloseCashDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Fechar Caixa", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Split Layout: Left (Catalog / Products) & Right (Shopping Cart)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth > 800.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Left Catalog Section
                    Box(modifier = Modifier.weight(1.3f)) {
                        PosCatalogSection(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setPosSearchQuery(it) },
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onSelectCategory = { viewModel.setPosSelectedCategory(it) },
                            products = filteredProducts,
                            equipmentServices = filteredEquipment,
                            onAddProduct = { viewModel.addToPosCart(it) },
                            onAddEquipment = { viewModel.addServiceToPosCart(it) }
                        )
                    }

                    // Right Cart Section
                    Box(modifier = Modifier.weight(1f)) {
                        PosCartSection(
                            cartItems = cartItems,
                            subtotal = subtotal,
                            discount = calculatedDiscount,
                            finalTotal = finalTotal,
                            selectedClient = selectedClient,
                            onSelectClientClick = { showClientSelectDialog = true },
                            onOpenDiscountDialog = { showDiscountDialog = true },
                            onUpdateQuantity = { item, qty -> viewModel.updateCartQuantity(item, qty) },
                            onRemoveItem = { viewModel.removeCartItem(it) },
                            onClearCart = { viewModel.clearPosCart() },
                            onCheckout = { showPaymentDialog = true }
                        )
                    }
                }
            } else {
                // Mobile Vertical Layout: Tabs or Stacked View
                var mobileTab by remember { mutableStateOf(0) } // 0: Catalog, 1: Cart

                Column(modifier = Modifier.fillMaxSize()) {
                    TabRow(selectedTabIndex = mobileTab) {
                        Tab(
                            selected = mobileTab == 0,
                            onClick = { mobileTab = 0 },
                            text = { Text("Produtos & Serviços") },
                            icon = { Icon(Icons.Default.Storefront, contentDescription = null) }
                        )
                        Tab(
                            selected = mobileTab == 1,
                            onClick = { mobileTab = 1 },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Carrinho")
                                    if (cartItems.isNotEmpty()) {
                                        Badge { Text("${cartItems.sumOf { it.quantity }}") }
                                    }
                                }
                            },
                            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) }
                        )
                    }

                    if (mobileTab == 0) {
                        PosCatalogSection(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setPosSearchQuery(it) },
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onSelectCategory = { viewModel.setPosSelectedCategory(it) },
                            products = filteredProducts,
                            equipmentServices = filteredEquipment,
                            onAddProduct = { viewModel.addToPosCart(it) },
                            onAddEquipment = { viewModel.addServiceToPosCart(it) }
                        )
                    } else {
                        PosCartSection(
                            cartItems = cartItems,
                            subtotal = subtotal,
                            discount = calculatedDiscount,
                            finalTotal = finalTotal,
                            selectedClient = selectedClient,
                            onSelectClientClick = { showClientSelectDialog = true },
                            onOpenDiscountDialog = { showDiscountDialog = true },
                            onUpdateQuantity = { item, qty -> viewModel.updateCartQuantity(item, qty) },
                            onRemoveItem = { viewModel.removeCartItem(it) },
                            onClearCart = { viewModel.clearPosCart() },
                            onCheckout = { showPaymentDialog = true }
                        )
                    }
                }
            }
        }
    }

    // Client Selection Dialog
    if (showClientSelectDialog) {
        AlertDialog(
            onDismissRequest = { showClientSelectDialog = false },
            title = { Text("Selecionar Cliente para a Venda") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.selectPosClient(null)
                            showClientSelectDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cliente Avulso (Não Identificado)")
                    }

                    HorizontalDivider()

                    if (clientsList.isEmpty()) {
                        Text(
                            text = "Nenhum cliente cadastrado ainda. Cadastre clientes na aba 'Clientes'.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 300.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(clientsList) { client ->
                                Surface(
                                    onClick = {
                                        viewModel.selectPosClient(client)
                                        showClientSelectDialog = false
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(client.name, fontWeight = FontWeight.Bold)
                                            if (client.phone.isNotBlank()) Text("Tel: ${client.phone}", fontSize = 12.sp)
                                        }
                                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showClientSelectDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Discount Dialog
    if (showDiscountDialog) {
        AlertDialog(
            onDismissRequest = { showDiscountDialog = false },
            title = { Text("Aplicar Desconto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = discountInputText,
                        onValueChange = { discountInputText = it },
                        label = { Text("Valor do Desconto") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !discountIsPercent,
                            onClick = { viewModel.setCartDiscount(discountInputText.toDoubleOrNull() ?: 0.0, false) },
                            label = { Text("Reais (R$)") }
                        )
                        FilterChip(
                            selected = discountIsPercent,
                            onClick = { viewModel.setCartDiscount(discountInputText.toDoubleOrNull() ?: 0.0, true) },
                            label = { Text("Porcentagem (%)") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val valD = discountInputText.toDoubleOrNull() ?: 0.0
                    viewModel.setCartDiscount(valD, discountIsPercent)
                    showDiscountDialog = false
                }) { Text("Aplicar") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscountDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Checkout / Payment Modal
    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Finalizar Venda - R$ %.2f".format(finalTotal), fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Forma de Pagamento:", style = MaterialTheme.typography.labelLarge)

                    val paymentOptions = listOf("Dinheiro", "Pix", "Cartão de Débito", "Cartão de Crédito", "Outros")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(paymentOptions) { option ->
                            FilterChip(
                                selected = paymentMethod == option,
                                onClick = { paymentMethod = option },
                                label = { Text(option) },
                                leadingIcon = {
                                    if (paymentMethod == option) Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                    }

                    if (paymentMethod == "Dinheiro") {
                        OutlinedTextField(
                            value = amountReceivedText,
                            onValueChange = { amountReceivedText = it },
                            label = { Text("Valor Recebido em Dinheiro (R$)") },
                            placeholder = { Text("Ex: %.2f".format(finalTotal)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val receivedVal = amountReceivedText.toDoubleOrNull() ?: finalTotal
                        val changeVal = (receivedVal - finalTotal).coerceAtLeast(0.0)

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Troco a Devolver:", fontWeight = FontWeight.Bold)
                                Text(
                                    "R$ %.2f".format(changeVal),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = saleNotes,
                        onValueChange = { saleNotes = it },
                        label = { Text("Observações da Venda (Opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val received = if (paymentMethod == "Dinheiro") (amountReceivedText.toDoubleOrNull() ?: finalTotal) else finalTotal
                        viewModel.finalizePosSale(
                            paymentMethod = paymentMethod,
                            amountReceived = received,
                            notes = saleNotes,
                            onSuccess = {
                                showPaymentDialog = false
                                amountReceivedText = ""
                                saleNotes = ""
                            }
                        )
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Confirmar Venda")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Open Cash Register Dialog
    if (showOpenCashDialog) {
        AlertDialog(
            onDismissRequest = { showOpenCashDialog = false },
            title = { Text("Abrir Caixa do Dia") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Informe o valor de fundo/troco inicial em dinheiro no caixa:")
                    OutlinedTextField(
                        value = openCashAmountText,
                        onValueChange = { openCashAmountText = it },
                        label = { Text("Valor Inicial (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val initialVal = openCashAmountText.toDoubleOrNull() ?: 0.0
                    viewModel.openCashRegister(initialVal)
                    showOpenCashDialog = false
                }) { Text("Confirmar Abertura") }
            },
            dismissButton = {
                TextButton(onClick = { showOpenCashDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Close Cash Register Dialog
    if (showCloseCashDialog && openCashRegister != null) {
        val expected = openCashRegister.initialAmount + openCashRegister.totalCash + openCashRegister.totalPix + openCashRegister.totalDebit + openCashRegister.totalCredit + openCashRegister.totalOther - openCashRegister.totalOutflows

        AlertDialog(
            onDismissRequest = { showCloseCashDialog = false },
            title = { Text("Fechamento de Caixa") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Resumo do Caixa de Hoje:", style = MaterialTheme.typography.labelLarge)
                    Text("• Fundo Inicial: R$ %.2f".format(openCashRegister.initialAmount))
                    Text("• Total Vendas Dinheiro: R$ %.2f".format(openCashRegister.totalCash))
                    Text("• Total Pix: R$ %.2f".format(openCashRegister.totalPix))
                    Text("• Total Cartões: R$ %.2f".format(openCashRegister.totalDebit + openCashRegister.totalCredit))
                    Text("• Total Saídas/Sangrias: R$ %.2f".format(openCashRegister.totalOutflows))
                    Text("• Valor Esperado Total: R$ %.2f".format(expected), fontWeight = FontWeight.Bold)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    OutlinedTextField(
                        value = closeCashReportedText,
                        onValueChange = { closeCashReportedText = it },
                        label = { Text("Valor Contado/Informado no Caixa (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val reported = closeCashReportedText.toDoubleOrNull() ?: expected
                    val diff = reported - expected

                    Text(
                        text = "Diferença: R$ %.2f %s".format(diff, if (diff < 0) "(Falta)" else if (diff > 0) "(Sobra)" else "(Exato)"),
                        color = if (diff < 0) Color.Red else if (diff > 0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = closeCashNotes,
                        onValueChange = { closeCashNotes = it },
                        label = { Text("Observações do Fechamento") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val reported = closeCashReportedText.toDoubleOrNull() ?: expected
                        viewModel.closeCashRegister(reported, closeCashNotes)
                        showCloseCashDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Confirmar Fechamento") }
            },
            dismissButton = {
                TextButton(onClick = { showCloseCashDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Cash Movement (Sangria / Aporte) Dialog
    if (showCashMovementDialog && openCashRegister != null) {
        AlertDialog(
            onDismissRequest = { showCashMovementDialog = false },
            title = { Text("Registrar Movimentação no Caixa") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = movementType == "Saída/Sangria",
                            onClick = { movementType = "Saída/Sangria" },
                            label = { Text("Sangria (Saída)") }
                        )
                        FilterChip(
                            selected = movementType == "Aporte",
                            onClick = { movementType = "Aporte" },
                            label = { Text("Aporte (Entrada)") }
                        )
                    }

                    OutlinedTextField(
                        value = movementAmountText,
                        onValueChange = { movementAmountText = it },
                        label = { Text("Valor (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = movementDescText,
                        onValueChange = { movementDescText = it },
                        label = { Text("Motivo / Descrição") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amount = movementAmountText.toDoubleOrNull() ?: 0.0
                    if (amount > 0 && movementDescText.isNotBlank()) {
                        viewModel.addCashMovement(movementType, amount, movementDescText)
                        showCashMovementDialog = false
                        movementAmountText = ""
                        movementDescText = ""
                    }
                }) { Text("Registrar") }
            },
            dismissButton = {
                TextButton(onClick = { showCashMovementDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Print Receipt Dialog After Sale
    if (showReceiptDialog && lastSaleForReceipt != null) {
        PrintReceiptDialog(
            sale = lastSaleForReceipt.first,
            items = lastSaleForReceipt.second,
            settings = settings,
            onDismiss = { viewModel.closeReceiptDialog() }
        )
    }
}

@Composable
private fun PosCatalogSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    products: List<ProductEntity>,
    equipmentServices: List<EquipmentEntity>,
    onAddProduct: (ProductEntity) -> Unit,
    onAddEquipment: (EquipmentEntity) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Pesquisar produto pelo nome, código ou leitor de código de barras...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category) },
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Grid of Available Products & Services
            if (products.isEmpty() && equipmentServices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum produto ou serviço encontrado para os filtros aplicados.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(products) { product ->
                        Card(
                            onClick = { onAddProduct(product) },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = product.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                        Text("${product.quantity} un", fontSize = 10.sp)
                                    }
                                }

                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "${product.brand} ${product.model}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "R$ %.2f".format(product.price),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(
                                        onClick = { onAddProduct(product) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.AddShoppingCart, contentDescription = "Adicionar", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }

                    items(equipmentServices) { eq ->
                        Card(
                            onClick = { onAddEquipment(eq) },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = eq.osNumber,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    Text(
                                        text = "Serviço OS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }

                                Text(
                                    text = eq.equipmentName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "Cliente: ${eq.clientName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                val price = if (eq.finalAmount > 0) eq.finalAmount else eq.budgetAmount
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "R$ %.2f".format(price),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    IconButton(
                                        onClick = { onAddEquipment(eq) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.AddCircle, contentDescription = "Cobrar OS", tint = MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PosCartSection(
    cartItems: List<PosCartItem>,
    subtotal: Double,
    discount: Double,
    finalTotal: Double,
    selectedClient: ClientEntity?,
    onSelectClientClick: () -> Unit,
    onOpenDiscountDialog: () -> Unit,
    onUpdateQuantity: (PosCartItem, Int) -> Unit,
    onRemoveItem: (PosCartItem) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Shopping Cart & Client Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Carrinho de Venda",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    if (cartItems.isNotEmpty()) {
                        TextButton(onClick = onClearCart) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limpar", fontSize = 12.sp)
                        }
                    }
                }

                // Client selector bar
                Surface(
                    onClick = onSelectClientClick,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                text = selectedClient?.name ?: "Cliente Avulso (Clique para selecionar)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                        }
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            // Cart Items List
            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.RemoveShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Carrinho vazio. Adicione produtos ou serviços da lista.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(cartItems) { item ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Un: R$ %.2f".format(item.unitPrice),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { onUpdateQuantity(item, item.quantity - 1) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Diminuir", modifier = Modifier.size(18.dp))
                                    }

                                    Text(
                                        text = "${item.quantity}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )

                                    IconButton(
                                        onClick = { onUpdateQuantity(item, item.quantity + 1) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.AddCircleOutline, contentDescription = "Aumentar", modifier = Modifier.size(18.dp))
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = "R$ %.2f".format(item.totalPrice),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )

                                    IconButton(
                                        onClick = { onRemoveItem(item) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Financial Summary & Checkout Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Subtotal:", style = MaterialTheme.typography.bodyMedium)
                    Text("R$ %.2f".format(subtotal), style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.clickable { onOpenDiscountDialog() }
                    ) {
                        Text("Desconto:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    }
                    Text("- R$ %.2f".format(discount), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL:",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "R$ %.2f".format(finalTotal),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Button(
                    onClick = onCheckout,
                    enabled = cartItems.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "FINALIZAR VENDA (R$ %.2f)".format(finalTotal),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
