package com.brunodm99.bankmonitor

import com.brunodm99.bankmonitor.banking.EnableBankingClient
import com.brunodm99.bankmonitor.banking.EnableBankingTokenProvider
import com.brunodm99.bankmonitor.config.AppConfig
import com.brunodm99.bankmonitor.config.AppDependencies
import com.brunodm99.bankmonitor.config.ApplicationDependenciesKey
import com.brunodm99.bankmonitor.config.configureSecurity
import com.brunodm99.bankmonitor.config.configureStatusPages
import com.brunodm99.bankmonitor.database.DatabaseFactory
import com.brunodm99.bankmonitor.database.DatabaseSchema
import com.brunodm99.bankmonitor.service.BankSyncService
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install

fun Application.module() {
    if(!DatabaseFactory.testConnection()) {
        error("No se puedo conectar con MySQL.")
    }

    DatabaseSchema.createTables()

    val tokenProvider = EnableBankingTokenProvider(
        AppConfig.enableBankingAppId,
        AppConfig.privateKeyPath
    )

    val httpClient = HttpClient(CIO) {
        expectSuccess = false
    }

    val bankingClient = EnableBankingClient(httpClient, tokenProvider)
    val bankSyncService = BankSyncService(bankingClient)

    val dependencies = AppDependencies(
        httpClient,
        bankingClient,
        bankSyncService
    )

    attributes.put(
        ApplicationDependenciesKey,
        dependencies
    )

    monitor.subscribe(ApplicationStopped) {
        dependencies.close()
    }

    install(ContentNegotiation) { json() }
    configureSecurity()
    configureStatusPages()
    configureRouting()
}