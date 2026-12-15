package com.m3widgetstudio.app.data.system

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.view.KeyEvent
import com.m3widgetstudio.app.domain.model.MediaSnapshot

class M3MediaNotificationListener : NotificationListenerService()

class MediaSystemProvider(private val context: Context) {

    private val componentName by lazy {
        ComponentName(context, M3MediaNotificationListener::class.java)
    }

    fun hasNotificationAccess(): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
        return flat.contains(componentName.flattenToString()) || flat.contains(componentName.packageName)
    }

    fun openNotificationListenerSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun getCurrentMedia(): MediaSnapshot {
        val hasPerm = hasNotificationAccess()
        if (!hasPerm) {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val active = am?.isMusicActive == true
            return MediaSnapshot(
                hasNotificationAccess = false,
                isPlaying = active,
                title = if (active) "Audio Playing" else "No Active Media",
                artist = "Grant Notification Access for track info"
            )
        }
        val controller = primaryController() ?: return MediaSnapshot(
            hasNotificationAccess = true,
            isPlaying = false,
            title = "Nothing Playing",
            artist = "Play audio in Spotify, YT Music, etc."
        )
        val meta = controller.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Unknown Track"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: "Unknown Artist"
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        return MediaSnapshot(true, playing, title, artist, controller.packageName)
    }

    fun togglePlayPause() {
        val controller = if (hasNotificationAccess()) primaryController() else null
        if (controller != null) {
            val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
            if (playing) controller.transportControls.pause() else controller.transportControls.play()
        } else {
            dispatchKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
    }

    fun skipNext() {
        val controller = if (hasNotificationAccess()) primaryController() else null
        if (controller != null) controller.transportControls.skipToNext() else dispatchKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    fun skipPrevious() {
        val controller = if (hasNotificationAccess()) primaryController() else null
        if (controller != null) controller.transportControls.skipToPrevious() else dispatchKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }

    private fun primaryController(): MediaController? = runCatching {
        val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
        val list = msm.getActiveSessions(componentName)
        list.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING } ?: list.firstOrNull()
    }.getOrNull()

    private fun dispatchKey(code: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }
}
