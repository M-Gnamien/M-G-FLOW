package com.example.data.repository

import com.example.data.local.EmployeeDao
import com.example.data.local.EmployeeEntity
import com.example.data.local.IncidentDao
import com.example.data.local.IncidentEntity
import com.example.data.local.MgFlowDatabase
import com.example.data.local.ProductionDao
import com.example.data.local.ProductionRecordEntity
import com.example.data.local.SeedData
import com.example.data.local.StockDao
import com.example.data.local.StockItemEntity
import com.example.data.local.StockMovementEntity
import kotlinx.coroutines.flow.Flow

class MgFlowRepository(
    private val productionDao: ProductionDao,
    private val employeeDao: EmployeeDao,
    private val stockDao: StockDao,
    private val incidentDao: IncidentDao
) {
    val productions: Flow<List<ProductionRecordEntity>> = productionDao.observeAll()
    val employees: Flow<List<EmployeeEntity>> = employeeDao.observeAll()
    val stockItems: Flow<List<StockItemEntity>> = stockDao.observeItems()
    val stockMovements: Flow<List<StockMovementEntity>> = stockDao.observeMovements()
    val incidents: Flow<List<IncidentEntity>> = incidentDao.observeAll()

    suspend fun ensureSeeded() {
        val isEmpty = productionDao.count() == 0 &&
            employeeDao.count() == 0 &&
            stockDao.countItems() == 0 &&
            incidentDao.count() == 0
        if (isEmpty) {
            seedDemoData()
        }
    }

    suspend fun resetDemoData() {
        productionDao.deleteAll()
        employeeDao.deleteAll()
        stockDao.deleteAllMovements()
        stockDao.deleteAllItems()
        incidentDao.deleteAll()
        seedDemoData()
    }

    private suspend fun seedDemoData() {
        productionDao.insertAll(SeedData.sampleProductions())
        employeeDao.insertAll(SeedData.sampleEmployees())
        val items = SeedData.sampleStockItems()
        val insertedIds = stockDao.insertItems(items)
        stockDao.insertMovements(SeedData.sampleStockMovements(insertedIds, items))
        incidentDao.insertAll(SeedData.sampleIncidents())
    }

    // Production
    suspend fun saveProduction(record: ProductionRecordEntity) {
        if (record.id == 0L) {
            productionDao.insert(record)
        } else {
            productionDao.update(record)
        }
    }

    suspend fun deleteProduction(record: ProductionRecordEntity) {
        productionDao.delete(record)
    }

    // Équipes & Employés
    suspend fun saveEmployee(employee: EmployeeEntity) {
        if (employee.id == 0L) {
            employeeDao.insert(employee)
        } else {
            employeeDao.update(employee)
        }
    }

    suspend fun deleteEmployee(employee: EmployeeEntity) {
        employeeDao.delete(employee)
    }

    // Stock
    suspend fun saveStockItem(item: StockItemEntity) {
        if (item.id == 0L) {
            stockDao.insertItem(item)
        } else {
            stockDao.updateItem(item)
        }
    }

    suspend fun deleteStockItem(item: StockItemEntity) {
        stockDao.deleteItem(item)
    }

    suspend fun recordStockMovement(
        stockItemId: Long,
        type: String,
        quantity: Double,
        dateIso: String,
        reason: String
    ): Boolean {
        return stockDao.applyStockMovement(
            stockItemId = stockItemId,
            type = type,
            quantity = quantity,
            dateIso = dateIso,
            reason = reason
        )
    }

    // Incidents
    suspend fun saveIncident(incident: IncidentEntity) {
        if (incident.id == 0L) {
            incidentDao.insert(incident)
        } else {
            incidentDao.update(incident)
        }
    }

    suspend fun deleteIncident(incident: IncidentEntity) {
        incidentDao.delete(incident)
    }

    companion object {
        fun fromDatabase(db: MgFlowDatabase): MgFlowRepository = MgFlowRepository(
            productionDao = db.productionDao(),
            employeeDao = db.employeeDao(),
            stockDao = db.stockDao(),
            incidentDao = db.incidentDao()
        )
    }
}
