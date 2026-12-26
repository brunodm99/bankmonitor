package com.brunodm99.bankmonitor.repository

import com.brunodm99.bankmonitor.database.DatabaseFactory
import com.brunodm99.bankmonitor.model.Transaction
import java.math.BigDecimal
import java.sql.Date
import java.sql.Timestamp
import java.sql.Types
import java.time.LocalDate
import kotlin.collections.joinToString
import kotlin.text.trimIndent

object TransactionRepository {

    fun save(accountUid: String, transaction: Transaction): Boolean {
        val sql = """
            INSERT IGNORE INTO transactions (
                account_uid,
                entry_reference,
                amount,
                currency,
                credit_debit_indicator,
                status,
                booking_date,
                description
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """.trimIndent()

        DatabaseFactory.connect().use { connection ->
            connection.prepareStatement(sql).use { statement ->

                statement.setString(1, accountUid)
                statement.setString(2, transaction.entry_reference)
                statement.setBigDecimal(
                    3,
                    BigDecimal(transaction.transaction_amount.amount)
                )
                statement.setString(4, transaction.transaction_amount.currency)
                statement.setString(5, transaction.credit_debit_indicator)
                statement.setString(6, transaction.status)

                val date = transaction.booking_date
                if (date != null) {
                    statement.setDate(7, Date.valueOf(date))
                } else {
                    statement.setNull(7, Types.DATE)
                }

                statement.setString(
                    8,
                    transaction.remittance_information.joinToString(" ")
                )

                return statement.executeUpdate() > 0
            }
        }
    }

    fun saveAll(accountUid: String, transactions: List<Transaction>): Int {
        var inserted = 0

        transactions.forEach { transaction ->
            if (save(accountUid, transaction)) {
                inserted++
            }
        }

        return inserted
    }

    fun findAll(accountUid: String): List<StoredTransaction> {
        val sql = """
        SELECT
            id,
            account_uid,
            entry_reference,
            amount,
            currency,
            credit_debit_indicator,
            status,
            booking_date,
            description,
            created_at
        FROM transactions
        WHERE account_uid = ?
        ORDER BY booking_date DESC, id DESC
    """.trimIndent()

        DatabaseFactory.connect().use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, accountUid)

                statement.executeQuery().use { result ->
                    val transactions = mutableListOf<StoredTransaction>()

                    while (result.next()) {
                        transactions.add(
                            StoredTransaction(
                                id = result.getLong("id"),
                                accountUid = result.getString("account_uid"),
                                entryReference = result.getString("entry_reference"),
                                amount = result.getBigDecimal("amount"),
                                currency = result.getString("currency"),
                                creditDebitIndicator = result.getString("credit_debit_indicator"),
                                status = result.getString("status"),
                                bookingDate = result.getDate("booking_date")?.toLocalDate(),
                                description = result.getString("description"),
                                createdAt = result.getTimestamp("created_at")
                            )
                        )
                    }

                    return transactions
                }
            }
        }
    }
}


data class StoredTransaction(
    val id: Long,
    val accountUid: String,
    val entryReference: String?,
    val amount: BigDecimal,
    val currency: String,
    val creditDebitIndicator: String?,
    val status: String?,
    val bookingDate: LocalDate?,
    val description: String?,
    val createdAt: Timestamp?
)

