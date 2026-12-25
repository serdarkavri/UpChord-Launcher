package app.lawnchair.upchord

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UpchordSettings(
    val liquidGlassDockEnabled: Boolean = true,
    val liquidGlassDockOpacity: Float = 0.72f,
    val liquidGlassDockCornerDp: Int = 28,
    val dynamicIslandEnabled: Boolean = true,
    val dynamicIslandVisibility: Int = VISIBILITY_WHEN_PLAYING,
    val dynamicIslandStyle: Int = STYLE_LIQUID_GLASS,
    val ambientGlowEnabled: Boolean = true,
) {
    companion object {
        const val VISIBILITY_ALWAYS = 0
        const val VISIBILITY_WHEN_PLAYING = 1
        const val VISIBILITY_OFF = 2

        const val STYLE_LIQUID_GLASS = 0
        const val STYLE_OBSIDIAN = 1
        const val STYLE_ADAPTIVE_ALBUM = 2
    }
}

class UpchordPrefs private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<UpchordSettings> = _settings.asStateFlow()

    private fun readSettings(): UpchordSettings = UpchordSettings(
        liquidGlassDockEnabled = prefs.getBoolean(KEY_DOCK_ENABLED, true),
        liquidGlassDockOpacity = prefs.getFloat(KEY_DOCK_OPACITY, 0.72f).coerceIn(0.25f, 0.95f),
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
        ambientGlowEnabled = prefs.getBoolean(KEY_AMBIENT_GLOW, true),
    )

    private fun update(block: (UpchordSettings) -> UpchordSettings) {
        val updated = block(_settings.value)
        prefs.edit()
            .putBoolean(KEY_DOCK_ENABLED, updated.liquidGlassDockEnabled)
            .putFloat(KEY_DOCK_OPACITY, updated.liquidGlassDockOpacity)
            .putInt(KEY_DOCK_CORNER_DP, updated.liquidGlassDockCornerDp)
            .putBoolean(KEY_ISLAND_ENABLED, updated.dynamicIslandEnabled)
            .putInt(KEY_ISLAND_VISIBILITY, updated.dynamicIslandVisibility)
            .putInt(KEY_ISLAND_STYLE, updated.dynamicIslandStyle)
            .putBoolean(KEY_AMBIENT_GLOW, updated.ambientGlowEnabled)
            .apply()
        _settings.value = updated
    }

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

    fun setAmbientGlowEnabled(enabled: Boolean) = update { it.copy(ambientGlowEnabled = enabled) }

    fun applyIos27Preset() = update {
        UpchordSettings(
            liquidGlassDockEnabled = true,
            liquidGlassDockOpacity = 0.72f,
            liquidGlassDockCornerDp = 28,
            dynamicIslandEnabled = true,
            dynamicIslandVisibility = UpchordSettings.VISIBILITY_ALWAYS,
            dynamicIslandStyle = UpchordSettings.STYLE_LIQUID_GLASS,
            ambientGlowEnabled = true,
        )
    }

    companion object {
        private const val PREFS_NAME = "upchord_launcher_prefs"
        private const val KEY_DOCK_ENABLED = "upchord_dock_enabled"
        private const val KEY_DOCK_OPACITY = "upchord_dock_opacity"
        private const val KEY_DOCK_CORNER_DP = "upchord_dock_corner_dp"
        private const val KEY_ISLAND_ENABLED = "upchord_island_enabled"
        private const val KEY_ISLAND_VISIBILITY = "upchord_island_visibility"
        private const val KEY_ISLAND_STYLE = "upchord_island_style"
        private const val KEY_AMBIENT_GLOW = "upchord_ambient_glow"

        @Volatile
        private var instance: UpchordPrefs? = null

        fun getInstance(context: Context): UpchordPrefs = instance ?: synchronized(this) {
            instance ?: UpchordPrefs(context).also { instance = it }
        }
    }
}
