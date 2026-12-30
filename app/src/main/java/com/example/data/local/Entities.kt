package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.util.FormatUtils

object MgFlowConstants {
    val SHIFTS = listOf("Matin", "Après-midi", "Nuit")
    val TEAMS = listOf("Équipe Alpha", "Équipe Bêta", "Équipe Gamma")
    val ROLES = listOf(
        "Chef de ligne",
        "Opérateur machine",
        "Contrôleur qualité",
        "Technicien maintenance",
        "Magasinier"
    )
    val STOCK_CATEGORIES = listOf(
        "Matière première",
        "Emballage",
        "Additif",
        "Consommable"
    )
    val STOCK_UNITS = listOf("kg", "L", "unités", "sacs", "rouleaux", "cartons")
    val INCIDENT_CATEGORIES = listOf(
        "Panne machine",
        "Qualité",
        "Énergie / Réseau",
        "Sécurité"
    )
    val INCIDENT_SEVERITIES = listOf("Faible", "Moyenne", "Critique")
    val INCIDENT_STATUSES = listOf("Ouvert", "En cours", "Résolu")

    const val MOVEMENT_IN = "ENTREE"
    const val MOVEMENT_OUT = "SORTIE"

    val COMMON_PRODUCTS = listOf(
        "Huile de Palme Raffinée 1L",
        "Savon Ménager 400g",
        "Bouteilles Eau Minérale 1.5L",
        "Farine de Manioc 5kg",
        "Jus de Bissap 50cl"
    )
}

@Entity(tableName = "production_records")
data class ProductionRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productName: String,
    val batchCode: String,
    val dateIso: String,
    val shift: String,
    val teamName: String,
    val producedQty: Int,
    val acceptedQty: Int,
    val rejectedQty: Int,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val complianceRate: Double
        get() = FormatUtils.calculatePercent(acceptedQty, producedQty)

    val rejectionRate: Double
        get() = FormatUtils.calculatePercent(rejectedQty, producedQty)
}

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val role: String,
    val shift: String,
    val teamName: String,
    val phone: String = "",
    val isActive: Boolean = true,
    val targetUnits: Int = 500,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stock_items")
data class StockItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val unit: String,
    val availableQty: Double,
    val minThreshold: Double,
    val supplier: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isLowStock: Boolean
        get() = availableQty <= minThreshold
}

@Entity(
    tableName = "stock_movements",
    foreignKeys = [
        ForeignKey(
            entity = StockItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["stockItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("stockItemId")]
)
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stockItemId: Long,
    val stockItemName: String,
    val type: String,
    val quantity: Double,
    val unit: String,
    val dateIso: String,
    val reason: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val machineName: String,
    val category: String,
    val severity: String,
    val status: String,
    val dateIso: String,
    val downtimeMinutes: Int = 0,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)
