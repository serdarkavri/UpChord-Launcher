package app.lawnchair.upchord

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.android.launcher3.R
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

enum class UpchordNavTab {
    HOME,
    APPS,
    SEARCH,
    HUB,
}

@Composable
fun UpchordExperienceHost(
    prefs: UpchordPrefs,
    mediaStateFlow: StateFlow<UpchordMediaState>,
    isHomeStateFlow: StateFlow<Boolean>,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenUpchord: () -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings by prefs.settings.collectAsState()
    val media by mediaStateFlow.collectAsState()
    val isHome by isHomeStateFlow.collectAsState()
    var activeTab by remember { mutableStateOf(UpchordNavTab.HOME) }

    val showBar = isHome && settings.glassNavBarEnabled
    if (!showBar && activeTab != UpchordNavTab.HOME) {
        activeTab = UpchordNavTab.HOME
    }

    val accent = UpchordDesignTokens.resolveAccentColor(
        preset = settings.expressiveThemePreset,
        albumColor = Color(media.dominantColor),
    )

    // Compact floating UpChord GlassNavBar on the Home screen
    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = settings.glassNavBarBottomOffsetDp.dp, start = 14.dp, end = 14.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedVisibility(
            visible = showBar && activeTab == UpchordNavTab.HOME,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            ),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.94f),
        ) {
            UpchordGlassNavBar(
                activeTab = activeTab,
                accent = accent,
                opacity = settings.liquidGlassDockOpacity,
                onSelectTab = { activeTab = it },
            )
        }
    }

    // Full-screen UpChord Liquid Glass Experience Dialog for Apps / Search / Hub tabs
    if (showBar && activeTab != UpchordNavTab.HOME) {
        UpchordFullExperienceDialog(
            activeTab = activeTab,
            prefs = prefs,
            settings = settings,
            media = media,
            accent = accent,
            onSelectTab = { activeTab = it },
            onTogglePlayPause = onTogglePlayPause,
            onSkipPrevious = onSkipPrevious,
            onSkipNext = onSkipNext,
            onOpenUpchord = {
                activeTab = UpchordNavTab.HOME
                onOpenUpchord()
            },
            onOpenStudio = {
                activeTab = UpchordNavTab.HOME
                onOpenStudio()
            },
            onDismiss = { activeTab = UpchordNavTab.HOME },
        )
    }
}

@Composable
private fun UpchordGlassNavBar(
    activeTab: UpchordNavTab,
    accent: Color,
    opacity: Float,
    onSelectTab: (UpchordNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navOpacity = (opacity * 1.05f).coerceIn(0.68f, 0.92f)
    Row(
        modifier = modifier
            .upchordLiquidGlass(
                shape = CircleShape,
                isDark = true,
                opacity = navOpacity,
            )
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassNavItem(
            icon = Icons.Rounded.Home,
            label = stringResource(R.string.upchord_tab_home),
            selected = activeTab == UpchordNavTab.HOME,
            accent = accent,
            onClick = { onSelectTab(UpchordNavTab.HOME) },
        )
        GlassNavItem(
            icon = Icons.Rounded.Apps,
            label = stringResource(R.string.upchord_tab_apps),
            selected = activeTab == UpchordNavTab.APPS,
            accent = accent,
            onClick = { onSelectTab(UpchordNavTab.APPS) },
        )
        GlassNavItem(
            icon = Icons.Rounded.Search,
            label = stringResource(R.string.upchord_tab_search),
            selected = activeTab == UpchordNavTab.SEARCH,
            accent = accent,
            onClick = { onSelectTab(UpchordNavTab.SEARCH) },
        )
        GlassNavItem(
            icon = Icons.Rounded.Tune,
            label = stringResource(R.string.upchord_tab_hub),
            selected = activeTab == UpchordNavTab.HUB,
            accent = accent,
            onClick = { onSelectTab(UpchordNavTab.HUB) },
        )
    }
}

@Composable
private fun GlassNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.26f) else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "upchord_nav_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
        animationSpec = tween(180),
        label = "upchord_nav_fg",
    )

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = if (selected) 13.dp else 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) accent else contentColor,
            modifier = Modifier.size(18.dp),
        )
        if (selected) {
            Text(
                text = label,
                style = UpchordDesignTokens.ChipLabelStyle,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun UpchordFullExperienceDialog(
    activeTab: UpchordNavTab,
    prefs: UpchordPrefs,
    settings: UpchordSettings,
    media: UpchordMediaState,
    accent: Color,
    onSelectTab: (UpchordNavTab) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenUpchord: () -> Unit,
    onOpenStudio: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<UpchordAppEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var contextMenuApp by remember { mutableStateOf<UpchordAppEntry?>(null) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { UpchordAppRepository.loadInstalledApps(context) }
        isLoading = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xF50B0B14),
                            Color(0xFA08080E),
                            Color(0xFC050509),
                        ),
                    ),
                ),
        ) {
            // Subtle M3E+ top ambient glow
            if (settings.ambientGlowEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.24f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    AnimatedContent(
                        targetState = activeTab,
                        label = "upchord_experience_tab",
                    ) { tab ->
                        when (tab) {
                            UpchordNavTab.APPS -> UpchordAppDrawerPage(
                                apps = apps,
                                isLoading = isLoading,
                                settings = settings,
                                accent = accent,
                                onLaunchApp = { app ->
                                    UpchordAppRepository.launchApp(context, app)
                                    onDismiss()
                                },
                                onLongPressApp = { app -> contextMenuApp = app },
                                onOpenStudio = onOpenStudio,
                            )

                            UpchordNavTab.SEARCH -> UpchordSpotlightPage(
                                apps = apps,
                                isLoading = isLoading,
                                accent = accent,
                                onLaunchApp = { app ->
                                    UpchordAppRepository.launchApp(context, app)
                                    onDismiss()
                                },
                                onOpenUpchord = onOpenUpchord,
                                onOpenStudio = onOpenStudio,
                                onDismiss = onDismiss,
                            )

                            UpchordNavTab.HUB -> UpchordHubPage(
                                prefs = prefs,
                                settings = settings,
                                media = media,
                                accent = accent,
                                onTogglePlayPause = onTogglePlayPause,
                                onSkipPrevious = onSkipPrevious,
                                onSkipNext = onSkipNext,
                                onOpenUpchord = onOpenUpchord,
                                onOpenStudio = onOpenStudio,
                                onDismiss = onDismiss,
                            )

                            UpchordNavTab.HOME -> Unit
                        }
                    }
                }

                // Persistent UpChord GlassNavBar at bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 6.dp,
                            bottom = settings.glassNavBarBottomOffsetDp.coerceAtLeast(8).dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    UpchordGlassNavBar(
                        activeTab = activeTab,
                        accent = accent,
                        opacity = settings.liquidGlassDockOpacity,
                        onSelectTab = onSelectTab,
                    )
                }
            }

            // Long-press Liquid Glass Context Sheet for App Actions
            val selectedApp = contextMenuApp
            if (selectedApp != null) {
                UpchordAppContextSheet(
                    app = selectedApp,
                    isPinned = selectedApp.packageName in settings.pinnedAppPackages,
                    isHidden = selectedApp.packageName in settings.hiddenAppPackages,
                    accent = accent,
                    onTogglePin = {
                        prefs.togglePinnedApp(selectedApp.packageName)
                        contextMenuApp = null
                    },
                    onToggleHide = {
                        prefs.toggleHiddenApp(selectedApp.packageName)
                        contextMenuApp = null
                    },
                    onOpenInfo = {
                        UpchordAppRepository.openAppInfo(context, selectedApp.packageName)
                        contextMenuApp = null
                        onDismiss()
                    },
                    onDismiss = { contextMenuApp = null },
                )
            }
        }
    }
}

@Composable
private fun UpchordAppDrawerPage(
    apps: List<UpchordAppEntry>,
    isLoading: Boolean,
    settings: UpchordSettings,
    accent: Color,
    onLaunchApp: (UpchordAppEntry) -> Unit,
    onLongPressApp: (UpchordAppEntry) -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(UpchordAppCategory.ALL) }
    var sortByNewest by remember { mutableStateOf(false) }

    val normalizedQuery = query.trim().lowercase(Locale.getDefault())
    val visibleApps = remember(
        apps,
        normalizedQuery,
        selectedCategory,
        sortByNewest,
        settings.hiddenAppPackages,
        settings.showHiddenApps,
    ) {
        val base = apps.filter { app ->
            val hiddenOk = settings.showHiddenApps || app.packageName !in settings.hiddenAppPackages
            val catOk = selectedCategory == UpchordAppCategory.ALL || app.category == selectedCategory
            val queryOk = normalizedQuery.isEmpty() ||
                app.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                app.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
            hiddenOk && catOk && queryOk
        }
        if (sortByNewest) {
            base.sortedByDescending { it.installTimeMs }
        } else {
            base
        }
    }

    val pinnedApps = remember(apps, settings.pinnedAppPackages, settings.hiddenAppPackages, settings.showHiddenApps) {
        apps.filter { app ->
            app.packageName in settings.pinnedAppPackages &&
                (settings.showHiddenApps || app.packageName !in settings.hiddenAppPackages)
        }
    }

    val columns = settings.drawerColumns.coerceIn(4, 5)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // M3E+ Expressive Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.upchord_drawer_title),
                    style = UpchordDesignTokens.DisplayTitleStyle,
                    color = Color.White,
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "${visibleApps.size}",
                        style = UpchordDesignTokens.ChipLabelStyle,
                        color = accent,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .upchordLiquidGlass(shape = CircleShape, isDark = true, opacity = 0.72f)
                        .clickable { sortByNewest = !sortByNewest }
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SortByAlpha,
                            contentDescription = null,
                            tint = if (sortByNewest) accent else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (sortByNewest) {
                                stringResource(R.string.upchord_drawer_sort_new)
                            } else {
                                stringResource(R.string.upchord_drawer_sort_az)
                            },
                            style = UpchordDesignTokens.ChipLabelStyle,
                            color = Color.White.copy(alpha = 0.90f),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .upchordLiquidGlass(shape = CircleShape, isDark = true, opacity = 0.72f)
                        .clickable(onClick = onOpenStudio),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }

        // Liquid Glass Filter Bar
        UpchordGlassSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = stringResource(R.string.upchord_drawer_search_hint),
            accent = accent,
            onSubmit = {
                visibleApps.firstOrNull()?.let(onLaunchApp)
            },
        )

        // M3E+ Expressive Category Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                UpchordAppCategory.ALL to R.string.upchord_cat_all,
                UpchordAppCategory.MEDIA to R.string.upchord_cat_media,
                UpchordAppCategory.SOCIAL to R.string.upchord_cat_social,
                UpchordAppCategory.TOOLS to R.string.upchord_cat_tools,
                UpchordAppCategory.GAMES to R.string.upchord_cat_games,
            ).forEach { (category, labelRes) ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .upchordLiquidGlass(
                            shape = RoundedCornerShape(18.dp),
                            isDark = true,
                            opacity = if (isSelected) 0.88f else 0.62f,
                            tintColor = if (isSelected) accent else null,
                        )
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = UpchordDesignTokens.ChipLabelStyle,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                    )
                }
            }
        }

        // Pinned Apps Liquid Glass Shelf
        if (pinnedApps.isNotEmpty() && normalizedQuery.isEmpty() && selectedCategory == UpchordAppCategory.ALL) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .upchordLiquidGlass(
                        shape = RoundedCornerShape(26.dp),
                        isDark = true,
                        opacity = 0.74f,
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.upchord_drawer_pinned),
                        style = UpchordDesignTokens.SectionTitleStyle,
                        color = Color.White.copy(alpha = 0.82f),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pinnedApps.forEach { app ->
                        ExpressiveAppTile(
                            app = app,
                            isPinned = true,
                            accent = accent,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                            modifier = Modifier.width(72.dp),
                        )
                    }
                }
            }
        }

        // Main Liquid Glass App Grid Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .upchordLiquidGlass(
                    shape = RoundedCornerShape(28.dp),
                    isDark = true,
                    opacity = 0.74f,
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = accent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                visibleApps.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.upchord_spotlight_no_apps),
                        style = UpchordDesignTokens.CaptionStyle,
                        color = Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }

                else -> {
                    visibleApps.chunked(columns).forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowApps.forEach { app ->
                                ExpressiveAppTile(
                                    app = app,
                                    isPinned = app.packageName in settings.pinnedAppPackages,
                                    accent = accent,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongPressApp(app) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columns - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun UpchordSpotlightPage(
    apps: List<UpchordAppEntry>,
    isLoading: Boolean,
    accent: Color,
    onLaunchApp: (UpchordAppEntry) -> Unit,
    onOpenUpchord: () -> Unit,
    onOpenStudio: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val upchordPkg = remember(context) { UpchordMediaBridge.findInstalledUpchordPackage(context) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val normalizedQuery = query.trim().lowercase(Locale.getDefault())
    val filteredApps = remember(apps, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            apps.sortedByDescending { it.installTimeMs }.take(8)
        } else {
            apps.filter { app ->
                app.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                    app.packageName.lowercase(Locale.getDefault()).contains(normalizedQuery)
            }.take(12)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.upchord_spotlight_section),
            style = UpchordDesignTokens.DisplayTitleStyle,
            color = Color.White,
        )

        UpchordGlassSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = stringResource(R.string.upchord_spotlight_placeholder),
            accent = accent,
            focusRequester = focusRequester,
            onSubmit = {
                val first = filteredApps.firstOrNull()
                if (first != null && normalizedQuery.isNotEmpty()) {
                    onLaunchApp(first)
                } else if (normalizedQuery.isNotEmpty()) {
                    UpchordAppRepository.launchWebSearch(context, query.trim())
                    onDismiss()
                }
            },
        )

        if (normalizedQuery.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (upchordPkg != null) {
                    HubActionChip(
                        icon = Icons.Rounded.MusicNote,
                        label = stringResource(R.string.upchord_island_idle_label),
                        accent = accent,
                        onClick = onOpenUpchord,
                        modifier = Modifier.weight(1f),
                    )
                }
                HubActionChip(
                    icon = Icons.Rounded.AutoAwesome,
                    label = stringResource(R.string.upchord_spotlight_studio_chip),
                    accent = Color(0xFF7B9CFF),
                    onClick = onOpenStudio,
                    modifier = Modifier.weight(1f),
                )
                HubActionChip(
                    icon = Icons.Rounded.Settings,
                    label = stringResource(R.string.upchord_spotlight_settings_chip),
                    accent = Color(0xFFA0A8B8),
                    onClick = {
                        onDismiss()
                        UpchordAppRepository.openSystemAction(context, Settings.ACTION_SETTINGS)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .upchordLiquidGlass(shape = RoundedCornerShape(26.dp), isDark = true, opacity = 0.76f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (normalizedQuery.isEmpty()) {
                    stringResource(R.string.upchord_spotlight_suggested_apps)
                } else {
                    stringResource(R.string.upchord_spotlight_apps_results)
                },
                style = UpchordDesignTokens.SectionTitleStyle,
                color = Color.White.copy(alpha = 0.72f),
            )

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = accent, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                }
            } else if (filteredApps.isEmpty()) {
                Text(
                    text = stringResource(R.string.upchord_spotlight_no_apps),
                    style = UpchordDesignTokens.CaptionStyle,
                    color = Color.White.copy(alpha = 0.62f),
                )
            } else {
                filteredApps.chunked(4).forEach { rowApps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowApps.forEach { app ->
                            ExpressiveAppTile(
                                app = app,
                                isPinned = false,
                                accent = accent,
                                onClick = { onLaunchApp(app) },
                                onLongClick = {
                                    UpchordAppRepository.openAppInfo(context, app.packageName)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(4 - rowApps.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (normalizedQuery.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .upchordLiquidGlass(shape = RoundedCornerShape(24.dp), isDark = true, opacity = 0.76f)
                    .padding(vertical = 6.dp),
            ) {
                if (upchordPkg != null) {
                    SpotlightSearchActionRow(
                        icon = Icons.Rounded.MusicNote,
                        accent = accent,
                        title = stringResource(R.string.upchord_spotlight_search_upchord),
                        subtitle = query.trim(),
                        onClick = {
                            UpchordAppRepository.launchUpchordSearch(context, upchordPkg, query.trim())
                            onDismiss()
                        },
                    )
                }
                SpotlightSearchActionRow(
                    icon = Icons.Rounded.Language,
                    accent = Color(0xFF64B5F6),
                    title = stringResource(R.string.upchord_spotlight_search_web),
                    subtitle = query.trim(),
                    onClick = {
                        UpchordAppRepository.launchWebSearch(context, query.trim())
                        onDismiss()
                    },
                )
            }
        }
    }
}

@Composable
private fun UpchordHubPage(
    prefs: UpchordPrefs,
    settings: UpchordSettings,
    media: UpchordMediaState,
    accent: Color,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenUpchord: () -> Unit,
    onOpenStudio: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val hasNotificationAccess = UpchordMediaBridge.isNotificationListenerEnabled(context)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.upchord_hub_title),
            style = UpchordDesignTokens.DisplayTitleStyle,
            color = Color.White,
        )

        // Live UpChord Media Glass Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .upchordLiquidGlass(
                    shape = RoundedCornerShape(26.dp),
                    isDark = true,
                    opacity = 0.80f,
                    tintColor = if (media.hasSession) accent else null,
                )
                .clickable(onClick = onOpenUpchord)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val art = media.artwork
            if (art != null && media.hasSession) {
                Image(
                    bitmap = art.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (media.hasSession && media.title.isNotBlank()) {
                        media.title
                    } else {
                        stringResource(R.string.upchord_island_idle_label)
                    },
                    style = UpchordDesignTokens.SectionTitleStyle,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (media.hasSession && media.artist.isNotBlank()) {
                        media.artist
                    } else {
                        stringResource(R.string.upchord_hub_media_idle)
                    },
                    style = UpchordDesignTokens.CaptionStyle,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (media.hasSession) {
                IconButton(onClick = onSkipPrevious, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = Color.White)
                }
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
                IconButton(onClick = onSkipNext, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = Color.White)
                }
            }
        }

        // M3E+ Theme Style Presets
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .upchordLiquidGlass(shape = RoundedCornerShape(24.dp), isDark = true, opacity = 0.76f)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.upchord_m3e_style_title),
                style = UpchordDesignTokens.SectionTitleStyle,
                color = Color.White.copy(alpha = 0.85f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    UpchordSettings.THEME_M3E_LIQUID_GLASS to R.string.upchord_theme_m3e_glass,
                    UpchordSettings.THEME_OBSIDIAN_PRO to R.string.upchord_theme_obsidian,
                    UpchordSettings.THEME_UPCHORD_CRIMSON to R.string.upchord_theme_crimson,
                    UpchordSettings.THEME_ADAPTIVE_ALBUM to R.string.upchord_theme_adaptive,
                ).forEach { (preset, labelRes) ->
                    val selected = settings.expressiveThemePreset == preset
                    Box(
                        modifier = Modifier
                            .upchordLiquidGlass(
                                shape = RoundedCornerShape(16.dp),
                                isDark = true,
                                opacity = if (selected) 0.88f else 0.60f,
                                tintColor = if (selected) accent else null,
                            )
                            .clickable { prefs.setExpressiveThemePreset(preset) }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = UpchordDesignTokens.ChipLabelStyle,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Quick System Control Center Tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HubActionChip(
                icon = Icons.Rounded.Wifi,
                label = "Wi-Fi",
                accent = Color(0xFF4FC3F7),
                onClick = {
                    onDismiss()
                    UpchordAppRepository.openSystemAction(context, Settings.ACTION_WIFI_SETTINGS)
                },
                modifier = Modifier.weight(1f),
            )
            HubActionChip(
                icon = Icons.Rounded.Bluetooth,
                label = "Bluetooth",
                accent = Color(0xFF7986CB),
                onClick = {
                    onDismiss()
                    UpchordAppRepository.openSystemAction(context, Settings.ACTION_BLUETOOTH_SETTINGS)
                },
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HubActionChip(
                icon = Icons.Rounded.Brightness6,
                label = stringResource(R.string.upchord_hub_display),
                accent = Color(0xFFFFB74D),
                onClick = {
                    onDismiss()
                    UpchordAppRepository.openSystemAction(context, Settings.ACTION_DISPLAY_SETTINGS)
                },
                modifier = Modifier.weight(1f),
            )
            HubActionChip(
                icon = Icons.Rounded.VolumeUp,
                label = stringResource(R.string.upchord_hub_sound),
                accent = Color(0xFF81C784),
                onClick = {
                    onDismiss()
                    UpchordAppRepository.openSystemAction(context, Settings.ACTION_SOUND_SETTINGS)
                },
                modifier = Modifier.weight(1f),
            )
        }

        // Launcher Quick Toggles Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .upchordLiquidGlass(shape = RoundedCornerShape(24.dp), isDark = true, opacity = 0.76f)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            HubQuickSwitch(
                title = stringResource(R.string.upchord_glass_dock_title),
                checked = settings.liquidGlassDockEnabled,
                accent = accent,
                onCheckedChange = prefs::setLiquidGlassDockEnabled,
            )
            HubQuickSwitch(
                title = stringResource(R.string.upchord_island_enable_title),
                checked = settings.dynamicIslandEnabled,
                accent = accent,
                onCheckedChange = prefs::setDynamicIslandEnabled,
            )
            HubQuickSwitch(
                title = stringResource(R.string.upchord_ambient_glow_title),
                checked = settings.ambientGlowEnabled,
                accent = accent,
                onCheckedChange = prefs::setAmbientGlowEnabled,
            )
            HubQuickSwitch(
                title = stringResource(R.string.upchord_drawer_5col_title),
                checked = settings.drawerColumns == 5,
                accent = accent,
                onCheckedChange = { prefs.setDrawerColumns(if (it) 5 else 4) },
            )
        }

        // Open Full UpChord iOS 27 Studio + Notification Access
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HubActionChip(
                icon = Icons.Rounded.AutoAwesome,
                label = stringResource(R.string.upchord_studio_label),
                accent = accent,
                onClick = onOpenStudio,
                modifier = Modifier.weight(1f),
            )
            if (!hasNotificationAccess) {
                HubActionChip(
                    icon = Icons.Rounded.NotificationsActive,
                    label = stringResource(R.string.upchord_grant_media_access),
                    accent = Color(0xFFFF8A65),
                    onClick = {
                        onDismiss()
                        UpchordMediaBridge.openNotificationAccessSettings(context)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun UpchordGlassSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    accent: Color,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .upchordLiquidGlass(shape = RoundedCornerShape(22.dp), isDark = true, opacity = 0.82f)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.80f),
            modifier = Modifier.size(19.dp),
        )
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    color = Color.White.copy(alpha = 0.54f),
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val fieldModifier = if (focusRequester != null) {
                Modifier.fillMaxWidth().focusRequester(focusRequester)
            } else {
                Modifier.fillMaxWidth()
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = UpchordDesignTokens.SectionTitleStyle.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                ),
                cursorBrush = SolidColor(accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                modifier = fieldModifier,
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(26.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpressiveAppTile(
    app: UpchordAppEntry,
    isPinned: Boolean,
    accent: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon.asImageBitmap(),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(15.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            if (isPinned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(9.dp),
                    )
                }
            }
        }
        Text(
            text = app.label,
            style = UpchordDesignTokens.AppLabelStyle,
            color = Color.White.copy(alpha = 0.92f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HubActionChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .upchordLiquidGlass(shape = RoundedCornerShape(18.dp), isDark = true, opacity = 0.76f)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = label,
            style = UpchordDesignTokens.ChipLabelStyle,
            color = Color.White.copy(alpha = 0.94f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HubQuickSwitch(
    title: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = UpchordDesignTokens.SectionTitleStyle,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent,
            ),
        )
    }
}

@Composable
private fun SpotlightSearchActionRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = UpchordDesignTokens.SectionTitleStyle,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = UpchordDesignTokens.CaptionStyle,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UpchordAppContextSheet(
    app: UpchordAppEntry,
    isPinned: Boolean,
    isHidden: Boolean,
    accent: Color,
    onTogglePin: () -> Unit,
    onToggleHide: () -> Unit,
    onOpenInfo: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .upchordLiquidGlass(shape = RoundedCornerShape(28.dp), isDark = true, opacity = 0.90f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = app.label,
                style = UpchordDesignTokens.SectionTitleStyle.copy(fontSize = 16.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            ContextActionRow(
                icon = Icons.Rounded.PushPin,
                label = if (isPinned) {
                    stringResource(R.string.upchord_action_unpin)
                } else {
                    stringResource(R.string.upchord_action_pin)
                },
                accent = accent,
                onClick = onTogglePin,
            )
            ContextActionRow(
                icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                label = if (isHidden) {
                    stringResource(R.string.upchord_action_unhide)
                } else {
                    stringResource(R.string.upchord_action_hide)
                },
                accent = Color(0xFFFFB74D),
                onClick = onToggleHide,
            )
            ContextActionRow(
                icon = Icons.Rounded.Info,
                label = stringResource(R.string.upchord_action_app_info),
                accent = Color(0xFF64B5F6),
                onClick = onOpenInfo,
            )
        }
    }
}

@Composable
private fun ContextActionRow(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
        Text(
            text = label,
            style = UpchordDesignTokens.SectionTitleStyle,
            color = Color.White,
        )
    }
}
