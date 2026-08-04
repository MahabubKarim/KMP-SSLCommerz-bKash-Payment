package com.mmk.paymentintegration

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import org.koin.compose.koinInject
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavEntry
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.ExperimentalSerializationApi
import com.mmk.paymentintegration.ui.screens.*
import com.mmk.paymentintegration.ui.theme.AppTheme
import com.mmk.paymentintegration.ui.viewmodel.SettingsViewModel
import com.mmk.paymentintegration.domain.settings.ThemeMode
import com.mmk.paymentintegration.domain.settings.Language
import com.mmk.paymentintegration.util.changePlatformLanguage

@OptIn(ExperimentalSerializationApi::class)
private val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(PaymentRoute::class, PaymentRoute.serializer())
            subclass(ConfirmationRoute::class, ConfirmationRoute.serializer())
            subclass(PaymentWebViewRoute::class, PaymentWebViewRoute.serializer())
            subclass(SuccessRoute::class, SuccessRoute.serializer())
            subclass(FailureRoute::class, FailureRoute.serializer())
            subclass(CancelledRoute::class, CancelledRoute.serializer())
            subclass(RiskRoute::class, RiskRoute.serializer())
        }
    }
}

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
            val backStack = rememberNavBackStack(navConfig, PaymentRoute)
            var isBackEnabledInWebView by remember { mutableStateOf(false) }

            // Reset back enabled state when navigating to a new route
            LaunchedEffect(backStack.lastOrNull()) {
                isBackEnabledInWebView = false
            }

            NavDisplay(
                backStack = backStack,
                onBack = {
                    val currentKey = backStack.lastOrNull()
                    when (currentKey) {
                        is PaymentWebViewRoute -> {
                            if (isBackEnabledInWebView) {
                                if (backStack.size > 1) {
                                    backStack.removeAt(backStack.size - 1)
                                }
                            }
                        }
                        is SuccessRoute, is FailureRoute, is CancelledRoute, is RiskRoute -> {
                            // Instead of going back to WebView, go to home
                            backStack.clear()
                            backStack.add(PaymentRoute)
                        }
                        else -> {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.size - 1)
                            }
                        }
                    }
                }
            ) { key ->
                NavEntry(key) {
                    when (key) {
                        is PaymentRoute -> {
                            PaymentScreen(
                                onNavigateToConfirmation = { request ->
                                    backStack.add(ConfirmationRoute(request))
                                }
                            )
                        }
                        is ConfirmationRoute -> {
                            ConfirmationScreen(
                                request = key.request,
                                onBack = { backStack.removeAt(backStack.size - 1) },
                                onNavigateToWebView = { url, request ->
                                    backStack.add(PaymentWebViewRoute(url, request))
                                }
                            )
                        }
                        is PaymentWebViewRoute -> {
                            PaymentWebViewScreen(
                                url = key.url,
                                request = key.request,
                                onNavigateToSuccess = { request, txId ->
                                    backStack.add(SuccessRoute(request, txId))
                                },
                                onNavigateToFailure = { error ->
                                    backStack.add(FailureRoute(error))
                                },
                                onNavigateToCancelled = {
                                    backStack.add(CancelledRoute)
                                },
                                onNavigateToRisk = {
                                    backStack.add(RiskRoute)
                                },
                                onEnableBack = { isBackEnabledInWebView = true }
                            )
                        }
                        is SuccessRoute -> {
                            SuccessScreen(
                                paymentRequest = key.request,
                                transactionId = key.transactionId,
                                onBackToHome = {
                                    backStack.clear()
                                    backStack.add(PaymentRoute)
                                }
                            )
                        }
                        is FailureRoute -> {
                            FailureScreen(
                                errorMessage = key.errorMessage,
                                onBackToHome = {
                                    backStack.clear()
                                    backStack.add(PaymentRoute)
                                }
                            )
                        }
                        is CancelledRoute -> {
                            CancelledScreen(
                                onBackToHome = {
                                    backStack.clear()
                                    backStack.add(PaymentRoute)
                                }
                            )
                        }
                        is RiskRoute -> {
                            RiskScreen(
                                onBackToHome = {
                                    backStack.clear()
                                    backStack.add(PaymentRoute)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
