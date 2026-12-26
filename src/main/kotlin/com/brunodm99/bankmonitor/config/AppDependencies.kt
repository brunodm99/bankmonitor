package com.brunodm99.bankmonitor.config

import com.brunodm99.bankmonitor.banking.EnableBankingClient
import com.brunodm99.bankmonitor.service.BankSyncService
import io.ktor.client.HttpClient
import io.ktor.util.AttributeKey

val ApplicationDependenciesKey =
    AttributeKey<AppDependencies>("ApplicationDependencies")

data class AppDependencies(
    val httpClient: HttpClient,
    val bankingClient: EnableBankingClient,
    val bankSyncService: BankSyncService
) {
    fun close() {
        httpClient.close()
    }
}
