package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        EquipmentEntity::class,
        ProductEntity::class,
        ChargeEntity::class,
        HistoryEntity::class,
        ScheduleEntity::class,
        WorkshopSettingsEntity::class,
        ClientEntity::class,
        SaleEntity::class,
        SaleItemEntity::class,
        CashRegisterEntity::class,
        CashMovementEntity::class,
        StockMovementEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun equipmentDao(): EquipmentDao
    abstract fun productDao(): ProductDao
    abstract fun chargeDao(): ChargeDao
    abstract fun historyDao(): HistoryDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun settingsDao(): SettingsDao
    abstract fun clientDao(): ClientDao
    abstract fun saleDao(): SaleDao
    abstract fun cashRegisterDao(): CashRegisterDao
    abstract fun stockMovementDao(): StockMovementDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fixtech_erp_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Populate initial default settings
                        CoroutineScope(Dispatchers.IO).launch {
                            val database = getDatabase(context)
                            database.settingsDao().saveSettings(
                                WorkshopSettingsEntity(
                                    shopName = "ELETROSOUZA - Assistência Técnica",
                                    shopPhone = "(00) 00000-0000",
                                    shopWhatsapp = "5500000000000",
                                    shopAddress = "Endereço da Assistência",
                                    defaultMessage = "Olá {CLIENTE}! Seu equipamento {EQUIPAMENTO} (OS {OS}) está pronto para retirada na {ASSISTENCIA}. Valor total: R$ {VALOR}."
                                )
                            )
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
