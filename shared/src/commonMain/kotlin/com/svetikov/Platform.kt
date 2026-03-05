package com.svetikov

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform