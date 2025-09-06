package com.zk.app.eye.care.android.service

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.*

class UsageTimeManager(context: Context) {
    companion object {
        fun setBreakReminderEnabled(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit {
                    putBoolean("break_reminder_enabled", enabled)
                }
        }

        fun setBreakInterval(context: Context, interval: Int) {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit {
                    putInt("break_interval", interval)
                }
        }

        fun setBreakDuration(context: Context, duration: Int) {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit {
                    putInt("break_duration", duration)
                }
        }

        fun setUsageStatsEnabled(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit {
                    putBoolean("usage_stats_enabled", enabled)
                }
        }

        fun clearAllStats(context: Context) {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit {
                    clear()
                }
        }

        const val KEY_DAILY_USAGE = "daily_usage"
        const val KEY_MONTHLY_USAGE = "monthly_usage"
        const val KEY_LAST_DAY = "last_day"
        const val KEY_USAGE_COUNT = "usage_count"
        const val KEY_LAST_MONTH = "last_month"
        const val PREF_NAME = "usage_time_prefs"
        const val BREAK_INTERVAL = 300 // 5分钟
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private val _timeElapsed = MutableStateFlow(0)
    val timeElapsed: StateFlow<Int> = _timeElapsed

    private val _usageCount = MutableStateFlow(0)
    val usageCount: StateFlow<Int> = _usageCount

    private val _dailyUsage = MutableStateFlow(0)
    val dailyUsage: StateFlow<Int> = _dailyUsage

    private val _monthlyUsage = MutableStateFlow(0)
    val monthlyUsage: StateFlow<Int> = _monthlyUsage

    private var startTime: Long = 0
    private var timer: Timer? = null
    private var isMonitoring = false

    init {
        loadUsageStats()
    }

    private fun loadUsageData() {
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_YEAR)
        val currentMonth = calendar.get(Calendar.MONTH)

        val lastDay = prefs.getInt(KEY_LAST_DAY, -1)
        val lastMonth = prefs.getInt(KEY_LAST_MONTH, -1)

        if (lastDay != currentDay) {
            prefs.edit { putInt(KEY_DAILY_USAGE, 0) }
            _dailyUsage.value = 0
        } else {
            _dailyUsage.value = prefs.getInt(KEY_DAILY_USAGE, 0)
        }

        if (lastMonth != currentMonth) {
            prefs.edit { putInt(KEY_MONTHLY_USAGE, 0) }
            _monthlyUsage.value = 0
        } else {
            _monthlyUsage.value = prefs.getInt(KEY_MONTHLY_USAGE, 0)
        }
    }

    fun startMonitoring() {
        if (!isMonitoring) {
            startTime = System.currentTimeMillis()
            isMonitoring = true
            updateUsageTime()
        }
    }

    fun stopMonitoring() {
        isMonitoring = false
        timer?.cancel()
        timer = null
        saveUsageData()
    }

    private fun updateUsageTime() {
        Thread {
            while (isMonitoring) {
                val elapsedTime = (System.currentTimeMillis() - startTime) / 1000
                _timeElapsed.value = elapsedTime.toInt()

                // 每5分钟增加一次使用次数
                if (elapsedTime % 300 == 0L) {
                    _usageCount.value++
                }

                Thread.sleep(1000)
            }
        }.start()
    }

    private fun loadUsageStats() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val lastDay = prefs.getInt(Companion.KEY_LAST_DAY, -1)

        if (today != lastDay) {
            // 新的一天，重置每日使用统计
            _dailyUsage.value = 0
            prefs.edit { putInt(Companion.KEY_LAST_DAY, today) }
        } else {
            _dailyUsage.value = prefs.getInt(Companion.KEY_DAILY_USAGE, 0)
        }

        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        val lastMonth = prefs.getInt(Companion.KEY_LAST_MONTH, -1)

        if (currentMonth != lastMonth) {
            // 新的月份，重置每月使用统计
            _monthlyUsage.value = 0
            prefs.edit { putInt(Companion.KEY_LAST_MONTH, currentMonth) }
        } else {
            _monthlyUsage.value = prefs.getInt(Companion.KEY_MONTHLY_USAGE, 0)
        }

        _usageCount.value = prefs.getInt(Companion.KEY_USAGE_COUNT, 0)
    }

    private fun saveUsageData() {
        prefs.edit {
            putInt(KEY_DAILY_USAGE, _dailyUsage.value + _timeElapsed.value / 60)
            putInt(KEY_MONTHLY_USAGE, _monthlyUsage.value + _timeElapsed.value / 60)
            putInt(KEY_LAST_DAY, Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
            putInt(KEY_LAST_MONTH, Calendar.getInstance().get(Calendar.MONTH))
        }
    }

} 