package com.example.ui.model

import com.example.data.local.EmployeeEntity
import com.example.data.local.IncidentEntity
import com.example.data.local.ProductionRecordEntity
import com.example.data.local.StockItemEntity
import com.example.data.local.StockMovementEntity
import com.example.util.FormatUtils

enum class AppDestination(val route: String) {
    DASHBOARD("dashboard"),
    PRODUCTION("production"),
    TEAMS("teams"),
    STOCK("stock"),
    INCIDENTS("incidents"),
    REPORTS("reports")
}

enum class ReportPeriod(val label: String) {
    DAILY("Journalier"),
    WEEKLY("Hebdomadaire"),
    MONTHLY("Mensuel")
}

data class DailyStat(
    val dateIso: String,
    val shortLabel: String,
    val fullLabel: String,
    val produced: Int,
    val accepted: Int,
    val rejected: Int
) {
    val complianceRate: Double
        get() = FormatUtils.calculatePercent(accepted, produced)
}

data class TeamPerformance(
    val teamName: String,
    val memberCount: Int,
    val activeCount: Int,
    val primaryShift: String,
    val totalProduced: Int,
    val totalAccepted: Int,
    val totalRejected: Int,
    val targetTotal: Int
) {
    val complianceRate: Double
        get() = FormatUtils.calculatePercent(totalAccepted, totalProduced)

    val attainmentRate: Double
        get() = if (targetTotal > 0) (totalProduced.toDouble() / targetTotal.toDouble()) * 100.0 else 0.0
}

data class ShiftSummary(
    val shift: String,
    val produced: Int,
    val accepted: Int,
    val rejected: Int
) {
    val complianceRate: Double
        get() = FormatUtils.calculatePercent(accepted, produced)
}

data class ProductSummary(
    val productName: String,
    val lotsCount: Int,
    val produced: Int,
    val accepted: Int,
    val rejected: Int
) {
    val complianceRate: Double
        get() = FormatUtils.calculatePercent(accepted, produced)
}

data class ReportSummary(
    val period: ReportPeriod,
    val periodTitle: String,
    val startDateIso: String,
    val endDateIso: String,
    val totalProduced: Int,
    val totalAccepted: Int,
    val totalRejected: Int,
    val lotCount: Int,
    val openIncidents: Int,
    val resolvedIncidents: Int,
    val totalDowntimeMinutes: Int,
    val stockInCount: Int,
    val stockOutCount: Int,
    val series: List<DailyStat>,
    val shiftSummaries: List<ShiftSummary>,
    val productSummaries: List<ProductSummary>
) {
    val complianceRate: Double
        get() = FormatUtils.calculatePercent(totalAccepted, totalProduced)

    val rejectionRate: Double
        get() = FormatUtils.calculatePercent(totalRejected, totalProduced)

    fun toShareText(): String = buildString {
        appendLine("M-G FLOW — Rapport ${period.label}")
        appendLine("Période : $periodTitle")
        appendLine("────────────────────────")
        appendLine("Production totale : ${FormatUtils.formatInt(totalProduced)} unités ($lotCount lots)")
        appendLine("Produits conformes : ${FormatUtils.formatInt(totalAccepted)} (${FormatUtils.formatPercent(complianceRate)})")
        appendLine("Produits rejetés : ${FormatUtils.formatInt(totalRejected)} (${FormatUtils.formatPercent(rejectionRate)})")
        appendLine()
        if (shiftSummaries.any { it.produced > 0 }) {
            appendLine("Performance par poste :")
            shiftSummaries.filter { it.produced > 0 }.forEach { s ->
                appendLine("• ${s.shift} : ${FormatUtils.formatInt(s.produced)} unités — ${FormatUtils.formatPercent(s.complianceRate)} conforme")
            }
            appendLine()
        }
        if (productSummaries.isNotEmpty()) {
            appendLine("Top produits :")
            productSummaries.take(5).forEach { p ->
                appendLine("• ${p.productName} : ${FormatUtils.formatInt(p.produced)} unités (${FormatUtils.formatPercent(p.complianceRate)})")
            }
            appendLine()
        }
        appendLine("Incidents : $openIncidents ouverts / $resolvedIncidents résolus")
        appendLine("Temps d'arrêt total : ${FormatUtils.formatDuration(totalDowntimeMinutes)}")
        appendLine("Mouvements stock : $stockInCount entrées • $stockOutCount sorties")
        appendLine("────────────────────────")
        append("Généré hors ligne par M-G FLOW")
    }
}

data class DashboardSummary(
    val totalProduced: Int = 0,
    val totalAccepted: Int = 0,
    val totalRejected: Int = 0,
    val todayProduced: Int = 0,
    val todayAccepted: Int = 0,
    val todayRejected: Int = 0,
    val activeEmployees: Int = 0,
    val totalEmployees: Int = 0,
    val lowStockCount: Int = 0,
    val openIncidentsCount: Int = 0,
    val weeklySeries: List<DailyStat> = emptyList()
) {
    val complianceRate: Double
        get() = FormatUtils.calculatePercent(totalAccepted, totalProduced)

    val rejectionRate: Double
        get() = FormatUtils.calculatePercent(totalRejected, totalProduced)

    val todayComplianceRate: Double
        get() = FormatUtils.calculatePercent(todayAccepted, todayProduced)
}

data class MgFlowUiState(
    val isLoading: Boolean = true,
    val productions: List<ProductionRecordEntity> = emptyList(),
    val employees: List<EmployeeEntity> = emptyList(),
    val stockItems: List<StockItemEntity> = emptyList(),
    val stockMovements: List<StockMovementEntity> = emptyList(),
    val incidents: List<IncidentEntity> = emptyList(),
    val dashboard: DashboardSummary = DashboardSummary(),
    val teamPerformances: List<TeamPerformance> = emptyList(),
    val reportPeriod: ReportPeriod = ReportPeriod.WEEKLY,
    val reportOffset: Int = 0,
    val reportSummary: ReportSummary? = null,
    val feedbackMessage: String? = null
)

sealed interface SaveResult {
    data object Success : SaveResult
    data class Error(val message: String) : SaveResult
}
