package com.zk.app.eye.care.android.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class UsageStatsManager(
    private val context: Context,
    private val prefs: SharedPreferences
) {
    companion object {
        private const val TAG = "UsageStatsManager"
        private const val PREF_DAILY_STATS = "daily_stats"
        private const val PREF_MONTHLY_STATS = "monthly_stats"
        private const val PREF_LAST_EXPORT = "last_export"
    }

    private val gson = Gson()
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    data class UsageRecord(
        val date: String,
        val totalMinutes: Int,
        val breakCount: Int,
        val warningCount: Int
    )

    data class UsageStats(
        val records: MutableList<UsageRecord> = mutableListOf()
    )

    fun addUsage(minutes: Int, breakCount: Int = 0, warningCount: Int = 0) {
        val today = LocalDate.now().format(dateFormatter)
        val stats = getDailyStats()
        val record = stats.records.find { it.date == today }
        
        if (record != null) {
            record.totalMinutes += minutes
            record.breakCount += breakCount
            record.warningCount += warningCount
        } else {
            stats.records.add(
                UsageRecord(
                    date = today,
                    totalMinutes = minutes,
                    breakCount = breakCount,
                    warningCount = warningCount
                )
            )
        }
        saveDailyStats(stats)
    }

    fun getDailyStats(): UsageStats {
        return try {
            val json = prefs.getString(PREF_DAILY_STATS, null)
            json?.let { gson.fromJson(it, UsageStats::class.java) } ?: UsageStats()
        } catch (e: Exception) {
            Log.e(TAG, "Error loading daily stats", e)
            UsageStats()
        }
    }

    fun saveDailyStats(stats: UsageStats) {
        prefs.edit().putString(PREF_DAILY_STATS, gson.toJson(stats)).apply()
    }

    fun getMonthlyStats(): UsageStats {
        return try {
            val json = prefs.getString(PREF_MONTHLY_STATS, null)
            json?.let { gson.fromJson(it, UsageStats::class.java) } ?: UsageStats()
        } catch (e: Exception) {
            Log.e(TAG, "Error loading monthly stats", e)
            UsageStats()
        }
    }

    fun saveMonthlyStats(stats: UsageStats) {
        prefs.edit().putString(PREF_MONTHLY_STATS, gson.toJson(stats)).apply()
    }

    fun generateReport(): String {
        val stats = getDailyStats()
        val monthlyStats = getMonthlyStats()
        
        val today = LocalDate.now()
        val monthStart = today.withDayOfMonth(1)
        
        val dailyRecords = stats.records
            .filter { LocalDate.parse(it.date, dateFormatter).isAfter(monthStart) }
            .sortedBy { LocalDate.parse(it.date, dateFormatter) }
        
        val monthlyRecords = monthlyStats.records
            .filter { LocalDate.parse(it.date, dateFormatter).isAfter(monthStart) }
            .sortedBy { LocalDate.parse(it.date, dateFormatter) }
        
        return buildString {
            append("护眼助手使用报告\n")
            append("日期: ${LocalDateTime.now().format(dateTimeFormatter)}\n\n")
            
            append("本月使用统计:\n")
            for (record in monthlyRecords) {
                append("日期: ${record.date}\n")
                append("使用时间: ${record.totalMinutes}分钟\n")
                append("休息次数: ${record.breakCount}次\n")
                append("警告次数: ${record.warningCount}次\n\n")
            }
            
            append("今日使用统计:\n")
            dailyRecords.firstOrNull()?.let { record ->
                append("使用时间: ${record.totalMinutes}分钟\n")
                append("休息次数: ${record.breakCount}次\n")
                append("警告次数: ${record.warningCount}次\n")
            }
        }
    }

    fun exportReport(): Boolean {
        val report = generateReport()
        return try {
            // 这里需要实现具体的导出逻辑
            // 可以导出到文件或分享
            prefs.edit().putString(PREF_LAST_EXPORT, LocalDateTime.now().format(dateTimeFormatter)).apply()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error exporting report", e)
            false
        }
    }

    fun getLastExportTime(): String? {
        return prefs.getString(PREF_LAST_EXPORT, null)
    }

    fun resetStats() {
        saveDailyStats(UsageStats())
        saveMonthlyStats(UsageStats())
    }
}
