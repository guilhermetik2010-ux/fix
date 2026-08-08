package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientEntity
import com.example.data.EquipmentEntity
import com.example.data.SaleEntity
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(
    viewModel: MainViewModel,
    clientsList: List<ClientEntity>,
    allEquipment: List<EquipmentEntity>,
    allSales: List<SaleEntity>
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    var showClientDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }

    var clientToDelete by remember { mutableStateOf<ClientEntity?>(null) }
    var clientDetailsForView by remember { mutableStateOf<ClientEntity?>(null) }

    // Form fields
    var nameText by remember { mutableStateOf("") }
    var phoneText by remember { mutableStateOf("") }
    var whatsappText by remember { mutableStateOf("") }
    var cpfText by remember { mutableStateOf("") }
    var addressText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }

    fun openForm(client: ClientEntity? = null) {
        editingClient = client
        if (client != null) {
            nameText = client.name
            phoneText = client.phone
            whatsappText = client.whatsapp
            cpfText = client.cpf
            addressText = client.address
            notesText = client.notes
        } else {
            nameText = ""
            phoneText = ""
            whatsappText = ""
            cpfText = ""
            addressText = ""
            notesText = ""
        }
        showClientDialog = true
    }

    val filteredClients = remember(clientsList, searchQuery) {
        clientsList.filter { c ->
            searchQuery.isBlank() ||
                    c.name.contains(searchQuery, ignoreCase = true) ||
                    c.phone.contains(searchQuery, ignoreCase = true) ||
                    c.whatsapp.contains(searchQuery, ignoreCase = true) ||
                    c.cpf.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row: Search & Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Pesquisar cliente por nome, telefone ou CPF...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { openForm(null) },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Novo Cliente")
            }
        }

        if (filteredClients.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nenhum cliente cadastrado.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredClients) { client ->
                    val clientEquipment = remember(allEquipment, client) {
                        allEquipment.filter {
                            it.clientName.equals(client.name, ignoreCase = true) ||
                                    (client.phone.isNotBlank() && it.clientPhone.contains(client.phone))
                        }
                    }

                    val clientSales = remember(allSales, client) {
                        allSales.filter {
                            it.clientId == client.id || (it.clientName.isNotBlank() && it.clientName.equals(client.name, ignoreCase = true))
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                                    Text(
                                        text = client.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }

                                Row {
                                    IconButton(onClick = { openForm(client) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { clientToDelete = client }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                if (client.phone.isNotBlank()) Text("Tel: ${client.phone}", style = MaterialTheme.typography.bodySmall)
                                if (client.cpf.isNotBlank()) Text("CPF: ${client.cpf}", style = MaterialTheme.typography.bodySmall)
                            }

                            if (client.address.isNotBlank()) {
                                Text("Endereço: ${client.address}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                        Text("${clientEquipment.size} Equipamento(s) OS", fontSize = 11.sp)
                                    }
                                    Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                        Text("${clientSales.size} Venda(s) PDV", fontSize = 11.sp)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val whatsNum = client.whatsapp.ifEmpty { client.phone }
                                    if (whatsNum.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                val cleanNum = whatsNum.replace(Regex("[^0-9]"), "")
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=55$cleanNum"))
                                                context.startActivity(intent)
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("WhatsApp", fontSize = 12.sp)
                                        }
                                    }

                                    Button(
                                        onClick = { clientDetailsForView = client },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Histórico", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Client Dialog
    if (showClientDialog) {
        AlertDialog(
            onDismissRequest = { showClientDialog = false },
            title = { Text(if (editingClient == null) "Cadastrar Novo Cliente" else "Editar Cliente") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text("Nome do Cliente *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = phoneText,
                        onValueChange = { phoneText = it },
                        label = { Text("Telefone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = whatsappText,
                        onValueChange = { whatsappText = it },
                        label = { Text("WhatsApp (com DDD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = cpfText,
                        onValueChange = { cpfText = it },
                        label = { Text("CPF (Opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = addressText,
                        onValueChange = { addressText = it },
                        label = { Text("Endereço Completo") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Observações") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nameText.isNotBlank()) {
                        val client = ClientEntity(
                            id = editingClient?.id ?: 0L,
                            name = nameText,
                            phone = phoneText,
                            whatsapp = whatsappText,
                            cpf = cpfText,
                            address = addressText,
                            notes = notesText,
                            createdDate = editingClient?.createdDate ?: ""
                        )
                        viewModel.saveClient(client)
                        showClientDialog = false
                    } else {
                        Toast.makeText(context, "Preencha o nome do cliente", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Salvar") }
            },
            dismissButton = {
                TextButton(onClick = { showClientDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Confirmation Delete Dialog
    if (clientToDelete != null) {
        val client = clientToDelete!!
        AlertDialog(
            onDismissRequest = { clientToDelete = null },
            title = { Text("Excluir Cliente") },
            text = { Text("Tem certeza que deseja excluir o cliente '${client.name}'? Esta ação não poderá ser desfeita.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteClient(client.id)
                        clientToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Excluir") }
            },
            dismissButton = {
                OutlinedButton(onClick = { clientToDelete = null }) { Text("Cancelar") }
            }
        )
    }

    // Client History Details Modal
    if (clientDetailsForView != null) {
        val client = clientDetailsForView!!
        val clientEquipment = remember(allEquipment, client) {
            allEquipment.filter {
                it.clientName.equals(client.name, ignoreCase = true) ||
                        (client.phone.isNotBlank() && it.clientPhone.contains(client.phone))
            }
        }
        val clientSales = remember(allSales, client) {
            allSales.filter {
                it.clientId == client.id || (it.clientName.isNotBlank() && it.clientName.equals(client.name, ignoreCase = true))
            }
        }

        AlertDialog(
            onDismissRequest = { clientDetailsForView = null },
            title = { Text("Histórico do Cliente: ${client.name}") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Equipamentos / Ordens de Serviço:", style = MaterialTheme.typography.labelLarge)
                    if (clientEquipment.isEmpty()) {
                        Text("Nenhum equipamento registrado.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        clientEquipment.forEach { eq ->
                            Text("• OS: ${eq.osNumber} | ${eq.equipmentName} - Status: ${eq.status} (R$ %.2f)".format(eq.finalAmount.ifZero(eq.budgetAmount)), fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider()

                    Text("Compras no PDV:", style = MaterialTheme.typography.labelLarge)
                    if (clientSales.isEmpty()) {
                        Text("Nenhuma compra no PDV registrada.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        clientSales.forEach { sale ->
                            Text("• Venda: ${sale.saleNumber} em ${sale.date} - Total: R$ %.2f (${sale.paymentMethod})".format(sale.finalAmount), fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { clientDetailsForView = null }) { Text("Fechar") }
            }
        )
    }
}

private fun Double.ifZero(other: Double): Double = if (this > 0) this else other
