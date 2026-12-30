package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.IncidentEntity
import com.example.data.local.MgFlowConstants
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MgFlowTextField
import com.example.ui.components.StatusBadge
import com.example.ui.model.SaveResult
import com.example.ui.theme.MgFlowTheme
import com.example.util.DateUtils
import com.example.util.FormatUtils

@Composable
fun IncidentsScreen(
    incidents: List<IncidentEntity>,
    onSaveIncident: (
        existingId: Long,
        title: String,
        machineName: String,
        category: String,
        severity: String,
        status: String,
        dateIso: String,
        downtimeText: String,
        description: String
    ) -> SaveResult,
    onUpdateStatus: (IncidentEntity, String) -> Unit,
    onDeleteIncident: (IncidentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = MgFlowTheme.extendedColors
    var selectedStatus by remember { mutableStateOf("Tous") }
    var editingIncident by remember { mutableStateOf<IncidentEntity?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var incidentToDelete by remember { mutableStateOf<IncidentEntity?>(null) }

    val filtered = remember(incidents, selectedStatus) {
        if (selectedStatus == "Tous") incidents
        else incidents.filter { it.status == selectedStatus }
    }

    val openCount = remember(incidents) { incidents.count { it.status == "Ouvert" } }
    val inProgressCount = remember(incidents) { incidents.count { it.status == "En cours" } }
    val resolvedCount = remember(incidents) { incidents.count { it.status == "Résolu" } }
    val totalDowntime = remember(incidents) { incidents.sumOf { it.downtimeMinutes } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingIncident = null
                    showSheet = true
                },
                containerColor = ext.danger,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_incident_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Signaler un incident"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Incidents & Pannes",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Signalement des arrêts machines et problèmes de production",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ext.navyHero,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IncidentStat("Ouverts", "$openCount", Color(0xFFF87171))
                        IncidentStat("En cours", "$inProgressCount", Color(0xFFFBBF24))
                        IncidentStat("Résolus", "$resolvedCount", Color(0xFF4ADE80))
                        IncidentStat("Arrêt total", FormatUtils.formatDuration(totalDowntime), ext.goldBright)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("Tous") + MgFlowConstants.INCIDENT_STATUSES).forEach { status ->
                        val selected = selectedStatus == status
                        FilterChip(
                            selected = selected,
                            onClick = { selectedStatus = status },
                            label = {
                                Text(
                                    text = status,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.navyHero,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReportProblem,
                        title = "Aucun incident",
                        message = "Aucun problème signalé dans cette catégorie.",
                        actionLabel = "Signaler un incident",
                        onActionClick = {
                            editingIncident = null
                            showSheet = true
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { incident ->
                    IncidentCard(
                        incident = incident,
                        onUpdateStatus = { newStatus -> onUpdateStatus(incident, newStatus) },
                        onEdit = {
                            editingIncident = incident
                            showSheet = true
                        },
                        onDelete = { incidentToDelete = incident }
                    )
                }
            }
        }
    }

    if (showSheet) {
        IncidentFormSheet(
            initialIncident = editingIncident,
            onDismiss = { showSheet = false },
            onSubmit = { id, title, machine, category, severity, status, date, downtime, desc ->
                val res = onSaveIncident(id, title, machine, category, severity, status, date, downtime, desc)
                if (res is SaveResult.Success) showSheet = false
                res
            }
        )
    }

    incidentToDelete?.let { inc ->
        ConfirmDeleteDialog(
            title = "Supprimer cet incident ?",
            message = "Le rapport « ${inc.title} » sera supprimé définitivement.",
            onConfirm = {
                onDeleteIncident(inc)
                incidentToDelete = null
            },
            onDismiss = { incidentToDelete = null }
        )
    }
}

@Composable
private fun IncidentStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1
        )
    }
}

@Composable
private fun IncidentCard(
    incident: IncidentEntity,
    onUpdateStatus: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = MgFlowTheme.extendedColors
    val severityColor = when (incident.severity) {
        "Critique" -> ext.danger
        "Moyenne" -> ext.warning
        else -> ext.info
    }
    val severityBg = when (incident.severity) {
        "Critique" -> ext.dangerContainer
        "Moyenne" -> ext.warningContainer
        else -> ext.infoContainer
    }
    val (statusBg, statusColor) = when (incident.status) {
        "Ouvert" -> ext.dangerContainer to ext.danger
        "En cours" -> ext.warningContainer to ext.warning
        else -> ext.successContainer to ext.success
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(severityColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                label = incident.severity,
                                containerColor = severityBg,
                                contentColor = severityColor,
                                leadingDot = true
                            )
                            StatusBadge(
                                label = incident.status,
                                containerColor = statusBg,
                                contentColor = statusColor
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = incident.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Modifier l'incident",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Supprimer l'incident",
                                tint = ext.danger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Build,
                            contentDescription = null,
                            tint = ext.gold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = incident.machineName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (incident.downtimeMinutes > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = ext.danger,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = FormatUtils.formatDuration(incident.downtimeMinutes),
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.danger
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = incident.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${DateUtils.formatShortDisplay(incident.dateIso)} • ${incident.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    when (incident.status) {
                        "Ouvert" -> Button(
                            onClick = { onUpdateStatus("En cours") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.navyHero,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Prendre en charge", style = MaterialTheme.typography.labelSmall)
                        }
                        "En cours" -> Button(
                            onClick = { onUpdateStatus("Résolu") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.success,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Marquer résolu", style = MaterialTheme.typography.labelSmall)
                        }
                        else -> OutlinedButton(
                            onClick = { onUpdateStatus("Ouvert") },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Rouvrir", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IncidentFormSheet(
    initialIncident: IncidentEntity?,
    onDismiss: () -> Unit,
    onSubmit: (
        existingId: Long,
        title: String,
        machineName: String,
        category: String,
        severity: String,
        status: String,
        dateIso: String,
        downtimeText: String,
        description: String
    ) -> SaveResult
) {
    val ext = MgFlowTheme.extendedColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initialIncident?.title ?: "") }
    var machineName by remember { mutableStateOf(initialIncident?.machineName ?: "") }
    var category by remember { mutableStateOf(initialIncident?.category ?: MgFlowConstants.INCIDENT_CATEGORIES.first()) }
    var severity by remember { mutableStateOf(initialIncident?.severity ?: "Moyenne") }
    var status by remember { mutableStateOf(initialIncident?.status ?: "Ouvert") }
    var dateIso by remember { mutableStateOf(initialIncident?.dateIso ?: DateUtils.todayIso()) }
    var downtimeText by remember { mutableStateOf((initialIncident?.downtimeMinutes ?: 0).toString()) }
    var description by remember { mutableStateOf(initialIncident?.description ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initialIncident == null) "Signaler un incident" else "Modifier l'incident",
                style = MaterialTheme.typography.headlineMedium
            )

            MgFlowTextField(
                value = title,
                onValueChange = { title = it; errorMessage = null },
                label = "Titre de l'incident *",
                placeholder = "Ex : Arrêt convoyeur emballage",
                testTag = "incident_title_input"
            )

            MgFlowTextField(
                value = machineName,
                onValueChange = { machineName = it; errorMessage = null },
                label = "Machine / Ligne concernée *",
                placeholder = "Ex : Extrudeuse E-200",
                testTag = "incident_machine_input"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropdownField(
                    label = "Catégorie",
                    selectedValue = category,
                    options = MgFlowConstants.INCIDENT_CATEGORIES,
                    onOptionSelected = { category = it },
                    modifier = Modifier.weight(1.2f)
                )
                DropdownField(
                    label = "Gravité",
                    selectedValue = severity,
                    options = MgFlowConstants.INCIDENT_SEVERITIES,
                    onOptionSelected = { severity = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DatePickerField(
                    label = "Date *",
                    dateIso = dateIso,
                    onDateSelected = { dateIso = it },
                    modifier = Modifier.weight(1.2f)
                )
                MgFlowTextField(
                    value = downtimeText,
                    onValueChange = { downtimeText = it.filter { c -> c.isDigit() } },
                    label = "Arrêt (min)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            if (initialIncident != null) {
                DropdownField(
                    label = "Statut",
                    selectedValue = status,
                    options = MgFlowConstants.INCIDENT_STATUSES,
                    onOptionSelected = { status = it }
                )
            }

            MgFlowTextField(
                value = description,
                onValueChange = { description = it; errorMessage = null },
                label = "Description détaillée *",
                placeholder = "Causes constatées, actions immédiates, pièces nécessaires...",
                singleLine = false,
                maxLines = 4,
                testTag = "incident_desc_input"
            )

            errorMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.dangerContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.danger,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Annuler")
                }
                Button(
                    onClick = {
                        val res = onSubmit(
                            initialIncident?.id ?: 0L,
                            title,
                            machineName,
                            category,
                            severity,
                            status,
                            dateIso,
                            downtimeText,
                            description
                        )
                        if (res is SaveResult.Error) errorMessage = res.message
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.danger,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("save_incident_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Enregistrer")
                }
            }
        }
    }
}
