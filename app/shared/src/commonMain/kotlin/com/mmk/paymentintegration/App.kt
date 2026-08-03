package com.mmk.paymentintegration

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import org.koin.compose.koinInject
import cafe.adriel.voyager.navigator.Navigator
import com.mmk.paymentintegration.ui.screens.PaymentScreen
import com.mmk.paymentintegration.ui.theme.AppTheme
import com.mmk.paymentintegration.ui.viewmodel.SettingsViewModel
import com.mmk.paymentintegration.domain.settings.ThemeMode

@Composable
fun App() {
    val settingsViewModel = koinInject<SettingsViewModel>()
    val themeModeState = settingsViewModel.themeMode.collectAsState()
    
    val themeMode = themeModeState.value
    
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
    }

    AppTheme(darkTheme = darkTheme) {
        Navigator(PaymentScreen())
    }
}
