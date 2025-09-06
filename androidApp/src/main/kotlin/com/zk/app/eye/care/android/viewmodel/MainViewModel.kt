package com.zk.app.eye.care.android.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zk.app.eye.care.android.service.DistanceMonitorService
import com.zk.app.eye.care.android.service.NotificationService
import com.zk.app.eye.care.android.service.VideoTimeManager
import com.zk.app.eye.care.android.utils.Logger
import com.zk.app.eye.care.android.utils.CrashReporter
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val logger = Logger(javaClass.simpleName)
    private val crashReporter = CrashReporter()
    private val distanceMonitor = DistanceMonitorService(context)
    private val notificationService = NotificationService(context)
    private val videoTimeManager = VideoTimeManager(context)

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val prefs = context.getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        val warningDistance = prefs.getFloat("warning_distance", 30f)
        val warningAngle = prefs.getFloat("warning_angle", 30f)
        val breakInterval = prefs.getLong("break_interval", 60)
        val breakDuration = prefs.getLong("break_duration", 5)
        
        distanceMonitor.setWarningDistance(warningDistance)
        distanceMonitor.setWarningAngle(warningAngle)
        distanceMonitor.setBreakInterval(breakInterval)
        distanceMonitor.setBreakDuration(breakDuration)
    }

    fun setWarningDistance(distance: Float) {
        viewModelScope.launch {
            try {
                distanceMonitor.setWarningDistance(distance)
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Failed to set warning distance: ${e.message}")
            }
        }
    }

    fun setWarningAngle(angle: Float) {
        viewModelScope.launch {
            try {
                distanceMonitor.setWarningAngle(angle)
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Failed to set warning angle: ${e.message}")
            }
        }
    }

    fun setBreakInterval(interval: Long) {
        viewModelScope.launch {
            try {
                distanceMonitor.setBreakInterval(interval)
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Failed to set break interval: ${e.message}")
            }
        }
    }

    fun setBreakDuration(duration: Long) {
        viewModelScope.launch {
            try {
                distanceMonitor.setBreakDuration(duration)
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Failed to set break duration: ${e.message}")
            }
        }
    }

    fun setDistanceWarningEnabled(enabled: Boolean) {
        viewModelScope.launch {
            try {
                distanceMonitor.setDistanceWarningEnabled(enabled)
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Failed to set distance warning: ${e.message}")
            }
        }
    }

    fun setBreakReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            try {
                distanceMonitor.setBreakReminderEnabled(enabled)
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Failed to set break reminder: ${e.message}")
            }
        }
    }

    fun getTodayUsageTime(): Long {
        return videoTimeManager.getTodayUsageTime()
    }

    fun getMonthlyUsageTime(): Long {
        return videoTimeManager.getMonthlyUsageTime()
    }

    fun getTodayBreakCount(): Int {
        return distanceMonitor.getTodayBreakCount()
    }

    fun getMonthlyBreakCount(): Int {
        return distanceMonitor.getMonthlyBreakCount()
    }

    fun isServiceRunning(): Boolean {
        return distanceMonitor.isServiceRunning()
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            try {
                distanceMonitor.resetToDefaults()
            } catch (e: Exception) {
                crashReporter.report(e)
                logger.error("Failed to reset to defaults: ${e.message}")
            }
        }
    }
}