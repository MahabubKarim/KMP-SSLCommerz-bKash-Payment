package com.mmk.paymentintegration.util

import java.util.Locale

actual fun changePlatformLanguage(languageCode: String) {
    Locale.setDefault(Locale(languageCode))
}
