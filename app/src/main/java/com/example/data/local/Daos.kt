package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductionDao {
    @Query("SELECT * FROM production_records ORDER BY dateIso DESC, createdAt DESC")
    fun observeAll(): Flow<List<ProductionRecordEntity>>

    @Query("SELECT COUNT(*) FROM production_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ProductionRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ProductionRecordEntity>)

    @Update
    suspend fun update(record: ProductionRecordEntity)

    @Delete
    suspend fun delete(record: ProductionRecordEntity)

    @Query("DELETE FROM production_records")
    suspend fun deleteAll()
}

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees ORDER BY teamName ASC, fullName ASC")
    fun observeAll(): Flow<List<EmployeeEntity>>

    @Query("SELECT COUNT(*) FROM employees")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(employee: EmployeeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(employees: List<EmployeeEntity>)

    @Update
    suspend fun update(employee: EmployeeEntity)

    @Delete
    suspend fun delete(employee: EmployeeEntity)

    @Query("DELETE FROM employees")
    suspend fun deleteAll()
}

@Dao
interface StockDao {
    @Query("SELECT * FROM stock_items ORDER BY (availableQty <= minThreshold) DESC, name ASC")
    fun observeItems(): Flow<List<StockItemEntity>>

    @Query("SELECT * FROM stock_movements ORDER BY dateIso DESC, createdAt DESC")
    fun observeMovements(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): StockItemEntity?

    @Query("SELECT COUNT(*) FROM stock_items")
    suspend fun countItems(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: StockItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<StockItemEntity>): List<Long>

    @Update
    suspend fun updateItem(item: StockItemEntity)

    @Delete
    suspend fun deleteItem(item: StockItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: StockMovementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovements(movements: List<StockMovementEntity>)

    @Query("DELETE FROM stock_movements")
    suspend fun deleteAllMovements()

    @Query("DELETE FROM stock_items")
    suspend fun deleteAllItems()

    @Transaction
    suspend fun applyStockMovement(
        stockItemId: Long,
        type: String,
        quantity: Double,
        dateIso: String,
        reason: String
    ): Boolean {
        val current = getItemById(stockItemId) ?: return false
        val newQty = if (type == MgFlowConstants.MOVEMENT_IN) {
            current.availableQty + quantity
        } else {
            if (quantity > current.availableQty) return false
            current.availableQty - quantity
        }
        updateItem(
            current.copy(
                availableQty = newQty,
                updatedAt = System.currentTimeMillis()
            )
        )
        insertMovement(
            StockMovementEntity(
                stockItemId = current.id,
                stockItemName = current.name,
                type = type,
                quantity = quantity,
                unit = current.unit,
                dateIso = dateIso,
                reason = reason
            )
        )
        return true
    }
}

@Dao
interface IncidentDao {
    @Query("SELECT * FROM incidents ORDER BY CASE status WHEN 'Ouvert' THEN 0 WHEN 'En cours' THEN 1 ELSE 2 END, dateIso DESC, createdAt DESC")
    fun observeAll(): Flow<List<IncidentEntity>>

    @Query("SELECT COUNT(*) FROM incidents")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(incident: IncidentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(incidents: List<IncidentEntity>)

    @Update
    suspend fun update(incident: IncidentEntity)

    @Delete
    suspend fun delete(incident: IncidentEntity)

    @Query("DELETE FROM incidents")
    suspend fun deleteAll()
}
