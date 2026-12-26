package com.brunodm99.bankmonitor.config

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import kotlinx.serialization.Serializable
import kotlin.coroutines.cancellation.CancellationException

@Serializable
data class ApiErrorResponse(
    val error: ApiError
)

@Serializable
data class ApiError(
    val code: String,
    val message: String
)

fun Application.configureStatusPages() {
    val logger = environment.log

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            if(cause is CancellationException) {
                throw cause
            }

            logger.error(
                "Error inesperado durante una petición",
                cause
            )

            call.respond(
                HttpStatusCode.InternalServerError,
                ApiErrorResponse(
                    error = ApiError(
                        code = "INTERNAL_SERVER_ERROR",
                        message = "Se ha producido un error interno"
                    )
                )
            )
        }
    }
}