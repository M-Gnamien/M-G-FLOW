package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.MgFlowDatabase
import com.example.data.repository.MgFlowRepository
import com.example.ui.MgFlowViewModel
import com.example.ui.MgFlowViewModelFactory
import com.example.ui.model.AppDestination
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.IncidentsScreen
import com.example.ui.screens.ProductionScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.StockScreen
import com.example.ui.screens.TeamsScreen
import com.example.ui.theme.MgFlowAppTheme
import com.example.ui.theme.MgFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = MgFlowDatabase.getInstance(applicationContext)
        val repository = MgFlowRepository.fromDatabase(database)
        val factory = MgFlowViewModelFactory(repository)

        setContent {
            MgFlowAppTheme {
                val viewModel: MgFlowViewModel = viewModel(factory = factory)
                MgFlowAppShell(viewModel = viewModel)
            }
        }
    }
}

private data class NavItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val PhoneNavItems = listOf(
    NavItem(AppDestination.DASHBOARD, R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavItem(AppDestination.PRODUCTION, R.string.nav_production, Icons.Rounded.PrecisionManufacturing, Icons.Outlined.PrecisionManufacturing),
    NavItem(AppDestination.TEAMS, R.string.nav_teams, Icons.Rounded.Groups, Icons.Outlined.Groups),
    NavItem(AppDestination.STOCK, R.string.nav_stock, Icons.Rounded.Inventory2, Icons.Outlined.Inventory2),
    NavItem(AppDestination.INCIDENTS, R.string.nav_incidents, Icons.Rounded.ReportProblem, Icons.Outlined.ReportProblem)
)

private val RailNavItems = PhoneNavItems + NavItem(
    AppDestination.REPORTS,
    R.string.nav_reports,
    Icons.Rounded.Assessment,
    Icons.Outlined.Assessment
)

@Composable
fun MgFlowAppShell(viewModel: MgFlowViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = MgFlowTheme.extendedColors
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.DASHBOARD) }
    var openAddProduction by rememberSaveable { mutableStateOf(false) }

    // Retour vers l'accueil depuis les écrans secondaires
    if (currentDestination != AppDestination.DASHBOARD && currentDestination != AppDestination.REPORTS) {
        BackHandler { currentDestination = AppDestination.DASHBOARD }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 700.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = ext.navyHero,
                    contentColor = Color.White
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "M-G",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.goldBright
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    RailNavItems.forEach { item ->
                        val selected = currentDestination == item.destination
                        val badgeCount = if (item.destination == AppDestination.INCIDENTS) {
                            uiState.dashboard.openIncidentsCount
                        } else 0
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentDestination = item.destination },
                            icon = {
                                NavIconWithBadge(
                                    icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes),
                                    badgeCount = badgeCount
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ext.navyHero,
                                selectedTextColor = ext.goldBright,
                                indicatorColor = ext.goldBright,
                                unselectedIconColor = Color.White.copy(alpha = 0.72f),
                                unselectedTextColor = Color.White.copy(alpha = 0.72f)
                            ),
                            modifier = Modifier.testTag("nav_${item.destination.route}")
                        )
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = ext.navyHero,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        ScreenContent(
                            currentDestination = currentDestination,
                            uiState = uiState,
                            openAddProduction = openAddProduction,
                            onConsumeOpenAdd = { openAddProduction = false },
                            onNavigate = { currentDestination = it },
                            onQuickAddProduction = {
                                openAddProduction = true
                                currentDestination = AppDestination.PRODUCTION
                            },
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(max = 900.dp)
                        )
                    }
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ext.navyHero,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = ext.navyHero,
                        contentColor = Color.White,
                        tonalElevation = 0.dp
                    ) {
                        PhoneNavItems.forEach { item ->
                            val selected = currentDestination == item.destination ||
                                (item.destination == AppDestination.DASHBOARD && currentDestination == AppDestination.REPORTS)
                            val badgeCount = if (item.destination == AppDestination.INCIDENTS) {
                                uiState.dashboard.openIncidentsCount
                            } else 0
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = item.destination },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                        badgeCount = badgeCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ext.navyHero,
                                    selectedTextColor = ext.goldBright,
                                    indicatorColor = ext.goldBright,
                                    unselectedIconColor = Color.White.copy(alpha = 0.72f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.72f)
                                ),
                                modifier = Modifier.testTag("nav_${item.destination.route}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                ScreenContent(
                    currentDestination = currentDestination,
                    uiState = uiState,
                    openAddProduction = openAddProduction,
                    onConsumeOpenAdd = { openAddProduction = false },
                    onNavigate = { currentDestination = it },
                    onQuickAddProduction = {
                        openAddProduction = true
                        currentDestination = AppDestination.PRODUCTION
                    },
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MgFlowTheme.extendedColors.danger,
                    contentColor = Color.White
                ) {
                    Text(text = badgeCount.toString())
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(22.dp)
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun ScreenContent(
    currentDestination: AppDestination,
    uiState: com.example.ui.model.MgFlowUiState,
    openAddProduction: Boolean,
    onConsumeOpenAdd: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onQuickAddProduction: () -> Unit,
    viewModel: MgFlowViewModel,
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MgFlowTheme.extendedColors.gold)
        }
        return
    }

    Crossfade(
        targetState = currentDestination,
        animationSpec = tween(durationMillis = 200),
        modifier = modifier,
        label = "screen_crossfade"
    ) { destination ->
        when (destination) {
            AppDestination.DASHBOARD -> DashboardScreen(
                uiState = uiState,
                onNavigate = onNavigate,
                onQuickAddProduction = onQuickAddProduction,
                onResetDemo = { viewModel.resetDemoData() }
            )
            AppDestination.PRODUCTION -> ProductionScreen(
                productions = uiState.productions,
                openAddImmediately = openAddProduction,
                onConsumeOpenAdd = onConsumeOpenAdd,
                onSave = viewModel::saveProduction,
                onDelete = viewModel::deleteProduction
            )
            AppDestination.TEAMS -> TeamsScreen(
                employees = uiState.employees,
                teamPerformances = uiState.teamPerformances,
                onSaveEmployee = viewModel::saveEmployee,
                onToggleActive = viewModel::toggleEmployeeActive,
                onDeleteEmployee = viewModel::deleteEmployee
            )
            AppDestination.STOCK -> StockScreen(
                items = uiState.stockItems,
                movements = uiState.stockMovements,
                onSaveItem = viewModel::saveStockItem,
                onDeleteItem = viewModel::deleteStockItem,
                onRecordMovement = viewModel::recordStockMovement
            )
            AppDestination.INCIDENTS -> IncidentsScreen(
                incidents = uiState.incidents,
                onSaveIncident = viewModel::saveIncident,
                onUpdateStatus = viewModel::updateIncidentStatus,
                onDeleteIncident = viewModel::deleteIncident
            )
            AppDestination.REPORTS -> ReportsScreen(
                period = uiState.reportPeriod,
                offset = uiState.reportOffset,
                summary = uiState.reportSummary,
                onSelectPeriod = viewModel::selectReportPeriod,
                onShiftOffset = viewModel::shiftReportOffset,
                onBack = { onNavigate(AppDestination.DASHBOARD) }
            )
        }
    }
}
