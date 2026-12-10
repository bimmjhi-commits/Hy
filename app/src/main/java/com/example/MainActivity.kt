package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notifications.LocalReminderScheduler
import com.example.ui.StylishTextViewModel
import com.example.ui.components.AppModalSheets
import com.example.ui.components.CopiedFloatingToast
import com.example.ui.components.StylishDrawerContent
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.components.sendFeedbackEmail
import com.example.ui.components.shareApp
import com.example.ui.screens.KamuScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StyleFontScreen
import com.example.ui.screens.WordRepeaterScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalSoftColors
import com.example.ui.theme.StylishTextTheme
import kotlinx.coroutines.launch

enum class StylishTab(
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    STYLE_FONT(
        labelRes = R.string.nav_style_font,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_style_font",
    ),
    WORD_REPEATER(
        labelRes = R.string.nav_word_repeater,
        selectedIcon = Icons.Rounded.Repeat,
        unselectedIcon = Icons.Outlined.Repeat,
        testTag = "nav_word_repeater",
    ),
    KAMU(
        labelRes = R.string.nav_kamu,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_kamu",
    ),
}

class MainActivity : ComponentActivity() {
    private var openStyleFontSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleNotificationIntent(intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: StylishTextViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }

            StylishTextTheme(themeMode = themeMode) {
                if (showSplash) {
                    SplashScreen(onFinished = { showSplash = false })
                } else {
                    StylishTextApp(
                        viewModel = viewModel,
                        openStyleFontSignal = openStyleFontSignal,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent?.getStringExtra(LocalReminderScheduler.EXTRA_OPEN_TAB) ==
            LocalReminderScheduler.TAB_VALUE_STYLE_FONT
        ) {
            openStyleFontSignal++
            intent.removeExtra(LocalReminderScheduler.EXTRA_OPEN_TAB)
        }
    }
}

@Composable
fun StylishTextApp(
    viewModel: StylishTextViewModel,
    openStyleFontSignal: Int = 0,
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val softColors = LocalSoftColors.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val previewTextSize by viewModel.previewTextSize.collectAsStateWithLifecycle()
    val favoriteStyleIds by viewModel.favoriteStyleIds.collectAsStateWithLifecycle()
    val copyHistory by viewModel.copyHistory.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val styleFontState by viewModel.styleFontState.collectAsStateWithLifecycle()
    val wordRepeaterState by viewModel.wordRepeaterState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val updateInfo by viewModel.updateInfo.collectAsStateWithLifecycle()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(StylishTab.STYLE_FONT) }
    var visitedTabNames by rememberSaveable { mutableStateOf(listOf(StylishTab.STYLE_FONT.name)) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showFavoritesSheet by remember { mutableStateOf(false) }
    var showAboutSheet by remember { mutableStateOf(false) }
    var askedNotificationPermissionOnce by rememberSaveable { mutableStateOf(false) }

    val showPage: (StylishTab) -> Unit = { page ->
        if (page.name !in visitedTabNames) {
            visitedTabNames = visitedTabNames + page.name
        }
        selectedTab = page
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.ensureNotificationScheduleIfEnabled()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.ensureNotificationScheduleIfEnabled()
        if (notificationsEnabled &&
            !askedNotificationPermissionOnce &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !LocalReminderScheduler.hasNotificationPermission(context)
        ) {
            askedNotificationPermissionOnce = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(openStyleFontSignal) {
        if (openStyleFontSignal > 0) {
            showPage(StylishTab.STYLE_FONT)
            showSettingsSheet = false
            showHistorySheet = false
            showFavoritesSheet = false
            showAboutSheet = false
            if (drawerState.isOpen) {
                drawerState.close()
            }
        }
    }

    val anyModalOpen = showSettingsSheet || showHistorySheet || showFavoritesSheet || showAboutSheet || updateInfo != null

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    BackHandler(enabled = !drawerState.isOpen && !anyModalOpen && selectedTab != StylishTab.STYLE_FONT) {
        showPage(StylishTab.STYLE_FONT)
    }

    val openDrawer: () -> Unit = {
        scope.launch { drawerState.open() }
    }

    val toggleTheme: () -> Unit = {
        val next = if (themeMode == AppThemeMode.LIGHT_SOFT) {
            AppThemeMode.DARK_SOFT
        } else {
            AppThemeMode.LIGHT_SOFT
        }
        viewModel.setThemeMode(next)
    }

    val copyWithFeedback: (String, String) -> Unit = { text, sourceLabel ->
        if (text.isBlank()) {
            viewModel.showToast(context.getString(R.string.empty_copy_hint))
        } else {
            clipboardManager.setText(AnnotatedString(text))
            viewModel.recordCopyHistory(text, sourceLabel)
            viewModel.showToast(context.getString(R.string.copied_toast))
        }
    }

    val copySymbolWithFeedback: (String, String) -> Unit = { text, sourceLabel ->
        if (text.isNotBlank()) {
            clipboardManager.setText(AnnotatedString(text))
            viewModel.recordCopyHistory(text, sourceLabel)
            viewModel.showToast(
                message = context.getString(R.string.symbol_copied_toast),
                durationMs = 1000L,
            )
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            softColors.headerGlowStart,
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background,
        ),
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            StylishDrawerContent(
                onOpenSettings = {
                    scope.launch {
                        drawerState.close()
                        showSettingsSheet = true
                    }
                },
                onOpenAbout = {
                    scope.launch {
                        drawerState.close()
                        showAboutSheet = true
                    }
                },
                onShareApp = {
                    scope.launch {
                        drawerState.close()
                        shareApp(context)
                    }
                },
                onSendFeedback = {
                    scope.launch {
                        drawerState.close()
                        val opened = sendFeedbackEmail(context)
                        if (!opened) {
                            viewModel.showToast(context.getString(R.string.feedback_unavailable_msg))
                        }
                    }
                },
            )
        },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush),
        ) {
            val useNavigationRail = maxWidth >= 680.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useNavigationRail) {
                        StylishBottomNavBar(
                            selectedTab = selectedTab,
                            onSelectTab = showPage,
                        )
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavigationRail) {
                            StylishNavRail(
                                selectedTab = selectedTab,
                                onSelectTab = showPage,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            StylishTab.entries.forEach { tab ->
                                if (tab.name in visitedTabNames) {
                                    val isActive = tab == selectedTab
                                    val pageAlpha by animateFloatAsState(
                                        targetValue = if (isActive) 1f else 0f,
                                        animationSpec = tween(durationMillis = 120),
                                        label = "page_fade_${tab.name}",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .cachedPageVisibility(visible = isActive)
                                            .graphicsLayer { alpha = pageAlpha },
                                    ) {
                                        when (tab) {
                                            StylishTab.STYLE_FONT -> StyleFontScreen(
                                                uiState = styleFontState,
                                                themeMode = themeMode,
                                                previewTextSize = previewTextSize,
                                                favoriteStyleIds = favoriteStyleIds,
                                                copyHistory = copyHistory,
                                                isOverlayOpen = drawerState.isOpen || anyModalOpen,
                                                onOpenDrawer = openDrawer,
                                                onToggleTheme = toggleTheme,
                                                onInputChange = viewModel::onStyleInputChange,
                                                onCopyStyle = copyWithFeedback,
                                                onCopySymbol = copySymbolWithFeedback,
                                                onToggleFavorite = viewModel::toggleFavoriteStyle,
                                            )

                                            StylishTab.WORD_REPEATER -> WordRepeaterScreen(
                                                uiState = wordRepeaterState,
                                                themeMode = themeMode,
                                                onOpenDrawer = openDrawer,
                                                onToggleTheme = toggleTheme,
                                                onWordChange = viewModel::onRepeaterWordChange,
                                                onLimitChange = viewModel::onRepeaterLimitChange,
                                                onShapeSelected = viewModel::onShapeSelected,
                                                onRepeatClick = {
                                                    val generated = viewModel.generateRepeatedOutput()
                                                    if (!generated) {
                                                        viewModel.showToast(context.getString(R.string.empty_copy_hint))
                                                    }
                                                },
                                                onResetClick = viewModel::resetWordRepeater,
                                            )

                                            StylishTab.KAMU -> KamuScreen(
                                                themeMode = themeMode,
                                                notificationsEnabled = notificationsEnabled,
                                                onOpenDrawer = openDrawer,
                                                onToggleTheme = toggleTheme,
                                                onToggleNotifications = viewModel::setNotificationsEnabled,
                                                onShowMessage = viewModel::showToast,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CopiedFloatingToast(
                        message = toastMessage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp),
                    )
                }
            }
        }
    }

    AppModalSheets(
        showSettingsSheet = showSettingsSheet,
        showHistorySheet = showHistorySheet,
        showFavoritesSheet = showFavoritesSheet,
        showAboutSheet = showAboutSheet,
        previewTextSize = previewTextSize,
        favoriteStyles = styleFontState.styles.filter { it.id in favoriteStyleIds },
        copyHistory = copyHistory,
        isCheckingUpdate = isCheckingUpdate,
        onDismissSettings = { showSettingsSheet = false },
        onOpenHistory = { showHistorySheet = true },
        onDismissHistory = { showHistorySheet = false },
        onOpenFavorites = { showFavoritesSheet = true },
        onDismissFavorites = { showFavoritesSheet = false },
        onDismissAbout = { showAboutSheet = false },
        onPreviewTextSizeChange = viewModel::setPreviewTextSize,
        onToggleFavorite = viewModel::toggleFavoriteStyle,
        onCopyText = copyWithFeedback,
        onClearHistory = viewModel::clearCopyHistory,
        onCheckForUpdate = { viewModel.checkForUpdate(manual = true) },
        onShowMessage = viewModel::showToast,
    )

    UpdateAvailableDialog(
        updateInfo = updateInfo,
        onDismiss = viewModel::dismissUpdateDialog,
        onOpenUrlFailed = {
            viewModel.showToast(context.getString(R.string.update_open_url_error))
        },
    )
}

private fun Modifier.cachedPageVisibility(visible: Boolean): Modifier =
    this.layout { measurable, constraints ->
        if (!visible) {
            layout(0, 0) {}
        } else {
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) {
                placeable.placeRelative(0, 0)
            }
        }
    }

@Composable
private fun StylishBottomNavBar(
    selectedTab: StylishTab,
    onSelectTab: (StylishTab) -> Unit,
) {
    val softColors = LocalSoftColors.current
    Box(
        modifier = Modifier.shadow(
            elevation = 14.dp,
            ambientColor = softColors.softShadow,
            spotColor = softColors.softShadow,
        ),
    ) {
        HorizontalDivider(color = softColors.cardBorder, thickness = 1.dp)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            StylishTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.15f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "nav_icon_scale_${tab.name}",
                )
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag(tab.testTag),
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                        )
                    },
                    label = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Box(
                                modifier = Modifier.height(4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = selected,
                                    enter = scaleIn(tween(200)) + fadeIn(tween(180)),
                                    exit = scaleOut(tween(150)) + fadeOut(tween(150)),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(14.dp)
                                            .height(3.5.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                    )
                                }
                            }
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@Composable
private fun StylishNavRail(
    selectedTab: StylishTab,
    onSelectTab: (StylishTab) -> Unit,
) {
    val softColors = LocalSoftColors.current
    NavigationRail(
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Spacer(modifier = Modifier.weight(1f))
        StylishTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val iconScale by animateFloatAsState(
                targetValue = if (selected) 1.15f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "rail_icon_scale_${tab.name}",
            )
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = stringResource(tab.labelRes),
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
                    )
                },
                label = {
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .background(softColors.cardBorder),
    )
}
