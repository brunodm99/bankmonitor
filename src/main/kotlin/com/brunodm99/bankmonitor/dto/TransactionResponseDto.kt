package com.brunodm99.bankmonitor.dto

import kotlinx.serialization.Serializable

@Serializable
data class TransactionResponseDto(
    val id: Long,
    val amount: String,
    val currency: String,
    val creditDebitIndicator: String?,
    val status: String?,
    val bookingDate: String?,
    val description: String?
)
