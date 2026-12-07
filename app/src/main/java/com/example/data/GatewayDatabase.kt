package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RoutingRuleEntity::class,
        DlpMaskingRuleEntity::class,
        EgressNodeEntity::class,
        AuditVaultLogEntity::class,
        TokenUsageHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GatewayDatabase : RoomDatabase() {
    abstract fun gatewayDao(): GatewayDao

    companion object {
        @Volatile
        private var INSTANCE: GatewayDatabase? = null

        fun getInstance(context: Context): GatewayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GatewayDatabase::class.java,
                    "aegisgate_encrypted_vault.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
