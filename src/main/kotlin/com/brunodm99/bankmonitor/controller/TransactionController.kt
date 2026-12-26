package com.brunodm99.bankmonitor.controller

import com.brunodm99.bankmonitor.config.ApplicationDependenciesKey
import com.brunodm99.bankmonitor.dto.TransactionResponseDto
import com.brunodm99.bankmonitor.model.BankSession
import com.brunodm99.bankmonitor.model.BankSessionManager
import com.brunodm99.bankmonitor.repository.TransactionRepository
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

fun Route.transactionRoutes() {
    get("/api/transaction") {
        val session = BankSessionManager.load()

        if (session == null) {
            call.respondText(
                "No hay ninguna cuenta bancaria autorizada.",
                status = io.ktor.http.HttpStatusCode.ServiceUnavailable
            )
            return@get
        }

        val accountUid = session.accountUid

        val transactions = TransactionRepository.findAll(accountUid)

        val response = transactions.map { transaction ->
            TransactionResponseDto(
                id = transaction.id,
                amount = transaction.amount.toPlainString(),
                currency = transaction.currency,
                creditDebitIndicator = transaction.creditDebitIndicator,
                status = transaction.status,
                bookingDate = transaction.bookingDate?.toString(),
                description = transaction.description
            )
        }

        call.respond(response)

    }
}