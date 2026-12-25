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
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreVert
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
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
    var miniPlayerExpanded by remember { mutableStateOf(false) }

    val showTopShell = isHome && (settings.glassNavBarEnabled || settings.dynamicIslandEnabled)
    if (!showTopShell && activeTab != UpchordNavTab.HOME) {
        activeTab = UpchordNavTab.HOME
    }

    val accent = UpchordDesignTokens.resolveAccentColor(
        preset = settings.expressiveThemePreset,
        albumColor = Color(media.dominantColor),
    )
    val typo = remember(settings.fontStyle) { UpchordDesignTokens.typographyFor(settings.fontStyle) }

    val showMiniPlayerOnHome = isHome &&
        settings.dynamicIslandEnabled &&
        settings.dynamicIslandVisibility != UpchordSettings.VISIBILITY_OFF &&
        (settings.dynamicIslandVisibility == UpchordSettings.VISIBILITY_ALWAYS || media.hasSession)

    // Unified Top UpChord Liquid Glass Command Area (no bottom dock clutter)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                top = settings.dynamicIslandTopOffsetDp.dp,
                start = 14.dp,
                end = 14.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnimatedVisibility(
            visible = isHome && settings.glassNavBarEnabled && activeTab == UpchordNavTab.HOME,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            ),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.94f),
        ) {
            UpchordTopCommandCapsule(
                activeTab = activeTab,
                accent = accent,
                typo = typo,
                opacity = settings.liquidGlassDockOpacity,
                isPlaying = media.isPlaying,
                onSelectTab = { activeTab = it },
                onOpenUpchord = onOpenUpchord,
            )
        }

        AnimatedVisibility(
            visible = showMiniPlayerOnHome && activeTab == UpchordNavTab.HOME,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            ),
            exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.94f),
        ) {
            UpchordLiquidMiniPlayer(
                media = media,
                accent = accent,
                typo = typo,
                opacity = settings.liquidGlassDockOpacity,
                expanded = miniPlayerExpanded,
                onToggleExpand = {
                    if (media.hasSession) {
                        miniPlayerExpanded = !miniPlayerExpanded
                    } else {
                        onOpenUpchord()
                    }
                },
                onTogglePlayPause = onTogglePlayPause,
                onSkipPrevious = onSkipPrevious,
                onSkipNext = onSkipNext,
                onOpenUpchord = onOpenUpchord,
            )
        }
    }

    // Full-screen Pure UpChord Experience Dialog for Apps / Search / Hub
    if (isHome && activeTab != UpchordNavTab.HOME) {
        UpchordFullExperienceDialog(
            activeTab = activeTab,
            prefs = prefs,
            settings = settings,
            media = media,
            accent = accent,
            typo = typo,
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
private fun UpchordTopCommandCapsule(
    activeTab: UpchordNavTab,
    accent: Color,
    typo: UpchordTypographySet,
    opacity: Float,
    isPlaying: Boolean,
    onSelectTab: (UpchordNavTab) -> Unit,
    onOpenUpchord: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .upchordLiquidGlass(
                shape = CircleShape,
                isDark = true,
                opacity = (opacity * 1.04f).coerceIn(0.68f, 0.92f),
            )
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopCapsuleTabButton(
            icon = Icons.Rounded.Home,
            label = stringResource(R.string.upchord_tab_home),
            selected = activeTab == UpchordNavTab.HOME,
            typo = typo,
            onClick = { onSelectTab(UpchordNavTab.HOME) },
        )
        TopCapsuleTabButton(
            icon = Icons.Rounded.Apps,
            label = stringResource(R.string.upchord_tab_apps),
            selected = activeTab == UpchordNavTab.APPS,
            typo = typo,
            onClick = { onSelectTab(UpchordNavTab.APPS) },
        )
        TopCapsuleTabButton(
            icon = Icons.Rounded.Search,
            label = stringResource(R.string.upchord_tab_search),
            selected = activeTab == UpchordNavTab.SEARCH,
            typo = typo,
            onClick = { onSelectTab(UpchordNavTab.SEARCH) },
        )
        TopCapsuleTabButton(
            icon = Icons.Rounded.Tune,
            label = stringResource(R.string.upchord_tab_hub),
            selected = activeTab == UpchordNavTab.HUB,
            typo = typo,
            onClick = { onSelectTab(UpchordNavTab.HUB) },
        )

        // Direct UpChord Music quick button inside the top Liquid Glass capsule
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isPlaying) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.10f))
                .clickable(onClick = onOpenUpchord),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = stringResource(R.string.upchord_open_music_app),
                tint = if (isPlaying) accent else Color.White.copy(alpha = 0.88f),
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Composable
private fun TopCapsuleTabButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    typo: UpchordTypographySet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
        animationSpec = tween(180),
        label = "upchord_top_tab_fg",
    )

    val itemModifier = if (selected) {
        modifier.upchordGlassBubble(CircleShape)
    } else {
        modifier.clip(CircleShape)
    }

    Row(
        modifier = itemModifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = if (selected) 13.dp else 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(18.dp),
        )
        if (selected) {
            Text(
                text = label,
                style = typo.chipLabel,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

/**
 * Authentic UpChord floating Liquid Glass MiniPlayer (compact bar + expandable controls).
 */
@Composable
private fun UpchordLiquidMiniPlayer(
    media: UpchordMediaState,
    accent: Color,
    typo: UpchordTypographySet,
    opacity: Float,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenUpchord: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = if (media.durationMs > 0L) {
        (media.positionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .upchordLiquidGlass(
                shape = RoundedCornerShape(if (expanded) 28.dp else 24.dp),
                isDark = true,
                opacity = (opacity * 1.06f).coerceIn(0.72f, 0.92f),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleExpand,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        .size(if (expanded) 52.dp else 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenUpchord),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(if (expanded) 52.dp else 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.24f))
                        .clickable(onClick = onOpenUpchord),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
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
                    style = typo.itemTitle,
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
                    style = typo.caption,
                    color = Color.White.copy(alpha = 0.68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (media.hasSession && !expanded) {
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                IconButton(onClick = onSkipNext, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            } else if (expanded) {
                IconButton(onClick = onToggleExpand, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.78f),
                    )
                }
            }
        }

        if (expanded && media.hasSession) {
            if (media.durationMs > 0L) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape),
                    color = accent,
                    trackColor = Color.White.copy(alpha = 0.20f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onSkipPrevious) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .upchordGlassBubble(CircleShape)
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                IconButton(onClick = onSkipNext) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}

/**
 * Authentic UpChord floating Liquid Glass Bottom Tab Bar shown inside Apps / Search / Hub.
 */
@Composable
private fun UpchordOverlayBottomBar(
    activeTab: UpchordNavTab,
    typo: UpchordTypographySet,
    opacity: Float,
    onSelectTab: (UpchordNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .upchordLiquidGlass(
                shape = CircleShape,
                isDark = true,
                opacity = (opacity * 1.08f).coerceIn(0.76f, 0.94f),
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OverlayBottomTabItem(
            icon = Icons.Rounded.Home,
            label = stringResource(R.string.upchord_tab_home),
            selected = activeTab == UpchordNavTab.HOME,
            typo = typo,
            onClick = { onSelectTab(UpchordNavTab.HOME) },
            modifier = Modifier.weight(1f),
        )
        OverlayBottomTabItem(
            icon = Icons.Rounded.Apps,
            label = stringResource(R.string.upchord_tab_apps),
            selected = activeTab == UpchordNavTab.APPS,
            typo = typo,
            onClick = { onSelectTab(UpchordNavTab.APPS) },
            modifier = Modifier.weight(1f),
        )
        OverlayBottomTabItem(
            icon = Icons.Rounded.Search,
            label = stringResource(R.string.upchord_tab_search),
            selected = activeTab == UpchordNavTab.SEARCH,
            typo = typo,
            onClick = { onSelectTab(UpchordNavTab.SEARCH) },
            modifier = Modifier.weight(1f),
        )
        OverlayBottomTabItem(
            icon = Icons.Rounded.Tune,
            label = stringResource(R.string.upchord_tab_hub),
            selected = activeTab == UpchordNavTab.HUB,
            typo = typo,
            onClick = { onSelectTab(UpchordNavTab.HUB) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun OverlayBottomTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    typo: UpchordTypographySet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemModifier = if (selected) {
        modifier.upchordGlassBubble(RoundedCornerShape(24.dp))
    } else {
        modifier.clip(RoundedCornerShape(24.dp))
    }

    Column(
        modifier = itemModifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = typo.appLabel.copy(fontSize = 10.sp),
            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun UpchordFullExperienceDialog(
    activeTab: UpchordNavTab,
    prefs: UpchordPrefs,
    settings: UpchordSettings,
    media: UpchordMediaState,
    accent: Color,
    typo: UpchordTypographySet,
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
                            UpchordDesignTokens.DeepEmeraldCanvas,
                            Color(0xFF080B0D),
                            Color(0xFF050608),
                        ),
                    ),
                ),
        ) {
            if (settings.ambientGlowEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.22f),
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
                                prefs = prefs,
                                settings = settings,
                                accent = accent,
                                typo = typo,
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
                                typo = typo,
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
                                typo = typo,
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

                // Authentic UpChord MiniPlayer + Frosted Glass Bottom Tab Bar inside overlay
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (media.hasSession && activeTab != UpchordNavTab.HUB) {
                        UpchordLiquidMiniPlayer(
                            media = media,
                            accent = accent,
                            typo = typo,
                            opacity = settings.liquidGlassDockOpacity,
                            expanded = false,
                            onToggleExpand = onOpenUpchord,
                            onTogglePlayPause = onTogglePlayPause,
                            onSkipPrevious = onSkipPrevious,
                            onSkipNext = onSkipNext,
                            onOpenUpchord = onOpenUpchord,
                        )
                    }
                    UpchordOverlayBottomBar(
                        activeTab = activeTab,
                        typo = typo,
                        opacity = settings.liquidGlassDockOpacity,
                        onSelectTab = onSelectTab,
                    )
                }
            }

            val selectedApp = contextMenuApp
            if (selectedApp != null) {
                UpchordAppContextSheet(
                    app = selectedApp,
                    isPinned = selectedApp.packageName in settings.pinnedAppPackages,
                    isHidden = selectedApp.packageName in settings.hiddenAppPackages,
                    accent = accent,
                    typo = typo,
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
    prefs: UpchordPrefs,
    settings: UpchordSettings,
    accent: Color,
    typo: UpchordTypographySet,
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
        if (sortByNewest) base.sortedByDescending { it.installTimeMs } else base
    }

    val featuredApps = remember(apps, settings.pinnedAppPackages, settings.hiddenAppPackages, settings.showHiddenApps) {
        val allowed = apps.filter { settings.showHiddenApps || it.packageName !in settings.hiddenAppPackages }
        val pinned = allowed.filter { it.packageName in settings.pinnedAppPackages }
        if (pinned.isNotEmpty()) {
            pinned
        } else {
            allowed.sortedByDescending { it.installTimeMs }.take(5)
        }
    }

    val columns = settings.drawerColumns.coerceIn(4, 5)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Authentic UpChord Top Bar: Badge on left + Liquid Glass icon capsule on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.24f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "UPCHORD • ${visibleApps.size}",
                        style = typo.microBadge,
                        color = accent,
                    )
                }
                Text(
                    text = stringResource(R.string.upchord_drawer_title),
                    style = typo.displayTitle,
                    color = Color.White,
                )
            }

            // UpChord top-right Liquid Glass utility capsule
            Row(
                modifier = Modifier
                    .upchordLiquidGlass(shape = CircleShape, isDark = true, opacity = 0.74f)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { prefs.setDrawerListMode(!settings.drawerListMode) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (settings.drawerListMode) Icons.Rounded.GridView else Icons.Rounded.ViewList,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { sortByNewest = !sortByNewest },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SortByAlpha,
                        contentDescription = null,
                        tint = if (sortByNewest) accent else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f))
                        .clickable(onClick = onOpenStudio),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Liquid Glass Inline Filter
        UpchordGlassSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = stringResource(R.string.upchord_drawer_search_hint),
            accent = accent,
            typo = typo,
            onSubmit = { visibleApps.firstOrNull()?.let(onLaunchApp) },
        )

        // Category Filter Pills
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
                val chipModifier = if (isSelected) {
                    Modifier.upchordGlassBubble(CircleShape)
                } else {
                    Modifier.upchordLiquidGlass(shape = CircleShape, isDark = true, opacity = 0.56f)
                }
                Box(
                    modifier = chipModifier
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = typo.chipLabel,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.76f),
                    )
                }
            }
        }

        // UpChord "Top Picks" Style Horizontal Hero Cards
        if (featuredApps.isNotEmpty() && normalizedQuery.isEmpty() && selectedCategory == UpchordAppCategory.ALL) {
            Text(
                text = if (settings.pinnedAppPackages.isNotEmpty()) {
                    stringResource(R.string.upchord_drawer_pinned)
                } else {
                    stringResource(R.string.upchord_drawer_top_picks)
                },
                style = typo.sectionTitle,
                color = Color.White,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                featuredApps.forEachIndexed { idx, app ->
                    UpchordHeroAppCard(
                        app = app,
                        accent = if (idx % 2 == 0) accent else Color(0xFFFF6D3B),
                        typo = typo,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) },
                    )
                }
            }
        }

        // Section Title for All Applications
        Text(
            text = if (sortByNewest) {
                stringResource(R.string.upchord_drawer_recent_section)
            } else {
                stringResource(R.string.upchord_drawer_all_section)
            },
            style = typo.sectionTitle,
            color = Color.White,
        )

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
                    style = typo.caption,
                    color = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }

            settings.drawerListMode -> {
                // UpChord Editorial List Design (distinct from stock Android launchers)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    visibleApps.forEach { app ->
                        UpchordEditorialAppRow(
                            app = app,
                            isPinned = app.packageName in settings.pinnedAppPackages,
                            accent = accent,
                            typo = typo,
                            onClick = { onLaunchApp(app) },
                            onMoreClick = { onLongPressApp(app) },
                        )
                    }
                }
            }

            else -> {
                // Liquid Glass Expressive Grid Mode
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .upchordLiquidGlass(shape = RoundedCornerShape(26.dp), isDark = true, opacity = 0.72f)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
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
                                    typo = typo,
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
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UpchordHeroAppCard(
    app: UpchordAppEntry,
    accent: Color,
    typo: UpchordTypographySet,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(152.dp)
            .height(176.dp)
            .upchordLiquidGlass(
                shape = RoundedCornerShape(24.dp),
                isDark = true,
                opacity = 0.76f,
            )
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.30f),
                        Color(0xFF101318).copy(alpha = 0.85f),
                    ),
                ),
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon.asImageBitmap(),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.GridView, contentDescription = null, tint = Color.White)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = app.category.name,
                    style = typo.microBadge,
                    color = Color.White.copy(alpha = 0.68f),
                    maxLines = 1,
                )
                Text(
                    text = app.label,
                    style = typo.itemTitle,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UpchordEditorialAppRow(
    app: UpchordAppEntry,
    isPinned: Boolean,
    accent: Color,
    typo: UpchordTypographySet,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .combinedClickable(onClick = onClick, onLongClick = onMoreClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon.asImageBitmap(),
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp)),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.White.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.GridView, contentDescription = null, tint = Color.White)
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = app.label,
                    style = typo.itemTitle,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (isPinned) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Text(
                text = app.category.name.lowercase(Locale.ROOT)
                    .replaceFirstChar { it.titlecase(Locale.getDefault()) },
                style = typo.caption,
                color = Color.White.copy(alpha = 0.58f),
                maxLines = 1,
            )
        }

        IconButton(onClick = onMoreClick, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.62f),
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun UpchordSpotlightPage(
    apps: List<UpchordAppEntry>,
    isLoading: Boolean,
    accent: Color,
    typo: UpchordTypographySet,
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
            style = typo.displayTitle,
            color = Color.White,
        )

        UpchordGlassSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = stringResource(R.string.upchord_spotlight_placeholder),
            accent = accent,
            typo = typo,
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
                        typo = typo,
                        onClick = onOpenUpchord,
                        modifier = Modifier.weight(1f),
                    )
                }
                HubActionChip(
                    icon = Icons.Rounded.AutoAwesome,
                    label = stringResource(R.string.upchord_spotlight_studio_chip),
                    accent = Color(0xFF7B9CFF),
                    typo = typo,
                    onClick = onOpenStudio,
                    modifier = Modifier.weight(1f),
                )
                HubActionChip(
                    icon = Icons.Rounded.Settings,
                    label = stringResource(R.string.upchord_spotlight_settings_chip),
                    accent = Color(0xFFA0A8B8),
                    typo = typo,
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
                .upchordLiquidGlass(shape = RoundedCornerShape(26.dp), isDark = true, opacity = 0.74f)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (normalizedQuery.isEmpty()) {
                    stringResource(R.string.upchord_spotlight_suggested_apps)
                } else {
                    stringResource(R.string.upchord_spotlight_apps_results)
                },
                style = typo.sectionTitle,
                color = Color.White.copy(alpha = 0.80f),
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
                    style = typo.caption,
                    color = Color.White.copy(alpha = 0.62f),
                )
            } else {
                filteredApps.forEach { app ->
                    UpchordEditorialAppRow(
                        app = app,
                        isPinned = false,
                        accent = accent,
                        typo = typo,
                        onClick = { onLaunchApp(app) },
                        onMoreClick = {
                            UpchordAppRepository.openAppInfo(context, app.packageName)
                            onDismiss()
                        },
                    )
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
                        typo = typo,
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
                    typo = typo,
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
    typo: UpchordTypographySet,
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
            style = typo.displayTitle,
            color = Color.White,
        )

        UpchordLiquidMiniPlayer(
            media = media,
            accent = accent,
            typo = typo,
            opacity = settings.liquidGlassDockOpacity,
            expanded = media.hasSession,
            onToggleExpand = onOpenUpchord,
            onTogglePlayPause = onTogglePlayPause,
            onSkipPrevious = onSkipPrevious,
            onSkipNext = onSkipNext,
            onOpenUpchord = onOpenUpchord,
        )

        // Expressive Font Style Selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .upchordLiquidGlass(shape = RoundedCornerShape(24.dp), isDark = true, opacity = 0.74f)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.upchord_font_style_title),
                style = typo.sectionTitle,
                color = Color.White.copy(alpha = 0.88f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    UpchordSettings.FONT_UPCHORD_EDITORIAL to R.string.upchord_font_editorial,
                    UpchordSettings.FONT_EDITORIAL_SERIF to R.string.upchord_font_serif,
                    UpchordSettings.FONT_TECHNO_MONO to R.string.upchord_font_mono,
                    UpchordSettings.FONT_M3E_EXPRESSIVE to R.string.upchord_font_m3e,
                ).forEach { (styleId, labelRes) ->
                    val selected = settings.fontStyle == styleId
                    val chipModifier = if (selected) {
                        Modifier.upchordGlassBubble(CircleShape)
                    } else {
                        Modifier.upchordLiquidGlass(shape = CircleShape, isDark = true, opacity = 0.56f)
                    }
                    Box(
                        modifier = chipModifier
                            .clickable { prefs.setFontStyle(styleId) }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = typo.chipLabel,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // M3E+ Theme Style Presets
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .upchordLiquidGlass(shape = RoundedCornerShape(24.dp), isDark = true, opacity = 0.74f)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.upchord_m3e_style_title),
                style = typo.sectionTitle,
                color = Color.White.copy(alpha = 0.88f),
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
                    val chipModifier = if (selected) {
                        Modifier.upchordGlassBubble(CircleShape)
                    } else {
                        Modifier.upchordLiquidGlass(shape = CircleShape, isDark = true, opacity = 0.56f)
                    }
                    Box(
                        modifier = chipModifier
                            .clickable { prefs.setExpressiveThemePreset(preset) }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = typo.chipLabel,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // System Control Center Tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HubActionChip(
                icon = Icons.Rounded.Wifi,
                label = "Wi-Fi",
                accent = Color(0xFF4FC3F7),
                typo = typo,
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
                typo = typo,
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
                typo = typo,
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
                typo = typo,
                onClick = {
                    onDismiss()
                    UpchordAppRepository.openSystemAction(context, Settings.ACTION_SOUND_SETTINGS)
                },
                modifier = Modifier.weight(1f),
            )
        }

        // Pure UpChord Quick Toggles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .upchordLiquidGlass(shape = RoundedCornerShape(24.dp), isDark = true, opacity = 0.74f)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            HubQuickSwitch(
                title = stringResource(R.string.upchord_hide_dock_title),
                checked = settings.hideLawnchairDock,
                accent = accent,
                typo = typo,
                onCheckedChange = prefs::setHideLawnchairDock,
            )
            HubQuickSwitch(
                title = stringResource(R.string.upchord_drawer_list_mode_title),
                checked = settings.drawerListMode,
                accent = accent,
                typo = typo,
                onCheckedChange = prefs::setDrawerListMode,
            )
            HubQuickSwitch(
                title = stringResource(R.string.upchord_island_enable_title),
                checked = settings.dynamicIslandEnabled,
                accent = accent,
                typo = typo,
                onCheckedChange = prefs::setDynamicIslandEnabled,
            )
            HubQuickSwitch(
                title = stringResource(R.string.upchord_ambient_glow_title),
                checked = settings.ambientGlowEnabled,
                accent = accent,
                typo = typo,
                onCheckedChange = prefs::setAmbientGlowEnabled,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HubActionChip(
                icon = Icons.Rounded.AutoAwesome,
                label = stringResource(R.string.upchord_studio_label),
                accent = accent,
                typo = typo,
                onClick = onOpenStudio,
                modifier = Modifier.weight(1f),
            )
            if (!hasNotificationAccess) {
                HubActionChip(
                    icon = Icons.Rounded.NotificationsActive,
                    label = stringResource(R.string.upchord_grant_media_access),
                    accent = Color(0xFFFF8A65),
                    typo = typo,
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
    typo: UpchordTypographySet,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .upchordLiquidGlass(shape = CircleShape, isDark = true, opacity = 0.78f)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(19.dp),
        )
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = typo.caption.copy(fontSize = 14.sp),
                    color = Color.White.copy(alpha = 0.52f),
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
                textStyle = typo.itemTitle.copy(color = Color.White, fontWeight = FontWeight.Medium),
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
    typo: UpchordTypographySet,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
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
            style = typo.appLabel,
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
    typo: UpchordTypographySet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .upchordLiquidGlass(shape = RoundedCornerShape(18.dp), isDark = true, opacity = 0.74f)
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
            style = typo.chipLabel,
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
    typo: UpchordTypographySet,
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
            style = typo.itemTitle.copy(fontSize = 14.sp),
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
    typo: UpchordTypographySet,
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
                style = typo.itemTitle.copy(fontSize = 14.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = typo.caption,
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
    typo: UpchordTypographySet,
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
                style = typo.sectionTitle,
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
                typo = typo,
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
                typo = typo,
                onClick = onToggleHide,
            )
            ContextActionRow(
                icon = Icons.Rounded.Info,
                label = stringResource(R.string.upchord_action_app_info),
                accent = Color(0xFF64B5F6),
                typo = typo,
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
    typo: UpchordTypographySet,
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
            style = typo.itemTitle.copy(fontSize = 14.sp),
            color = Color.White,
        )
    }
}
