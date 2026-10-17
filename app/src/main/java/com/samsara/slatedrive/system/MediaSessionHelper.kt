package com.samsara.slatedrive.system

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.samsara.slatedrive.data.model.MediaPlaybackState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaNotificationListenerService : NotificationListenerService() {

    companion object {
        var isServiceConnected = false
        var instance: MediaNotificationListenerService? = null
        var onNotificationPostedListener: ((android.service.notification.StatusBarNotification) -> Unit)? = null
        var onNotificationRemovedListener: ((android.service.notification.StatusBarNotification) -> Unit)? = null
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        isServiceConnected = true
        instance = this
        Log.d("MediaListenerService", "NotificationListenerService connected")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        isServiceConnected = false
        instance = null
        Log.d("MediaListenerService", "NotificationListenerService disconnected")
    }

    override fun onNotificationPosted(sbn: android.service.notification.StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn?.let { onNotificationPostedListener?.invoke(it) }
    }

    override fun onNotificationRemoved(sbn: android.service.notification.StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        sbn?.let { onNotificationRemovedListener?.invoke(it) }
    }
}

class MediaSessionHelper(private val context: Context) {

    private val tag = "MediaSessionHelper"

    private val _playbackState = MutableStateFlow(MediaPlaybackState())
    val playbackState: StateFlow<MediaPlaybackState> = _playbackState.asStateFlow()

    private val mediaSessionManager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private var activeController: MediaController? = null
    private var sessionListener: MediaSessionManager.OnActiveSessionsChangedListener? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            updateFromController()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            updateFromController()
        }

        override fun onSessionDestroyed() {
            activeController = null
            findAndAttachController()
        }
    }

    fun isNotificationAccessGranted(): Boolean {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        return enabledPackages.contains(context.packageName)
    }

    fun openNotificationAccessSettings() {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(tag, "Failed to open notification settings: ${e.message}")
        }
    }

    fun start() {
        refresh()
    }

    fun refresh() {
        val hasPermission = isNotificationAccessGranted()
        if (!hasPermission) {
            _playbackState.value = MediaPlaybackState(
                isAvailable = false,
                hasNotificationPermission = false
            )
            return
        }

        findAndAttachController()
    }

    fun stop() {
        mainHandler.removeCallbacks(positionTickerRunnable)
        try {
            activeController?.unregisterCallback(controllerCallback)
            activeController = null
            sessionListener?.let {
                mediaSessionManager?.removeOnActiveSessionsChangedListener(it)
                sessionListener = null
            }
        } catch (e: Exception) {
            Log.w(tag, "Error stopping media session listener: ${e.message}")
        }
    }

    private val positionTickerRunnable = object : Runnable {
        override fun run() {
            val controller = activeController
            val pbState = controller?.playbackState
            if (pbState != null && pbState.state == PlaybackState.STATE_PLAYING) {
                val estimatedPos = computeEstimatedPosition(pbState)
                val dur = _playbackState.value.durationMs
                val clamped = if (dur > 0) estimatedPos.coerceIn(0L, dur) else estimatedPos.coerceAtLeast(0L)
                _playbackState.value = _playbackState.value.copy(positionMs = clamped)
                mainHandler.postDelayed(this, 500L)
            }
        }
    }

    private fun computeEstimatedPosition(pbState: PlaybackState?): Long {
        if (pbState == null) return 0L
        val basePos = pbState.position
        if (pbState.state == PlaybackState.STATE_PLAYING && pbState.playbackSpeed > 0f) {
            val updateTime = pbState.lastPositionUpdateTime
            val now = android.os.SystemClock.elapsedRealtime()
            if (updateTime > 0L) {
                val elapsed = now - updateTime
                return basePos + (elapsed * pbState.playbackSpeed).toLong()
            }
        }
        return basePos
    }

    private fun findAndAttachController() {
        val hasPermission = isNotificationAccessGranted()
        if (!hasPermission || mediaSessionManager == null) {
            _playbackState.value = MediaPlaybackState(
                isAvailable = false,
                hasNotificationPermission = hasPermission
            )
            return
        }

        try {
            val component = ComponentName(context, MediaNotificationListenerService::class.java)
            val controllers = mediaSessionManager.getActiveSessions(component)

            if (sessionListener == null) {
                sessionListener = MediaSessionManager.OnActiveSessionsChangedListener { updatedList ->
                    mainHandler.post {
                        attachTopController(updatedList)
                    }
                }
                mediaSessionManager.addOnActiveSessionsChangedListener(sessionListener!!, component)
            }

            attachTopController(controllers)
        } catch (e: SecurityException) {
            Log.w(tag, "SecurityException getting active sessions: ${e.message}")
            _playbackState.value = MediaPlaybackState(
                isAvailable = false,
                hasNotificationPermission = false
            )
        } catch (e: Exception) {
            Log.e(tag, "Error accessing media sessions: ${e.message}")
            _playbackState.value = MediaPlaybackState(
                isAvailable = false,
                hasNotificationPermission = true
            )
        }
    }

    private fun attachTopController(controllers: List<MediaController>?) {
        activeController?.unregisterCallback(controllerCallback)
        activeController = null

        val controller = controllers?.firstOrNull()
        if (controller != null) {
            activeController = controller
            controller.registerCallback(controllerCallback)
            updateFromController()
        } else {
            mainHandler.removeCallbacks(positionTickerRunnable)
            _playbackState.value = MediaPlaybackState(
                isAvailable = false,
                hasNotificationPermission = true
            )
        }
    }

    private fun updateFromController() {
        val controller = activeController
        if (controller == null) {
            mainHandler.removeCallbacks(positionTickerRunnable)
            _playbackState.value = MediaPlaybackState(
                isAvailable = false,
                hasNotificationPermission = true
            )
            return
        }

        val metadata = controller.metadata
        val pbState = controller.playbackState

        val isPlaying = pbState?.state == PlaybackState.STATE_PLAYING
        val position = computeEstimatedPosition(pbState)

        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_AUTHOR)
            ?: ""
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L

        val artwork = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)

        val pkgName = controller.packageName ?: ""
        val appName = try {
            val appInfo = context.packageManager.getApplicationInfo(pkgName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            pkgName
        }

        val isAvailable = title.isNotBlank() || isPlaying

        _playbackState.value = MediaPlaybackState(
            title = if (title.isBlank()) "Unknown Track" else title,
            artist = artist,
            album = album,
            packageName = pkgName,
            appName = appName,
            isPlaying = isPlaying,
            positionMs = position,
            durationMs = duration,
            artwork = artwork,
            isAvailable = isAvailable,
            hasNotificationPermission = true
        )

        mainHandler.removeCallbacks(positionTickerRunnable)
        if (isPlaying) {
            mainHandler.postDelayed(positionTickerRunnable, 500L)
        }
    }

    fun playPause() {
        val controller = activeController ?: return
        val pbState = controller.playbackState
        val isPlaying = pbState?.state == PlaybackState.STATE_PLAYING
        if (isPlaying) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    fun pause() {
        activeController?.transportControls?.pause()
    }

    fun play() {
        activeController?.transportControls?.play()
    }

    fun skipToNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun skipToPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    fun seekTo(positionMs: Long) {
        mainHandler.removeCallbacks(positionTickerRunnable)
        activeController?.transportControls?.seekTo(positionMs)
        _playbackState.value = _playbackState.value.copy(positionMs = positionMs)
        if (_playbackState.value.isPlaying) {
            mainHandler.postDelayed(positionTickerRunnable, 500L)
        }
    }
}
