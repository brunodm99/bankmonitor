package com.brunodm99.bankmomitor.com.brunodm99.bankmonitor.config.model

import kotlinx.serialization.Serializable

@Serializable
data class TransactionsResponse(
    val transactions: List<Transaction> = emptyList()
)