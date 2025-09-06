package com.zk.app.eye.care.android.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.zk.app.eye.care.android.utils.Logger
import com.zk.app.eye.care.android.utils.CrashReporter
import kotlinx.coroutines.*

class VideoTimeManager : Service() {
    private val logger = Logger(javaClass.simpleName)
    private val crashReporter = CrashReporter()
    private var job: Job? = null
    private var isPlaying = false
    private var isPaused = false
    private var isStopped = true
    private var startTime = 0L
    private var lastUpdateTime = 0L
    private var todayUsageTime = 0L
    private var monthlyUsageTime = 0L

    companion object {
        private const val TAG = "VideoTimeManager"
        private const val CHANNEL_ID = "video_time_channel"
        private const val NOTIFICATION_ID = 1
        private const val ACTION_PLAY = "ACTION_PLAY"
        private const val ACTION_PAUSE = "ACTION_PAUSE"
        private const val ACTION_STOP = "ACTION_STOP"

        fun onVideoPlaying() {
            val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("is_video_playing", true).apply()
        }

        fun onVideoPaused() {
            val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("is_video_playing", false).apply()
        }

        fun onVideoStopped() {
            val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("is_video_playing", false).apply()
        }

        fun getTodayUsageTime(context: Context): Long {
            val prefs = context.getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
            return prefs.getLong("today_usage_time", 0)
        }

        fun getMonthlyUsageTime(context: Context): Long {
            val prefs = context.getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
            return prefs.getLong("monthly_usage_time", 0)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        handleIntent(intent)
        return START_STICKY
    }

    private fun handleIntent(intent: Intent?) {
        intent?.action?.let { action ->
            when (action) {
                ACTION_PLAY -> {
                    startTracking()
                }
                ACTION_PAUSE -> {
                    pauseTracking()
                }
                ACTION_STOP -> {
                    stopTracking()
                }
            }
        }
    }

    private fun startTracking() {
        if (isStopped) {
            isPlaying = true
            isPaused = false
            isStopped = false
            startTime = System.currentTimeMillis()
            lastUpdateTime = startTime
            startForeground(NOTIFICATION_ID, createNotification())
            job = GlobalScope.launch(Dispatchers.Default) {
                while (isPlaying) {
                    updateUsageTime()
                    delay(1000)
                }
            }
        }
    }

    private fun pauseTracking() {
        if (isPlaying && !isPaused) {
            isPaused = true
            job?.cancel()
            updateUsageTime()
        }
    }

    private fun stopTracking() {
        if (isPlaying) {
            isPlaying = false
            isPaused = false
            isStopped = true
            job?.cancel()
            updateUsageTime()
            stopForeground(true)
            stopSelf()
        }
    }

    private fun updateUsageTime() {
        val currentTime = System.currentTimeMillis()
        if (isPlaying && !isPaused) {
            val timeDiff = currentTime - lastUpdateTime
            todayUsageTime += timeDiff
            monthlyUsageTime += timeDiff
            lastUpdateTime = currentTime
            
            val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
            prefs.edit().apply {
                putLong("today_usage_time", todayUsageTime)
                putLong("monthly_usage_time", monthlyUsageTime)
                apply()
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Time Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Tracks video usage time"
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val playIntent = Intent(this, VideoTimeManager::class.java).apply {
            action = ACTION_PLAY
        }
        val pauseIntent = Intent(this, VideoTimeManager::class.java).apply {
            action = ACTION_PAUSE
        }
        val stopIntent = Intent(this, VideoTimeManager::class.java).apply {
            action = ACTION_STOP
        }

        val playPendingIntent = PendingIntent.getService(
            this,
            1,
            playIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
        val pausePendingIntent = PendingIntent.getService(
            this,
            2,
            pauseIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopPendingIntent = PendingIntent.getService(
            this,
            3,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Video Time Tracking")
            .setContentText("Tracking video usage time")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_media_play, "Play", playPendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "Pause", pausePendingIntent)
            .addAction(android.R.drawable.ic_media_stop, "Stop", stopPendingIntent)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
