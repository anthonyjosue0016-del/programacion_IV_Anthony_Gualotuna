package com.ute.techdash.ui.media

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class ReproduccionService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private lateinit var reproductor: ExoPlayer

    override fun onCreate() {
        super.onCreate()

        val atributosAudio = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        reproductor = ExoPlayer.Builder(this)
            .setAudioAttributes(atributosAudio, /* handleAudioFocus= */ true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        mediaSession = MediaSession.Builder(this, reproductor)
            .build()
    }

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.run {
            reproductor.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
