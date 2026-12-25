package app.lawnchair.upchord

import android.content.res.Configuration
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.lifecycleScope
import app.lawnchair.LawnchairLauncher
import com.android.launcher3.LauncherState
import com.android.launcher3.statemanager.StateManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Coordinates UpChord Launcher's iOS 27 Liquid Glass dock backdrop and
 * Dynamic Island media overlay inside [LawnchairLauncher].
 */
class UpchordLauncherController(
    private val launcher: LawnchairLauncher,
) {
    private val prefs = UpchordPrefs.getInstance(launcher)
    private val mediaBridge = UpchordMediaBridge(launcher)
    private val isHomeState = MutableStateFlow(true)
    private var islandOverlay: ComposeView? = null

    private val stateListener = object : StateManager.StateListener<LauncherState> {
        override fun onStateTransitionStart(toState: LauncherState) {
            isHomeState.value = toState == LauncherState.NORMAL
        }

        override fun onStateTransitionComplete(finalState: LauncherState) {
            isHomeState.value = finalState == LauncherState.NORMAL
        }
    }

    fun attach() {
        launcher.stateManager.addStateListener(stateListener)
        mediaBridge.start()
        attachDynamicIslandOverlay()

        prefs.settings
            .onEach { settings ->
                applyLiquidGlassDock(settings)
            }
            .launchIn(launcher.lifecycleScope)
    }

    fun onResume() {
        mediaBridge.refresh()
        applyLiquidGlassDock(prefs.settings.value)
        isHomeState.value = launcher.stateManager.state == LauncherState.NORMAL
    }

    fun onDestroy() {
        launcher.stateManager.removeStateListener(stateListener)
        mediaBridge.stop()
        islandOverlay?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
        }
        islandOverlay = null
    }

    private fun attachDynamicIslandOverlay() {
        val dragLayer = launcher.dragLayer ?: return
        if (islandOverlay != null) return

        val composeView = ComposeView(launcher).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            elevation = 24f
            setContent {
                UpchordDynamicIslandHost(
                    settingsFlow = prefs.settings,
                    mediaStateFlow = mediaBridge.state,
                    isHomeStateFlow = isHomeState,
                    onTogglePlayPause = mediaBridge::togglePlayPause,
                    onSkipPrevious = mediaBridge::skipPrevious,
                    onSkipNext = mediaBridge::skipNext,
                    onOpenPlayer = { mediaBridge.openPlayerApp(launcher) },
                )
            }
        }

        val params = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL,
        )
        dragLayer.addView(composeView, params)
        islandOverlay = composeView
    }

    private fun applyLiquidGlassDock(settings: UpchordSettings) {
        val hotseat = launcher.hotseat ?: return
        if (!settings.liquidGlassDockEnabled) {
            if (hotseat.background is UpchordDockDrawable) {
                hotseat.background = null
            }
            return
        }

        val nightMask = launcher.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val isDark = nightMask == Configuration.UI_MODE_NIGHT_YES
        hotseat.background = UpchordDockDrawable(
            context = launcher,
            isDark = isDark,
            opacity = settings.liquidGlassDockOpacity,
            cornerDp = settings.liquidGlassDockCornerDp,
        )
    }
}
