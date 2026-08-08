package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EquipmentEntity
import com.example.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentFormScreen(
    viewModel: MainViewModel,
    editingEquipment: EquipmentEntity?,
    onSave: (EquipmentEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onDuplicate: (EquipmentEntity) -> Unit,
    onPrint: (EquipmentEntity) -> Unit,
    onCancel: () -> Unit
) {
    var osNumber by remember(editingEquipment) { mutableStateOf(editingEquipment?.osNumber ?: "") }
    var clientName by remember(editingEquipment) { mutableStateOf(editingEquipment?.clientName ?: "") }
    var clientPhone by remember(editingEquipment) { mutableStateOf(editingEquipment?.clientPhone ?: "") }
    var clientWhatsapp by remember(editingEquipment) { mutableStateOf(editingEquipment?.clientWhatsapp ?: "") }
    var clientCpf by remember(editingEquipment) { mutableStateOf(editingEquipment?.clientCpf ?: "") }
    var clientAddress by remember(editingEquipment) { mutableStateOf(editingEquipment?.clientAddress ?: "") }

    var equipmentName by remember(editingEquipment) { mutableStateOf(editingEquipment?.equipmentName ?: "") }
    var category by remember(editingEquipment) { mutableStateOf(editingEquipment?.category ?: "Smartphone") }
    var brand by remember(editingEquipment) { mutableStateOf(editingEquipment?.brand ?: "") }
    var model by remember(editingEquipment) { mutableStateOf(editingEquipment?.model ?: "") }
    var serialNumber by remember(editingEquipment) { mutableStateOf(editingEquipment?.serialNumber ?: "") }
    var color by remember(editingEquipment) { mutableStateOf(editingEquipment?.color ?: "") }
    var accessories by remember(editingEquipment) { mutableStateOf(editingEquipment?.accessories ?: "") }
    var password by remember(editingEquipment) { mutableStateOf(editingEquipment?.password ?: "") }

    var reportedDefect by remember(editingEquipment) { mutableStateOf(editingEquipment?.reportedDefect ?: "") }
    var internalNotes by remember(editingEquipment) { mutableStateOf(editingEquipment?.internalNotes ?: "") }

    var budgetAmountStr by remember(editingEquipment) {
        mutableStateOf(if ((editingEquipment?.budgetAmount ?: 0.0) > 0) editingEquipment?.budgetAmount.toString() else "")
    }
    var finalAmountStr by remember(editingEquipment) {
        mutableStateOf(if ((editingEquipment?.finalAmount ?: 0.0) > 0) editingEquipment?.finalAmount.toString() else "")
    }

    val currentDateStr = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()) }
    var entryDate by remember(editingEquipment) { mutableStateOf(editingEquipment?.entryDate ?: currentDateStr) }
    var estimatedDeliveryDate by remember(editingEquipment) { mutableStateOf(editingEquipment?.estimatedDeliveryDate ?: "") }

    var status by remember(editingEquipment) { mutableStateOf(editingEquipment?.status ?: "Recebido") }
    var isStatusMenuExpanded by remember { mutableStateOf(false) }

    // Fetch auto-generated OS number if creating new
    LaunchedEffect(editingEquipment) {
        if (editingEquipment == null || editingEquipment.osNumber.isBlank()) {
            osNumber = viewModel.repository.getNextOsNumber()
        }
    }

    val categories = listOf("Smartphone", "Notebook", "Desktop", "TV/Monitor", "Console/Videogame", "Placa/Componente", "Outros")
    val statuses = listOf(
        "Recebido",
        "Aguardando orçamento",
        "Aguardando aprovação",
        "Aguardando peça",
        "Em manutenção",
        "Consertado",
        "Aguardando retirada",
        "Entregue",
        "Cancelado"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (editingEquipment != null && editingEquipment.id > 0) "Editar Equipamento / OS" else "Cadastrar Novo Equipamento",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Preencha as informações do cliente e dados técnicos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = osNumber.ifBlank { "GERANDO OS..." },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Section 1: Dados do Cliente
        FormCard(title = "1. DADOS DO CLIENTE", icon = Icons.Default.Person) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Nome do Cliente *") },
                    modifier = Modifier.weight(1.5f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = clientPhone,
                    onValueChange = { clientPhone = it },
                    label = { Text("Telefone *") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = clientWhatsapp,
                    onValueChange = { clientWhatsapp = it },
                    label = { Text("WhatsApp (com DDD)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = clientCpf,
                    onValueChange = { clientCpf = it },
                    label = { Text("CPF") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = clientAddress,
                onValueChange = { clientAddress = it },
                label = { Text("Endereço Completo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // Section 2: Dados do Equipamento
        FormCard(title = "2. DADOS DO EQUIPAMENTO", icon = Icons.Default.Devices) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = equipmentName,
                    onValueChange = { equipmentName = it },
                    label = { Text("Nome do Equipamento * (Ex: Notebook Dell)") },
                    modifier = Modifier.weight(1.5f),
                    singleLine = true
                )

                // Category dropdown
                var catExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = !catExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoria") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = catExpanded,
                        onDismissRequest = { catExpanded = false }
                    ) {
                        categories.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c) },
                                onClick = {
                                    category = c
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Marca *") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Modelo *") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = serialNumber,
                    onValueChange = { serialNumber = it },
                    label = { Text("Número de Série") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = { Text("Cor") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = accessories,
                    onValueChange = { accessories = it },
                    label = { Text("Acessórios (Carregador, Cabo...)") },
                    modifier = Modifier.weight(1.5f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Senha / Padrão") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        // Section 3: Defeito e Observações
        FormCard(title = "3. DEFEITO E OBSERVAÇÕES", icon = Icons.Default.BugReport) {
            OutlinedTextField(
                value = reportedDefect,
                onValueChange = { reportedDefect = it },
                label = { Text("Defeito Informado *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = internalNotes,
                onValueChange = { internalNotes = it },
                label = { Text("Observações Internas (Técnico)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }

        // Section 4: Orçamento, Status e Datas
        FormCard(title = "4. VALORES, STATUS E DATAS", icon = Icons.Default.AttachMoney) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = budgetAmountStr,
                    onValueChange = { budgetAmountStr = it },
                    label = { Text("Valor Orçamento (R$)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = finalAmountStr,
                    onValueChange = { finalAmountStr = it },
                    label = { Text("Valor Final (R$)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = entryDate,
                    onValueChange = { entryDate = it },
                    label = { Text("Data Entrada") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = estimatedDeliveryDate,
                    onValueChange = { estimatedDeliveryDate = it },
                    label = { Text("Data Prevista Entrega") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Status Selector Dropdown
            ExposedDropdownMenuBox(
                expanded = isStatusMenuExpanded,
                onExpandedChange = { isStatusMenuExpanded = !isStatusMenuExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = status,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status do Atendimento") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isStatusMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = isStatusMenuExpanded,
                    onDismissRequest = { isStatusMenuExpanded = false }
                ) {
                    statuses.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s, fontWeight = FontWeight.Bold) },
                            onClick = {
                                status = s
                                isStatusMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Action Buttons Row (Salvar, Editar, Excluir, Duplicar, Imprimir)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (clientName.isBlank() || equipmentName.isBlank() || reportedDefect.isBlank()) {
                            return@Button
                        }
                        val budgetVal = budgetAmountStr.toDoubleOrNull() ?: 0.0
                        val finalVal = finalAmountStr.toDoubleOrNull() ?: 0.0
                        val eq = EquipmentEntity(
                            id = editingEquipment?.id ?: 0L,
                            osNumber = osNumber,
                            clientName = clientName,
                            clientPhone = clientPhone,
                            clientWhatsapp = clientWhatsapp,
                            clientCpf = clientCpf,
                            clientAddress = clientAddress,
                            equipmentName = equipmentName,
                            category = category,
                            brand = brand,
                            model = model,
                            serialNumber = serialNumber,
                            color = color,
                            accessories = accessories,
                            password = password,
                            reportedDefect = reportedDefect,
                            internalNotes = internalNotes,
                            budgetAmount = budgetVal,
                            finalAmount = finalVal,
                            entryDate = entryDate,
                            estimatedDeliveryDate = estimatedDeliveryDate,
                            status = status
                        )
                        onSave(eq)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salvar OS", fontWeight = FontWeight.Bold)
                }

                if (editingEquipment != null && editingEquipment.id > 0) {
                    OutlinedButton(
                        onClick = { onDuplicate(editingEquipment) }
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Duplicar", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Duplicar")
                    }

                    OutlinedButton(
                        onClick = { onPrint(editingEquipment) }
                    ) {
                        Icon(Icons.Default.Print, contentDescription = "Imprimir OS", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Imprimir")
                    }

                    IconButton(
                        onClick = { onDelete(editingEquipment.id) },
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFFDC2626))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Excluir")
                    }
                }
            }
        }
    }
}

@Composable
private fun FormCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            content()
        }
    }
}
