package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.EquipmentEntity
import java.net.URLEncoder

object WhatsAppUtils {

    enum class MessageType(val title: String) {
        ORCAMENTO("Orçamento Pronto"),
        APROVADO("Equipamento Aprovado"),
        MANUTENCAO("Em Manutenção"),
        CONSERTADO("Equipamento Consertado"),
        RETIRADA("Aguardando Retirada"),
        COBRANCA("Cobrança Pendente")
    }

    fun buildMessage(
        type: MessageType,
        equipment: EquipmentEntity,
        shopName: String = "ELETROSOUZA"
    ): String {
        val os = equipment.osNumber
        val cliente = equipment.clientName
        val equip = "${equipment.equipmentName} (${equipment.brand} ${equipment.model})"
        val valor = String.format("%.2f", if (equipment.finalAmount > 0) equipment.finalAmount else equipment.budgetAmount)

        return when (type) {
            MessageType.ORCAMENTO ->
                "Olá $cliente! O orçamento da sua OS $os ($equip) ficou em R$ $valor na $shopName. Podemos aprovar o serviço?"
            MessageType.APROVADO ->
                "Olá $cliente! Confirmamos a aprovação do serviço da sua OS $os ($equip). Já iniciamos a manutenção na $shopName."
            MessageType.MANUTENCAO ->
                "Olá $cliente! Seu equipamento $equip (OS $os) está em processo de manutenção na $shopName."
            MessageType.CONSERTADO ->
                "Olá $cliente! Comunicamos que o seu equipamento $equip (OS $os) foi consertado com sucesso! Valor total: R$ $valor. Atenciosamente, $shopName."
            MessageType.RETIRADA ->
                "Olá $cliente! Seu equipamento $equip (OS $os) já está PRONTO e AGUARDANDO RETIRADA na $shopName. Valor: R$ $valor."
            MessageType.COBRANCA ->
                "Olá $cliente! Lembramos que há um saldo pendente de R$ $valor referente à OS $os ($equip) na $shopName. Ficamos no aguardo!"
        }
    }

    fun openWhatsApp(context: Context, phone: String, message: String) {
        val cleanPhone = phone.replace(Regex("[^0-9]"), "")
        val formattedPhone = if (!cleanPhone.startsWith("55") && cleanPhone.length in 10..11) "55$cleanPhone" else cleanPhone
        val encodedMessage = try {
            URLEncoder.encode(message, "UTF-8")
        } catch (e: Exception) {
            message
        }
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$formattedPhone&text=$encodedMessage")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
