package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.VelluneCyan
import com.example.ui.theme.VelluneObsidian
import com.example.ui.theme.VelluneViolet

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: VelluneViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = uiState.isDarkTheme) {
                VelluneAppRoot(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun VelluneAppRoot(
    uiState: VelluneUiState,
    viewModel: VelluneViewModel
) {
    val context = LocalContext.current
    val webViewController = remember { WebViewController() }
    val snackbarHostState = remember { SnackbarHostState() }
    var showUrlDialog by rememberSaveable { mutableStateOf(false) }
    var showAddNoteDialog by rememberSaveable { mutableStateOf(false) }
    var showAddLinkDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Back button behavior:
    // 1. If on secondary tab -> return to Web App tab
    // 2. If in Web App tab and WebView can go back -> navigate back inside vellune7.ai.studio
    // 3. If in immersive mode and cannot go back -> exit immersive mode
    BackHandler(
        enabled = uiState.activeTab != VelluneTab.WEB_APP ||
            uiState.canGoBack ||
            uiState.isImmersiveMode
    ) {
        when {
            uiState.activeTab != VelluneTab.WEB_APP -> {
                viewModel.selectTab(VelluneTab.WEB_APP)
            }
            webViewController.goBack() -> {
                // Handled by WebView history
            }
            uiState.isImmersiveMode -> {
                viewModel.toggleImmersiveMode()
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                AnimatedVisibility(visible = !uiState.isImmersiveMode) {
                    VelluneTopBar(
                        uiState = uiState,
                        onBack = { webViewController.goBack() },
                        onForward = { webViewController.goForward() },
                        onReload = { webViewController.reload() },
                        onHome = { viewModel.navigateToUrl(VELLUNE_HOME_URL) },
                        onBookmark = { viewModel.bookmarkCurrentPage() },
                        onToggleImmersive = { viewModel.toggleImmersiveMode() },
                        onOpenUrlDialog = { showUrlDialog = true },
                        onShare = { shareCurrentUrl(context, uiState.currentUrl, uiState.pageTitle) }
                    )
                }
            },
            bottomBar = {
                if (!uiState.isImmersiveMode && !isExpandedScreen) {
                    VelluneBottomNav(
                        activeTab = uiState.activeTab,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }
            },
            floatingActionButton = {
                if (!uiState.isImmersiveMode && uiState.activeTab == VelluneTab.NOTES) {
                    FloatingActionButton(
                        onClick = { showAddNoteDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_note_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Session Note"
                        )
                    }
                } else if (!uiState.isImmersiveMode && uiState.activeTab == VelluneTab.QUICK_LINKS) {
                    FloatingActionButton(
                        onClick = { showAddLinkDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_quick_link_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Quick Link"
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (uiState.isImmersiveMode) PaddingValues(0.dp) else innerPadding)
            ) {
                if (!uiState.isImmersiveMode && isExpandedScreen) {
                    VelluneSideRail(
                        activeTab = uiState.activeTab,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    // Always keep the WebView alive in the composition tree so switching tabs never loses state
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (uiState.isImmersiveMode) {
                                    Modifier
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        RememberedVelluneWebView(
                            controller = webViewController,
                            initialUrl = VELLUNE_HOME_URL,
                            pendingLoadUrl = uiState.pendingLoadUrl,
                            isDesktopMode = uiState.isDesktopMode,
                            zoomPercent = uiState.zoomPercent,
                            onPendingUrlConsumed = { viewModel.consumePendingLoadUrl() },
                            onPageStarted = { url -> viewModel.onPageStarted(url) },
                            onPageFinished = { url, title, canBack, canForward ->
                                viewModel.onPageFinished(url, title, canBack, canForward)
                            },
                            onProgressChanged = { progress, canBack, canForward ->
                                viewModel.onProgressChanged(progress, canBack, canForward)
                            },
                            onWebError = { desc -> viewModel.onWebError(desc) },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("vellune_webview")
                        )

                        // Error overlay if main frame fails to load
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.hasError,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            VelluneOfflineOverlay(
                                currentUrl = uiState.currentUrl,
                                errorMessage = uiState.errorMessage,
                                onRetry = {
                                    viewModel.clearErrorAndRetry()
                                    webViewController.reload()
                                },
                                onResetHome = {
                                    viewModel.navigateToUrl(VELLUNE_HOME_URL)
                                },
                                onOpenExternal = {
                                    openExternalBrowser(context, uiState.currentUrl)
                                }
                            )
                        }
                    }

                    // Overlay secondary tabs smoothly over the WebView so WebView state stays preserved
                    if (!uiState.isImmersiveMode && uiState.activeTab != VelluneTab.WEB_APP) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            when (uiState.activeTab) {
                                VelluneTab.QUICK_LINKS -> QuickLinksScreen(
                                    uiState = uiState,
                                    onLaunchLink = { url -> viewModel.navigateToUrl(url) },
                                    onBookmarkCurrent = { viewModel.bookmarkCurrentPage() },
                                    onRemoveLink = { id -> viewModel.removeQuickLink(id) },
                                    onShowAddDialog = { showAddLinkDialog = true }
                                )
                                VelluneTab.NOTES -> SessionNotesScreen(
                                    uiState = uiState,
                                    onAddNoteClick = { showAddNoteDialog = true },
                                    onDeleteNote = { id -> viewModel.deleteSessionNote(id) },
                                    onCopyNote = { text ->
                                        copyToClipboard(context, text)
                                        viewModel.showStatusMessage("Copied note to clipboard")
                                    },
                                    onOpenNoteUrl = { url -> viewModel.navigateToUrl(url) }
                                )
                                VelluneTab.SHELL_SETTINGS -> ShellSettingsScreen(
                                    uiState = uiState,
                                    onToggleDesktop = { viewModel.toggleDesktopMode() },
                                    onToggleDark = { viewModel.toggleDarkTheme() },
                                    onToggleImmersive = { viewModel.toggleImmersiveMode() },
                                    onZoomChange = { viewModel.updateZoomPercent(it) },
                                    onClearCache = {
                                        webViewController.clearCacheAndStorage {
                                            viewModel.showStatusMessage("Web cache and cookies cleared")
                                        }
                                    },
                                    onOpenExternal = {
                                        openExternalBrowser(context, uiState.currentUrl)
                                    },
                                    onShareApp = {
                                        shareCurrentUrl(context, uiState.currentUrl, uiState.pageTitle)
                                    }
                                )
                                VelluneTab.WEB_APP -> Unit
                            }
                        }
                    }

                    // Immersive Fullscreen Floating Pill Controller
                    if (uiState.isImmersiveMode) {
                        ImmersiveFloatingControls(
                            isExpanded = uiState.isFloatingPillExpanded,
                            canGoBack = uiState.canGoBack,
                            onToggleExpand = { viewModel.toggleFloatingPill() },
                            onBack = { webViewController.goBack() },
                            onReload = { webViewController.reload() },
                            onHome = { viewModel.navigateToUrl(VELLUNE_HOME_URL) },
                            onQuickNote = { showAddNoteDialog = true },
                            onExitImmersive = { viewModel.toggleImmersiveMode() },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .navigationBarsPadding()
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }

    if (showUrlDialog) {
        UrlSwitcherDialog(
            currentUrl = uiState.currentUrl,
            onDismiss = { showUrlDialog = false },
            onNavigate = { target ->
                showUrlDialog = false
                viewModel.navigateToUrl(target)
            },
            onCopyUrl = {
                copyToClipboard(context, uiState.currentUrl)
                showUrlDialog = false
                viewModel.showStatusMessage("URL copied to clipboard")
            }
        )
    }

    if (showAddNoteDialog) {
        AddNoteDialog(
            currentUrl = uiState.currentUrl,
            onDismiss = { showAddNoteDialog = false },
            onSave = { title, content ->
                showAddNoteDialog = false
                viewModel.addSessionNote(title, content)
            }
        )
    }

    if (showAddLinkDialog) {
        AddQuickLinkDialog(
            onDismiss = { showAddLinkDialog = false },
            onSave = { title, url, tag ->
                showAddLinkDialog = false
                viewModel.addCustomQuickLink(title, url, tag)
            }
        )
    }
}

@Composable
private fun VelluneTopBar(
    uiState: VelluneUiState,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReload: () -> Unit,
    onHome: () -> Unit,
    onBookmark: () -> Unit,
    onToggleImmersive: () -> Unit,
    onOpenUrlDialog: () -> Unit,
    onShare: () -> Unit
) {
    val isBookmarked = uiState.savedLinks.any {
        it.url.equals(uiState.currentUrl, ignoreCase = true)
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    enabled = uiState.canGoBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("nav_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back)
                    )
                }

                // Interactive URL / Brand Pill
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(50)
                        )
                        .clickable { onOpenUrlDialog() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("url_bar_pill"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    uiState.hasError -> MaterialTheme.colorScheme.error
                                    uiState.isLoading -> VelluneCyan
                                    else -> Color(0xFF00E676)
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.pageTitle,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = uiState.currentUrl.removePrefix("https://").removeSuffix("/"),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onReload,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reload_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.action_reload)
                    )
                }

                IconButton(
                    onClick = onBookmark,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bookmark_page_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkAdd,
                        contentDescription = stringResource(R.string.action_bookmark_current),
                        tint = if (isBookmarked) VelluneCyan else MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onToggleImmersive,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("fullscreen_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = stringResource(R.string.action_fullscreen)
                    )
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("share_url_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.action_share)
                    )
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    progress = { (uiState.loadingProgress / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .testTag("loading_progress_bar"),
                    color = VelluneCyan,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VelluneBottomNav(
    activeTab: VelluneTab,
    onSelectTab: (VelluneTab) -> Unit
) {
    NavigationBar(
        modifier = Modifier.testTag("bottom_navigation_bar"),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = activeTab == VelluneTab.WEB_APP,
            onClick = { onSelectTab(VelluneTab.WEB_APP) },
            icon = {
                Icon(
                    imageVector = if (activeTab == VelluneTab.WEB_APP) Icons.Default.Language else Icons.Outlined.Language,
                    contentDescription = stringResource(R.string.nav_app)
                )
            },
            label = { Text(stringResource(R.string.nav_app)) },
            modifier = Modifier.testTag("tab_web_app")
        )
        NavigationBarItem(
            selected = activeTab == VelluneTab.QUICK_LINKS,
            onClick = { onSelectTab(VelluneTab.QUICK_LINKS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == VelluneTab.QUICK_LINKS) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.nav_bookmarks)
                )
            },
            label = { Text(stringResource(R.string.nav_bookmarks)) },
            modifier = Modifier.testTag("tab_quick_links")
        )
        NavigationBarItem(
            selected = activeTab == VelluneTab.NOTES,
            onClick = { onSelectTab(VelluneTab.NOTES) },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Notes,
                    contentDescription = stringResource(R.string.nav_notes)
                )
            },
            label = { Text(stringResource(R.string.nav_notes)) },
            modifier = Modifier.testTag("tab_notes")
        )
        NavigationBarItem(
            selected = activeTab == VelluneTab.SHELL_SETTINGS,
            onClick = { onSelectTab(VelluneTab.SHELL_SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (activeTab == VelluneTab.SHELL_SETTINGS) Icons.Default.Tune else Icons.Outlined.Tune,
                    contentDescription = stringResource(R.string.nav_settings)
                )
            },
            label = { Text(stringResource(R.string.nav_settings)) },
            modifier = Modifier.testTag("tab_shell_settings")
        )
    }
}

@Composable
private fun VelluneSideRail(
    activeTab: VelluneTab,
    onSelectTab: (VelluneTab) -> Unit
) {
    NavigationRail(
        modifier = Modifier
            .fillMaxHeight()
            .testTag("side_navigation_rail"),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = activeTab == VelluneTab.WEB_APP,
            onClick = { onSelectTab(VelluneTab.WEB_APP) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = stringResource(R.string.nav_app)
                )
            },
            label = { Text(stringResource(R.string.nav_app)) },
            modifier = Modifier.testTag("rail_web_app")
        )
        NavigationRailItem(
            selected = activeTab == VelluneTab.QUICK_LINKS,
            onClick = { onSelectTab(VelluneTab.QUICK_LINKS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = stringResource(R.string.nav_bookmarks)
                )
            },
            label = { Text(stringResource(R.string.nav_bookmarks)) },
            modifier = Modifier.testTag("rail_quick_links")
        )
        NavigationRailItem(
            selected = activeTab == VelluneTab.NOTES,
            onClick = { onSelectTab(VelluneTab.NOTES) },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Notes,
                    contentDescription = stringResource(R.string.nav_notes)
                )
            },
            label = { Text(stringResource(R.string.nav_notes)) },
            modifier = Modifier.testTag("rail_notes")
        )
        NavigationRailItem(
            selected = activeTab == VelluneTab.SHELL_SETTINGS,
            onClick = { onSelectTab(VelluneTab.SHELL_SETTINGS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = stringResource(R.string.nav_settings)
                )
            },
            label = { Text(stringResource(R.string.nav_settings)) },
            modifier = Modifier.testTag("rail_shell_settings")
        )
    }
}

@Composable
private fun ImmersiveFloatingControls(
    isExpanded: Boolean,
    canGoBack: Boolean,
    onToggleExpand: () -> Unit,
    onBack: () -> Unit,
    onReload: () -> Unit,
    onHome: () -> Unit,
    onQuickNote: () -> Unit,
    onExitImmersive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = VelluneObsidian.copy(alpha = 0.88f),
        tonalElevation = 8.dp,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(listOf(VelluneViolet, VelluneCyan)),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + scaleIn(spring(stiffness = Spring.StiffnessMedium)),
                exit = fadeOut() + scaleOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        enabled = canGoBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("immersive_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onReload,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("immersive_reload_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.action_reload),
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onHome,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("immersive_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = stringResource(R.string.action_home),
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onQuickNote,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("immersive_note_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Notes,
                            contentDescription = "Quick Note",
                            tint = VelluneCyan
                        )
                    }
                    IconButton(
                        onClick = onExitImmersive,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("immersive_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FullscreenExit,
                            contentDescription = "Exit Fullscreen",
                            tint = VelluneCyan
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleExpand,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("immersive_pill_toggle")
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.Close else Icons.Default.MoreVert,
                    contentDescription = "Toggle Floating Controls",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun VelluneOfflineOverlay(
    currentUrl: String,
    errorMessage: String?,
    onRetry: () -> Unit,
    onResetHome: () -> Unit,
    onOpenExternal: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = "Connection Error",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.offline_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage ?: stringResource(R.string.offline_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentUrl,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onResetHome,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("error_home_button")
                    ) {
                        Text("Vellune Home")
                    }
                    Button(
                        onClick = onRetry,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("error_retry_button")
                    ) {
                        Text(stringResource(R.string.action_retry))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onOpenExternal,
                    modifier = Modifier.testTag("error_open_external_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_open_browser))
                }
            }
        }
    }
}

@Composable
private fun QuickLinksScreen(
    uiState: VelluneUiState,
    onLaunchLink: (String) -> Unit,
    onBookmarkCurrent: () -> Unit,
    onRemoveLink: (String) -> Unit,
    onShowAddDialog: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quick_links_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .height(180.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_vellune_hero_1795700973546),
                    contentDescription = "Vellune Hero Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    VelluneObsidian.copy(alpha = 0.88f)
                                )
                            )
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            text = "Vellune Portal",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Instant routes & pinned workspaces for vellune7.ai.studio",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Session URL",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.currentUrl,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    FilledTonalButton(
                        onClick = onBookmarkCurrent,
                        modifier = Modifier.testTag("pin_active_url_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pin Current")
                    }
                }
            }
        }

        items(uiState.savedLinks, key = { it.id }) { link ->
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchLink(link.url) }
                    .testTag("quick_link_card_${link.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = link.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AssistChip(
                                onClick = { onLaunchLink(link.url) },
                                label = {
                                    Text(
                                        text = link.tag,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                        Text(
                            text = link.url,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!link.isBuiltIn) {
                        IconButton(
                            onClick = { onRemoveLink(link.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_link_${link.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove Quick Link",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionNotesScreen(
    uiState: VelluneUiState,
    onAddNoteClick: () -> Unit,
    onDeleteNote: (String) -> Unit,
    onCopyNote: (String) -> Unit,
    onOpenNoteUrl: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("session_notes_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Vellune Session Notes",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Save prompts, ideas, or snippets while browsing Vellune",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (uiState.sessionNotes.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Notes,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.notes_empty_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.notes_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onAddNoteClick,
                            modifier = Modifier.testTag("empty_state_add_note_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create First Note")
                        }
                    }
                }
            }
        } else {
            items(uiState.sessionNotes, key = { it.id }) { note ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_card_${note.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = note.timestamp,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { onOpenNoteUrl(note.pageUrl) },
                                modifier = Modifier.testTag("open_note_url_${note.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Open Linked Page",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = { onCopyNote(note.content) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("copy_note_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy Note"
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteNote(note.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_note_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete Note"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShellSettingsScreen(
    uiState: VelluneUiState,
    onToggleDesktop: () -> Unit,
    onToggleDark: () -> Unit,
    onToggleImmersive: () -> Unit,
    onZoomChange: (Int) -> Unit,
    onClearCache: () -> Unit,
    onOpenExternal: () -> Unit,
    onShareApp: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("shell_settings_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Vellune App Shell",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Customize how vellune7.ai.studio renders on your Android device",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Immersive Fullscreen Mode",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Hide top & bottom bars for a 100% full-bleed native experience",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isImmersiveMode,
                            onCheckedChange = { onToggleImmersive() },
                            modifier = Modifier.testTag("switch_immersive_mode")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (uiState.isDesktopMode) Icons.Default.DesktopWindows else Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Desktop Viewport Mode",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Request the full desktop layout of vellune7.ai.studio",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isDesktopMode,
                            onCheckedChange = { onToggleDesktop() },
                            modifier = Modifier.testTag("switch_desktop_mode")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (uiState.isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Obsidian Dark Shell Theme",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Use midnight violet & cyan chrome around the app viewport",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isDarkTheme,
                            onCheckedChange = { onToggleDark() },
                            modifier = Modifier.testTag("switch_dark_theme")
                        )
                    }
                }
            }
        }

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Interface Text Scale",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${uiState.zoomPercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = uiState.zoomPercent.toFloat(),
                        onValueChange = { onZoomChange(it.toInt()) },
                        valueRange = 75f..150f,
                        steps = 4,
                        modifier = Modifier.testTag("zoom_slider")
                    )
                }
            }
        }

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Session & External Actions",
                        style = MaterialTheme.typography.titleMedium
                    )

                    FilledTonalButton(
                        onClick = onOpenExternal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_external_browser_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_open_browser))
                    }

                    FilledTonalButton(
                        onClick = onShareApp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_share_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Vellune Link")
                    }

                    OutlinedButton(
                        onClick = onClearCache,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clear_cache_button"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.CleaningServices, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear Web Cache & Cookies")
                    }
                }
            }
        }
    }
}

@Composable
private fun UrlSwitcherDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onNavigate: (String) -> Unit,
    onCopyUrl: () -> Unit
) {
    var inputUrl by rememberSaveable { mutableStateOf(currentUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Vellune Route & URL") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Jump to any route on vellune7.ai.studio or enter a custom URL:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = inputUrl,
                    onValueChange = { inputUrl = it },
                    label = { Text("URL or #route") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { onNavigate(inputUrl) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("url_dialog_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = { inputUrl = VELLUNE_HOME_URL },
                        label = { Text("Reset to Home") }
                    )
                    AssistChip(
                        onClick = onCopyUrl,
                        label = { Text("Copy Current") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onNavigate(inputUrl) },
                modifier = Modifier.testTag("url_dialog_go_button")
            ) {
                Text("Load Page")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AddNoteDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Session Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Linked to: $currentUrl",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (optional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Note or prompt snippet") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, content) },
                enabled = content.isNotBlank() || title.isNotBlank(),
                modifier = Modifier.testTag("save_note_button")
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AddQuickLinkDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf(VELLUNE_HOME_URL) }
    var tag by rememberSaveable { mutableStateOf("Shortcut") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Quick Link") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_link_title_input")
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL or route") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_link_url_input")
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Badge Tag") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_link_tag_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, url, tag) },
                enabled = url.isNotBlank(),
                modifier = Modifier.testTag("save_quick_link_button")
            ) {
                Text("Save Shortcut")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun openExternalBrowser(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

private fun shareCurrentUrl(context: Context, url: String, title: String) {
    try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title — $url")
        }
        val chooser = Intent.createChooser(sendIntent, "Share Vellune").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    } catch (_: Exception) {
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Vellune", text))
}
