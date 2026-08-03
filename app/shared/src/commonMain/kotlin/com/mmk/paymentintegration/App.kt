package com.mmk.paymentintegration

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import org.koin.compose.koinInject
import cafe.adriel.voyager.navigator.Navigator
import com.mmk.paymentintegration.ui.screens.PaymentScreen
import com.mmk.paymentintegration.ui.theme.AppTheme
import com.mmk.paymentintegration.ui.viewmodel.SettingsViewModel
import com.mmk.paymentintegration.domain.settings.ThemeMode
import com.mmk.paymentintegration.domain.settings.Language
import com.mmk.paymentintegration.util.changePlatformLanguage

@Composable
fun App() {
    val settingsViewModel = koinInject<SettingsViewModel>()
    val themeModeState = settingsViewModel.themeMode.collectAsState()
    val languageState = settingsViewModel.language.collectAsState()

    val themeMode = themeModeState.value
    val language = languageState.value

    LaunchedEffect(language) {
        changePlatformLanguage(language.iso)
    }

    key(language.iso) {
        val darkTheme = when (themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        }

        AppTheme(darkTheme = darkTheme) {
            Navigator(PaymentScreen())
        }
    }
}
