package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.EmployeeEntity
import com.example.data.local.IncidentEntity
import com.example.data.local.MgFlowConstants
import com.example.data.local.ProductionRecordEntity
import com.example.data.local.StockItemEntity
import com.example.data.repository.MgFlowRepository
import com.example.ui.model.DailyStat
import com.example.ui.model.DashboardSummary
import com.example.ui.model.MgFlowUiState
import com.example.ui.model.ProductSummary
import com.example.ui.model.ReportPeriod
import com.example.ui.model.ReportSummary
import com.example.ui.model.SaveResult
import com.example.ui.model.ShiftSummary
import com.example.ui.model.TeamPerformance
import com.example.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MgFlowViewModel(
    private val repository: MgFlowRepository
) : ViewModel() {

    private val reportPeriod = MutableStateFlow(ReportPeriod.WEEKLY)
    private val reportOffset = MutableStateFlow(0)
    private val feedbackMessage = MutableStateFlow<String?>(null)
    private val isSeedReady = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeedReady.value = true
        }
    }

    private data class RawData(
        val productions: List<ProductionRecordEntity>,
        val employees: List<EmployeeEntity>,
        val stockItems: List<StockItemEntity>,
        val stockMovements: List<com.example.data.local.StockMovementEntity>,
        val incidents: List<IncidentEntity>
    )

    private val rawDataFlow = combine(
        repository.productions,
        repository.employees,
        repository.stockItems,
        repository.stockMovements,
        repository.incidents
    ) { productions, employees, stockItems, stockMovements, incidents ->
        RawData(productions, employees, stockItems, stockMovements, incidents)
    }

    val uiState: StateFlow<MgFlowUiState> = combine(
        rawDataFlow,
        reportPeriod,
        reportOffset,
        feedbackMessage,
        isSeedReady
    ) { raw, period, offset, feedback, ready ->
        val dashboard = buildDashboardSummary(raw)
        val teams = buildTeamPerformances(raw.employees, raw.productions)
        val report = buildReportSummary(raw, period, offset)
        MgFlowUiState(
            isLoading = !ready,
            productions = raw.productions,
            employees = raw.employees,
            stockItems = raw.stockItems,
            stockMovements = raw.stockMovements,
            incidents = raw.incidents,
            dashboard = dashboard,
            teamPerformances = teams,
            reportPeriod = period,
            reportOffset = offset,
            reportSummary = report,
            feedbackMessage = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MgFlowUiState(isLoading = true)
    )

    fun clearFeedback() {
        feedbackMessage.value = null
    }

    fun selectReportPeriod(period: ReportPeriod) {
        reportPeriod.value = period
        reportOffset.value = 0
    }

    fun shiftReportOffset(delta: Int) {
        val next = reportOffset.value + delta
        if (next <= 0) {
            reportOffset.value = next
        }
    }

    // ─── PRODUCTION ──────────────────────────────────────────────────────────────

    fun saveProduction(
        existingId: Long,
        productName: String,
        batchCode: String,
        dateIso: String,
        shift: String,
        teamName: String,
        producedText: String,
        acceptedText: String,
        rejectedText: String,
        notes: String
    ): SaveResult {
        val cleanProduct = productName.trim()
        val cleanDate = dateIso.trim()
        val produced = producedText.trim().toIntOrNull()
        val accepted = acceptedText.trim().toIntOrNull()
        val rejected = rejectedText.trim().toIntOrNull()

        if (cleanProduct.isEmpty()) {
            return SaveResult.Error("Veuillez renseigner le nom du produit.")
        }
        if (!DateUtils.isValidIsoDate(cleanDate)) {
            return SaveResult.Error("Date invalide. Utilisez le format AAAA-MM-JJ.")
        }
        if (produced == null || produced <= 0) {
            return SaveResult.Error("La quantité produite doit être supérieure à 0.")
        }
        if (accepted == null || accepted < 0) {
            return SaveResult.Error("La quantité conforme doit être un nombre positif ou nul.")
        }
        if (rejected == null || rejected < 0) {
            return SaveResult.Error("La quantité rejetée doit être un nombre positif ou nul.")
        }
        if (accepted + rejected != produced) {
            return SaveResult.Error(
                "Cohérence invalide : conformes ($accepted) + rejetés ($rejected) doit égaler la production totale ($produced)."
            )
        }

        val generatedBatch = batchCode.trim().ifEmpty {
            val suffix = (System.currentTimeMillis() % 1000).toString().padStart(3, '0')
            "LOT-$suffix"
        }

        val entity = ProductionRecordEntity(
            id = existingId,
            productName = cleanProduct,
            batchCode = generatedBatch.uppercase(),
            dateIso = cleanDate,
            shift = shift,
            teamName = teamName,
            producedQty = produced,
            acceptedQty = accepted,
            rejectedQty = rejected,
            notes = notes.trim(),
            createdAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveProduction(entity)
            feedbackMessage.value = if (existingId == 0L) {
                "Enregistrement de production ajouté."
            } else {
                "Enregistrement de production mis à jour."
            }
        }
        return SaveResult.Success
    }

    fun deleteProduction(record: ProductionRecordEntity) {
        viewModelScope.launch {
            repository.deleteProduction(record)
            feedbackMessage.value = "Lot ${record.batchCode} supprimé."
        }
    }

    // ─── ÉQUIPES & EMPLOYÉS ──────────────────────────────────────────────────────

    fun saveEmployee(
        existingId: Long,
        fullName: String,
        role: String,
        shift: String,
        teamName: String,
        phone: String,
        targetUnitsText: String,
        isActive: Boolean
    ): SaveResult {
        val cleanName = fullName.trim()
        if (cleanName.length < 2) {
            return SaveResult.Error("Veuillez saisir le nom complet de l'employé.")
        }
        val target = targetUnitsText.trim().ifEmpty { "0" }.toIntOrNull()
        if (target == null || target < 0) {
            return SaveResult.Error("L'objectif d'unités doit être un nombre positif.")
        }
        val entity = EmployeeEntity(
            id = existingId,
            fullName = cleanName,
            role = role,
            shift = shift,
            teamName = teamName,
            phone = phone.trim(),
            isActive = isActive,
            targetUnits = target
        )
        viewModelScope.launch {
            repository.saveEmployee(entity)
            feedbackMessage.value = if (existingId == 0L) {
                "$cleanName ajouté à $teamName."
            } else {
                "Fiche de $cleanName mise à jour."
            }
        }
        return SaveResult.Success
    }

    fun toggleEmployeeActive(employee: EmployeeEntity) {
        viewModelScope.launch {
            repository.saveEmployee(employee.copy(isActive = !employee.isActive))
            feedbackMessage.value = if (!employee.isActive) {
                "${employee.fullName} marqué actif."
            } else {
                "${employee.fullName} marqué en repos."
            }
        }
    }

    fun deleteEmployee(employee: EmployeeEntity) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
            feedbackMessage.value = "${employee.fullName} retiré de l'effectif."
        }
    }

    // ─── STOCK ───────────────────────────────────────────────────────────────────

    fun saveStockItem(
        existingId: Long,
        name: String,
        category: String,
        unit: String,
        availableQtyText: String,
        minThresholdText: String,
        supplier: String
    ): SaveResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return SaveResult.Error("Veuillez saisir la désignation de l'article.")
        }
        val available = availableQtyText.trim().replace(',', '.').toDoubleOrNull()
        val threshold = minThresholdText.trim().replace(',', '.').toDoubleOrNull()
        if (available == null || available < 0.0) {
            return SaveResult.Error("La quantité disponible doit être positive ou nulle.")
        }
        if (threshold == null || threshold < 0.0) {
            return SaveResult.Error("Le seuil d'alerte doit être positif ou nul.")
        }
        val entity = StockItemEntity(
            id = existingId,
            name = cleanName,
            category = category,
            unit = unit,
            availableQty = available,
            minThreshold = threshold,
            supplier = supplier.trim(),
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveStockItem(entity)
            feedbackMessage.value = if (existingId == 0L) {
                "Article « $cleanName » ajouté au stock."
            } else {
                "Article « $cleanName » mis à jour."
            }
        }
        return SaveResult.Success
    }

    fun deleteStockItem(item: StockItemEntity) {
        viewModelScope.launch {
            repository.deleteStockItem(item)
            feedbackMessage.value = "Article « ${item.name} » supprimé."
        }
    }

    fun recordStockMovement(
        item: StockItemEntity,
        type: String,
        quantityText: String,
        dateIso: String,
        reason: String
    ): SaveResult {
        val cleanDate = dateIso.trim()
        val qty = quantityText.trim().replace(',', '.').toDoubleOrNull()
        val cleanReason = reason.trim()
        if (qty == null || qty <= 0.0) {
            return SaveResult.Error("La quantité du mouvement doit être supérieure à 0.")
        }
        if (!DateUtils.isValidIsoDate(cleanDate)) {
            return SaveResult.Error("Date invalide. Utilisez le format AAAA-MM-JJ.")
        }
        if (type == MgFlowConstants.MOVEMENT_OUT && qty > item.availableQty) {
            return SaveResult.Error(
                "Stock insuffisant : seulement ${item.availableQty} ${item.unit} disponible(s)."
            )
        }
        val finalReason = cleanReason.ifEmpty {
            if (type == MgFlowConstants.MOVEMENT_IN) "Entrée de stock" else "Sortie de production"
        }
        viewModelScope.launch {
            val ok = repository.recordStockMovement(
                stockItemId = item.id,
                type = type,
                quantity = qty,
                dateIso = cleanDate,
                reason = finalReason
            )
            feedbackMessage.value = if (ok) {
                if (type == MgFlowConstants.MOVEMENT_IN) {
                    "Entrée enregistrée pour ${item.name}."
                } else {
                    "Sortie enregistrée pour ${item.name}."
                }
            } else {
                "Impossible d'enregistrer le mouvement (stock insuffisant)."
            }
        }
        return SaveResult.Success
    }

    // ─── INCIDENTS ───────────────────────────────────────────────────────────────

    fun saveIncident(
        existingId: Long,
        title: String,
        machineName: String,
        category: String,
        severity: String,
        status: String,
        dateIso: String,
        downtimeText: String,
        description: String
    ): SaveResult {
        val cleanTitle = title.trim()
        val cleanMachine = machineName.trim()
        val cleanDesc = description.trim()
        val cleanDate = dateIso.trim()
        val downtime = downtimeText.trim().ifEmpty { "0" }.toIntOrNull()

        if (cleanTitle.isEmpty()) {
            return SaveResult.Error("Veuillez renseigner un titre pour l'incident.")
        }
        if (cleanMachine.isEmpty()) {
            return SaveResult.Error("Veuillez indiquer la machine ou la ligne concernée.")
        }
        if (!DateUtils.isValidIsoDate(cleanDate)) {
            return SaveResult.Error("Date invalide. Utilisez le format AAAA-MM-JJ.")
        }
        if (downtime == null || downtime < 0) {
            return SaveResult.Error("Le temps d'arrêt doit être un nombre positif (minutes).")
        }
        if (cleanDesc.length < 5) {
            return SaveResult.Error("Veuillez décrire brièvement l'incident.")
        }
        val entity = IncidentEntity(
            id = existingId,
            title = cleanTitle,
            machineName = cleanMachine,
            category = category,
            severity = severity,
            status = status,
            dateIso = cleanDate,
            downtimeMinutes = downtime,
            description = cleanDesc
        )
        viewModelScope.launch {
            repository.saveIncident(entity)
            feedbackMessage.value = if (existingId == 0L) {
                "Incident signalé et enregistré."
            } else {
                "Incident mis à jour."
            }
        }
        return SaveResult.Success
    }

    fun updateIncidentStatus(incident: IncidentEntity, newStatus: String) {
        viewModelScope.launch {
            repository.saveIncident(incident.copy(status = newStatus))
            feedbackMessage.value = "Statut mis à jour : $newStatus."
        }
    }

    fun deleteIncident(incident: IncidentEntity) {
        viewModelScope.launch {
            repository.deleteIncident(incident)
            feedbackMessage.value = "Incident supprimé."
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            feedbackMessage.value = "Données de démonstration réinitialisées."
        }
    }

    // ─── CALCULS & AGRÉGATIONS ───────────────────────────────────────────────────

    private fun buildDashboardSummary(raw: RawData): DashboardSummary {
        val today = DateUtils.todayIso()
        val totalProduced = raw.productions.sumOf { it.producedQty }
        val totalAccepted = raw.productions.sumOf { it.acceptedQty }
        val totalRejected = raw.productions.sumOf { it.rejectedQty }

        val todayRecords = raw.productions.filter { it.dateIso == today }
        val todayProduced = todayRecords.sumOf { it.producedQty }
        val todayAccepted = todayRecords.sumOf { it.acceptedQty }
        val todayRejected = todayRecords.sumOf { it.rejectedQty }

        val weeklySeries = DateUtils.lastNDaysIso(7).map { dateIso ->
            val dayItems = raw.productions.filter { it.dateIso == dateIso }
            DailyStat(
                dateIso = dateIso,
                shortLabel = DateUtils.formatShortWeekday(dateIso),
                fullLabel = DateUtils.formatShortDisplay(dateIso),
                produced = dayItems.sumOf { it.producedQty },
                accepted = dayItems.sumOf { it.acceptedQty },
                rejected = dayItems.sumOf { it.rejectedQty }
            )
        }

        return DashboardSummary(
            totalProduced = totalProduced,
            totalAccepted = totalAccepted,
            totalRejected = totalRejected,
            todayProduced = todayProduced,
            todayAccepted = todayAccepted,
            todayRejected = todayRejected,
            activeEmployees = raw.employees.count { it.isActive },
            totalEmployees = raw.employees.size,
            lowStockCount = raw.stockItems.count { it.isLowStock },
            openIncidentsCount = raw.incidents.count { it.status != "Résolu" },
            weeklySeries = weeklySeries
        )
    }

    private fun buildTeamPerformances(
        employees: List<EmployeeEntity>,
        productions: List<ProductionRecordEntity>
    ): List<TeamPerformance> {
        val allTeamNames = (MgFlowConstants.TEAMS + employees.map { it.teamName } + productions.map { it.teamName })
            .distinct()
        return allTeamNames.map { team ->
            val members = employees.filter { it.teamName == team }
            val teamLots = productions.filter { it.teamName == team }
            val primaryShift = members.groupingBy { it.shift }.eachCount().maxByOrNull { it.value }?.key
                ?: teamLots.groupingBy { it.shift }.eachCount().maxByOrNull { it.value }?.key
                ?: "Matin"
            TeamPerformance(
                teamName = team,
                memberCount = members.size,
                activeCount = members.count { it.isActive },
                primaryShift = primaryShift,
                totalProduced = teamLots.sumOf { it.producedQty },
                totalAccepted = teamLots.sumOf { it.acceptedQty },
                totalRejected = teamLots.sumOf { it.rejectedQty },
                targetTotal = members.sumOf { it.targetUnits }
            )
        }.sortedByDescending { it.complianceRate }
    }

    private fun buildReportSummary(
        raw: RawData,
        period: ReportPeriod,
        offset: Int
    ): ReportSummary {
        val (startIso, endIso, title) = when (period) {
            ReportPeriod.DAILY -> {
                val day = DateUtils.offsetDaysIso(offset)
                Triple(day, day, DateUtils.formatFullFrench(day))
            }
            ReportPeriod.WEEKLY -> {
                val (s, e) = DateUtils.weekRangeIso(offset)
                Triple(s, e, "${DateUtils.formatDayNum(s)} – ${DateUtils.formatShortDisplay(e)}")
            }
            ReportPeriod.MONTHLY -> {
                val (s, e) = DateUtils.monthRangeIso(offset)
                Triple(s, e, DateUtils.formatMonthYear(offset))
            }
        }

        val periodProductions = raw.productions.filter { it.dateIso in startIso..endIso }
        val periodIncidents = raw.incidents.filter { it.dateIso in startIso..endIso }
        val periodMovements = raw.stockMovements.filter { it.dateIso in startIso..endIso }

        val series = when (period) {
            ReportPeriod.DAILY -> {
                MgFlowConstants.SHIFTS.map { shift ->
                    val items = periodProductions.filter { it.shift == shift }
                    DailyStat(
                        dateIso = shift,
                        shortLabel = if (shift == "Après-midi") "A-M" else shift.take(5),
                        fullLabel = shift,
                        produced = items.sumOf { it.producedQty },
                        accepted = items.sumOf { it.acceptedQty },
                        rejected = items.sumOf { it.rejectedQty }
                    )
                }
            }
            ReportPeriod.WEEKLY -> {
                DateUtils.weekDaysIso(offset).map { day ->
                    val items = periodProductions.filter { it.dateIso == day }
                    DailyStat(
                        dateIso = day,
                        shortLabel = DateUtils.formatShortWeekday(day),
                        fullLabel = DateUtils.formatShortDisplay(day),
                        produced = items.sumOf { it.producedQty },
                        accepted = items.sumOf { it.acceptedQty },
                        rejected = items.sumOf { it.rejectedQty }
                    )
                }
            }
            ReportPeriod.MONTHLY -> {
                // Regrouper en 4 semaines du mois (S1..S4)
                val grouped = periodProductions.groupBy { rec ->
                    val dayOfMonth = rec.dateIso.takeLast(2).toIntOrNull() ?: 1
                    when {
                        dayOfMonth <= 7 -> 1
                        dayOfMonth <= 14 -> 2
                        dayOfMonth <= 21 -> 3
                        else -> 4
                    }
                }
                (1..4).map { weekIndex ->
                    val items = grouped[weekIndex].orEmpty()
                    DailyStat(
                        dateIso = "S$weekIndex",
                        shortLabel = "Sem $weekIndex",
                        fullLabel = "Semaine $weekIndex",
                        produced = items.sumOf { it.producedQty },
                        accepted = items.sumOf { it.acceptedQty },
                        rejected = items.sumOf { it.rejectedQty }
                    )
                }
            }
        }

        val shiftSummaries = MgFlowConstants.SHIFTS.map { shift ->
            val items = periodProductions.filter { it.shift == shift }
            ShiftSummary(
                shift = shift,
                produced = items.sumOf { it.producedQty },
                accepted = items.sumOf { it.acceptedQty },
                rejected = items.sumOf { it.rejectedQty }
            )
        }

        val productSummaries = periodProductions
            .groupBy { it.productName }
            .map { (name, items) ->
                ProductSummary(
                    productName = name,
                    lotsCount = items.size,
                    produced = items.sumOf { it.producedQty },
                    accepted = items.sumOf { it.acceptedQty },
                    rejected = items.sumOf { it.rejectedQty }
                )
            }
            .sortedByDescending { it.produced }

        return ReportSummary(
            period = period,
            periodTitle = title,
            startDateIso = startIso,
            endDateIso = endIso,
            totalProduced = periodProductions.sumOf { it.producedQty },
            totalAccepted = periodProductions.sumOf { it.acceptedQty },
            totalRejected = periodProductions.sumOf { it.rejectedQty },
            lotCount = periodProductions.size,
            openIncidents = periodIncidents.count { it.status != "Résolu" },
            resolvedIncidents = periodIncidents.count { it.status == "Résolu" },
            totalDowntimeMinutes = periodIncidents.sumOf { it.downtimeMinutes },
            stockInCount = periodMovements.count { it.type == MgFlowConstants.MOVEMENT_IN },
            stockOutCount = periodMovements.count { it.type == MgFlowConstants.MOVEMENT_OUT },
            series = series,
            shiftSummaries = shiftSummaries,
            productSummaries = productSummaries
        )
    }
}

class MgFlowViewModelFactory(
    private val repository: MgFlowRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MgFlowViewModel::class.java)) {
            return MgFlowViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
