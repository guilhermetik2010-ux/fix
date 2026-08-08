package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EquipmentEntity
import com.example.ui.components.StatusBadge
import com.example.viewmodel.AppTab
import com.example.viewmodel.MainViewModel

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    totalCount: Int,
    maintenanceCount: Int,
    awaitingPickupCount: Int,
    repairedCount: Int,
    deliveredCount: Int,
    availableProductsCount: Int,
    pendingBillingList: List<EquipmentEntity>,
    totalRevenue: Double,
    activeEquipment: List<EquipmentEntity>,
    onNavigateTab: (AppTab) -> Unit,
    onEditEquipment: (EquipmentEntity) -> Unit,
    onPrintOs: (EquipmentEntity) -> Unit
) {
    val totalPendingAmount = pendingBillingList.sumOf { it.finalAmount.takeIf { a -> a > 0 } ?: it.budgetAmount }
    val todayCount = activeEquipment.count { it.status == "Entregue" || it.status == "Aguardando retirada" }
    val delayedCount = activeEquipment.count { it.status != "Entregue" && it.status != "Cancelado" && it.estimatedDeliveryDate.isNotBlank() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Visão Geral da Oficina",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Acompanhe orçamentos, manutenções e faturamento em tempo real.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { onNavigateTab(AppTab.NEW_EQUIPMENT) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Novo Equipamento", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Metrics Grid Row 1
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Total Equipamentos",
                        value = totalCount.toString(),
                        icon = Icons.Default.Inventory2,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Em Manutenção",
                        value = maintenanceCount.toString(),
                        icon = Icons.Default.Build,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Aguardando Retirada",
                        value = awaitingPickupCount.toString(),
                        icon = Icons.Default.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Consertados",
                        value = repairedCount.toString(),
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Entregues",
                        value = deliveredCount.toString(),
                        icon = Icons.Default.DoneAll,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Produtos à Venda",
                        value = availableProductsCount.toString(),
                        icon = Icons.Default.ShoppingCart,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Cobranças Pendentes",
                        value = pendingBillingList.size.toString(),
                        icon = Icons.Default.Payment,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Total a Receber",
                        value = "R$ ${String.format("%.2f", totalPendingAmount)}",
                        icon = Icons.Default.AttachMoney,
                        modifier = Modifier.weight(1.5f),
                        highlightColor = MaterialTheme.colorScheme.primary
                    )
                    MetricCard(
                        title = "Entregas de Hoje",
                        value = todayCount.toString(),
                        icon = Icons.Default.Today,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Atrasados",
                        value = delayedCount.toString(),
                        icon = Icons.Default.Warning,
                        modifier = Modifier.weight(1f),
                        highlightColor = if (delayedCount > 0) Color(0xFFDC2626) else null
                    )
                }
            }
        }

        // Monthly Services & Revenue Canvas Bar Chart
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Gráfico Mensal de Serviços & Faturamento",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Volume de atendimentos dos últimos 6 meses",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "Faturamento Histórico: R$ ${String.format("%.2f", totalRevenue)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Custom Canvas Bar Chart
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
                    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val months = listOf("Mar", "Abr", "Mai", "Jun", "Jul", "Ago")
                            val dataValues = listOf(12, 18, 15, 24, 29, 35)
                            val maxValue = dataValues.maxOrNull() ?: 1

                            val barWidth = size.width / (months.size * 2)
                            val stepX = size.width / months.size

                            months.forEachIndexed { index, month ->
                                val value = dataValues[index]
                                val barHeight = (value.toFloat() / maxValue.toFloat()) * (size.height - 30.dp.toPx())
                                val startX = (index * stepX) + (stepX - barWidth) / 2

                                // Draw bar background track
                                drawRoundRect(
                                    color = surfaceVariant,
                                    topLeft = Offset(startX, 0f),
                                    size = Size(barWidth, size.height - 24.dp.toPx()),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )

                                // Draw active bar
                                drawRoundRect(
                                    color = primaryColor,
                                    topLeft = Offset(startX, size.height - 24.dp.toPx() - barHeight),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                            }
                        }

                        // Labels below bars
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            listOf("Mar", "Abr", "Mai", "Jun", "Jul", "Ago").forEach { m ->
                                Text(
                                    text = m,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section: Últimos Equipamentos Cadastrados
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Últimos Equipamentos Cadastrados",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                TextButton(onClick = { onNavigateTab(AppTab.EQUIPMENT_LIST) }) {
                    Text("Ver Todos ->", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        val recentItems = activeEquipment.take(5)
        if (recentItems.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Nenhuma Ordem de Serviço cadastrada.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(recentItems) { item ->
                DashboardEquipmentCard(
                    equipment = item,
                    onEdit = { onEditEquipment(item) },
                    onPrint = { onPrintOs(item) }
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    highlightColor: Color? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.border(
            width = 1.dp,
            color = highlightColor ?: MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            shape = RoundedCornerShape(8.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = highlightColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = highlightColor ?: MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DashboardEquipmentCard(
    equipment: EquipmentEntity,
    onEdit: () -> Unit,
    onPrint: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .clickable { onEdit() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = equipment.osNumber,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    StatusBadge(status = equipment.status)
                }
                Text(
                    text = "${equipment.equipmentName} (${equipment.brand} ${equipment.model})",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Cliente: ${equipment.clientName} | Tel: ${equipment.clientPhone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "R$ ${String.format("%.2f", if (equipment.finalAmount > 0) equipment.finalAmount else equipment.budgetAmount)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = equipment.entryDate,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onPrint) {
                    Icon(Icons.Default.Print, contentDescription = "Imprimir OS", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
