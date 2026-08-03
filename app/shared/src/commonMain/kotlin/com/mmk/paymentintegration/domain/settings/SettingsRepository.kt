package com.mmk.paymentintegration.domain.settings

import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

enum class Language(val iso: String) {
    ENGLISH("en"), BANGLA("bn")
}

interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    val language: StateFlow<Language>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLanguage(language: Language)
}
