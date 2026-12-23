package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PublishedWithChanges
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.PublishedWithChanges
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PipelineStatus
import com.example.ui.AgencyViewModel
import com.example.ui.NavTab
import com.example.ui.OverlayScreen
import com.example.ui.screens.AutopilotScreen
import com.example.ui.screens.BriefReaderScreen
import com.example.ui.screens.CastScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeptATrendsScreen
import com.example.ui.screens.DeptBEditorScreen
import com.example.ui.screens.DeptCUploadSeoScreen
import com.example.ui.screens.DeptDCartoonScreen
import com.example.ui.screens.GrowthPlaybookSheet
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.ReelDeskTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI, ViewModels, or AI calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val viewModel: AgencyViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            LaunchedEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(Color.Transparent.toArgb())
                    } else {
                        SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                    },
                )
            }

            ReelDeskTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AgencyHqApp(viewModel = viewModel, isDarkTheme = isDarkTheme)
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: NavTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val Destinations = listOf(
    NavDestination(
        tab = NavTab.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_home_item",
    ),
    NavDestination(
        tab = NavTab.DEPT_A,
        labelRes = R.string.nav_dept_a,
        selectedIcon = Icons.Filled.TrendingUp,
        unselectedIcon = Icons.Outlined.TrendingUp,
        testTag = "nav_dept_a_item",
    ),
    NavDestination(
        tab = NavTab.DEPT_B,
        labelRes = R.string.nav_dept_b,
        selectedIcon = Icons.Filled.ContentCut,
        unselectedIcon = Icons.Outlined.ContentCut,
        testTag = "nav_dept_b_item",
    ),
    NavDestination(
        tab = NavTab.DEPT_D,
        labelRes = R.string.nav_dept_d,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_dept_d_item",
    ),
    NavDestination(
        tab = NavTab.DEPT_C,
        labelRes = R.string.nav_dept_c,
        selectedIcon = Icons.Filled.PublishedWithChanges,
        unselectedIcon = Icons.Outlined.PublishedWithChanges,
        testTag = "nav_dept_c_item",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgencyHqApp(
    viewModel: AgencyViewModel,
    isDarkTheme: Boolean,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val overlayScreen by viewModel.overlayScreen.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
    val showPlaybook by viewModel.showPlaybookSheet.collectAsStateWithLifecycle()

    val taskInput by viewModel.taskInput.collectAsStateWithLifecycle()
    val castCharacters by viewModel.castCharacters.collectAsStateWithLifecycle()
    val selectedCharacterIds by viewModel.selectedCharacterIds.collectAsStateWithLifecycle()
    val generateState by viewModel.generateState.collectAsStateWithLifecycle()
    val allBriefs by viewModel.allBriefs.collectAsStateWithLifecycle()
    val filteredBriefs by viewModel.filteredBriefs.collectAsStateWithLifecycle()
    val vaultQuery by viewModel.vaultQuery.collectAsStateWithLifecycle()
    val vaultFavoritesOnly by viewModel.vaultFavoritesOnly.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val activeBrief by viewModel.activeBrief.collectAsStateWithLifecycle()
    val checkedApiKeyIds by viewModel.checkedApiKeyIds.collectAsStateWithLifecycle()
    val sampleScriptState by viewModel.sampleScriptState.collectAsStateWithLifecycle()

    val deptAState by viewModel.deptAState.collectAsStateWithLifecycle()
    val deptBState by viewModel.deptBState.collectAsStateWithLifecycle()
    val deptDState by viewModel.deptDState.collectAsStateWithLifecycle()
    val deptCState by viewModel.deptCState.collectAsStateWithLifecycle()

    val hqSettings by viewModel.hqSettings.collectAsStateWithLifecycle()
    val webhookBusy by viewModel.webhookBusy.collectAsStateWithLifecycle()
    val weeklyCheckedIds by viewModel.weeklyChecklistChecked.collectAsStateWithLifecycle()
    val worksheetRows by viewModel.worksheetRows.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val copyToClipboard: (String, String) -> Unit = { text, toastMessage ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AI Content Agency HQ", text))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(toastMessage)
        }
    }

    val shareText: (String, String) -> Unit = { title, content ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
    }

    val showingReader = activeBrief != null
    val showingOverlay = overlayScreen != OverlayScreen.NONE

    if (showingOverlay && !showingReader) {
        BackHandler { viewModel.closeOverlay() }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (!showingReader) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        navigationIcon = {
                            if (showingOverlay) {
                                IconButton(
                                    onClick = viewModel::closeOverlay,
                                    modifier = Modifier.testTag("overlay_back_button"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                        title = {
                            val titleText = when (overlayScreen) {
                                OverlayScreen.CAST -> "3D Cast Studio"
                                OverlayScreen.VAULT -> "Saved Briefs Vault"
                                OverlayScreen.AUTOPILOT -> "Safe Auto Blueprint"
                                OverlayScreen.NONE -> stringResource(R.string.app_name)
                            }
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.setPlaybookSheetVisible(true) },
                                modifier = Modifier.testTag("header_playbook_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = stringResource(R.string.playbook_desc),
                                    tint = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            IconButton(
                                onClick = { viewModel.setSettingsSheetVisible(true) },
                                modifier = Modifier.testTag("header_settings_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = stringResource(R.string.settings_desc),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                    )
                }
            },
            bottomBar = {
                if (!useRail && !showingReader && !showingOverlay) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag),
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
                if (useRail && !showingReader && !showingOverlay) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0)),
                    ) {
                        Destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("${dest.testTag}_rail"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val briefToShow = activeBrief
                    when {
                        briefToShow != null -> {
                            BriefReaderScreen(
                                brief = briefToShow,
                                activeDepartment = readerState.activeDepartment,
                                regeneratingDept = readerState.regeneratingDept,
                                regenError = readerState.regenError,
                                castCharacters = castCharacters,
                                onBack = viewModel::closeBrief,
                                onSelectDepartment = viewModel::selectDepartment,
                                onToggleFavorite = { viewModel.toggleFavorite(briefToShow) },
                                onToggleChecklist = { idx -> viewModel.toggleChecklistItem(briefToShow, idx) },
                                onRegenerateDept = { direction -> viewModel.regenerateActiveDepartment(direction) },
                                onDismissRegenError = viewModel::dismissRegenError,
                                onCopyText = copyToClipboard,
                                onShareBrief = { shareText("Agency Brief: ${briefToShow.title}", briefToShow.toShareableText()) },
                                onDeleteBrief = { viewModel.deleteBrief(briefToShow.id) },
                            )
                        }

                        overlayScreen == OverlayScreen.CAST -> {
                            CastScreen(
                                castCharacters = castCharacters,
                                selectedCharacterIds = selectedCharacterIds,
                                onToggleSelect = viewModel::toggleCharacterSelection,
                                onAddCharacter = viewModel::addCustomCharacter,
                                onDeleteCharacter = viewModel::deleteCustomCharacter,
                                onCopyPrompt = copyToClipboard,
                            )
                        }

                        overlayScreen == OverlayScreen.VAULT -> {
                            VaultScreen(
                                briefs = filteredBriefs,
                                query = vaultQuery,
                                favoritesOnly = vaultFavoritesOnly,
                                onQueryChange = viewModel::updateVaultQuery,
                                onToggleFavoritesOnly = viewModel::toggleVaultFavoritesOnly,
                                onOpenBrief = { id -> viewModel.openBrief(id) },
                                onGoToDesk = { viewModel.selectTab(NavTab.HOME) },
                            )
                        }

                        overlayScreen == OverlayScreen.AUTOPILOT -> {
                            AutopilotScreen(
                                castCharacters = castCharacters,
                                checkedKeyIds = checkedApiKeyIds,
                                sampleScriptState = sampleScriptState,
                                onToggleKeyChecked = viewModel::toggleApiKeyChecked,
                                onGenerateSampleScript = viewModel::generateSampleScript,
                                onDismissSampleError = viewModel::dismissSampleScriptError,
                                onCopy = copyToClipboard,
                                onShare = shareText,
                            )
                        }

                        else -> {
                            when (currentTab) {
                                NavTab.HOME -> DashboardScreen(
                                    briefs = allBriefs,
                                    taskInput = taskInput,
                                    generateState = generateState,
                                    webhookBusy = webhookBusy,
                                    weeklyDoneCount = weeklyCheckedIds.size,
                                    onTaskInputChange = viewModel::updateTaskInput,
                                    onRunFullPipeline = viewModel::generateBrief,
                                    onDismissGenerateError = viewModel::dismissGenerateError,
                                    onOpenBrief = { id -> viewModel.openBrief(id) },
                                    onAdvanceStatus = viewModel::updateBriefStatus,
                                    onDeleteBrief = viewModel::deleteBrief,
                                    onSendWebhook = { viewModel.sendToWebhook(null) },
                                    onGetCsvExport = viewModel::exportAllAsCsv,
                                    onGetJsonExport = viewModel::exportAllAsJson,
                                    onCopy = copyToClipboard,
                                    onShare = shareText,
                                    onOpenPlaybook = { viewModel.setPlaybookSheetVisible(true) },
                                    onOpenCast = { viewModel.openOverlay(OverlayScreen.CAST) },
                                    onOpenVault = { viewModel.openOverlay(OverlayScreen.VAULT) },
                                    onOpenAutopilot = { viewModel.openOverlay(OverlayScreen.AUTOPILOT) },
                                )

                                NavTab.DEPT_A -> DeptATrendsScreen(
                                    state = deptAState,
                                    onSelectNiche = viewModel::updateDeptANiche,
                                    onCustomNicheChange = viewModel::updateDeptACustomNiche,
                                    onYoutubeUrlChange = viewModel::updateDeptAYoutubeUrl,
                                    onFindTopics = viewModel::findViralTopics,
                                    onSendToBAndD = viewModel::sendTrendToBAndD,
                                    onCopy = copyToClipboard,
                                )

                                NavTab.DEPT_B -> DeptBEditorScreen(
                                    state = deptBState,
                                    onInputChange = viewModel::updateDeptBInput,
                                    onGenerateGuide = viewModel::generateDeptBGuide,
                                    onMarkReadyToPost = viewModel::markDeptBReadyToPost,
                                    onCopy = copyToClipboard,
                                )

                                NavTab.DEPT_D -> DeptDCartoonScreen(
                                    state = deptDState,
                                    castCharacters = castCharacters,
                                    selectedCharacterIds = selectedCharacterIds,
                                    onToggleCharacter = viewModel::toggleCharacterSelection,
                                    onAddCustomCharacter = viewModel::addCustomCharacter,
                                    onSituationChange = viewModel::updateDeptDSituation,
                                    onGenerateScript = viewModel::generateDeptDScript,
                                    onSendToDeptC = viewModel::sendDeptDToDeptC,
                                    onCopy = copyToClipboard,
                                )

                                NavTab.DEPT_C -> DeptCUploadSeoScreen(
                                    state = deptCState,
                                    briefs = allBriefs,
                                    onSelectBrief = viewModel::selectDeptCBrief,
                                    onGenerateSeo = viewModel::generateSeoForSelectedBrief,
                                    onToggleChecklist = viewModel::toggleChecklistItem,
                                    onMarkPublished = { brief -> viewModel.updateBriefStatus(brief, PipelineStatus.PUBLISHED) },
                                    onCopy = copyToClipboard,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsSheet(
            settings = hqSettings,
            isDarkTheme = isDarkTheme,
            onSaveSettings = viewModel::saveSettings,
            onToggleTheme = viewModel::toggleTheme,
            onOpenCast = { viewModel.openOverlay(OverlayScreen.CAST) },
            onOpenVault = { viewModel.openOverlay(OverlayScreen.VAULT) },
            onOpenAutopilot = { viewModel.openOverlay(OverlayScreen.AUTOPILOT) },
            onDismiss = { viewModel.setSettingsSheetVisible(false) },
        )
    }

    if (showPlaybook) {
        GrowthPlaybookSheet(
            weeklyCheckedIds = weeklyCheckedIds,
            worksheetRows = worksheetRows,
            onToggleWeeklyCheck = viewModel::toggleWeeklyCheck,
            onUpdateWorksheetRow = viewModel::updateWorksheetRow,
            onDismiss = { viewModel.setPlaybookSheetVisible(false) },
        )
    }
}
