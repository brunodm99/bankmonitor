package com.brunodm99.bankmomitor.com.brunodm99.bankmonitor.config.model

import kotlinx.serialization.Serializable

@Serializable
data class Transaction(
    val entry_reference: String? = null,
    val transaction_amount: TransactionAmount,
    val credit_debit_indicator: String,
    val status: String,
    val booking_date: String? = null,
    val remittance_information: List<String> = emptyList()
)

@Serializable
data class TransactionAmount(
    val currency: String,
    val amount: String,
){
    override fun toString(): String {
        return "$amount $currency"
    }
}


