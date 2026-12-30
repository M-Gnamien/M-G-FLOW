package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ComplianceRingGauge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SegmentedTabBar
import com.example.ui.components.StackedProductionBarChart
import com.example.ui.components.StatusBadge
import com.example.ui.model.ProductSummary
import com.example.ui.model.ReportPeriod
import com.example.ui.model.ReportSummary
import com.example.ui.model.ShiftSummary
import com.example.ui.theme.MgFlowTheme
import com.example.ui.theme.MonoMetricStyle
import com.example.util.FormatUtils

@Composable
fun ReportsScreen(
    period: ReportPeriod,
    offset: Int,
    summary: ReportSummary?,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onShiftOffset: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val ext = MgFlowTheme.extendedColors
    val context = LocalContext.current

    fun shareReport(report: ReportSummary) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "M-G FLOW — Rapport ${report.period.label} (${report.periodTitle})")
            putExtra(Intent.EXTRA_TEXT, report.toShareText())
        }
        context.startActivity(Intent.createChooser(intent, "Partager le rapport"))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // En-tête avec retour et partage
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reports_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Column {
                        Text(
                            text = "Rapports",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Statistiques de production hors ligne",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (summary != null) {
                    IconButton(
                        onClick = { shareReport(summary) },
                        modifier = Modifier.testTag("reports_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.cd_share),
                            tint = ext.gold
                        )
                    }
                }
            }
        }

        // Sélecteur Journalier / Hebdomadaire / Mensuel
        item {
            SegmentedTabBar(
                options = ReportPeriod.entries.map { it.label },
                selectedIndex = ReportPeriod.entries.indexOf(period),
                onSelect = { idx -> onSelectPeriod(ReportPeriod.entries[idx]) },
                testTagPrefix = "report_period"
            )
        }

        if (summary != null) {
            // Sélecteur de plage de dates
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onShiftOffset(-1) }) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = stringResource(R.string.cd_previous)
                            )
                        }
                        Text(
                            text = summary.periodTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(
                            onClick = { onShiftOffset(1) },
                            enabled = offset < 0
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = stringResource(R.string.cd_next),
                                tint = if (offset < 0) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }

            // Synthèse Exécutive Bleu Marine & Or
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ext.navyHero,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SYNTHÈSE ${summary.period.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.goldBright
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${FormatUtils.formatInt(summary.totalProduced)} unités",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${summary.lotCount} lot(s) • ${FormatUtils.formatInt(summary.totalAccepted)} conformes",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${FormatUtils.formatInt(summary.totalRejected)} rejetés (${FormatUtils.formatPercent(summary.rejectionRate)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFCA5A5)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ComplianceRingGauge(
                            percent = summary.complianceRate,
                            size = 86.dp,
                            strokeWidth = 9.dp,
                            progressColor = ext.goldBright,
                            caption = "QUALITÉ"
                        )
                    }
                }
            }

            // Indicateurs opérationnels annexes
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniReportTile(
                        icon = Icons.Rounded.ReportProblem,
                        value = "${summary.openIncidents}/${summary.openIncidents + summary.resolvedIncidents}",
                        label = "Incidents actifs",
                        tint = if (summary.openIncidents > 0) ext.danger else ext.success,
                        modifier = Modifier.weight(1f)
                    )
                    MiniReportTile(
                        icon = Icons.Rounded.Timer,
                        value = FormatUtils.formatDuration(summary.totalDowntimeMinutes),
                        label = "Temps d'arrêt",
                        tint = ext.warning,
                        modifier = Modifier.weight(1f)
                    )
                    MiniReportTile(
                        icon = Icons.Rounded.Inventory2,
                        value = "+${summary.stockInCount} / −${summary.stockOutCount}",
                        label = "Flux stock",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Graphique de la période
            item {
                val chartTitle = when (period) {
                    ReportPeriod.DAILY -> "Répartition par poste"
                    ReportPeriod.WEEKLY -> "Évolution sur la semaine"
                    ReportPeriod.MONTHLY -> "Évolution par semaine du mois"
                }
                StackedProductionBarChart(
                    data = summary.series,
                    title = chartTitle
                )
            }

            // Performance par poste
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Performance par poste",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        summary.shiftSummaries.forEach { s ->
                            ShiftBreakdownBar(s)
                        }
                    }
                }
            }

            // Classement produits
            item {
                Text(
                    text = "Détail par produit",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (summary.productSummaries.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inventory2,
                        title = "Aucune donnée sur la période",
                        message = "Utilisez les flèches pour consulter une autre période ou enregistrez une nouvelle production."
                    )
                }
            } else {
                items(summary.productSummaries, key = { it.productName }) { product ->
                    ProductReportRow(product)
                }
            }

            // Bouton partager en bas
            item {
                Button(
                    onClick = { shareReport(summary) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.navyHero,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("export_share_report_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = ext.goldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exporter / Partager le rapport", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MiniReportTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val ext = MgFlowTheme.extendedColors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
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
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShiftBreakdownBar(shiftSummary: ShiftSummary) {
    val ext = MgFlowTheme.extendedColors
    val progress = (shiftSummary.complianceRate / 100.0).toFloat().coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = shiftSummary.shift,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (shiftSummary.produced > 0) {
                    "${FormatUtils.formatInt(shiftSummary.produced)} u. • ${FormatUtils.formatPercent(shiftSummary.complianceRate)}"
                } else {
                    "0 u."
                },
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (shiftSummary.produced == 0) ext.cardBorder
            else if (shiftSummary.complianceRate >= 95.0) ext.success
            else ext.gold,
            trackColor = MaterialTheme.colorScheme.surfaceContainer
        )
    }
}

@Composable
private fun ProductReportRow(product: ProductSummary) {
    val ext = MgFlowTheme.extendedColors
    val isGood = product.complianceRate >= 95.0
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.productName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${product.lotsCount} lot(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(
                    label = FormatUtils.formatPercent(product.complianceRate),
                    containerColor = if (isGood) ext.successContainer else ext.warningContainer,
                    contentColor = if (isGood) ext.success else ext.warning
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ext.cardBorder)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total : ${FormatUtils.formatInt(product.produced)}",
                    style = MonoMetricStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Conformes : ${FormatUtils.formatInt(product.accepted)}",
                    style = MonoMetricStyle,
                    color = ext.success
                )
                Text(
                    text = "Rejetés : ${FormatUtils.formatInt(product.rejected)}",
                    style = MonoMetricStyle,
                    color = ext.danger
                )
            }
        }
    }
}
