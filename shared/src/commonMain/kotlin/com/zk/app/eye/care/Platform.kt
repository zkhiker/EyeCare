package com.zk.app.eye.care.android

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform