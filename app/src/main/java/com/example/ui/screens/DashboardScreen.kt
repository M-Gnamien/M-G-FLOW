package com.example.ui.screens

import android.content.Intent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ProductionRecordEntity
import com.example.ui.components.ComplianceRingGauge
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StackedProductionBarChart
import com.example.ui.components.StatusBadge
import com.example.ui.model.AppDestination
import com.example.ui.model.MgFlowUiState
import com.example.ui.theme.MgFlowTheme
import com.example.ui.theme.MonoMetricStyle
import com.example.util.DateUtils
import com.example.util.FormatUtils
import com.example.util.JsonExportUtils

@Composable
fun DashboardScreen(
    uiState: MgFlowUiState,
    onNavigate: (AppDestination) -> Unit,
    onQuickAddProduction: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = MgFlowTheme.extendedColors
    val d = uiState.dashboard
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPwaGuide by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // En-tête de marque M-G FLOW
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ext.navyHero),
                        contentAlignment = Alignment.Center
                    ) {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_launcher_emblem)
                        } else null
                        AsyncImage(
                            model = R.drawable.img_launcher_emblem,
                            contentDescription = "Logo M-G FLOW",
                            placeholder = previewPainter,
                            error = previewPainter,
                            modifier = Modifier.size(38.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "M-G FLOW",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            StatusBadge(
                                label = "Hors ligne",
                                containerColor = ext.goldContainer,
                                contentColor = ext.onGoldContainer,
                                leadingDot = true
                            )
                        }
                        Text(
                            text = DateUtils.formatFullFrench(DateUtils.todayIso()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showPwaGuide = true },
                        modifier = Modifier.testTag("pwa_guide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.InstallMobile,
                            contentDescription = "Guide d'installation PWA sur Chrome",
                            tint = ext.gold
                        )
                    }
                    IconButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("reset_demo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Réinitialiser les données de démonstration",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Bannière Hero Bleu Marine & Or avec Jauge de conformité
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_hero_card"),
                shape = RoundedCornerShape(24.dp),
                color = ext.navyHero
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    val heroPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_dashboard_hero)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_dashboard_hero,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = heroPainter,
                        error = heroPainter,
                        modifier = Modifier
                            .matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ext.navyHero.copy(alpha = 0.94f),
                                        ext.navyHero.copy(alpha = 0.78f),
                                        ext.navyHero.copy(alpha = 0.48f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TABLEAU DE BORD",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.goldBright
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${FormatUtils.formatInt(d.totalProduced)} unités",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (d.todayProduced > 0) {
                                    "Aujourd'hui : ${FormatUtils.formatInt(d.todayProduced)} unités (${FormatUtils.formatPercent(d.todayComplianceRate)})"
                                } else {
                                    "Aucune saisie aujourd'hui"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onQuickAddProduction,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ext.goldBright,
                                        contentColor = ext.navyHero
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("hero_add_production_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Saisir lot",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onNavigate(AppDestination.REPORTS) },
                                    border = BorderStroke(1.dp, ext.goldBright.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("hero_reports_button")
                                ) {
                                    Text(
                                        text = "Rapports",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ComplianceRingGauge(
                            percent = d.complianceRate,
                            size = 86.dp,
                            strokeWidth = 9.dp,
                            progressColor = if (d.complianceRate >= 95.0) ext.goldBright else Color(0xFFFBBF24),
                            caption = "CONFORME"
                        )
                    }
                }
            }
        }

        // Grille 2x2 des KPI essentiels
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiMetricCard(
                        title = "Production totale",
                        value = FormatUtils.formatInt(d.totalProduced),
                        subtitle = "${uiState.productions.size} lots enregistrés",
                        icon = Icons.Rounded.PrecisionManufacturing,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBg = MaterialTheme.colorScheme.surfaceContainer,
                        accentColor = ext.goldBright,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_total_production"
                    )
                    KpiMetricCard(
                        title = "Produits conformes",
                        value = FormatUtils.formatInt(d.totalAccepted),
                        subtitle = FormatUtils.formatPercent(d.complianceRate) + " du total",
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = ext.success,
                        iconBg = ext.successContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_accepted_production"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiMetricCard(
                        title = "Produits rejetés",
                        value = FormatUtils.formatInt(d.totalRejected),
                        subtitle = FormatUtils.formatPercent(d.rejectionRate) + " de perte",
                        icon = Icons.Rounded.Cancel,
                        iconTint = ext.danger,
                        iconBg = ext.dangerContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_rejected_production"
                    )
                    KpiMetricCard(
                        title = "Taux de conformité",
                        value = FormatUtils.formatPercent(d.complianceRate),
                        subtitle = if (d.complianceRate >= 95.0) "Objectif atteint (≥95%)" else "À améliorer (<95%)",
                        icon = Icons.Rounded.Verified,
                        iconTint = ext.onGoldContainer,
                        iconBg = ext.goldContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_compliance_rate"
                    )
                }
            }
        }

        // Alertes rapides (Incidents ouverts / Stock bas / Équipes actives)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OperationalPill(
                    icon = Icons.Rounded.Groups,
                    label = "${d.activeEmployees}/${d.totalEmployees}",
                    caption = "Employés actifs",
                    tint = MaterialTheme.colorScheme.primary,
                    bg = MaterialTheme.colorScheme.surface,
                    onClick = { onNavigate(AppDestination.TEAMS) },
                    modifier = Modifier.weight(1f),
                    testTag = "quick_teams_card"
                )
                OperationalPill(
                    icon = Icons.Rounded.Inventory2,
                    label = "${d.lowStockCount}",
                    caption = if (d.lowStockCount > 1) "Alertes stock" else "Alerte stock",
                    tint = if (d.lowStockCount > 0) ext.warning else ext.success,
                    bg = if (d.lowStockCount > 0) ext.warningContainer else MaterialTheme.colorScheme.surface,
                    onClick = { onNavigate(AppDestination.STOCK) },
                    modifier = Modifier.weight(1f),
                    testTag = "quick_stock_card"
                )
                OperationalPill(
                    icon = Icons.Rounded.ReportProblem,
                    label = "${d.openIncidentsCount}",
                    caption = "Incidents",
                    tint = if (d.openIncidentsCount > 0) ext.danger else ext.success,
                    bg = if (d.openIncidentsCount > 0) ext.dangerContainer else MaterialTheme.colorScheme.surface,
                    onClick = { onNavigate(AppDestination.INCIDENTS) },
                    modifier = Modifier.weight(1f),
                    testTag = "quick_incidents_card"
                )
            }
        }

        // Graphique performance quotidienne (7 derniers jours)
        item {
            StackedProductionBarChart(
                data = d.weeklySeries,
                title = "Performance quotidienne (7 jours)"
            )
        }

        // Carte d'accès aux Rapports (Journalier / Hebdo / Mensuel)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onNavigate(AppDestination.REPORTS) }
                    .testTag("dashboard_reports_banner"),
                shape = RoundedCornerShape(18.dp),
                color = ext.navyHero,
                border = BorderStroke(1.dp, ext.goldBright.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ext.goldBright.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assessment,
                            contentDescription = null,
                            tint = ext.goldBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rapports & Statistiques",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Journaliers, hebdomadaires, mensuels et partage",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = ext.goldBright
                    )
                }
            }
        }

        // Dernières productions
        item {
            SectionHeader(
                title = "Dernières productions",
                subtitle = "Lots les plus récents saisis sur le site",
                actionLabel = "Tout voir",
                actionTestTag = "see_all_production_button",
                onActionClick = { onNavigate(AppDestination.PRODUCTION) }
            )
        }

        val recent = uiState.productions.take(3)
        if (recent.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aucun lot enregistré. Touchez « Saisir lot » pour démarrer.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(recent, key = { it.id }) { record ->
                CompactProductionRow(
                    record = record,
                    onClick = { onNavigate(AppDestination.PRODUCTION) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = ext.warning
                )
            },
            title = { Text("Réinitialiser la démonstration ?") },
            text = {
                Text(
                    "Cette action remplacera vos données locales par le jeu d'exemple initial de M-G FLOW."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetDemo()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.navyHero,
                        contentColor = Color.White
                    )
                ) {
                    Text("Réinitialiser")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetConfirm = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    if (showPwaGuide) {
        AlertDialog(
            onDismissRequest = { showPwaGuide = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.InstallMobile,
                    contentDescription = null,
                    tint = ext.gold
                )
            },
            title = { Text("Installer M-G FLOW (PWA)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Le dossier /pwa contient la version Web Progressive complète (manifest.json, sw.js, icônes et mode hors ligne).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "1. Ouvrez l'URL HTTPS de la PWA dans Google Chrome sur Android.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "2. Touchez le menu ⋮ en haut à droite de Chrome.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "3. Touchez « Ajouter à l'écran d'accueil » (ou « Installer l'application »).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "4. Confirmez « Installer » : l'application fonctionnera hors ligne.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val json = JsonExportUtils.exportUiStateToJson(uiState)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_SUBJECT, "M-G FLOW — Sauvegarde JSON PWA")
                            putExtra(Intent.EXTRA_TEXT, json)
                        }
                        context.startActivity(Intent.createChooser(intent, "Exporter vers la PWA"))
                        showPwaGuide = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.navyHero,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = ext.goldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Exporter JSON")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showPwaGuide = false }) {
                    Text("Fermer")
                }
            }
        )
    }
}

@Composable
private fun OperationalPill(
    icon: ImageVector,
    label: String,
    caption: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val ext = MgFlowTheme.extendedColors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactProductionRow(
    record: ProductionRecordEntity,
    onClick: () -> Unit
) {
    val ext = MgFlowTheme.extendedColors
    val isGood = record.complianceRate >= 95.0
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Factory,
                    contentDescription = null,
                    tint = ext.onGoldContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.productName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${DateUtils.formatShortDisplay(record.dateIso)} • ${record.shift} • ${record.batchCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = FormatUtils.formatInt(record.producedQty),
                    style = MonoMetricStyle.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                StatusBadge(
                    label = FormatUtils.formatPercent(record.complianceRate),
                    containerColor = if (isGood) ext.successContainer else ext.warningContainer,
                    contentColor = if (isGood) ext.success else ext.warning
                )
            }
        }
    }
}
