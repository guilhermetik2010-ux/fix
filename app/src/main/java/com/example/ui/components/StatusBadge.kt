package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, borderColor) = when (status) {
        "Recebido" -> Triple(Color(0xFFEFF6FF), Color(0xFF1E40AF), Color(0xFFBFDBFE))
        "Aguardando orçamento" -> Triple(Color(0xFFFFFBEB), Color(0xFFB45309), Color(0xFFFDE68A))
        "Aguardando aprovação" -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), Color(0xFFFCD34D))
        "Aguardando peça" -> Triple(Color(0xFFF5F3FF), Color(0xFF6B21A8), Color(0xFFDDD6FE))
        "Em manutenção" -> Triple(Color(0xFFECFEFF), Color(0xFF155E75), Color(0xFFA5F3FC))
        "Consertado" -> Triple(Color(0xFFECFDF5), Color(0xFF047857), Color(0xFFA7F3D0))
        "Aguardando retirada" -> Triple(Color(0xFFF0FDF4), Color(0xFF15803D), Color(0xFFBBF7D0))
        "Entregue" -> Triple(Color(0xFFF3F4F6), Color(0xFF374151), Color(0xFFE5E7EB))
        "Cancelado" -> Triple(Color(0xFFFEF2F2), Color(0xFFB91C1C), Color(0xFFFECACA))
        // Product statuses
        "Disponível" -> Triple(Color(0xFFECFDF5), Color(0xFF047857), Color(0xFFA7F3D0))
        "Reservado" -> Triple(Color(0xFFFFFBEB), Color(0xFFB45309), Color(0xFFFDE68A))
        "Vendido" -> Triple(Color(0xFFF3F4F6), Color(0xFF4B5563), Color(0xFFE5E7EB))
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.outline)
    }

    Text(
        text = status,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        ),
        color = textColor,
        modifier = modifier
            .background(bgColor, shape = RoundedCornerShape(6.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
