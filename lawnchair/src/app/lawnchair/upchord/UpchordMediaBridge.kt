package app.lawnchair.upchord

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import com.android.launcher3.notification.NotificationListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UpchordMediaState(
    val hasSession: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val artwork: Bitmap? = null,
    val dominantColor: Int = 0xFFFA2D48.toInt(),
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val packageName: String = "",
    val hasNotificationAccess: Boolean = false,
) {
    val isUpchord: Boolean
        get() = packageName.startsWith("com.serdarkavri.upchord")
}

class UpchordMediaBridge(private val context: Context) {

    private val appContext = context.applicationContext
    private val mediaSessionManager =
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private val listenerComponent = ComponentName(appContext, NotificationListener::class.java)

    private val _state = MutableStateFlow(UpchordMediaState())
    val state: StateFlow<UpchordMediaState> = _state.asStateFlow()

    private var activeController: MediaController? = null
    private var started = false

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            bindBestController(controllers.orEmpty())
        }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishFromController(activeController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishFromController(activeController)
        }

        override fun onSessionDestroyed() {
            refresh()
        }
    }

    fun start() {
        if (started) {
            refresh()
            return
        }
        started = true
        refresh()
        try {
            mediaSessionManager?.addOnActiveSessionsChangedListener(
                sessionsChangedListener,
                listenerComponent,
            )
        } catch (_: SecurityException) {
            _state.value = UpchordMediaState(hasNotificationAccess = false)
        } catch (_: Exception) {
            // Keep graceful fallback state.
        }
    }

    fun refresh() {
        val hasAccess = isNotificationListenerEnabled(appContext)
        if (!hasAccess) {
            detachController()
            _state.value = UpchordMediaState(hasNotificationAccess = false)
            return
        }
        try {
            val controllers = mediaSessionManager?.getActiveSessions(listenerComponent).orEmpty()
            bindBestController(controllers)
        } catch (_: SecurityException) {
            detachController()
            _state.value = UpchordMediaState(hasNotificationAccess = false)
        } catch (_: Exception) {
            _state.value = _state.value.copy(hasNotificationAccess = hasAccess)
        }
    }

    fun stop() {
        if (!started) return
        started = false
        try {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        } catch (_: Exception) {
            // Ignore cleanup errors.
        }
        detachController()
    }

    fun togglePlayPause() {
        val controller = activeController ?: return
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (isPlaying) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    fun skipNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    fun openPlayerApp(launcherContext: Context) {
        val pkg = activeController?.packageName?.takeIf { it.isNotBlank() }
            ?: findInstalledUpchordPackage(launcherContext)
            ?: return
        val launchIntent = launcherContext.packageManager.getLaunchIntentForPackage(pkg) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { launcherContext.startActivity(launchIntent) }
    }

    private fun bindBestController(controllers: List<MediaController>) {
        val best = controllers.firstOrNull {
            it.packageName.startsWith("com.serdarkavri.upchord") &&
                it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.packageName.startsWith("com.serdarkavri.upchord")
        } ?: controllers.firstOrNull()

        if (best?.sessionToken != activeController?.sessionToken) {
            detachController()
            activeController = best
            best?.registerCallback(controllerCallback)
        }
        publishFromController(best)
    }

    private fun detachController() {
        runCatching { activeController?.unregisterCallback(controllerCallback) }
        activeController = null
    }

    private fun publishFromController(controller: MediaController?) {
        val hasAccess = isNotificationListenerEnabled(appContext)
        if (controller == null) {
            _state.value = UpchordMediaState(hasNotificationAccess = hasAccess)
            return
        }
        val metadata = controller.metadata
        val playback = controller.playbackState
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty()
        val art = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val position = playback?.position ?: 0L
        val isPlaying = playback?.state == PlaybackState.STATE_PLAYING

        _state.value = UpchordMediaState(
            hasSession = title.isNotBlank() || isPlaying,
            isPlaying = isPlaying,
            title = title,
            artist = artist,
            artwork = art,
            dominantColor = extractAccentColor(art),
            positionMs = position.coerceAtLeast(0L),
            durationMs = duration.coerceAtLeast(0L),
            packageName = controller.packageName.orEmpty(),
            hasNotificationAccess = hasAccess,
        )
    }

    private fun extractAccentColor(bitmap: Bitmap?): Int {
        if (bitmap == null || bitmap.width <= 0 || bitmap.height <= 0) {
            return 0xFFFA2D48.toInt()
        }
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L
        val stepX = (bitmap.width / 8).coerceAtLeast(1)
        val stepY = (bitmap.height / 8).coerceAtLeast(1)
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)
                val max = maxOf(r, g, b)
                val min = minOf(r, g, b)
                if (max - min >= 28 && max > 48) {
                    rSum += r
                    gSum += g
                    bSum += b
                    count++
                }
                x += stepX
            }
            y += stepY
        }
        if (count == 0L) return 0xFFFA2D48.toInt()
        return Color.rgb((rSum / count).toInt(), (gSum / count).toInt(), (bSum / count).toInt())
    }

    companion object {
        fun isNotificationListenerEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners",
            ).orEmpty()
            return enabled.contains(context.packageName)
        }

        fun openNotificationAccessSettings(context: Context) {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }

        fun findInstalledUpchordPackage(context: Context): String? {
            val candidates = listOf(
                "com.serdarkavri.upchord",
                "com.serdarkavri.upchord.debug",
            )
            return candidates.firstOrNull { pkg ->
                context.packageManager.getLaunchIntentForPackage(pkg) != null
            }
        }
    }
}
