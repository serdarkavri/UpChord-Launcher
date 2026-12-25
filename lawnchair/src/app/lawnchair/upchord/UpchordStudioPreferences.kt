package app.lawnchair.upchord

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.lawnchair.ui.preferences.LocalIsExpandedScreen
import app.lawnchair.ui.preferences.components.layout.PreferenceGroup
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import com.android.launcher3.R
import kotlin.math.roundToInt

@Composable
fun UpchordStudioPreferences(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember(context) { UpchordPrefs.getInstance(context) }
    val settings by prefs.settings.collectAsState()
    val hasNotificationAccess = UpchordMediaBridge.isNotificationListenerEnabled(context)
    val upchordPkg = remember(context) { UpchordMediaBridge.findInstalledUpchordPackage(context) }

    PreferenceLayout(
        label = stringResource(R.string.upchord_studio_label),
        backArrowVisible = !LocalIsExpandedScreen.current,
        modifier = modifier,
    ) {
        // Hero Liquid Glass Preview Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF191926),
                            Color(0xFF2B1320),
                            Color(0xFF101018),
                        ),
                    ),
                )
                .padding(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(UpchordDesignTokens.AccentRed.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = UpchordDesignTokens.AccentRed,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.upchord_studio_hero_title),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.upchord_studio_hero_subtitle),
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp,
                        )
                    }
                }

                Button(
                    onClick = { prefs.applyIos27Preset() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UpchordDesignTokens.AccentRed,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.upchord_apply_ios27_preset))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        PreferenceGroup(heading = stringResource(R.string.upchord_dock_section)) {
            UpchordToggleRow(
                title = stringResource(R.string.upchord_glass_dock_title),
                subtitle = stringResource(R.string.upchord_glass_dock_desc),
                checked = settings.liquidGlassDockEnabled,
                onCheckedChange = prefs::setLiquidGlassDockEnabled,
            )

            if (settings.liquidGlassDockEnabled) {
                UpchordSliderRow(
                    title = stringResource(R.string.upchord_glass_opacity_title),
                    valueLabel = "${(settings.liquidGlassDockOpacity * 100).roundToInt()}%",
                    value = settings.liquidGlassDockOpacity,
                    valueRange = 0.25f..0.95f,
                    onValueChange = prefs::setLiquidGlassDockOpacity,
                )

                UpchordSliderRow(
                    title = stringResource(R.string.upchord_glass_corner_title),
                    valueLabel = "${settings.liquidGlassDockCornerDp} dp",
                    value = settings.liquidGlassDockCornerDp.toFloat(),
                    valueRange = 16f..36f,
                    onValueChange = { prefs.setLiquidGlassDockCornerDp(it.roundToInt()) },
                )
            }
        }

        PreferenceGroup(heading = stringResource(R.string.upchord_island_section)) {
            UpchordToggleRow(
                title = stringResource(R.string.upchord_island_enable_title),
                subtitle = stringResource(R.string.upchord_island_enable_desc),
                checked = settings.dynamicIslandEnabled,
                onCheckedChange = prefs::setDynamicIslandEnabled,
            )

            if (settings.dynamicIslandEnabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.upchord_island_visibility_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FilterChip(
                            selected = settings.dynamicIslandVisibility == UpchordSettings.VISIBILITY_ALWAYS,
                            onClick = { prefs.setDynamicIslandVisibility(UpchordSettings.VISIBILITY_ALWAYS) },
                            label = { Text(stringResource(R.string.upchord_island_vis_always)) },
                        )
                        FilterChip(
                            selected = settings.dynamicIslandVisibility == UpchordSettings.VISIBILITY_WHEN_PLAYING,
                            onClick = { prefs.setDynamicIslandVisibility(UpchordSettings.VISIBILITY_WHEN_PLAYING) },
                            label = { Text(stringResource(R.string.upchord_island_vis_playing)) },
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.upchord_island_style_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FilterChip(
                            selected = settings.dynamicIslandStyle == UpchordSettings.STYLE_LIQUID_GLASS,
                            onClick = { prefs.setDynamicIslandStyle(UpchordSettings.STYLE_LIQUID_GLASS) },
                            label = { Text(stringResource(R.string.upchord_style_liquid_glass)) },
                        )
                        FilterChip(
                            selected = settings.dynamicIslandStyle == UpchordSettings.STYLE_OBSIDIAN,
                            onClick = { prefs.setDynamicIslandStyle(UpchordSettings.STYLE_OBSIDIAN) },
                            label = { Text(stringResource(R.string.upchord_style_obsidian)) },
                        )
                        FilterChip(
                            selected = settings.dynamicIslandStyle == UpchordSettings.STYLE_ADAPTIVE_ALBUM,
                            onClick = { prefs.setDynamicIslandStyle(UpchordSettings.STYLE_ADAPTIVE_ALBUM) },
                            label = { Text(stringResource(R.string.upchord_style_adaptive)) },
                        )
                    }
                }

                UpchordToggleRow(
                    title = stringResource(R.string.upchord_ambient_glow_title),
                    subtitle = stringResource(R.string.upchord_ambient_glow_desc),
                    checked = settings.ambientGlowEnabled,
                    onCheckedChange = prefs::setAmbientGlowEnabled,
                )

                UpchordSliderRow(
                    title = stringResource(R.string.upchord_island_top_offset_title),
                    valueLabel = "${settings.dynamicIslandTopOffsetDp} dp",
                    value = settings.dynamicIslandTopOffsetDp.toFloat(),
                    valueRange = 0f..48f,
                    onValueChange = { prefs.setDynamicIslandTopOffsetDp(it.roundToInt()) },
                )
            }
        }

        PreferenceGroup(heading = stringResource(R.string.upchord_design_section)) {
            UpchordToggleRow(
                title = stringResource(R.string.upchord_hide_dock_title),
                subtitle = stringResource(R.string.upchord_hide_dock_desc),
                checked = settings.hideLawnchairDock,
                onCheckedChange = prefs::setHideLawnchairDock,
            )

            UpchordToggleRow(
                title = stringResource(R.string.upchord_hide_smartspace_title),
                subtitle = stringResource(R.string.upchord_hide_smartspace_desc),
                checked = settings.hideLawnchairSmartspace,
                onCheckedChange = prefs::setHideLawnchairSmartspace,
            )

            UpchordToggleRow(
                title = stringResource(R.string.upchord_drawer_list_mode_title),
                subtitle = stringResource(R.string.upchord_drawer_list_mode_desc),
                checked = settings.drawerListMode,
                onCheckedChange = prefs::setDrawerListMode,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.upchord_font_style_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    FilterChip(
                        selected = settings.fontStyle == UpchordSettings.FONT_UPCHORD_EDITORIAL,
                        onClick = { prefs.setFontStyle(UpchordSettings.FONT_UPCHORD_EDITORIAL) },
                        label = { Text(stringResource(R.string.upchord_font_editorial)) },
                    )
                    FilterChip(
                        selected = settings.fontStyle == UpchordSettings.FONT_EDITORIAL_SERIF,
                        onClick = { prefs.setFontStyle(UpchordSettings.FONT_EDITORIAL_SERIF) },
                        label = { Text(stringResource(R.string.upchord_font_serif)) },
                    )
                    FilterChip(
                        selected = settings.fontStyle == UpchordSettings.FONT_TECHNO_MONO,
                        onClick = { prefs.setFontStyle(UpchordSettings.FONT_TECHNO_MONO) },
                        label = { Text(stringResource(R.string.upchord_font_mono)) },
                    )
                    FilterChip(
                        selected = settings.fontStyle == UpchordSettings.FONT_M3E_EXPRESSIVE,
                        onClick = { prefs.setFontStyle(UpchordSettings.FONT_M3E_EXPRESSIVE) },
                        label = { Text(stringResource(R.string.upchord_font_m3e)) },
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.upchord_m3e_style_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    FilterChip(
                        selected = settings.expressiveThemePreset == UpchordSettings.THEME_M3E_LIQUID_GLASS,
                        onClick = { prefs.setExpressiveThemePreset(UpchordSettings.THEME_M3E_LIQUID_GLASS) },
                        label = { Text(stringResource(R.string.upchord_theme_m3e_glass)) },
                    )
                    FilterChip(
                        selected = settings.expressiveThemePreset == UpchordSettings.THEME_OBSIDIAN_PRO,
                        onClick = { prefs.setExpressiveThemePreset(UpchordSettings.THEME_OBSIDIAN_PRO) },
                        label = { Text(stringResource(R.string.upchord_theme_obsidian)) },
                    )
                    FilterChip(
                        selected = settings.expressiveThemePreset == UpchordSettings.THEME_UPCHORD_CRIMSON,
                        onClick = { prefs.setExpressiveThemePreset(UpchordSettings.THEME_UPCHORD_CRIMSON) },
                        label = { Text(stringResource(R.string.upchord_theme_crimson)) },
                    )
                    FilterChip(
                        selected = settings.expressiveThemePreset == UpchordSettings.THEME_ADAPTIVE_ALBUM,
                        onClick = { prefs.setExpressiveThemePreset(UpchordSettings.THEME_ADAPTIVE_ALBUM) },
                        label = { Text(stringResource(R.string.upchord_theme_adaptive)) },
                    )
                }
            }

            UpchordToggleRow(
                title = stringResource(R.string.upchord_navbar_enable_title),
                subtitle = stringResource(R.string.upchord_navbar_enable_desc),
                checked = settings.glassNavBarEnabled,
                onCheckedChange = prefs::setGlassNavBarEnabled,
            )

            if (settings.glassNavBarEnabled) {
                UpchordSliderRow(
                    title = stringResource(R.string.upchord_navbar_offset_title),
                    valueLabel = "${settings.glassNavBarBottomOffsetDp} dp",
                    value = settings.glassNavBarBottomOffsetDp.toFloat(),
                    valueRange = 0f..64f,
                    onValueChange = { prefs.setGlassNavBarBottomOffsetDp(it.roundToInt()) },
                )
            }

            UpchordToggleRow(
                title = stringResource(R.string.upchord_drawer_5col_title),
                subtitle = stringResource(R.string.upchord_drawer_5col_desc),
                checked = settings.drawerColumns == 5,
                onCheckedChange = { prefs.setDrawerColumns(if (it) 5 else 4) },
            )

            if (settings.hiddenAppPackages.isNotEmpty()) {
                UpchordToggleRow(
                    title = stringResource(R.string.upchord_show_hidden_apps_title),
                    subtitle = stringResource(R.string.upchord_show_hidden_apps_desc),
                    checked = settings.showHiddenApps,
                    onCheckedChange = prefs::setShowHiddenApps,
                )
                OutlinedButton(
                    onClick = { prefs.clearHiddenApps() },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(text = stringResource(R.string.upchord_unhide_all_apps))
                }
            }
        }

        PreferenceGroup(heading = stringResource(R.string.upchord_media_bridge_section)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (hasNotificationAccess) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            UpchordDesignTokens.AccentRed
                        },
                    )
                    Text(
                        text = if (hasNotificationAccess) {
                            stringResource(R.string.upchord_media_access_granted)
                        } else {
                            stringResource(R.string.upchord_media_access_needed)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                if (!hasNotificationAccess) {
                    Button(
                        onClick = { UpchordMediaBridge.openNotificationAccessSettings(context) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.upchord_grant_media_access))
                    }
                }

                if (upchordPkg != null) {
                    OutlinedButton(
                        onClick = {
                            context.packageManager.getLaunchIntentForPackage(upchordPkg)?.let {
                                context.startActivity(it)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(text = stringResource(R.string.upchord_open_music_app))
                    }
                }
            }
        }
    }
}

@Composable
private fun UpchordToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun UpchordSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
        )
    }
}
