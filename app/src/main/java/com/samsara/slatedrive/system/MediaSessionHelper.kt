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
            _playbackState.value = MediaPlaybackState(
                isAvailable = false,
                hasNotificationPermission = true
            )
        }
    }

    private fun updateFromController() {
        val controller = activeController
        if (controller == null) {
            _playbackState.value = MediaPlaybackState(
                isAvailable = false,
                hasNotificationPermission = true
            )
            return
        }

        val metadata = controller.metadata
        val pbState = controller.playbackState

        val isPlaying = pbState?.state == PlaybackState.STATE_PLAYING
        val position = pbState?.position ?: 0L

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
    }

    fun playPause() {
        val controller = activeController ?: return
        val pbState = controller.playbackState
        val isPlaying = pbState?.state == PlaybackState.STATE_PLAYING
        if (isPlaying) {
            controller.transportControls?.pause()
        } else {
            controller.transportControls?.play()
        }
    }

    fun skipToNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun skipToPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    fun seekTo(positionMs: Long) {
        activeController?.transportControls?.seekTo(positionMs)
    }
}
