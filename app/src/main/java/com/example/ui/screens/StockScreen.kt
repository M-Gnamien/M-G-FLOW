package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.data.local.MgFlowConstants
import com.example.data.local.StockItemEntity
import com.example.data.local.StockMovementEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MgFlowTextField
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.StatusBadge
import com.example.ui.model.SaveResult
import com.example.ui.theme.MgFlowTheme
import com.example.ui.theme.MonoMetricStyle
import com.example.util.DateUtils
import com.example.util.FormatUtils

@Composable
fun StockScreen(
    items: List<StockItemEntity>,
    movements: List<StockMovementEntity>,
    onSaveItem: (
        existingId: Long,
        name: String,
        category: String,
        unit: String,
        availableQtyText: String,
        minThresholdText: String,
        supplier: String
    ) -> SaveResult,
    onDeleteItem: (StockItemEntity) -> Unit,
    onRecordMovement: (
        item: StockItemEntity,
        type: String,
        quantityText: String,
        dateIso: String,
        reason: String
    ) -> SaveResult,
    modifier: Modifier = Modifier
) {
    val ext = MgFlowTheme.extendedColors
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Inventaire, 1 = Mouvements
    var editingItem by remember { mutableStateOf<StockItemEntity?>(null) }
    var showItemSheet by remember { mutableStateOf(false) }
    var movementTarget by remember { mutableStateOf<Pair<StockItemEntity, String>?>(null) }
    var itemToDelete by remember { mutableStateOf<StockItemEntity?>(null) }

    val lowStockCount = remember(items) { items.count { it.isLowStock } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    showItemSheet = true
                },
                containerColor = ext.goldBright,
                contentColor = ext.navyHero,
                modifier = Modifier.testTag("add_stock_item_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Ajouter une matière au stock"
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
                        text = "Stock & Matières",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${items.size} articles suivis • ${movements.size} mouvements enregistrés",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (lowStockCount > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.warningContainer,
                        border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = ext.warning
                            )
                            Text(
                                text = "$lowStockCount article(s) sous le seuil d'alerte minimum. Pensez à réapprovisionner.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ext.warning
                            )
                        }
                    }
                }
            }

            item {
                SegmentedTabBar(
                    options = listOf("Disponible (${items.size})", "Mouvements (${movements.size})"),
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it },
                    testTagPrefix = "stock_tab"
                )
            }

            if (activeTab == 0) {
                if (items.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Inventory2,
                            title = "Inventaire vide",
                            message = "Ajoutez vos matières premières et emballages pour suivre vos entrées et sorties.",
                            actionLabel = "Ajouter un article",
                            onActionClick = {
                                editingItem = null
                                showItemSheet = true
                            }
                        )
                    }
                } else {
                    items(items, key = { it.id }) { item ->
                        StockItemCard(
                            item = item,
                            onIncoming = { movementTarget = item to MgFlowConstants.MOVEMENT_IN },
                            onOutgoing = { movementTarget = item to MgFlowConstants.MOVEMENT_OUT },
                            onEdit = {
                                editingItem = item
                                showItemSheet = true
                            },
                            onDelete = { itemToDelete = item }
                        )
                    }
                }
            } else {
                if (movements.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Inventory2,
                            title = "Aucun mouvement enregistré",
                            message = "Utilisez les boutons Entrée / Sortie sur un article pour tracer les flux."
                        )
                    }
                } else {
                    items(movements, key = { it.id }) { mov ->
                        StockMovementRow(mov)
                    }
                }
            }
        }
    }

    if (showItemSheet) {
        StockItemFormSheet(
            initialItem = editingItem,
            onDismiss = { showItemSheet = false },
            onSubmit = { id, name, category, unit, qty, threshold, supplier ->
                val res = onSaveItem(id, name, category, unit, qty, threshold, supplier)
                if (res is SaveResult.Success) showItemSheet = false
                res
            }
        )
    }

    movementTarget?.let { (item, type) ->
        StockMovementSheet(
            item = item,
            initialType = type,
            onDismiss = { movementTarget = null },
            onSubmit = { movType, qty, dateIso, reason ->
                val res = onRecordMovement(item, movType, qty, dateIso, reason)
                if (res is SaveResult.Success) movementTarget = null
                res
            }
        )
    }

    itemToDelete?.let { item ->
        ConfirmDeleteDialog(
            title = "Supprimer cet article ?",
            message = "L'article « ${item.name} » et son historique de mouvements seront supprimés.",
            onConfirm = {
                onDeleteItem(item)
                itemToDelete = null
            },
            onDismiss = { itemToDelete = null }
        )
    }
}

@Composable
private fun StockItemCard(
    item: StockItemEntity,
    onIncoming: () -> Unit,
    onOutgoing: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = MgFlowTheme.extendedColors
    val capacityRef = (item.minThreshold * 3.0).coerceAtLeast(item.availableQty).coerceAtLeast(1.0)
    val fillRatio = (item.availableQty / capacityRef).toFloat().coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isLowStock) ext.warning.copy(alpha = 0.65f) else ext.cardBorder
        ),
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
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            label = item.category,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                        if (item.isLowStock) {
                            StatusBadge(
                                label = "Stock bas",
                                containerColor = ext.warningContainer,
                                contentColor = ext.warning,
                                leadingDot = true
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.supplier.isNotBlank()) {
                        Text(
                            text = "Fournisseur : ${item.supplier}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Modifier l'article",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Supprimer l'article",
                            tint = ext.danger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Disponible",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${FormatUtils.formatQty(item.availableQty)} ${item.unit}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (item.isLowStock) ext.warning else MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Seuil min : ${FormatUtils.formatQty(item.minThreshold)} ${item.unit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { fillRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (item.isLowStock) ext.warning else ext.success,
                trackColor = MaterialTheme.colorScheme.surfaceContainer
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onIncoming,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.navyHero,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ext.goldBright
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Entrée", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOutgoing,
                    border = BorderStroke(1.dp, ext.danger.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ext.danger
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sortie",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.danger
                    )
                }
            }
        }
    }
}

@Composable
private fun StockMovementRow(mov: StockMovementEntity) {
    val ext = MgFlowTheme.extendedColors
    val isIn = mov.type == MgFlowConstants.MOVEMENT_IN
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isIn) ext.successContainer else ext.dangerContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isIn) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = if (isIn) "Entrée" else "Sortie",
                    tint = if (isIn) ext.success else ext.danger,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mov.stockItemName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${DateUtils.formatShortDisplay(mov.dateIso)} • ${mov.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isIn) "+" else "−"}${FormatUtils.formatQty(mov.quantity)} ${mov.unit}",
                    style = MonoMetricStyle.copy(fontWeight = FontWeight.Bold),
                    color = if (isIn) ext.success else ext.danger
                )
                Text(
                    text = if (isIn) "Entrée" else "Sortie",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockItemFormSheet(
    initialItem: StockItemEntity?,
    onDismiss: () -> Unit,
    onSubmit: (
        existingId: Long,
        name: String,
        category: String,
        unit: String,
        availableQtyText: String,
        minThresholdText: String,
        supplier: String
    ) -> SaveResult
) {
    val ext = MgFlowTheme.extendedColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var category by remember { mutableStateOf(initialItem?.category ?: MgFlowConstants.STOCK_CATEGORIES.first()) }
    var unit by remember { mutableStateOf(initialItem?.unit ?: MgFlowConstants.STOCK_UNITS.first()) }
    var qtyText by remember { mutableStateOf(initialItem?.availableQty?.let { FormatUtils.formatQty(it).replace(" ", "") } ?: "0") }
    var thresholdText by remember { mutableStateOf(initialItem?.minThreshold?.let { FormatUtils.formatQty(it).replace(" ", "") } ?: "50") }
    var supplier by remember { mutableStateOf(initialItem?.supplier ?: "") }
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
                text = if (initialItem == null) "Nouvel article de stock" else "Modifier l'article",
                style = MaterialTheme.typography.headlineMedium
            )

            MgFlowTextField(
                value = name,
                onValueChange = { name = it; errorMessage = null },
                label = "Nom de la matière / article *",
                placeholder = "Ex : Bidons vides 1L",
                testTag = "stock_name_input"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropdownField(
                    label = "Catégorie",
                    selectedValue = category,
                    options = MgFlowConstants.STOCK_CATEGORIES,
                    onOptionSelected = { category = it },
                    modifier = Modifier.weight(1.3f)
                )
                DropdownField(
                    label = "Unité",
                    selectedValue = unit,
                    options = MgFlowConstants.STOCK_UNITS,
                    onOptionSelected = { unit = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MgFlowTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it; errorMessage = null },
                    label = "Stock initial *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    testTag = "stock_qty_input"
                )
                MgFlowTextField(
                    value = thresholdText,
                    onValueChange = { thresholdText = it; errorMessage = null },
                    label = "Seuil d'alerte *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            MgFlowTextField(
                value = supplier,
                onValueChange = { supplier = it },
                label = "Fournisseur (optionnel)",
                placeholder = "Ex : AgroPalm Côte d'Ivoire"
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
                            initialItem?.id ?: 0L,
                            name,
                            category,
                            unit,
                            qtyText,
                            thresholdText,
                            supplier
                        )
                        if (res is SaveResult.Error) errorMessage = res.message
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.navyHero,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("save_stock_item_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Enregistrer")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockMovementSheet(
    item: StockItemEntity,
    initialType: String,
    onDismiss: () -> Unit,
    onSubmit: (type: String, quantityText: String, dateIso: String, reason: String) -> SaveResult
) {
    val ext = MgFlowTheme.extendedColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedTypeIndex by remember {
        mutableIntStateOf(if (initialType == MgFlowConstants.MOVEMENT_IN) 0 else 1)
    }
    var qtyText by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(DateUtils.todayIso()) }
    var reason by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val type = if (selectedTypeIndex == 0) MgFlowConstants.MOVEMENT_IN else MgFlowConstants.MOVEMENT_OUT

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
                text = if (type == MgFlowConstants.MOVEMENT_IN) "Entrée de stock" else "Sortie de stock",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "${item.name} • Disponible : ${FormatUtils.formatQty(item.availableQty)} ${item.unit}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SegmentedTabBar(
                options = listOf("Entrée (+)", "Sortie (−)"),
                selectedIndex = selectedTypeIndex,
                onSelect = { selectedTypeIndex = it; errorMessage = null }
            )

            MgFlowTextField(
                value = qtyText,
                onValueChange = { qtyText = it; errorMessage = null },
                label = "Quantité (${item.unit}) *",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                testTag = "movement_qty_input"
            )

            DatePickerField(
                label = "Date *",
                dateIso = dateIso,
                onDateSelected = { dateIso = it }
            )

            MgFlowTextField(
                value = reason,
                onValueChange = { reason = it },
                label = "Motif / Référence",
                placeholder = if (type == MgFlowConstants.MOVEMENT_IN) {
                    "Ex : Livraison fournisseur"
                } else {
                    "Ex : Consommation ligne A"
                }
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
                        val res = onSubmit(type, qtyText, dateIso, reason)
                        if (res is SaveResult.Error) errorMessage = res.message
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (type == MgFlowConstants.MOVEMENT_IN) ext.navyHero else ext.danger,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("save_movement_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Valider")
                }
            }
        }
    }
}
