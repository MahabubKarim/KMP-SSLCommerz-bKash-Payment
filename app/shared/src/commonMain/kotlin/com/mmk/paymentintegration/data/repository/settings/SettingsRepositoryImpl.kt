package com.mmk.paymentintegration.data.repository.settings

import com.mmk.paymentintegration.domain.settings.Language
import com.mmk.paymentintegration.domain.settings.SettingsRepository
import com.mmk.paymentintegration.domain.settings.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl : SettingsRepository {
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _language = MutableStateFlow(Language.ENGLISH)
    override val language: StateFlow<Language> = _language.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    override suspend fun setLanguage(language: Language) {
        _language.value = language
    }
}
