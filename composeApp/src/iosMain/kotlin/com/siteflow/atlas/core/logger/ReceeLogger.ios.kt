package com.siteflow.atlas.core.logger

import platform.Foundation.NSLog

actual object ReceeLogger {

    actual fun d(tag: String, message: String) {
        NSLog("DEBUG [$tag] $message")
    }

    actual fun i(tag: String, message: String) {
        NSLog("INFO [$tag] $message")
    }

    actual fun e(tag: String, message: String, throwable: Throwable?) {
        if (throwable != null) {
            NSLog("ERROR [$tag] $message\n${throwable}")
        } else {
            NSLog("ERROR [$tag] $message")
        }
    }
}
