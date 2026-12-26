package com.brunodm99.bankmonitor.repository

import com.brunodm99.bankmonitor.database.DatabaseFactory
import kotlin.text.trimIndent
import kotlin.use

object SyncHistoryRepository {
    fun save(
        accountUid: String,
        transactionsFound: Int,
        status: String,
        errorMessage: String? = null
    ) {
        val sql = """
            INSERT INTO sync_history (
                account_uid,
                synced_at,
                transactions_found,
                status,
                error_message
            ) VALUES (?, CURRENT_TIMESTAMP, ?, ?, ?)
        """.trimIndent()

        DatabaseFactory.connect().use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, accountUid)
                statement.setInt(2, transactionsFound)
                statement.setString(3, status)
                statement.setString(4, errorMessage)
                statement.executeUpdate()
            }
        }
    }
}