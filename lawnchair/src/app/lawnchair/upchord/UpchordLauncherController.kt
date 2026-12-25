package app.lawnchair.upchord

import android.content.res.Configuration
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.lifecycleScope
import app.lawnchair.LawnchairLauncher
import app.lawnchair.ui.preferences.PreferenceActivity
import app.lawnchair.ui.preferences.navigation.UpchordStudio
import com.android.launcher3.LauncherState
import com.android.launcher3.statemanager.StateManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Coordinates UpChord Launcher's Pure UpChord Liquid Glass top command shell,
 * integrated Dynamic Island / MiniPlayer, App Drawer, Spotlight, Hub, and
 * suppression of stock Lawnchair dock/Smartspace chrome.
 */
class UpchordLauncherController(
    private val launcher: LawnchairLauncher,
) {
    private val prefs = UpchordPrefs.getInstance(launcher)
    private val mediaBridge = UpchordMediaBridge(launcher)
    private val isHomeState = MutableStateFlow(true)
    private var experienceOverlay: ComposeView? = null

    private val stateListener = object : StateManager.StateListener<LauncherState> {
        override fun onStateTransitionStart(toState: LauncherState) {
            isHomeState.value = toState == LauncherState.NORMAL
        }

        override fun onStateTransitionComplete(finalState: LauncherState) {
            isHomeState.value = finalState == LauncherState.NORMAL
            if (finalState == LauncherState.NORMAL) {
                applyPureUpchordChrome(prefs.settings.value)
            }
        }
    }

    fun attach() {
        launcher.stateManager.addStateListener(stateListener)
        mediaBridge.start()
        attachExperienceOverlay()

        prefs.settings
            .onEach { settings ->
                applyPureUpchordChrome(settings)
            }
            .launchIn(launcher.lifecycleScope)
    }

    fun onResume() {
        mediaBridge.refresh()
        applyPureUpchordChrome(prefs.settings.value)
        isHomeState.value = launcher.stateManager.state == LauncherState.NORMAL
    }

    fun onDestroy() {
        launcher.stateManager.removeStateListener(stateListener)
        mediaBridge.stop()
        experienceOverlay?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
        }
        experienceOverlay = null
    }

    private fun attachExperienceOverlay() {
        val dragLayer = launcher.dragLayer ?: return
        if (experienceOverlay != null) return

        val composeView = ComposeView(launcher).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            elevation = 24f
            setContent {
                UpchordExperienceHost(
                    prefs = prefs,
                    mediaStateFlow = mediaBridge.state,
                    isHomeStateFlow = isHomeState,
                    onTogglePlayPause = mediaBridge::togglePlayPause,
                    onSkipPrevious = mediaBridge::skipPrevious,
                    onSkipNext = mediaBridge::skipNext,
                    onOpenUpchord = { mediaBridge.openPlayerApp(launcher) },
                    onOpenStudio = {
                        runCatching {
                            launcher.startActivity(
                                PreferenceActivity.createIntent(launcher, UpchordStudio),
                            )
                        }
                    },
                )
            }
        }

        val params = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL,
        )
        dragLayer.addView(composeView, params)
        experienceOverlay = composeView
    }

    private fun applyPureUpchordChrome(settings: UpchordSettings) {
        val hotseat = launcher.hotseat
        if (hotseat != null) {
            if (settings.hideLawnchairDock) {
                hotseat.visibility = View.GONE
                hotseat.alpha = 0f
                hotseat.isEnabled = false
                if (hotseat.background is UpchordDockDrawable) {
                    hotseat.background = null
                }
            } else {
                hotseat.visibility = View.VISIBLE
                hotseat.alpha = 1f
                hotseat.isEnabled = true
                if (!settings.liquidGlassDockEnabled) {
                    if (hotseat.background is UpchordDockDrawable) {
                        hotseat.background = null
                    }
                } else {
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
        }

        val workspace = launcher.workspace
        if (workspace != null) {
            toggleSmartspaceViews(workspace, hide = settings.hideLawnchairSmartspace)
        }
    }

    private fun toggleSmartspaceViews(root: View, hide: Boolean) {
        val name = root.javaClass.simpleName
        if (name.contains("Smartspace", ignoreCase = true)) {
            root.visibility = if (hide) View.GONE else View.VISIBLE
            return
        }
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                toggleSmartspaceViews(root.getChildAt(i), hide)
            }
        }
    }
}
