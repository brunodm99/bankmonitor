package com.brunodm99.bankmomitor.com.brunodm99.bankmonitor.config.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class BankSession(
    val sessionId: String,
    val accountUid: String,
    val validUntil: String
) {
}

object BankSessionManager {
    private val sessionFile = File("data/bank-session.json")
    private val json = Json { prettyPrint = true }

    fun save(session: BankSession) {
        sessionFile.parentFile?.mkdirs()
        sessionFile.writeText(json.encodeToString(session))
        println("Saved session.")
    }

    fun load(): BankSession? {
        if (!sessionFile.exists()) return null

        return try {
            json.decodeFromString<BankSession>(sessionFile.readText())
        } catch (e: Exception){
            println("No se pudo recuperar la sesión.")
            null
        }
    }

    fun delete() {
        if(sessionFile.exists()) sessionFile.delete()
    }
}