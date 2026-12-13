package org.michaelbel.mobiledevemoji.ktx

import kotlinx.browser.window

actual fun isMobileBrowser(): Boolean {
    val userAgent = window.navigator.userAgent
    return userAgent.contains("Mobile") || userAgent.contains("Android") || userAgent.contains("iPhone")
}
