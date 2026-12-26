package com.brunodm99.bankmonitor.model

import kotlinx.serialization.Serializable

@Serializable
data class TransactionsResponse(
    val transactions: List<Transaction> = emptyList()
)