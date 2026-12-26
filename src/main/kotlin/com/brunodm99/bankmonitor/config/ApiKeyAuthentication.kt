package com.brunodm99.bankmonitor.config

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import java.security.MessageDigest

fun Application.configureSecurity() {
    install(Authentication) {
        provider("api-key") {
            authenticate { context ->
                val providedKey =
                    context.call.request.headers["X-API-Key"]

                val valid = providedKey != null &&
                        MessageDigest.isEqual(
                            providedKey.toByteArray(),
                            AppConfig.apiKey.toByteArray()
                        )

                if (valid) {
                    context.principal(UserIdPrincipal("bankmonitor"))
                } else {
                    context.challenge(
                        "ApiKey",
                        AuthenticationFailedCause.InvalidCredentials
                    ) { challenge, call ->
                        call.respond(
                            HttpStatusCode.Unauthorized,
                            mapOf("error" to "API Key inválida o ausente")
                        )
                        challenge.complete()
                    }
                }
            }
        }
    }
}