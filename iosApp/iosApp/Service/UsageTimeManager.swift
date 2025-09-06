import Foundation
import Combine

class UsageTimeManager {
    static let shared = UsageTimeManager()
    
    private let _timeElapsed = CurrentValueSubject<Int, Never>(0)
    private let _usageCount = CurrentValueSubject<Int, Never>(0)
    private let _dailyUsage = CurrentValueSubject<Int, Never>(0)
    private let _monthlyUsage = CurrentValueSubject<Int, Never>(0)
    
    var timeElapsed: AnyPublisher<Int, Never> { _timeElapsed.eraseToAnyPublisher() }
    var usageCount: AnyPublisher<Int, Never> { _usageCount.eraseToAnyPublisher() }
    var dailyUsage: AnyPublisher<Int, Never> { _dailyUsage.eraseToAnyPublisher() }
    var monthlyUsage: AnyPublisher<Int, Never> { _monthlyUsage.eraseToAnyPublisher() }
    
    private var startTime: TimeInterval = 0
    private var timer: Timer?
    private var isMonitoring = false
    
    private let userDefaults = UserDefaults.standard
    private let calendar = Calendar.current
    
    private init() {
        loadUsageStats()
    }
    
    static func setBreakReminderEnabled(_ enabled: Bool) {
        UserDefaults.standard.set(enabled, forKey: "break_reminder_enabled")
    }
    
    static func setBreakInterval(_ interval: Int) {
        UserDefaults.standard.set(interval, forKey: "break_interval")
    }
    
    static func setBreakDuration(_ duration: Int) {
        UserDefaults.standard.set(duration, forKey: "break_duration")
    }
    
    static func setUsageStatsEnabled(_ enabled: Bool) {
        UserDefaults.standard.set(enabled, forKey: "usage_stats_enabled")
    }
    
    static func clearAllStats() {
        let defaults = UserDefaults.standard
        defaults.removeObject(forKey: "daily_usage")
        defaults.removeObject(forKey: "monthly_usage")
        defaults.removeObject(forKey: "last_day")
        defaults.removeObject(forKey: "usage_count")
        defaults.removeObject(forKey: "last_month")
    }
    
    func startMonitoring() {
        if !isMonitoring {
            startTime = Date().timeIntervalSince1970
            isMonitoring = true
            updateUsageTime()
        }
    }
    
    func stopMonitoring() {
        isMonitoring = false
        timer?.invalidate()
        timer = nil
        saveUsageData()
    }
    
    private func updateUsageTime() {
        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
            guard let self = self else { return }
            
            let elapsedTime = Int(Date().timeIntervalSince1970 - self.startTime)
            self._timeElapsed.send(elapsedTime)
            
            // 每5分钟增加一次使用次数
            if elapsedTime % 300 == 0 {
                self._usageCount.send(self._usageCount.value + 1)
            }
        }
    }
    
    private func loadUsageStats() {
        let today = calendar.component(.day, from: Date())
        let lastDay = userDefaults.integer(forKey: "last_day")
        
        if today != lastDay {
            // 新的一天，重置每日使用统计
            _dailyUsage.send(0)
            userDefaults.set(today, forKey: "last_day")
        } else {
            _dailyUsage.send(userDefaults.integer(forKey: "daily_usage"))
        }
        
        let currentMonth = calendar.component(.month, from: Date())
        let lastMonth = userDefaults.integer(forKey: "last_month")
        
        if currentMonth != lastMonth {
            // 新的月份，重置每月使用统计
            _monthlyUsage.send(0)
            userDefaults.set(currentMonth, forKey: "last_month")
        } else {
            _monthlyUsage.send(userDefaults.integer(forKey: "monthly_usage"))
        }
        
        _usageCount.send(userDefaults.integer(forKey: "usage_count"))
    }
    
    private func saveUsageData() {
        userDefaults.set(_dailyUsage.value + _timeElapsed.value / 60, forKey: "daily_usage")
        userDefaults.set(_monthlyUsage.value + _timeElapsed.value / 60, forKey: "monthly_usage")
        userDefaults.set(calendar.component(.day, from: Date()), forKey: "last_day")
        userDefaults.set(calendar.component(.month, from: Date()), forKey: "last_month")
    }
} 