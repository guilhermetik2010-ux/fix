package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class WorkshopSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val shopName: String = "ELETROSOUZA - Assistência Técnica",
    val shopLogoUri: String? = null,
    val shopPhone: String = "(11) 99999-8888",
    val shopWhatsapp: String = "5511999998888",
    val shopAddress: String = "Av. Principal, 1000 - Centro",
    val defaultMessage: String = "Olá {CLIENTE}! Seu equipamento {EQUIPAMENTO} (OS {OS}) está pronto para retirada na {ASSISTENCIA}. Valor: R$ {VALOR}."
)
