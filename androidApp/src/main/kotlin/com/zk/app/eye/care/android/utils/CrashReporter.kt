package com.zk.app.eye.care.android.utils

import android.content.Context
import android.util.Log
import java.io.PrintWriter
import java.io.StringWriter

class CrashReporter {
    fun report(throwable: Throwable) {
        val writer = StringWriter()
        throwable.printStackTrace(PrintWriter(writer))
        Log.e("CrashReporter", "Error: ${writer.toString()}")
    }
}
