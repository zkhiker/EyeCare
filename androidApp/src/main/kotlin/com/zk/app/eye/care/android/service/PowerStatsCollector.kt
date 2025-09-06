package com.zk.app.eye.care.android.service

import android.content.Context

abstract class PowerStatsCollector(protected val context: Context) {
    abstract fun collectStats(): Any?
} 