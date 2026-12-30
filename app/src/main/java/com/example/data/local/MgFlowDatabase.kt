package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductionRecordEntity::class,
        EmployeeEntity::class,
        StockItemEntity::class,
        StockMovementEntity::class,
        IncidentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MgFlowDatabase : RoomDatabase() {
    abstract fun productionDao(): ProductionDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun stockDao(): StockDao
    abstract fun incidentDao(): IncidentDao

    companion object {
        @Volatile
        private var INSTANCE: MgFlowDatabase? = null

        fun getInstance(context: Context): MgFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MgFlowDatabase::class.java,
                    "mg_flow_database.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
