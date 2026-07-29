package com.siteflow.atlas

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform