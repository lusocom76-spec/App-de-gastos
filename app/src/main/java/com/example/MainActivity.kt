package com.example

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capture.BankNotificationListenerService
import com.example.data.local.BudgetEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.TransactionType
import com.example.di.AppContainer
import com.example.ui.components.AddTransactionSheet
import com.example.ui.components.AutoCaptureSheet
import com.example.ui.components.BudgetSheet
import com.example.ui.components.ContributionSheet
import com.example.ui.components.SavingsGoalSheet
import com.example.ui.components.SettingsSheet
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MovementsScreen
import com.example.ui.screens.SavingsScreen
import com.example.ui.theme.MisGastosUltimateTheme
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.FinanceUiState
import com.example.ui.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { AppContainer(applicationContext) }
    private val sharedAlertText = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        extractSharedText(intent)
        setContent {
            val viewModel: FinanceViewModel = viewModel(
                factory = FinanceViewModel.factory(
                    financeRepository = appContainer.financeRepository,
                    preferencesRepository = appContainer.preferencesRepository,
                ),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val pendingSharedText by sharedAlertText

            MisGastosUltimateTheme(themeMode = uiState.preferences.themeMode) {
                MisGastosApp(
                    viewModel = viewModel,
                    uiState = uiState,
                    sharedAlertText = pendingSharedText,
                    onConsumeSharedText = { sharedAlertText.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractSharedText(intent)
    }

    private fun extractSharedText(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
            if (!text.isNullOrEmpty()) {
                sharedAlertText.value = text
            }
        }
    }
}

private data class NavItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navItems = listOf(
    NavItem(AppDestination.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItem(AppDestination.MOVEMENTS, R.string.nav_movements, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_movements"),
    NavItem(AppDestination.BUDGETS, R.string.nav_budgets, Icons.Rounded.PieChart, Icons.Outlined.PieChart, "nav_budgets"),
    NavItem(AppDestination.SAVINGS, R.string.nav_savings, Icons.Rounded.Savings, Icons.Outlined.Savings, "nav_savings"),
)

@Composable
private fun MisGastosApp(
    viewModel: FinanceViewModel,
    uiState: FinanceUiState,
    sharedAlertText: String?,
    onConsumeSharedText: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    var isNotifPermissionGranted by remember {
        mutableStateOf(BankNotificationListenerService.isPermissionGranted(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isNotifPermissionGranted = BankNotificationListenerService.isPermissionGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isAutoCaptureConnected = isNotifPermissionGranted && uiState.preferences.autoCaptureEnabled

    // Modal state
    var showTransactionSheet by remember { mutableStateOf(false) }
    var txSheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    var showBudgetSheet by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }

    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    var activeContributionGoalId by remember { mutableStateOf<Long?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAutoCaptureSheet by remember { mutableStateOf(false) }
    var initialAutoCaptureText by remember { mutableStateOf("") }

    LaunchedEffect(sharedAlertText) {
        if (!sharedAlertText.isNullOrBlank()) {
            initialAutoCaptureText = sharedAlertText
            showAutoCaptureSheet = true
            onConsumeSharedText()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = currentDestination != AppDestination.HOME) {
        currentDestination = AppDestination.HOME
    }

    val openNewTransaction: (TransactionType) -> Unit = { type ->
        editingTransaction = null
        txSheetInitialType = type
        showTransactionSheet = true
    }

    val openEditTransaction: (TransactionEntity) -> Unit = { tx ->
        editingTransaction = tx
        txSheetInitialType = TransactionType.fromKey(tx.type)
        showTransactionSheet = true
    }

    val openNewBudget: () -> Unit = {
        editingBudget = null
        showBudgetSheet = true
    }

    val openEditBudget: (BudgetEntity) -> Unit = { budget ->
        editingBudget = budget
        showBudgetSheet = true
    }

    val openNewGoal: () -> Unit = {
        editingGoal = null
        showGoalSheet = true
    }

    val openEditGoal: (SavingsGoalEntity) -> Unit = { goal ->
        editingGoal = goal
        showGoalSheet = true
    }

    val openNotificationSettings: () -> Unit = {
        runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val usedBudgetCategories = remember(uiState.budgetSummaries) {
        uiState.budgetSummaries.map { it.category }.toSet()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        when (currentDestination) {
                            AppDestination.BUDGETS -> openNewBudget()
                            AppDestination.SAVINGS -> openNewGoal()
                            else -> openNewTransaction(TransactionType.EXPENSE)
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("main_fab"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_add_movement),
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = item.destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.statusBarsPadding(),
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = item.destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = currentDestination,
                        label = "tab_crossfade",
                    ) { dest ->
                        when (dest) {
                            AppDestination.HOME -> HomeDashboardScreen(
                                uiState = uiState,
                                isAutoCaptureConnected = isAutoCaptureConnected,
                                onPreviousMonth = viewModel::selectPreviousMonth,
                                onNextMonth = viewModel::selectNextMonth,
                                onTogglePrivacy = viewModel::toggleHideBalances,
                                onOpenSettings = { showSettingsSheet = true },
                                onOpenAutoCapture = {
                                    initialAutoCaptureText = ""
                                    showAutoCaptureSheet = true
                                },
                                onQuickAddTransaction = openNewTransaction,
                                onQuickAddBudget = openNewBudget,
                                onQuickAddGoal = openNewGoal,
                                onNavigateToMovements = { currentDestination = AppDestination.MOVEMENTS },
                                onNavigateToBudgets = { currentDestination = AppDestination.BUDGETS },
                                onNavigateToSavings = { currentDestination = AppDestination.SAVINGS },
                                onEditTransaction = openEditTransaction,
                            )

                            AppDestination.MOVEMENTS -> MovementsScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::selectPreviousMonth,
                                onNextMonth = viewModel::selectNextMonth,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onTypeFilterChange = viewModel::updateTypeFilter,
                                onCategoryFilterChange = viewModel::updateCategoryFilter,
                                onClearFilters = viewModel::clearFilters,
                                onOpenAutoCapture = {
                                    initialAutoCaptureText = ""
                                    showAutoCaptureSheet = true
                                },
                                onAddTransaction = openNewTransaction,
                                onEditTransaction = openEditTransaction,
                            )

                            AppDestination.BUDGETS -> BudgetsScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::selectPreviousMonth,
                                onNextMonth = viewModel::selectNextMonth,
                                onAddBudget = openNewBudget,
                                onEditBudget = openEditBudget,
                            )

                            AppDestination.SAVINGS -> SavingsScreen(
                                uiState = uiState,
                                onAddGoal = openNewGoal,
                                onOpenGoal = { goal -> activeContributionGoalId = goal.id },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTransactionSheet) {
        AddTransactionSheet(
            initialType = txSheetInitialType,
            existing = editingTransaction,
            currency = uiState.preferences.currency,
            onDismiss = {
                showTransactionSheet = false
                editingTransaction = null
            },
            onSave = viewModel::saveTransaction,
            onDelete = viewModel::deleteTransaction,
        )
    }

    if (showBudgetSheet) {
        BudgetSheet(
            existing = editingBudget,
            selectedMonth = uiState.selectedMonth,
            currency = uiState.preferences.currency,
            usedCategories = usedBudgetCategories,
            onDismiss = {
                showBudgetSheet = false
                editingBudget = null
            },
            onSave = viewModel::saveBudget,
            onDelete = viewModel::deleteBudget,
        )
    }

    if (showGoalSheet) {
        SavingsGoalSheet(
            existing = editingGoal,
            currency = uiState.preferences.currency,
            onDismiss = {
                showGoalSheet = false
                editingGoal = null
            },
            onSave = viewModel::saveSavingsGoal,
            onDelete = viewModel::deleteSavingsGoal,
        )
    }

    val activeGoal = remember(activeContributionGoalId, uiState.savingsGoalSummaries) {
        activeContributionGoalId?.let { id ->
            uiState.savingsGoalSummaries.firstOrNull { it.goal.id == id }?.goal
        }
    }
    if (activeGoal != null) {
        ContributionSheet(
            goal = activeGoal,
            contributions = uiState.contributionsByGoal[activeGoal.id].orEmpty(),
            currency = uiState.preferences.currency,
            hideBalances = uiState.preferences.hideBalances,
            onDismiss = { activeContributionGoalId = null },
            onSubmit = viewModel::addSavingsContribution,
            onEditGoal = openEditGoal,
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            preferences = uiState.preferences,
            isAutoCaptureConnected = isAutoCaptureConnected,
            pendingDetectedCount = uiState.pendingDetected.size,
            onDismiss = { showSettingsSheet = false },
            onOpenAutoCapture = {
                initialAutoCaptureText = ""
                showAutoCaptureSheet = true
            },
            onCurrencyChange = viewModel::setCurrency,
            onToggleHideBalances = viewModel::toggleHideBalances,
            onThemeModeChange = viewModel::setThemeMode,
            onClearAllData = viewModel::clearAllData,
        )
    }

    if (showAutoCaptureSheet) {
        AutoCaptureSheet(
            isPermissionGranted = isNotifPermissionGranted,
            preferences = uiState.preferences,
            pendingItems = uiState.pendingDetected,
            currency = uiState.preferences.currency,
            hideBalances = uiState.preferences.hideBalances,
            initialSharedText = initialAutoCaptureText,
            onOpenNotificationSettings = openNotificationSettings,
            onSetAutoCaptureEnabled = viewModel::setAutoCaptureEnabled,
            onSetReviewBeforeSave = viewModel::setAutoCaptureReviewBeforeSave,
            onSetBanksOnly = viewModel::setAutoCaptureBanksOnly,
            onApprovePending = viewModel::approvePendingDetected,
            onDismissPending = viewModel::dismissPendingDetected,
            onImportParsed = viewModel::importParsedExpense,
            onDismiss = {
                showAutoCaptureSheet = false
                initialAutoCaptureText = ""
            },
        )
    }
}
