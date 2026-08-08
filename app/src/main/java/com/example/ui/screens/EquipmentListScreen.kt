package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EquipmentEntity
import com.example.ui.components.StatusBadge
import com.example.util.WhatsAppUtils
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentListScreen(
    viewModel: MainViewModel,
    equipmentList: List<EquipmentEntity>,
    statusFilter: String,
    onStatusFilterChange: (String) -> Unit,
    onEditEquipment: (EquipmentEntity) -> Unit,
    onRequestStatusChange: (EquipmentEntity, String) -> Unit,
    onPrintOs: (EquipmentEntity) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var sortBy by remember { mutableStateOf("DATA_DESC") } // DATA_DESC, VALOR_DESC, OS_ASC

    var whatsAppEquipment by remember { mutableStateOf<EquipmentEntity?>(null) }
    var convertEquipment by remember { mutableStateOf<EquipmentEntity?>(null) }

    val statuses = listOf("TODOS", "Recebido", "Aguardando orçamento", "Aguardando aprovação", "Aguardando peça", "Em manutenção", "Consertado", "Aguardando retirada")

    val filteredSortedList = remember(equipmentList, statusFilter, searchQuery, sortBy) {
        equipmentList
            .filter { eq ->
                (statusFilter == "TODOS" || eq.status.equals(statusFilter, ignoreCase = true)) &&
                        (searchQuery.isBlank() ||
                                eq.clientName.contains(searchQuery, ignoreCase = true) ||
                                eq.osNumber.contains(searchQuery, ignoreCase = true) ||
                                eq.equipmentName.contains(searchQuery, ignoreCase = true) ||
                                eq.brand.contains(searchQuery, ignoreCase = true) ||
                                eq.model.contains(searchQuery, ignoreCase = true))
            }
            .sortedWith { a, b ->
                when (sortBy) {
                    "VALOR_DESC" -> (b.finalAmount.takeIf { it > 0 } ?: b.budgetAmount).compareTo(a.finalAmount.takeIf { it > 0 } ?: a.budgetAmount)
                    "OS_ASC" -> a.osNumber.compareTo(b.osNumber)
                    else -> b.id.compareTo(a.id)
                }
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Title & Search Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Gerenciamento de Ordens de Serviço",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Filtrar por nome, OS ou modelo...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    var sortExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = sortExpanded,
                        onExpandedChange = { sortExpanded = !sortExpanded }
                    ) {
                        OutlinedButton(
                            onClick = { sortExpanded = true },
                            modifier = Modifier.menuAnchor(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ordenar")
                        }
                        ExposedDropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { sortExpanded = false }
                        ) {
                            DropdownMenuItem(text = { Text("Mais Recentes") }, onClick = { sortBy = "DATA_DESC"; sortExpanded = false })
                            DropdownMenuItem(text = { Text("Maior Valor") }, onClick = { sortBy = "VALOR_DESC"; sortExpanded = false })
                            DropdownMenuItem(text = { Text("Número da OS") }, onClick = { sortBy = "OS_ASC"; sortExpanded = false })
                        }
                    }
                }
            }
        }

        // Horizontal Status Filters
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                statuses.forEach { st ->
                    val isSelected = statusFilter == st
                    FilterChip(
                        selected = isSelected,
                        onClick = { onStatusFilterChange(st) },
                        label = { Text(st, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        if (filteredSortedList.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Nenhuma Ordem de Serviço cadastrada nesta categoria/filtro.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredSortedList) { eq ->
                EquipmentItemRowCard(
                    equipment = eq,
                    onEdit = { onEditEquipment(eq) },
                    onStatusChange = { newStatus -> onRequestStatusChange(eq, newStatus) },
                    onPrint = { onPrintOs(eq) },
                    onSendToPos = { viewModel.addServiceToPosCart(eq) },
                    onWhatsApp = { whatsAppEquipment = eq },
                    onConvertAbandoned = { convertEquipment = eq }
                )
            }
        }
    }

    // WhatsApp Message Selector Dialog
    if (whatsAppEquipment != null) {
        val eq = whatsAppEquipment!!
        AlertDialog(
            onDismissRequest = { whatsAppEquipment = null },
            title = { Text("Enviar Mensagem WhatsApp", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cliente: ${eq.clientName} (${eq.clientPhone})", style = MaterialTheme.typography.bodyMedium)
                    Text("Escolha o modelo de mensagem para enviar:", style = MaterialTheme.typography.bodySmall)

                    WhatsAppUtils.MessageType.values().forEach { msgType ->
                        OutlinedButton(
                            onClick = {
                                val msg = WhatsAppUtils.buildMessage(msgType, eq)
                                WhatsAppUtils.openWhatsApp(context, eq.clientPhone, msg)
                                whatsAppEquipment = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(msgType.title, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { whatsAppEquipment = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Convert Abandoned Equipment Dialog
    if (convertEquipment != null) {
        val eq = convertEquipment!!
        var priceText by remember { mutableStateOf(if (eq.finalAmount > 0) eq.finalAmount.toString() else eq.budgetAmount.toString()) }
        var condition by remember { mutableStateOf("Consertado") }
        var descriptionText by remember { mutableStateOf("Equipamento retido/abandonado (OS ${eq.osNumber}). Testado e totalmente revisado.") }

        AlertDialog(
            onDismissRequest = { convertEquipment = null },
            title = { Text("Transformar em Produto para Venda", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Deseja converter esta OS de ${eq.equipmentName} (${eq.brand} ${eq.model}) em um produto usado à venda?",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Preço de Venda (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = descriptionText,
                        onValueChange = { descriptionText = it },
                        label = { Text("Descrição do Estado do Produto") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = priceText.toDoubleOrNull() ?: 0.0
                        viewModel.convertAbandonedEquipmentToProduct(
                            equipment = eq,
                            salePrice = price,
                            description = descriptionText,
                            condition = condition,
                            onSuccess = { convertEquipment = null }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Confirmar e Salvar Produto")
                }
            },
            dismissButton = {
                TextButton(onClick = { convertEquipment = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun EquipmentItemRowCard(
    equipment: EquipmentEntity,
    onEdit: () -> Unit,
    onStatusChange: (String) -> Unit,
    onPrint: () -> Unit,
    onSendToPos: () -> Unit,
    onWhatsApp: () -> Unit,
    onConvertAbandoned: () -> Unit
) {
    var statusMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .clickable { onEdit() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header Row: OS #, Status badge, Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = equipment.osNumber,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Box {
                        Surface(
                            modifier = Modifier.clickable { statusMenuExpanded = true }
                        ) {
                            StatusBadge(status = equipment.status)
                        }

                        DropdownMenu(
                            expanded = statusMenuExpanded,
                            onDismissRequest = { statusMenuExpanded = false }
                        ) {
                            listOf(
                                "Recebido",
                                "Aguardando orçamento",
                                "Aguardando aprovação",
                                "Aguardando peça",
                                "Em manutenção",
                                "Consertado",
                                "Aguardando retirada",
                                "Entregue",
                                "Cancelado"
                            ).forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        statusMenuExpanded = false
                                        onStatusChange(s)
                                    }
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "R$ ${String.format("%.2f", if (equipment.finalAmount > 0) equipment.finalAmount else equipment.budgetAmount)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Body Row: Client, Equipment details
            Text(
                text = "${equipment.equipmentName} - ${equipment.brand} ${equipment.model}",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Cliente: ${equipment.clientName} (${equipment.clientPhone})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Entrada: ${equipment.entryDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Defeito: ${equipment.reportedDefect}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onWhatsApp) {
                        Icon(Icons.Default.Send, contentDescription = "WhatsApp", tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onPrint) {
                        Icon(Icons.Default.Print, contentDescription = "Imprimir", modifier = Modifier.size(18.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (equipment.status == "Consertado" || equipment.status == "Aguardando retirada") {
                        OutlinedButton(
                            onClick = onSendToPos,
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.PointOfSale, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDV", style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = onConvertAbandoned,
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD97706))
                        ) {
                            Text("Virar Produto", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Button(
                        onClick = onEdit,
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Editar OS", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
