package com.brunodm99.bankmonitor.service

import com.brunodm99.bankmonitor.banking.EnableBankingClient
import com.brunodm99.bankmonitor.repository.SyncHistoryRepository
import com.brunodm99.bankmonitor.repository.TransactionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.Serializable

@Serializable
data class SyncResult(
    val received: Int,
    val inserted: Int,
    val success: Boolean,
    val message: String
)

class BankSyncService(
    private val banking: EnableBankingClient
) {
    suspend fun synchronize(accountUid: String): SyncResult {
        return try {
            val response = banking.getTransactions(accountUid)
            val received = response.transactions.size
            val inserted = TransactionRepository.saveAll(accountUid, response.transactions)

            SyncHistoryRepository.save(
                accountUid,
                received,
                "SUCCESS"
            )

            SyncResult(received, inserted, true, "Sincronización completada correctamente.")
        } catch (e: Exception) {
            if (e is CancellationException) {
                currentCoroutineContext().ensureActive()
            }
            try {
                SyncHistoryRepository.save(
                    accountUid,
                    0,
                    "ERROR",
                    e.message ?: "Error desconocido."
                )
            } catch (_: Exception) {}

            SyncResult(
                0, 0, false, "Error durante la sincronización"
            )
        }
    }
}