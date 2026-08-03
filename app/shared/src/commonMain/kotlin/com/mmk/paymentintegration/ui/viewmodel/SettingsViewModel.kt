package com.mmk.paymentintegration.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmk.paymentintegration.domain.settings.Language
import com.mmk.paymentintegration.domain.settings.SettingsRepository
import com.mmk.paymentintegration.domain.settings.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val themeMode = repository.themeMode
    val language = repository.language

    fun toggleTheme() {
        viewModelScope.launch {
            val nextMode = when (themeMode.value) {
                ThemeMode.LIGHT -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.LIGHT
                ThemeMode.SYSTEM -> ThemeMode.LIGHT
            }
            repository.setThemeMode(nextMode)
        }
    }

    fun setLanguage(language: Language) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }
    
    fun toggleLanguage() {
        val nextLanguage = if (language.value == Language.ENGLISH) Language.BANGLA else Language.ENGLISH
        setLanguage(nextLanguage)
    }
}
