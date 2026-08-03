package com.mmk.paymentintegration.util

import platform.Foundation.NSUserDefaults

actual fun changePlatformLanguage(languageCode: String) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(languageCode), "AppleLanguages")
}
