package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.EmployeeEntity
import com.example.data.local.MgFlowConstants
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DropdownField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MgFlowTextField
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.StatusBadge
import com.example.ui.model.SaveResult
import com.example.ui.model.TeamPerformance
import com.example.ui.theme.MgFlowTheme
import com.example.util.FormatUtils

@Composable
fun TeamsScreen(
    employees: List<EmployeeEntity>,
    teamPerformances: List<TeamPerformance>,
    onSaveEmployee: (
        existingId: Long,
        fullName: String,
        role: String,
        shift: String,
        teamName: String,
        phone: String,
        targetUnitsText: String,
        isActive: Boolean
    ) -> SaveResult,
    onToggleActive: (EmployeeEntity) -> Unit,
    onDeleteEmployee: (EmployeeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = MgFlowTheme.extendedColors
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Performance équipes, 1 = Employés
    var selectedShift by remember { mutableStateOf("Tous") }
    var editingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var employeeToDelete by remember { mutableStateOf<EmployeeEntity?>(null) }

    val filteredEmployees = remember(employees, selectedShift) {
        if (selectedShift == "Tous") employees
        else employees.filter { it.shift == selectedShift }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEmployee = null
                    showSheet = true
                },
                containerColor = ext.goldBright,
                contentColor = ext.navyHero,
                modifier = Modifier.testTag("add_employee_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = "Ajouter un employé"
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
                        text = "Équipes & Postes",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${employees.count { it.isActive }} actifs sur ${employees.size} employés • ${teamPerformances.size} équipes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SegmentedTabBar(
                    options = listOf("Performance", "Employés (${employees.size})"),
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it },
                    testTagPrefix = "teams_tab"
                )
            }

            if (activeTab == 0) {
                items(teamPerformances, key = { it.teamName }) { perf ->
                    val rank = teamPerformances.indexOf(perf) + 1
                    TeamPerformanceCard(
                        rank = rank,
                        perf = perf,
                        onViewMembers = {
                            selectedShift = perf.primaryShift
                            activeTab = 1
                        }
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (listOf("Tous") + MgFlowConstants.SHIFTS).forEach { shift ->
                            val selected = selectedShift == shift
                            FilterChip(
                                selected = selected,
                                onClick = { selectedShift = shift },
                                label = {
                                    Text(
                                        text = shift,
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

                if (filteredEmployees.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Groups,
                            title = "Aucun employé trouvé",
                            message = "Ajoutez un membre d'équipe pour organiser les postes de production.",
                            actionLabel = "Ajouter un employé",
                            onActionClick = {
                                editingEmployee = null
                                showSheet = true
                            }
                        )
                    }
                } else {
                    items(filteredEmployees, key = { it.id }) { employee ->
                        EmployeeCard(
                            employee = employee,
                            onToggleActive = { onToggleActive(employee) },
                            onEdit = {
                                editingEmployee = employee
                                showSheet = true
                            },
                            onDelete = { employeeToDelete = employee }
                        )
                    }
                }
            }
        }
    }

    if (showSheet) {
        EmployeeFormSheet(
            initialEmployee = editingEmployee,
            onDismiss = { showSheet = false },
            onSubmit = { id, name, role, shift, team, phone, target, active ->
                val res = onSaveEmployee(id, name, role, shift, team, phone, target, active)
                if (res is SaveResult.Success) {
                    showSheet = false
                }
                res
            }
        )
    }

    employeeToDelete?.let { emp ->
        ConfirmDeleteDialog(
            title = "Retirer l'employé ?",
            message = "${emp.fullName} sera retiré de ${emp.teamName}.",
            onConfirm = {
                onDeleteEmployee(emp)
                employeeToDelete = null
            },
            onDismiss = { employeeToDelete = null }
        )
    }
}

@Composable
private fun TeamPerformanceCard(
    rank: Int,
    perf: TeamPerformance,
    onViewMembers: () -> Unit
) {
    val ext = MgFlowTheme.extendedColors
    val isTop = rank == 1 && perf.totalProduced > 0
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isTop) ext.navyHero else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isTop) ext.goldBright else ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isTop) ext.goldBright else ext.goldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isTop) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Meilleure équipe",
                                tint = ext.navyHero,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = "#$rank",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.onGoldContainer
                            )
                        }
                    }
                    Column {
                        Text(
                            text = perf.teamName,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isTop) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Poste principal : ${perf.primaryShift} • ${perf.activeCount}/${perf.memberCount} actifs",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isTop) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusBadge(
                    label = FormatUtils.formatPercent(perf.complianceRate),
                    containerColor = if (isTop) ext.goldBright else if (perf.complianceRate >= 95.0) ext.successContainer else ext.warningContainer,
                    contentColor = if (isTop) ext.navyHero else if (perf.complianceRate >= 95.0) ext.success else ext.warning
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TeamMetric("Produit", FormatUtils.formatInt(perf.totalProduced), isTop)
                TeamMetric("Conformes", FormatUtils.formatInt(perf.totalAccepted), isTop)
                TeamMetric("Rejetés", FormatUtils.formatInt(perf.totalRejected), isTop)
                TeamMetric("Objectif", FormatUtils.formatInt(perf.targetTotal), isTop)
            }

            Spacer(modifier = Modifier.height(12.dp))

            val progress = (perf.complianceRate / 100.0).toFloat().coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (isTop) ext.goldBright else ext.success,
                trackColor = if (isTop) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (perf.targetTotal > 0) {
                        "Réalisation objectif : ${FormatUtils.formatPercent(perf.attainmentRate)}"
                    } else {
                        "Définissez des objectifs sur les membres"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isTop) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onViewMembers,
                    border = BorderStroke(
                        1.dp,
                        if (isTop) ext.goldBright.copy(alpha = 0.7f) else ext.cardBorder
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Voir membres",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isTop) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamMetric(label: String, value: String, onDark: Boolean) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (onDark) Color.White else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (onDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmployeeCard(
    employee: EmployeeEntity,
    onToggleActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = MgFlowTheme.extendedColors
    val initials = employee.fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "EM" }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (employee.isActive) ext.navyHero else MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (employee.isActive) ext.goldBright else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = employee.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${employee.role} • ${employee.teamName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            label = employee.shift,
                            containerColor = ext.goldContainer,
                            contentColor = ext.onGoldContainer
                        )
                        StatusBadge(
                            label = if (employee.isActive) "Actif" else "Repos",
                            containerColor = if (employee.isActive) ext.successContainer else MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = if (employee.isActive) ext.success else MaterialTheme.colorScheme.onSurfaceVariant,
                            leadingDot = true
                        )
                    }
                }
                Switch(
                    checked = employee.isActive,
                    onCheckedChange = { onToggleActive() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ext.success
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (employee.phone.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = employee.phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Objectif : ${FormatUtils.formatInt(employee.targetUnits)} u.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Modifier l'employé",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Supprimer l'employé",
                            tint = ext.danger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmployeeFormSheet(
    initialEmployee: EmployeeEntity?,
    onDismiss: () -> Unit,
    onSubmit: (
        existingId: Long,
        fullName: String,
        role: String,
        shift: String,
        teamName: String,
        phone: String,
        targetUnitsText: String,
        isActive: Boolean
    ) -> SaveResult
) {
    val ext = MgFlowTheme.extendedColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var fullName by remember { mutableStateOf(initialEmployee?.fullName ?: "") }
    var role by remember { mutableStateOf(initialEmployee?.role ?: MgFlowConstants.ROLES.first()) }
    var shift by remember { mutableStateOf(initialEmployee?.shift ?: MgFlowConstants.SHIFTS.first()) }
    var teamName by remember { mutableStateOf(initialEmployee?.teamName ?: MgFlowConstants.TEAMS.first()) }
    var phone by remember { mutableStateOf(initialEmployee?.phone ?: "") }
    var targetText by remember { mutableStateOf((initialEmployee?.targetUnits ?: 1000).toString()) }
    var isActive by remember { mutableStateOf(initialEmployee?.isActive ?: true) }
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
                text = if (initialEmployee == null) "Ajouter un employé" else "Modifier l'employé",
                style = MaterialTheme.typography.headlineMedium
            )

            MgFlowTextField(
                value = fullName,
                onValueChange = { fullName = it; errorMessage = null },
                label = "Nom complet *",
                placeholder = "Ex : Mariama Camara",
                testTag = "emp_name_input"
            )

            DropdownField(
                label = "Poste occupé *",
                selectedValue = role,
                options = MgFlowConstants.ROLES,
                onOptionSelected = { role = it }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropdownField(
                    label = "Équipe *",
                    selectedValue = teamName,
                    options = MgFlowConstants.TEAMS,
                    onOptionSelected = { teamName = it },
                    modifier = Modifier.weight(1f)
                )
                DropdownField(
                    label = "Horaire / Quart *",
                    selectedValue = shift,
                    options = MgFlowConstants.SHIFTS,
                    onOptionSelected = { shift = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MgFlowTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Téléphone",
                    placeholder = "+225 07...",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.weight(1.2f)
                )
                MgFlowTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { c -> c.isDigit() } },
                    label = "Objectif (u.)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Employé actuellement actif",
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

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
                            initialEmployee?.id ?: 0L,
                            fullName,
                            role,
                            shift,
                            teamName,
                            phone,
                            targetText,
                            isActive
                        )
                        if (res is SaveResult.Error) errorMessage = res.message
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.navyHero,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("save_employee_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Enregistrer")
                }
            }
        }
    }
}
