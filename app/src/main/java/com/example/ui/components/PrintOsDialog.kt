package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.EquipmentEntity
import com.example.data.WorkshopSettingsEntity

@Composable
fun PrintOsDialog(
    equipment: EquipmentEntity,
    settings: WorkshopSettingsEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.9f)
                .padding(12.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Dialog Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ordem de Serviço (Pré-visualização)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                    )
                    Row {
                        IconButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        """
                                        --- ${settings.shopName} ---
                                        ORDEM DE SERVIÇO: ${equipment.osNumber}
                                        Cliente: ${equipment.clientName} (${equipment.clientPhone})
                                        Equipamento: ${equipment.equipmentName} (${equipment.brand} ${equipment.model})
                                        Defect: ${equipment.reportedDefect}
                                        Valor Orçamento: R$ ${String.format("%.2f", equipment.budgetAmount)}
                                        Valor Final: R$ ${String.format("%.2f", equipment.finalAmount)}
                                        Data de Entrada: ${equipment.entryDate}
                                        Status: ${equipment.status}
                                        ---------------------------
                                        """.trimIndent()
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Compartilhar OS"))
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Compartilhar OS", tint = Color(0xFF111827))
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Fechar", tint = Color(0xFF111827))
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFE5E7EB))

                // Scrollable Printable Receipt Layout
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Document Box
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = settings.shopName.uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = Color(0xFF111827)
                                )
                            )
                            Text(
                                text = "Tel/WhatsApp: ${settings.shopPhone} | ${settings.shopWhatsapp}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF4B5563)
                            )
                            Text(
                                text = settings.shopAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF4B5563)
                            )
                        }

                        // OS Number Badge
                        Surface(
                            color = Color(0xFF111827),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "ORDEM DE SERVIÇO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color(0xFF9CA3AF)
                                )
                                Text(
                                    text = equipment.osNumber,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 2.dp)

                    // Client Information Box
                    ReceiptSectionTitle("1. DADOS DO CLIENTE")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReceiptRow("Cliente:", equipment.clientName)
                        ReceiptRow("Telefone / WA:", "${equipment.clientPhone} / ${equipment.clientWhatsapp}")
                        if (equipment.clientCpf.isNotBlank()) ReceiptRow("CPF:", equipment.clientCpf)
                        if (equipment.clientAddress.isNotBlank()) ReceiptRow("Endereço:", equipment.clientAddress)
                    }

                    // Equipment Information Box
                    ReceiptSectionTitle("2. DADOS DO EQUIPAMENTO")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReceiptRow("Equipamento:", "${equipment.equipmentName} (${equipment.category})")
                        ReceiptRow("Marca / Modelo:", "${equipment.brand} - ${equipment.model}")
                        if (equipment.serialNumber.isNotBlank()) ReceiptRow("N° Série:", equipment.serialNumber)
                        if (equipment.color.isNotBlank()) ReceiptRow("Cor:", equipment.color)
                        if (equipment.accessories.isNotBlank()) ReceiptRow("Acessórios:", equipment.accessories)
                        if (equipment.password.isNotBlank()) ReceiptRow("Senha/Padrão:", equipment.password)
                    }

                    // Defect & Technical Notes
                    ReceiptSectionTitle("3. DIAGNÓSTICO & SERVIÇOS")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReceiptRow("Defeito Informado:", equipment.reportedDefect)
                        if (equipment.internalNotes.isNotBlank()) ReceiptRow("Obs. Técnicas:", equipment.internalNotes)
                        ReceiptRow("Data de Entrada:", equipment.entryDate)
                        if (equipment.estimatedDeliveryDate.isNotBlank()) ReceiptRow("Previsão Entrega:", equipment.estimatedDeliveryDate)
                        ReceiptRow("Status Atual:", equipment.status)
                    }

                    // Values Box
                    ReceiptSectionTitle("4. VALORES E ORÇAMENTO")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF9FAFB), shape = RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(6.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Orçamento Previsto:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4B5563))
                            Text(
                                "R$ ${String.format("%.2f", equipment.budgetAmount)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("VALOR FINAL:", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4B5563))
                            Text(
                                "R$ ${String.format("%.2f", equipment.finalAmount)}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, color = Color(0xFF2563EB))
                            )
                        }
                    }

                    // Barcode & QR Code Graphic
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(modifier = Modifier.size(width = 160.dp, height = 36.dp)) {
                                val barWidth = 4f
                                val spacing = 3f
                                var startX = 0f
                                val pattern = listOf(2, 1, 3, 1, 2, 4, 1, 2, 1, 3, 2, 1, 4, 1, 2, 3)
                                pattern.forEachIndexed { index, widthFactor ->
                                    if (index % 2 == 0) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(startX, 0f),
                                            size = androidx.compose.ui.geometry.Size(barWidth * widthFactor, size.height)
                                        )
                                    }
                                    startX += (barWidth * widthFactor) + spacing
                                }
                            }
                            Text(
                                text = equipment.osNumber,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                                color = Color.Black
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(modifier = Modifier.size(44.dp)) {
                                drawRect(color = Color.Black)
                                drawRect(color = Color.White, topLeft = Offset(8f, 8f), size = androidx.compose.ui.geometry.Size(12f, 12f))
                                drawRect(color = Color.Black, topLeft = Offset(10f, 10f), size = androidx.compose.ui.geometry.Size(8f, 8f))

                                drawRect(color = Color.White, topLeft = Offset(size.width - 20f, 8f), size = androidx.compose.ui.geometry.Size(12f, 12f))
                                drawRect(color = Color.Black, topLeft = Offset(size.width - 18f, 10f), size = androidx.compose.ui.geometry.Size(8f, 8f))

                                drawRect(color = Color.White, topLeft = Offset(8f, size.height - 20f), size = androidx.compose.ui.geometry.Size(12f, 12f))
                                drawRect(color = Color.Black, topLeft = Offset(10f, size.height - 18f), size = androidx.compose.ui.geometry.Size(8f, 8f))
                            }
                            Text("QR Code OS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color(0xFF6B7280))
                        }
                    }

                    // Signature line
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HorizontalDivider(modifier = Modifier.width(220.dp), color = Color.Black, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Assinatura do Cliente / De acordo",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color(0xFF4B5563)
                        )
                    }
                }

                // Bottom Action
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "ORDEM DE SERVIÇO ${equipment.osNumber}\nCliente: ${equipment.clientName}\nEquipamento: ${equipment.equipmentName}\nValor: R$ ${equipment.finalAmount}\nAssistência: ${settings.shopName}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Imprimir / Compartlhar OS"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827))
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Imprimir / Enviar Ordem de Serviço", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ReceiptSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
        color = Color(0xFF374151)
    )
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = Color(0xFF4B5563))
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF111827), textAlign = TextAlign.End)
    }
}
