package com.zk.app.eye.care.android.utils

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Bundle
import android.util.Log
import androidx.core.app.NotificationCompat
import com.zk.app.eye.care.android.service.VideoTimeManager
import com.zk.app.eye.care.android.utils.Logger
import com.zk.app.eye.care.android.utils.CrashReporter

class VideoController(private val context: Context) {
    private val logger = Logger(javaClass.simpleName)
    private val crashReporter = CrashReporter()
    private val mediaSessionManager: MediaSessionManager
    private val mediaSession: MediaSession
    private val mediaController: MediaController
    private val callback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            when (state?.state) {
                PlaybackState.STATE_PLAYING -> {
                    VideoTimeManager.onVideoPlaying()
                }
                PlaybackState.STATE_PAUSED -> {
                    VideoTimeManager.onVideoPaused()
                }
                PlaybackState.STATE_STOPPED -> {
                    VideoTimeManager.onVideoStopped()
                }
            }
        }
    }

    init {
        try {
            mediaSessionManager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            mediaSession = MediaSession(context, "VideoController")
            mediaController = MediaController(context, mediaSession.sessionToken)
            mediaController.registerCallback(callback)
            
            // Set up media session
            mediaSession.setFlags(
                MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or
                MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS
            )
            
            // Set up playback state
            mediaSession.setPlaybackState(
                PlaybackState.Builder()
                    .setState(PlaybackState.STATE_STOPPED, 0L, 1f)
                    .build()
            )
            
            // Set up metadata
            mediaSession.setMetadata(
                android.media.session.MediaMetadata.Builder()
                    .putString(android.media.session.MediaMetadata.METADATA_KEY_TITLE, "Video")
                    .putString(android.media.session.MediaMetadata.METADATA_KEY_ARTIST, "Video Player")
                    .build()
            )
        } catch (e: Exception) {
            crashReporter.report(e)
            logger.error("Failed to initialize media session: ${e.message}")
        }
    }

    fun play() {
        try {
            mediaSession.setPlaybackState(
                PlaybackState.Builder()
                    .setState(PlaybackState.STATE_PLAYING, 0L, 1f)
                    .build()
            )
        } catch (e: Exception) {
            crashReporter.report(e)
            logger.error("Failed to play: ${e.message}")
        }
    }

    fun pause() {
        try {
            mediaSession.setPlaybackState(
                PlaybackState.Builder()
                    .setState(PlaybackState.STATE_PAUSED, 0L, 1f)
                    .build()
            )
        } catch (e: Exception) {
            crashReporter.report(e)
            logger.error("Failed to pause: ${e.message}")
        }
    }

    fun stop() {
        try {
            mediaSession.setPlaybackState(
                PlaybackState.Builder()
                    .setState(PlaybackState.STATE_STOPPED, 0L, 1f)
                    .build()
            )
            mediaSession.release()
        } catch (e: Exception) {
            crashReporter.report(e)
            logger.error("Failed to stop: ${e.message}")
        }
    }

    fun updateMetadata(title: String, artist: String) {
        try {
            mediaSession.setMetadata(
                android.media.session.MediaMetadata.Builder()
                    .putString(android.media.session.MediaMetadata.METADATA_KEY_TITLE, title)
                    .putString(android.media.session.MediaMetadata.METADATA_KEY_ARTIST, artist)
                    .build()
            )
        } catch (e: Exception) {
            crashReporter.report(e)
            logger.error("Failed to update metadata: ${e.message}")
        }
    }

    fun release() {
        try {
            mediaController.unregisterCallback(callback)
            mediaSession.release()
        } catch (e: Exception) {
            crashReporter.report(e)
            logger.error("Failed to release: ${e.message}")
        }
    }
}
