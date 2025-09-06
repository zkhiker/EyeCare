package com.zk.app.eye.care.android.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import com.zk.app.eye.care.android.service.DistanceMonitorService
import com.zk.app.eye.care.android.service.VideoTimeManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {
    private val _warningDistance = MutableStateFlow(30f)
    val warningDistance: StateFlow<Float> = _warningDistance.asStateFlow()

    private val _warningAngle = MutableStateFlow(30f)
    val warningAngle: StateFlow<Float> = _warningAngle.asStateFlow()

    private val _breakInterval = MutableStateFlow(10)
    val breakInterval: StateFlow<Int> = _breakInterval.asStateFlow()

    private val _breakDuration = MutableStateFlow(3)
    val breakDuration: StateFlow<Int> = _breakDuration.asStateFlow()

    private val _dailyLimit = MutableStateFlow(60)
    val dailyLimit: StateFlow<Int> = _dailyLimit.asStateFlow()

    private val _monthlyLimit = MutableStateFlow(960)
    val monthlyLimit: StateFlow<Int> = _monthlyLimit.asStateFlow()

    fun setWarningDistance(value: Float) {
        _warningDistance.update { value }
    }

    fun setWarningAngle(value: Float) {
        _warningAngle.update { value }
    }

    fun setBreakInterval(value: Int) {
        _breakInterval.update { value }
    }

    fun setBreakDuration(value: Int) {
        _breakDuration.update { value }
    }

    fun setDailyLimit(value: Int) {
        _dailyLimit.update { value }
    }

    fun setMonthlyLimit(value: Int) {
        _monthlyLimit.update { value }
    }

    fun saveSettings(context: Context) {
        val prefs = context.getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putFloat("warning_distance", warningDistance.value)
            putFloat("warning_angle", warningAngle.value)
            putInt("break_interval", breakInterval.value)
            putInt("break_duration", breakDuration.value)
            putInt("daily_limit", dailyLimit.value)
            putInt("monthly_limit", monthlyLimit.value)
            apply()
        }

        // 更新服务的配置
        DistanceMonitorService.setWarningDistance(warningDistance.value)
        DistanceMonitorService.setWarningAngle(warningAngle.value)
        VideoTimeManager.setBreakInterval(breakInterval.value)
        VideoTimeManager.setBreakDuration(breakDuration.value)
        VideoTimeManager.setMaxDailyTime(dailyLimit.value)
        VideoTimeManager.setMaxMonthlyTime(monthlyLimit.value)
    }

    fun loadSettings(context: Context) {
        val prefs = context.getSharedPreferences("eye_care_prefs", Context.MODE_PRIVATE)
        _warningDistance.value = prefs.getFloat("warning_distance", 30f)
        _warningAngle.value = prefs.getFloat("warning_angle", 30f)
        _breakInterval.value = prefs.getInt("break_interval", 10)
        _breakDuration.value = prefs.getInt("break_duration", 3)
        _dailyLimit.value = prefs.getInt("daily_limit", 60)
        _monthlyLimit.value = prefs.getInt("monthly_limit", 960)
    }
}
