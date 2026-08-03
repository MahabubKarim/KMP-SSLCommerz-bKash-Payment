package com.mmk.paymentintegration.di

import com.mmk.paymentintegration.data.repository.PaymentRepositoryImpl
import com.mmk.paymentintegration.domain.PaymentRepository
import com.mmk.paymentintegration.service.BkashService
import com.mmk.paymentintegration.service.PaymentServiceFactory
import com.mmk.paymentintegration.service.SSLCommerzService
import com.mmk.paymentintegration.ui.viewmodel.PaymentViewModel
import com.mmk.paymentintegration.data.repository.settings.SettingsRepositoryImpl
import com.mmk.paymentintegration.domain.settings.SettingsRepository
import com.mmk.paymentintegration.ui.viewmodel.SettingsViewModel
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val sharedModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }
        }
    }
    factory { PaymentViewModel(get()) }
    factory { SettingsViewModel(get()) }
    single { SSLCommerzService(get()) }
    single { BkashService(get()) }
    single { PaymentServiceFactory(get(), get()) }
    
    single<PaymentRepository> { PaymentRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl() }
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(sharedModule)
    }

fun initKoin() = initKoin {}
