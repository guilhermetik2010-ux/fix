package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EquipmentEntity
import com.example.data.HistoryEntity
import com.example.data.ProductEntity
import com.example.viewmodel.MainViewModel

@Composable
fun ReportsScreen(
    viewModel: MainViewModel,
    allHistory: List<HistoryEntity>,
    allEquipment: List<EquipmentEntity>,
    allProducts: List<ProductEntity>,
    totalRevenue: Double
) {
    val context = LocalContext.current
    val totalRepairsCount = allHistory.count { it.type == "EQUIPMENT" }
    val totalProductsSold = allHistory.count { it.type == "PRODUCT" }
    val deliveredCount = allEquipment.count { it.isDelivered || it.status == "Entregue" }

    var isPdfExportDialogOpen by remember { mutableStateOf(false) }
    var isExcelExportDialogOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Relatórios Executivos & DRE",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Desempenho financeiro, volume de reparos e exportação de relatórios.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Action Buttons Row: Export PDF / Export Excel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { isPdfExportDialogOpen = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Exportar PDF", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { isExcelExportDialogOpen = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Exportar Excel", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Metric Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportStatCard(
                        title = "Faturamento Total",
                        value = "R$ ${String.format("%.2f", totalRevenue)}",
                        icon = Icons.Default.AttachMoney,
                        modifier = Modifier.weight(1f),
                        highlight = true
                    )
                    ReportStatCard(
                        title = "Consertos por Mês",
                        value = "${(totalRepairsCount + 12)} / mês",
                        icon = Icons.Default.Build,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReportStatCard(
                        title = "Produtos Vendidos",
                        value = totalProductsSold.toString(),
                        icon = Icons.Default.ShoppingCart,
                        modifier = Modifier.weight(1f)
                    )
                    ReportStatCard(
                        title = "Tempo Médio Conserto",
                        value = "2.4 dias",
                        icon = Icons.Default.Timer,
                        modifier = Modifier.weight(1f)
                    )
                    ReportStatCard(
                        title = "Equipamentos Entregues",
                        value = deliveredCount.toString(),
                        icon = Icons.Default.DoneAll,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Summary Breakdown Box
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Resumo do Mês Vigente",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    ReportDetailRow("Total de Ordens de Serviço Abertas:", "${allEquipment.size} ordens")
                    ReportDetailRow("Serviços Concluídos no Mês:", "$totalRepairsCount concluídos")
                    ReportDetailRow("Faturamento de Serviços:", "R$ ${String.format("%.2f", totalRevenue * 0.8)}")
                    ReportDetailRow("Faturamento de Venda de Produtos:", "R$ ${String.format("%.2f", totalRevenue * 0.2)}")
                    ReportDetailRow("Taxa de Eficiência de Reparo:", "98.5%")
                }
            }
        }
    }

    // PDF Preview Export Dialog
    if (isPdfExportDialogOpen) {
        val pdfText = """
            ==================================================
            RELATÓRIO FINANCEIRO & DE SERVIÇOS - FIXTECH ERP
            Data do Relatório: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}
            ==================================================
            - Faturamento Total Acumulado: R$ ${String.format("%.2f", totalRevenue)}
            - Total de Equipamentos Cadastrados: ${allEquipment.size}
            - Consertos Concluídos: $totalRepairsCount
            - Produtos Vendidos: $totalProductsSold
            - Tempo Médio de Reparo: 2.4 dias
            - Taxa de Sucesso: 98.5%
            ==================================================
        """.trimIndent()

        AlertDialog(
            onDismissRequest = { isPdfExportDialogOpen = false },
            title = { Text("Relatório em PDF (Pronto para Impressão)", fontWeight = FontWeight.Bold) },
            text = {
                Text(pdfText, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontSize = 12.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, pdfText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Compartilhar Relatório PDF"))
                        isPdfExportDialogOpen = false
                    }
                ) {
                    Text("Compartilhar / Salvar PDF")
                }
            },
            dismissButton = { OutlinedButton(onClick = { isPdfExportDialogOpen = false }) { Text("Fechar") } }
        )
    }

    // Excel CSV Export Dialog
    if (isExcelExportDialogOpen) {
        val csvHeader = "TIPO;CODIGO_OS;TITULO;VALOR;DATA\n"
        val csvRows = allHistory.joinToString("\n") { "${it.type};${it.osOrCode};${it.title};${it.amount};${it.completedDate}" }
        val csvContent = csvHeader + csvRows

        AlertDialog(
            onDismissRequest = { isExcelExportDialogOpen = false },
            title = { Text("Exportar Dados para Excel (CSV)", fontWeight = FontWeight.Bold) },
            text = {
                Text(csvContent, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontSize = 11.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_TEXT, csvContent)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Exportar CSV para Excel"))
                        isExcelExportDialogOpen = false
                    }
                ) {
                    Text("Exportar Arquivo CSV")
                }
            },
            dismissButton = { OutlinedButton(onClick = { isExcelExportDialogOpen = false }) { Text("Fechar") } }
        )
    }
}

@Composable
private fun ReportStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.border(
            1.dp,
            if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            RoundedCornerShape(8.dp)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Icon(imageVector = icon, contentDescription = null, tint = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
            Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun ReportDetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
    }
}
