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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.local.MgFlowConstants
import com.example.data.local.ProductionRecordEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MgFlowTextField
import com.example.ui.components.StatusBadge
import com.example.ui.model.SaveResult
import com.example.ui.theme.MgFlowTheme
import com.example.ui.theme.MonoMetricStyle
import com.example.util.DateUtils
import com.example.util.FormatUtils

@Composable
fun ProductionScreen(
    productions: List<ProductionRecordEntity>,
    openAddImmediately: Boolean,
    onConsumeOpenAdd: () -> Unit,
    onSave: (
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
    ) -> SaveResult,
    onDelete: (ProductionRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = MgFlowTheme.extendedColors
    var selectedShift by remember { mutableStateOf("Tous") }
    var searchQuery by remember { mutableStateOf("") }
    var editingRecord by remember { mutableStateOf<ProductionRecordEntity?>(null) }
    var showFormSheet by remember { mutableStateOf(false) }
    var recordToDelete by remember { mutableStateOf<ProductionRecordEntity?>(null) }

    LaunchedEffect(openAddImmediately) {
        if (openAddImmediately) {
            editingRecord = null
            showFormSheet = true
            onConsumeOpenAdd()
        }
    }

    val filtered = remember(productions, selectedShift, searchQuery) {
        productions.filter { rec ->
            val shiftMatch = selectedShift == "Tous" || rec.shift == selectedShift
            val queryMatch = searchQuery.isBlank() ||
                rec.productName.contains(searchQuery, ignoreCase = true) ||
                rec.batchCode.contains(searchQuery, ignoreCase = true) ||
                rec.teamName.contains(searchQuery, ignoreCase = true)
            shiftMatch && queryMatch
        }
    }

    val sumProduced = remember(filtered) { filtered.sumOf { it.producedQty } }
    val sumAccepted = remember(filtered) { filtered.sumOf { it.acceptedQty } }
    val sumRejected = remember(filtered) { filtered.sumOf { it.rejectedQty } }
    val avgRate = FormatUtils.calculatePercent(sumAccepted, sumProduced)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingRecord = null
                    showFormSheet = true
                },
                containerColor = ext.goldBright,
                contentColor = ext.navyHero,
                modifier = Modifier.testTag("add_production_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Ajouter une production"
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
                        text = "Production",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Suivi des lots, conformes, rejetés et taux automatiques",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Bandeau résumé filtré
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
                        MiniSummaryMetric("Total", FormatUtils.formatInt(sumProduced), Color.White)
                        MiniSummaryMetric("Conformes", FormatUtils.formatInt(sumAccepted), Color(0xFF4ADE80))
                        MiniSummaryMetric("Rejetés", FormatUtils.formatInt(sumRejected), Color(0xFFF87171))
                        MiniSummaryMetric("Taux", FormatUtils.formatPercent(avgRate), ext.goldBright)
                    }
                }
            }

            // Recherche
            item {
                MgFlowTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Rechercher un produit, lot ou équipe",
                    testTag = "production_search_input",
                    suffix = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Effacer",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
            }

            // Filtres par poste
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
                            ),
                            modifier = Modifier.testTag("shift_filter_${shift.lowercase()}")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.PrecisionManufacturing,
                        title = "Aucun lot trouvé",
                        message = if (productions.isEmpty()) {
                            "Commencez par enregistrer votre premier lot de production."
                        } else {
                            "Aucun enregistrement ne correspond à vos filtres actuels."
                        },
                        actionLabel = "Nouvelle production",
                        onActionClick = {
                            editingRecord = null
                            showFormSheet = true
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { record ->
                    ProductionRecordCard(
                        record = record,
                        onEdit = {
                            editingRecord = record
                            showFormSheet = true
                        },
                        onDelete = { recordToDelete = record }
                    )
                }
            }
        }
    }

    if (showFormSheet) {
        ProductionFormSheet(
            initialRecord = editingRecord,
            onDismiss = { showFormSheet = false },
            onSubmit = { id, product, batch, date, shift, team, prod, acc, rej, notes ->
                val result = onSave(id, product, batch, date, shift, team, prod, acc, rej, notes)
                if (result is SaveResult.Success) {
                    showFormSheet = false
                }
                result
            }
        )
    }

    recordToDelete?.let { record ->
        ConfirmDeleteDialog(
            title = "Supprimer ce lot ?",
            message = "Le lot ${record.batchCode} (${record.productName}) sera supprimé définitivement.",
            onConfirm = {
                onDelete(record)
                recordToDelete = null
            },
            onDismiss = { recordToDelete = null }
        )
    }
}

@Composable
private fun MiniSummaryMetric(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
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
private fun ProductionRecordCard(
    record: ProductionRecordEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = MgFlowTheme.extendedColors
    val isGood = record.complianceRate >= 95.0
    val acceptedRatio = if (record.producedQty > 0) {
        (record.acceptedQty.toFloat() / record.producedQty.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ext.navyHero
                        ) {
                            Text(
                                text = record.batchCode,
                                style = MonoMetricStyle.copy(fontWeight = FontWeight.Bold),
                                color = ext.goldBright,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        StatusBadge(
                            label = record.shift,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = record.productName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${DateUtils.formatShortDisplay(record.dateIso)} • ${record.teamName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Modifier ce lot",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Supprimer ce lot",
                            tint = ext.danger,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Barre visuelle conformes / rejetés
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ext.dangerContainer)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(acceptedRatio)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isGood) ext.success else ext.gold)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatChip("Produit", FormatUtils.formatInt(record.producedQty), MaterialTheme.colorScheme.onSurface)
                StatChip(
                    "Conforme",
                    "${FormatUtils.formatInt(record.acceptedQty)} (${FormatUtils.formatPercent(record.complianceRate)})",
                    ext.success
                )
                StatChip(
                    "Rejeté",
                    "${FormatUtils.formatInt(record.rejectedQty)} (${FormatUtils.formatPercent(record.rejectionRate)})",
                    ext.danger
                )
            }

            if (record.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = ext.cardBorder)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = record.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductionFormSheet(
    initialRecord: ProductionRecordEntity?,
    onDismiss: () -> Unit,
    onSubmit: (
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
    ) -> SaveResult
) {
    val ext = MgFlowTheme.extendedColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var productName by remember { mutableStateOf(initialRecord?.productName ?: "") }
    var batchCode by remember { mutableStateOf(initialRecord?.batchCode ?: "") }
    var dateIso by remember { mutableStateOf(initialRecord?.dateIso ?: DateUtils.todayIso()) }
    var shift by remember { mutableStateOf(initialRecord?.shift ?: MgFlowConstants.SHIFTS.first()) }
    var teamName by remember { mutableStateOf(initialRecord?.teamName ?: MgFlowConstants.TEAMS.first()) }
    var producedText by remember { mutableStateOf(initialRecord?.producedQty?.toString() ?: "") }
    var acceptedText by remember { mutableStateOf(initialRecord?.acceptedQty?.toString() ?: "") }
    var rejectedText by remember { mutableStateOf(initialRecord?.rejectedQty?.toString() ?: "") }
    var notes by remember { mutableStateOf(initialRecord?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val prodVal = producedText.toIntOrNull() ?: 0
    val accVal = acceptedText.toIntOrNull() ?: 0
    val rejVal = rejectedText.toIntOrNull() ?: 0
    val liveCompliance = FormatUtils.calculatePercent(accVal, prodVal)
    val liveRejection = FormatUtils.calculatePercent(rejVal, prodVal)
    val isBalanced = prodVal > 0 && accVal >= 0 && rejVal >= 0 && (accVal + rejVal == prodVal)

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
                text = if (initialRecord == null) "Nouvelle production" else "Modifier le lot",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Suggestions rapides de produits
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MgFlowConstants.COMMON_PRODUCTS.forEach { suggestion ->
                    FilterChip(
                        selected = productName == suggestion,
                        onClick = { productName = suggestion },
                        label = { Text(suggestion, maxLines = 1) }
                    )
                }
            }

            MgFlowTextField(
                value = productName,
                onValueChange = { productName = it; errorMessage = null },
                label = "Nom du produit *",
                placeholder = "Ex : Huile de Palme Raffinée 1L",
                testTag = "prod_name_input"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MgFlowTextField(
                    value = batchCode,
                    onValueChange = { batchCode = it },
                    label = "Code lot (auto si vide)",
                    placeholder = "LOT-202",
                    modifier = Modifier.weight(1f),
                    testTag = "prod_batch_input"
                )
                DatePickerField(
                    label = "Date *",
                    dateIso = dateIso,
                    onDateSelected = { dateIso = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropdownField(
                    label = "Poste *",
                    selectedValue = shift,
                    options = MgFlowConstants.SHIFTS,
                    onOptionSelected = { shift = it },
                    modifier = Modifier.weight(1f)
                )
                DropdownField(
                    label = "Équipe *",
                    selectedValue = teamName,
                    options = MgFlowConstants.TEAMS,
                    onOptionSelected = { teamName = it },
                    modifier = Modifier.weight(1f)
                )
            }

            MgFlowTextField(
                value = producedText,
                onValueChange = { newVal ->
                    producedText = newVal.filter { it.isDigit() }
                    errorMessage = null
                },
                label = "Quantité produite *",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                testTag = "prod_total_input"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MgFlowTextField(
                    value = acceptedText,
                    onValueChange = { newVal ->
                        val digits = newVal.filter { it.isDigit() }
                        acceptedText = digits
                        val p = producedText.toIntOrNull()
                        val a = digits.toIntOrNull()
                        if (p != null && a != null && a <= p) {
                            rejectedText = (p - a).toString()
                        }
                        errorMessage = null
                    },
                    label = "Quantité conforme *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    testTag = "prod_accepted_input"
                )
                MgFlowTextField(
                    value = rejectedText,
                    onValueChange = { newVal ->
                        val digits = newVal.filter { it.isDigit() }
                        rejectedText = digits
                        val p = producedText.toIntOrNull()
                        val r = digits.toIntOrNull()
                        if (p != null && r != null && r <= p) {
                            acceptedText = (p - r).toString()
                        }
                        errorMessage = null
                    },
                    label = "Quantité rejetée *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    testTag = "prod_rejected_input"
                )
            }

            // Calcul automatique en direct
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isBalanced) ext.successContainer else ext.goldContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = if (isBalanced) ext.success else ext.onGoldContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Calcul automatique",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isBalanced) ext.success else ext.onGoldContainer
                            )
                            Text(
                                text = "Conforme : ${FormatUtils.formatPercent(liveCompliance)}  •  Rejet : ${FormatUtils.formatPercent(liveRejection)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (!isBalanced && prodVal > 0 && acceptedText.toIntOrNull() != null && (acceptedText.toInt() <= prodVal)) {
                        TextButton(onClick = { rejectedText = (prodVal - acceptedText.toInt()).toString() }) {
                            Text("Ajuster")
                        }
                    }
                }
            }

            MgFlowTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "Observations (optionnel)",
                placeholder = "Remarques qualité, incidents mineurs...",
                singleLine = false,
                maxLines = 3
            )

            errorMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.dangerContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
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
                            initialRecord?.id ?: 0L,
                            productName,
                            batchCode,
                            dateIso,
                            shift,
                            teamName,
                            producedText,
                            acceptedText,
                            rejectedText,
                            notes
                        )
                        if (res is SaveResult.Error) {
                            errorMessage = res.message
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.navyHero,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("save_production_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (initialRecord == null) "Enregistrer" else "Mettre à jour")
                }
            }
        }
    }
}
