package com.example

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.service.PermissionInspector
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.screens.AppRulesScreen
import com.example.ui.screens.ControlsSetupScreen
import com.example.ui.screens.DeckScreen
import com.example.ui.theme.GlassFillDock
import com.example.ui.theme.GlassSpecularBottomRight
import com.example.ui.theme.GlassSpecularMid
import com.example.ui.theme.GlassSpecularTopLeft
import com.example.ui.theme.ScreenDeckTheme
import com.example.ui.viewmodel.ScreenDeckViewModel

private enum class DeckDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DECK("Deck", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_deck"),
    APP_RULES("App Rules", Icons.Filled.Apps, Icons.Outlined.Apps, "nav_app_rules"),
    SETUP("Controls", Icons.Filled.Tune, Icons.Outlined.Tune, "nav_controls")
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            ScreenDeckTheme {
                ScreenDeckAppRoot(
                    onApplyActivityImmersive = { active ->
                        applyActivityImmersive(active)
                    }
                )
            }
        }
    }

    private fun applyActivityImmersive(immersive: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (immersive) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

@Composable
private fun ScreenDeckAppRoot(
    onApplyActivityImmersive: (Boolean) -> Unit,
    viewModel: ScreenDeckViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colorScheme = MaterialTheme.colorScheme

    val runtimeState by viewModel.runtimeState.collectAsStateWithLifecycle()
    val filteredAppRows by viewModel.filteredAppRows.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(DeckDestination.DECK) }
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshPermissions()
        viewModel.notifyMessage(
            if (granted) "Notification control bar enabled"
            else "Notifications denied — you can enable them in Android Settings"
        )
    }

    // Automatically refresh live permission checks whenever user returns from Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Bind active Immersive Mode to Activity WindowInsetsControllerCompat
    LaunchedEffect(runtimeState.effectiveImmersiveMode) {
        onApplyActivityImmersive(runtimeState.effectiveImmersiveMode.isImmersiveActive)
    }

    // Collect ViewModel snackbar messages
    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Return to main Deck tab on back press from secondary tabs
    BackHandler(enabled = currentDestination != DeckDestination.DECK) {
        currentDestination = DeckDestination.DECK
    }

    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp
            val isKeyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(bottom = if (useNavigationRail || isKeyboardVisible) 12.dp else 82.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = RoundedCornerShape(18.dp),
                            containerColor = GlassFillDock,
                            contentColor = colorScheme.onSurface,
                            actionColor = colorScheme.primary
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Horizontal + WindowInsetsSides.Top
                                )
                            )
                            .imePadding()
                    ) {
                        if (useNavigationRail) {
                            LiquidGlassNavigationRail(
                                currentDestination = currentDestination,
                                onSelect = { currentDestination = it }
                            )
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            val contentModifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp)

                            when (currentDestination) {
                                DeckDestination.DECK -> DeckScreen(
                                    state = runtimeState,
                                    onToggleMaster = viewModel::setMasterEnabled,
                                    onToggleGuard = viewModel::toggleGuard,
                                    onSelectRotation = viewModel::selectRotationMode,
                                    onSelectImmersive = viewModel::selectImmersiveMode,
                                    onApplyPreset = viewModel::applyPreset,
                                    onToggleFloating = viewModel::setFloatingDeckEnabled,
                                    onResetAll = viewModel::disableAllOverrides,
                                    onOpenSetupTab = { currentDestination = DeckDestination.SETUP },
                                    modifier = contentModifier
                                )

                                DeckDestination.APP_RULES -> AppRulesScreen(
                                    state = runtimeState,
                                    rows = filteredAppRows,
                                    isLoading = isLoadingApps,
                                    searchQuery = searchQuery,
                                    selectedFilter = selectedFilter,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onFilterSelected = viewModel::selectFilter,
                                    onSaveRule = viewModel::saveAppRule,
                                    onToggleRule = viewModel::toggleAppRuleEnabled,
                                    onDeleteRule = viewModel::deleteAppRule,
                                    onOpenAccessibilitySettings = {
                                        PermissionInspector.openAccessibilitySettings(context)
                                    },
                                    modifier = contentModifier
                                )

                                DeckDestination.SETUP -> ControlsSetupScreen(
                                    state = runtimeState,
                                    onRequestOverlayPermission = {
                                        PermissionInspector.openOverlaySettings(context)
                                    },
                                    onRequestAccessibilityPermission = {
                                        PermissionInspector.openAccessibilitySettings(context)
                                    },
                                    onRequestNotificationPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !runtimeState.permissions.hasNotification) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            PermissionInspector.openNotificationSettings(context)
                                        }
                                    },
                                    onRequestWriteSettingsPermission = {
                                        PermissionInspector.openWriteSettings(context)
                                    },
                                    onRefreshPermissions = viewModel::refreshPermissions,
                                    onToggleFloating = viewModel::setFloatingDeckEnabled,
                                    onFloatingOpacityChange = viewModel::setFloatingOpacity,
                                    onFloatingSizeChange = viewModel::setFloatingSize,
                                    onFloatingSnapChange = viewModel::setFloatingSnapToEdge,
                                    onNotificationBarChange = viewModel::setNotificationBarEnabled,
                                    onStartOnBootChange = viewModel::setStartOnBoot,
                                    onSyncAutoRotateChange = viewModel::setSyncSystemAutoRotate,
                                    onOledMaskChange = viewModel::setOledEdgeMaskEnabled,
                                    onHapticsChange = viewModel::setHapticsEnabled,
                                    onShowMessage = viewModel::notifyMessage,
                                    modifier = contentModifier
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = !useNavigationRail && !isKeyboardVisible,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        LiquidGlassBottomDock(
                            currentDestination = currentDestination,
                            onSelect = { currentDestination = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassBottomDock(
    currentDestination: DeckDestination,
    onSelect: (DeckDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val dockShape = CircleShape
    val rimBrush = Brush.linearGradient(
        colors = listOf(GlassSpecularTopLeft, GlassSpecularMid, GlassSpecularBottomRight)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .height(64.dp)
            .clip(dockShape)
            .background(GlassFillDock)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        androidx.compose.ui.graphics.Color(0x26FFFFFF),
                        androidx.compose.ui.graphics.Color(0x06FFFFFF)
                    )
                )
            )
            .border(1.dp, rimBrush, dockShape)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DeckDestination.entries.forEach { dest ->
            val selected = currentDestination == dest
            val pillFill = if (selected) {
                Brush.linearGradient(
                    colors = listOf(
                        colorScheme.primary.copy(alpha = 0.26f),
                        colorScheme.primary.copy(alpha = 0.12f)
                    )
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        androidx.compose.ui.graphics.Color.Transparent,
                        androidx.compose.ui.graphics.Color.Transparent
                    )
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(pillFill)
                    .then(
                        if (selected) {
                            Modifier.border(
                                1.dp,
                                colorScheme.primary.copy(alpha = 0.55f),
                                CircleShape
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelect(dest) }
                    .testTag(dest.testTag)
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                    tint = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = dest.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassNavigationRail(
    currentDestination: DeckDestination,
    onSelect: (DeckDestination) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val railShape = RoundedCornerShape(28.dp)
    val rimBrush = Brush.linearGradient(
        colors = listOf(GlassSpecularTopLeft, GlassSpecularMid, GlassSpecularBottomRight)
    )

    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = 12.dp, top = 14.dp, bottom = 14.dp)
            .width(84.dp)
            .fillMaxHeight()
            .clip(railShape)
            .background(GlassFillDock)
            .border(1.dp, rimBrush, railShape)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DeckDestination.entries.forEach { dest ->
            val selected = currentDestination == dest
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (selected) colorScheme.primary.copy(alpha = 0.22f)
                        else androidx.compose.ui.graphics.Color.Transparent
                    )
                    .then(
                        if (selected) {
                            Modifier.border(
                                1.dp,
                                colorScheme.primary.copy(alpha = 0.55f),
                                RoundedCornerShape(18.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelect(dest) }
                    .testTag(dest.testTag)
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                    tint = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = dest.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
