package app.lawnchair.upchord

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UpchordSettings(
    val hideLawnchairDock: Boolean = true,
    val hideLawnchairSmartspace: Boolean = true,
    val liquidGlassDockEnabled: Boolean = true,
    val liquidGlassDockOpacity: Float = 0.74f,
    val liquidGlassDockCornerDp: Int = 28,
    val dynamicIslandEnabled: Boolean = true,
    val dynamicIslandVisibility: Int = VISIBILITY_WHEN_PLAYING,
    val dynamicIslandStyle: Int = STYLE_LIQUID_GLASS,
    val dynamicIslandTopOffsetDp: Int = 8,
    val ambientGlowEnabled: Boolean = true,
    val glassNavBarEnabled: Boolean = true,
    val glassNavBarBottomOffsetDp: Int = 10,
    val expressiveThemePreset: Int = THEME_M3E_LIQUID_GLASS,
    val fontStyle: Int = FONT_UPCHORD_EDITORIAL,
    val drawerListMode: Boolean = true,
    val drawerColumns: Int = 4,
    val pinnedAppPackages: Set<String> = emptySet(),
    val hiddenAppPackages: Set<String> = emptySet(),
    val showHiddenApps: Boolean = false,
) {
    companion object {
        const val VISIBILITY_ALWAYS = 0
        const val VISIBILITY_WHEN_PLAYING = 1
        const val VISIBILITY_OFF = 2

        const val STYLE_LIQUID_GLASS = 0
        const val STYLE_OBSIDIAN = 1
        const val STYLE_ADAPTIVE_ALBUM = 2

        const val THEME_M3E_LIQUID_GLASS = 0
        const val THEME_OBSIDIAN_PRO = 1
        const val THEME_UPCHORD_CRIMSON = 2
        const val THEME_ADAPTIVE_ALBUM = 3

        const val FONT_UPCHORD_EDITORIAL = 0
        const val FONT_EDITORIAL_SERIF = 1
        const val FONT_TECHNO_MONO = 2
        const val FONT_M3E_EXPRESSIVE = 3
    }
}

class UpchordPrefs private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<UpchordSettings> = _settings.asStateFlow()

    private fun readSettings(): UpchordSettings = UpchordSettings(
        hideLawnchairDock = prefs.getBoolean(KEY_HIDE_LAWNCHAIR_DOCK, true),
        hideLawnchairSmartspace = prefs.getBoolean(KEY_HIDE_LAWNCHAIR_SMARTSPACE, true),
        liquidGlassDockEnabled = prefs.getBoolean(KEY_DOCK_ENABLED, true),
        liquidGlassDockOpacity = prefs.getFloat(KEY_DOCK_OPACITY, 0.74f).coerceIn(0.25f, 0.95f),
        liquidGlassDockCornerDp = prefs.getInt(KEY_DOCK_CORNER_DP, 28).coerceIn(16, 36),
        dynamicIslandEnabled = prefs.getBoolean(KEY_ISLAND_ENABLED, true),
        dynamicIslandVisibility = prefs.getInt(
            KEY_ISLAND_VISIBILITY,
            UpchordSettings.VISIBILITY_WHEN_PLAYING,
        ).coerceIn(0, 2),
        dynamicIslandStyle = prefs.getInt(
            KEY_ISLAND_STYLE,
            UpchordSettings.STYLE_LIQUID_GLASS,
        ).coerceIn(0, 2),
        dynamicIslandTopOffsetDp = prefs.getInt(KEY_ISLAND_TOP_OFFSET_DP, 8).coerceIn(0, 48),
        ambientGlowEnabled = prefs.getBoolean(KEY_AMBIENT_GLOW, true),
        glassNavBarEnabled = prefs.getBoolean(KEY_NAV_BAR_ENABLED, true),
        glassNavBarBottomOffsetDp = prefs.getInt(KEY_NAV_BAR_BOTTOM_DP, 10).coerceIn(0, 64),
        expressiveThemePreset = prefs.getInt(
            KEY_THEME_PRESET,
            UpchordSettings.THEME_M3E_LIQUID_GLASS,
        ).coerceIn(0, 3),
        fontStyle = prefs.getInt(
            KEY_FONT_STYLE,
            UpchordSettings.FONT_UPCHORD_EDITORIAL,
        ).coerceIn(0, 3),
        drawerListMode = prefs.getBoolean(KEY_DRAWER_LIST_MODE, true),
        drawerColumns = prefs.getInt(KEY_DRAWER_COLUMNS, 4).coerceIn(4, 5),
        pinnedAppPackages = prefs.getStringSet(KEY_PINNED_APPS, emptySet()).orEmpty().toSet(),
        hiddenAppPackages = prefs.getStringSet(KEY_HIDDEN_APPS, emptySet()).orEmpty().toSet(),
        showHiddenApps = prefs.getBoolean(KEY_SHOW_HIDDEN_APPS, false),
    )

    private fun update(block: (UpchordSettings) -> UpchordSettings) {
        val updated = block(_settings.value)
        prefs.edit()
            .putBoolean(KEY_HIDE_LAWNCHAIR_DOCK, updated.hideLawnchairDock)
            .putBoolean(KEY_HIDE_LAWNCHAIR_SMARTSPACE, updated.hideLawnchairSmartspace)
            .putBoolean(KEY_DOCK_ENABLED, updated.liquidGlassDockEnabled)
            .putFloat(KEY_DOCK_OPACITY, updated.liquidGlassDockOpacity)
            .putInt(KEY_DOCK_CORNER_DP, updated.liquidGlassDockCornerDp)
            .putBoolean(KEY_ISLAND_ENABLED, updated.dynamicIslandEnabled)
            .putInt(KEY_ISLAND_VISIBILITY, updated.dynamicIslandVisibility)
            .putInt(KEY_ISLAND_STYLE, updated.dynamicIslandStyle)
            .putInt(KEY_ISLAND_TOP_OFFSET_DP, updated.dynamicIslandTopOffsetDp)
            .putBoolean(KEY_AMBIENT_GLOW, updated.ambientGlowEnabled)
            .putBoolean(KEY_NAV_BAR_ENABLED, updated.glassNavBarEnabled)
            .putInt(KEY_NAV_BAR_BOTTOM_DP, updated.glassNavBarBottomOffsetDp)
            .putInt(KEY_THEME_PRESET, updated.expressiveThemePreset)
            .putInt(KEY_FONT_STYLE, updated.fontStyle)
            .putBoolean(KEY_DRAWER_LIST_MODE, updated.drawerListMode)
            .putInt(KEY_DRAWER_COLUMNS, updated.drawerColumns)
            .putStringSet(KEY_PINNED_APPS, updated.pinnedAppPackages.toSet())
            .putStringSet(KEY_HIDDEN_APPS, updated.hiddenAppPackages.toSet())
            .putBoolean(KEY_SHOW_HIDDEN_APPS, updated.showHiddenApps)
            .apply()
        _settings.value = updated
    }

    fun setHideLawnchairDock(hide: Boolean) = update { it.copy(hideLawnchairDock = hide) }

    fun setHideLawnchairSmartspace(hide: Boolean) = update { it.copy(hideLawnchairSmartspace = hide) }

    fun setLiquidGlassDockEnabled(enabled: Boolean) = update { it.copy(liquidGlassDockEnabled = enabled) }

    fun setLiquidGlassDockOpacity(opacity: Float) = update {
        it.copy(liquidGlassDockOpacity = opacity.coerceIn(0.25f, 0.95f))
    }

    fun setLiquidGlassDockCornerDp(cornerDp: Int) = update {
        it.copy(liquidGlassDockCornerDp = cornerDp.coerceIn(16, 36))
    }

    fun setDynamicIslandEnabled(enabled: Boolean) = update { it.copy(dynamicIslandEnabled = enabled) }

    fun setDynamicIslandVisibility(mode: Int) = update {
        it.copy(dynamicIslandVisibility = mode.coerceIn(0, 2))
    }

    fun setDynamicIslandStyle(style: Int) = update {
        it.copy(dynamicIslandStyle = style.coerceIn(0, 2))
    }

    fun setDynamicIslandTopOffsetDp(offsetDp: Int) = update {
        it.copy(dynamicIslandTopOffsetDp = offsetDp.coerceIn(0, 48))
    }

    fun setAmbientGlowEnabled(enabled: Boolean) = update { it.copy(ambientGlowEnabled = enabled) }

    fun setGlassNavBarEnabled(enabled: Boolean) = update { it.copy(glassNavBarEnabled = enabled) }

    fun setGlassNavBarBottomOffsetDp(offsetDp: Int) = update {
        it.copy(glassNavBarBottomOffsetDp = offsetDp.coerceIn(0, 64))
    }

    fun setExpressiveThemePreset(preset: Int) = update {
        it.copy(expressiveThemePreset = preset.coerceIn(0, 3))
    }

    fun setFontStyle(style: Int) = update {
        it.copy(fontStyle = style.coerceIn(0, 3))
    }

    fun setDrawerListMode(listMode: Boolean) = update { it.copy(drawerListMode = listMode) }

    fun setDrawerColumns(columns: Int) = update {
        it.copy(drawerColumns = columns.coerceIn(4, 5))
    }

    fun togglePinnedApp(packageName: String) = update { current ->
        val next = current.pinnedAppPackages.toMutableSet()
        if (!next.add(packageName)) {
            next.remove(packageName)
        }
        current.copy(pinnedAppPackages = next)
    }

    fun toggleHiddenApp(packageName: String) = update { current ->
        val next = current.hiddenAppPackages.toMutableSet()
        if (!next.add(packageName)) {
            next.remove(packageName)
        }
        current.copy(hiddenAppPackages = next)
    }

    fun setShowHiddenApps(show: Boolean) = update { it.copy(showHiddenApps = show) }

    fun clearHiddenApps() = update { it.copy(hiddenAppPackages = emptySet(), showHiddenApps = false) }

    fun applyIos27Preset() = update { current ->
        current.copy(
            hideLawnchairDock = true,
            hideLawnchairSmartspace = true,
            liquidGlassDockEnabled = true,
            liquidGlassDockOpacity = 0.74f,
            liquidGlassDockCornerDp = 28,
            dynamicIslandEnabled = true,
            dynamicIslandVisibility = UpchordSettings.VISIBILITY_WHEN_PLAYING,
            dynamicIslandStyle = UpchordSettings.STYLE_LIQUID_GLASS,
            dynamicIslandTopOffsetDp = 8,
            ambientGlowEnabled = true,
            glassNavBarEnabled = true,
            glassNavBarBottomOffsetDp = 10,
            expressiveThemePreset = UpchordSettings.THEME_M3E_LIQUID_GLASS,
            fontStyle = UpchordSettings.FONT_UPCHORD_EDITORIAL,
            drawerListMode = true,
            drawerColumns = 4,
        )
    }

    companion object {
        private const val PREFS_NAME = "upchord_launcher_prefs"
        private const val KEY_HIDE_LAWNCHAIR_DOCK = "upchord_hide_lawnchair_dock"
        private const val KEY_HIDE_LAWNCHAIR_SMARTSPACE = "upchord_hide_lawnchair_smartspace"
        private const val KEY_DOCK_ENABLED = "upchord_dock_enabled"
        private const val KEY_DOCK_OPACITY = "upchord_dock_opacity"
        private const val KEY_DOCK_CORNER_DP = "upchord_dock_corner_dp"
        private const val KEY_ISLAND_ENABLED = "upchord_island_enabled"
        private const val KEY_ISLAND_VISIBILITY = "upchord_island_visibility"
        private const val KEY_ISLAND_STYLE = "upchord_island_style"
        private const val KEY_ISLAND_TOP_OFFSET_DP = "upchord_island_top_offset_dp"
        private const val KEY_AMBIENT_GLOW = "upchord_ambient_glow"
        private const val KEY_NAV_BAR_ENABLED = "upchord_nav_bar_enabled"
        private const val KEY_NAV_BAR_BOTTOM_DP = "upchord_nav_bar_bottom_dp"
        private const val KEY_THEME_PRESET = "upchord_theme_preset"
        private const val KEY_FONT_STYLE = "upchord_font_style"
        private const val KEY_DRAWER_LIST_MODE = "upchord_drawer_list_mode"
        private const val KEY_DRAWER_COLUMNS = "upchord_drawer_columns"
        private const val KEY_PINNED_APPS = "upchord_pinned_apps"
        private const val KEY_HIDDEN_APPS = "upchord_hidden_apps"
        private const val KEY_SHOW_HIDDEN_APPS = "upchord_show_hidden_apps"

        @Volatile
        private var instance: UpchordPrefs? = null

        fun getInstance(context: Context): UpchordPrefs = instance ?: synchronized(this) {
            instance ?: UpchordPrefs(context).also { instance = it }
        }
    }
}
