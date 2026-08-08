package com.example.ui.components

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SaleEntity
import com.example.data.SaleItemEntity
import com.example.data.WorkshopSettingsEntity

@Composable
fun PrintReceiptDialog(
    sale: SaleEntity,
    items: List<SaleItemEntity>,
    settings: WorkshopSettingsEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Venda Realizada com Sucesso!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Comprovante de Venda / Recibo Térmico:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Thermal Receipt Preview Canvas
                Surface(
                    color = Color(0xFFFFFFF5), // Receipt paper look
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = settings.shopName.ifEmpty { "ELETROSOUZA" }.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp
                            ),
                            textAlign = TextAlign.Center,
                            color = Color.Black
                        )

                        if (settings.shopAddress.isNotBlank()) {
                            Text(
                                text = settings.shopAddress,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                ),
                                textAlign = TextAlign.Center,
                                color = Color.DarkGray
                            )
                        }

                        if (settings.shopPhone.isNotBlank()) {
                            Text(
                                text = "Tel/WhatsApp: ${settings.shopPhone}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                ),
                                textAlign = TextAlign.Center,
                                color = Color.DarkGray
                            )
                        }

                        Text(
                            text = "------------------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )

                        Text(
                            text = "CUPOM DE VENDA: ${sale.saleNumber}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = Color.Black
                        )

                        Text(
                            text = "Data/Hora: ${sale.date} ${sale.time}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            color = Color.DarkGray
                        )

                        if (sale.clientName.isNotBlank()) {
                            Text(
                                text = "Cliente: ${sale.clientName}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                ),
                                color = Color.DarkGray
                            )
                        }

                        Text(
                            text = "------------------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )

                        // Itemized Table
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.quantity}x ${item.description}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp
                                        ),
                                        color = Color.Black,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "R$ %.2f".format(item.totalPrice),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        Text(
                            text = "------------------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Subtotal:",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                            Text(
                                text = "R$ %.2f".format(sale.totalAmount),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }

                        if (sale.discountAmount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Desconto:",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = Color(0xFFC62828)
                                )
                                Text(
                                    text = "- R$ %.2f".format(sale.discountAmount),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "TOTAL:",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = Color.Black
                            )
                            Text(
                                text = "R$ %.2f".format(sale.finalAmount),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = Color.Black
                            )
                        }

                        Text(
                            text = "------------------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Forma Pagto:",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                            Text(
                                text = sale.paymentMethod,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color.Black
                            )
                        }

                        if (sale.paymentMethod == "Dinheiro" && sale.amountReceived > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Valor Recebido:",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = "R$ %.2f".format(sale.amountReceived),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color.Black
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Troco:",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32)
                                )
                                Text(
                                    text = "R$ %.2f".format(sale.changeAmount),
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Obrigado pela preferência!",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            textAlign = TextAlign.Center,
                            color = Color.Black
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    printReceiptHtml(context, sale, items, settings)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Print,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Imprimir Comprovante")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Concluir")
            }
        }
    )
}

private fun printReceiptHtml(
    context: Context,
    sale: SaleEntity,
    items: List<SaleItemEntity>,
    settings: WorkshopSettingsEntity
) {
    val itemsHtml = StringBuilder()
    items.forEach { item ->
        itemsHtml.append("""
            <tr>
                <td style="text-align:left;">${item.quantity}x ${item.description}</td>
                <td style="text-align:right;">R$ ${String.format("%.2f", item.totalPrice)}</td>
            </tr>
        """.trimIndent())
    }

    val html = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <style>
                body {
                    font-family: 'Courier New', Courier, monospace;
                    font-size: 12px;
                    width: 280px;
                    margin: 0 auto;
                    padding: 10px;
                }
                .text-center { text-align: center; }
                .text-right { text-align: right; }
                .bold { font-weight: bold; }
                .divider { border-top: 1px dashed #000; margin: 8px 0; }
                table { width: 100%; border-collapse: collapse; }
                td { padding: 2px 0; }
            </style>
        </head>
        <body>
            <div class="text-center bold" style="font-size:16px;">${settings.shopName.ifEmpty { "ELETROSOUZA" }}</div>
            <div class="text-center">${settings.shopAddress}</div>
            <div class="text-center">Tel: ${settings.shopPhone}</div>
            <div class="divider"></div>
            <div class="bold text-center">CUPOM DE VENDA: ${sale.saleNumber}</div>
            <div>Data: ${sale.date} ${sale.time}</div>
            ${if (sale.clientName.isNotBlank()) "<div>Cliente: ${sale.clientName}</div>" else ""}
            <div class="divider"></div>
            <table>
                ${itemsHtml.toString()}
            </table>
            <div class="divider"></div>
            <table>
                <tr><td>Subtotal:</td><td class="text-right">R$ ${String.format("%.2f", sale.totalAmount)}</td></tr>
                ${if (sale.discountAmount > 0) "<tr><td>Desconto:</td><td class=\"text-right\">- R$ ${String.format("%.2f", sale.discountAmount)}</td></tr>" else ""}
                <tr class="bold"><td>TOTAL:</td><td class="text-right">R$ ${String.format("%.2f", sale.finalAmount)}</td></tr>
            </table>
            <div class="divider"></div>
            <div>Forma Pagto: ${sale.paymentMethod}</div>
            ${if (sale.paymentMethod == "Dinheiro" && sale.amountReceived > 0) "<div>Recebido: R$ ${String.format("%.2f", sale.amountReceived)}</div><div>Troco: R$ ${String.format("%.2f", sale.changeAmount)}</div>" else ""}
            <div class="divider"></div>
            <div class="text-center bold" style="margin-top:10px;">Obrigado pela preferência!</div>
        </body>
        </html>
    """.trimIndent()

    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val printAdapter = webView.createPrintDocumentAdapter("Comprovante_${sale.saleNumber}")
            printManager.print("Comprovante_${sale.saleNumber}", printAdapter, PrintAttributes.Builder().build())
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
}
