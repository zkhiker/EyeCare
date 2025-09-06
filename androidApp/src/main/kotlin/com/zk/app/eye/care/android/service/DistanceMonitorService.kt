package com.zk.app.eye.care.android.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import com.zk.app.eye.care.android.utils.Logger
import com.zk.app.eye.care.android.utils.CrashReporter

class DistanceMonitorService : Service(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var proximitySensor: Sensor? = null
    private var accelerometer: Sensor? = null
    private lateinit var vibrator: Vibrator
    private val logger = Logger(javaClass.simpleName)
    private val crashReporter = CrashReporter()
    private var lastWarningTime = 0L
    private var isMonitoring = false

    override fun onCreate() {
        super.onCreate()
        initSensors()
        initVibrator()
    }

    private fun initSensors() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    private fun initVibrator() {
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        isMonitoring = true
        startMonitoring()
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopMonitoring()
        isMonitoring = false
    }

    private fun startMonitoring() {
        try {
            proximitySensor?.let { sensor ->
                sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            }
            accelerometer?.let { sensor ->
                sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            }
        } catch (e: Exception) {
            crashReporter.report(e)
            logger.error("Failed to start monitoring: ${e.message}")
        }
    }

    private fun stopMonitoring() {
        try {
            sensorManager.unregisterListener(this)
        } catch (e: Exception) {
            crashReporter.report(e)
            logger.error("Failed to stop monitoring: ${e.message}")
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> handleProximityEvent(event)
            Sensor.TYPE_ACCELEROMETER -> handleAccelerometerEvent(event)
        }
    }

    private fun handleProximityEvent(event: SensorEvent) {
        val distance = event.values[0]
        if (distance < getWarningDistance()) {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastWarningTime > 5000) {
                showDistanceWarning()
                lastWarningTime = currentTime
            }
        }
    }

    private fun handleAccelerometerEvent(event: SensorEvent) {
        val angle = calculateAngle(event.values)
        if (angle > getWarningAngle()) {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastWarningTime > 5000) {
                showAngleWarning()
                lastWarningTime = currentTime
            }
        }
    }

    private fun calculateAngle(values: FloatArray): Float {
        val x = values[0]
        val y = values[1]
        val z = values[2]
        val angle = Math.toDegrees(Math.acos(z.toDouble() / Math.sqrt(x.toDouble() * x.toDouble() + y.toDouble() * y.toDouble() + z.toDouble() * z.toDouble()))).toFloat()
        return angle.roundToInt().toFloat()
    }

    private fun showDistanceWarning() {
        vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        NotificationService(this).showDistanceWarning()
    }

    private fun showAngleWarning() {
        vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        NotificationService(this).showAngleWarning()
    }

    fun setWarningDistance(distance: Float) {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putFloat("warning_distance", distance).apply()
    }

    fun setWarningAngle(angle: Float) {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putFloat("warning_angle", angle).apply()
    }

    fun setBreakInterval(interval: Long) {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putLong("break_interval", interval).apply()
    }

    fun setBreakDuration(duration: Long) {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putLong("break_duration", duration).apply()
    }

    fun setDistanceWarningEnabled(enabled: Boolean) {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("distance_warning_enabled", enabled).apply()
    }

    fun setBreakReminderEnabled(enabled: Boolean) {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("break_reminder_enabled", enabled).apply()
    }

    fun setNotificationEnabled(enabled: Boolean) {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("notification_enabled", enabled).apply()
    }

    fun setNotificationType(type: String) {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("notification_type", type).apply()
    }

    fun resetToDefaults() {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putFloat("warning_distance", 30f)
            putFloat("warning_angle", 30f)
            putLong("break_interval", 60)
            putLong("break_duration", 5)
            putBoolean("distance_warning_enabled", true)
            putBoolean("break_reminder_enabled", true)
            putBoolean("notification_enabled", true)
            putString("notification_type", "Vibration")
            apply()
        }
    }

    fun isServiceRunning(): Boolean {
        return isMonitoring
    }

    fun getWarningDistance(): Float {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        return prefs.getFloat("warning_distance", 30f)
    }

    fun getWarningAngle(): Float {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        return prefs.getFloat("warning_angle", 30f)
    }

    fun getBreakInterval(): Long {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        return prefs.getLong("break_interval", 60)
    }

    fun getBreakDuration(): Long {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        return prefs.getLong("break_duration", 5)
    }

    fun getTodayBreakCount(): Int {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        return prefs.getInt("today_break_count", 0)
    }

    fun getMonthlyBreakCount(): Int {
        val prefs = getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        return prefs.getInt("monthly_break_count", 0)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}