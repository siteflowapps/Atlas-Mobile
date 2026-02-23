package com.siteflow.cdo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform