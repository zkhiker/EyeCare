package com.zk.app.eye.care.android.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.zk.app.eye.care.android.MainActivity
import com.zk.app.eye.care.android.R
import com.zk.app.eye.care.android.utils.PermissionUtils

class NotificationService(private val context: Context) {
    companion object {
        const val DISTANCE_WARNING_CHANNEL_ID = "distance_warning_channel"
        const val BREAK_REMINDER_CHANNEL_ID = "break_reminder_channel"
        const val DISTANCE_WARNING_NOTIFICATION_ID = 1
        const val BREAK_REMINDER_NOTIFICATION_ID = 2
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    public fun createNotificationChannels() {
        // 距离警告通知渠道
        val distanceWarningChannel = NotificationChannel(
            DISTANCE_WARNING_CHANNEL_ID,
            "距离警告",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "当设备距离过近时发出警告"
            enableVibration(true)
        }

        // 休息提醒通知渠道
        val breakReminderChannel = NotificationChannel(
            BREAK_REMINDER_CHANNEL_ID,
            "休息提醒",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "提醒用户适时休息"
            enableVibration(true)
        }

        notificationManager.createNotificationChannels(
            listOf(
                distanceWarningChannel,
                breakReminderChannel
            )
        )
    }

    public fun showDistanceWarning() {
        if (!PermissionUtils.hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, DISTANCE_WARNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("距离警告")
            .setContentText("您与设备的距离过近，请调整姿势以保护眼睛。")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(DISTANCE_WARNING_NOTIFICATION_ID, notification)
    }

    public fun showBreakReminder() {
        if (!PermissionUtils.hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, BREAK_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("休息提醒")
            .setContentText("您已经使用设备一段时间了，建议休息一下眼睛。")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(BREAK_REMINDER_NOTIFICATION_ID, notification)
    }

    public fun showAngleWarning() {
        if (!PermissionUtils.hasNotificationPermission(context)) return
        
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, DISTANCE_WARNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("姿势警告")
            .setContentText("您的坐姿不正确，请调整姿势以保护眼睛。")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        notificationManager.notify(DISTANCE_WARNING_NOTIFICATION_ID + 1, notification)
    }

    public fun createNotification(): android.app.Notification {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(context, DISTANCE_WARNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("EyeCare")
            .setContentText("正在监控使用情况")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    public fun showTestNotification() {
        if (!PermissionUtils.hasNotificationPermission(context)) return

        val notification = NotificationCompat.Builder(context, DISTANCE_WARNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("通知测试")
            .setContentText("通知权限已授予，可以正常接收通知了。")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(0, notification)
    }
} 