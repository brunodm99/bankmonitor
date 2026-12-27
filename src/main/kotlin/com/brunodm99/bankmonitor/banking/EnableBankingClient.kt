package com.brunodm99.bankmonitor.banking

import com.brunodm99.bankmonitor.model.BankSession
import com.brunodm99.bankmonitor.model.TransactionsResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.security.MessageDigest
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

private const val BASE_URL = "https://api.enablebanking.com"

class EnableBankingClient(
    private val client: HttpClient,
    private val tokenProvider: EnableBankingTokenProvider
) {
    private val json = Json { ignoreUnknownKeys = true }
    private var pendingAuthorizationState: String? = null

    // Comprobar aplicación
    suspend fun getApplication(): String {
        val response = client.get("$BASE_URL/application") {
            bearerAuth(tokenProvider.getToken())
        }

        check(response.status.value == 200) {
            "Error consultando aplicación: ${response.bodyAsText()}"
        }

        return response.bodyAsText()
    }

    // Iniciar autorización bancaria
    suspend fun startAuthorization(): String {
        val state = UUID.randomUUID().toString()
        pendingAuthorizationState = state

        val validUntil = Instant.now()
            .plus(10, ChronoUnit.DAYS)
            .toString()

        val requestBody = """
            {
                "access": {
                    "valid_until": "$validUntil",
                    "balances": true,
                    "transactins": true
                },
                "aspsp": {
                    "name": "imagin",
                    "country": "ES"
                },
                "state": "$state",
                "redirect_url": "https://example.com/callback",
                "psu_type": "personal"
            }
        """.trimIndent()

        val authResponse = client.post("$BASE_URL/auth"){
            bearerAuth(tokenProvider.getToken())
            contentType(ContentType.Application.Json)
            setBody(requestBody)
        }

        check(authResponse.status.value == 200) {
            "Error iniciando autorización: ${authResponse.bodyAsText()}"
        }

        return authResponse.bodyAsText()
    }

    // Crear sesión bancaria
    suspend fun createSession(code: String): BankSession {
        val sessionResponse = client.post("$BASE_URL/sessions") {
            bearerAuth(tokenProvider.getToken())
            contentType(ContentType.Application.Json)
            setBody(
                buildJsonObject {
                    put("code", code)
                }.toString()
            )
        }

        check(sessionResponse.status.value == 200) {
            "Error creando sesión: ${sessionResponse.bodyAsText()}"
        }

        val data = json.parseToJsonElement(sessionResponse.bodyAsText()).jsonObject
        val sessionId = data["session_id"]!!.jsonPrimitive.content
        val account = data["accounts"]!!.jsonArray.first()
        val accountId = if (account is JsonObject) {
            account["uid"]!!.jsonPrimitive.content
        } else {
            account.jsonPrimitive.content
        }
        val validUntil = data["access"]!!
            .jsonObject["valid_until"]!!
            .jsonPrimitive.content

        return BankSession(
            sessionId = sessionId,
            accountUid = accountId,
            validUntil = validUntil
        )
    }

    // Comprobar estado de sesión
    suspend fun isSessionAuthorized(sessionId: String): Boolean {
        val response = client.get("$BASE_URL/sessions/$sessionId"){
            bearerAuth(tokenProvider.getToken())
        }
        if (response.status.value != 200) return false

        val data = json.parseToJsonElement(response.bodyAsText()).jsonObject

        return data["status"]?.jsonPrimitive?.content == "AUTHORIZED"
    }

    // Consultar movimientos
    suspend fun getTransactions(accountUid: String): TransactionsResponse {
        val response = client.get("$BASE_URL/accounts/${accountUid}/transactions") {
            bearerAuth(tokenProvider.getToken())
        }

        check(response.status.value == 200) {
            "Error consultando movimientos: ${response.bodyAsText()}"
        }
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun completeAuthorization(code: String, receivedState: String): BankSession {
        val expectedState = pendingAuthorizationState ?: error("No hay ninguna autorización pendiente.")

        check(MessageDigest.isEqual(
            expectedState.toByteArray(),
            receivedState.toByteArray()
        )){
            "El estado de autorización no coincide."
        }

        pendingAuthorizationState = null
        return createSession(code)
    }
}