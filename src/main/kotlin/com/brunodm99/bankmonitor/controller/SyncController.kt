package com.brunodm99.bankmonitor.controller

import com.brunodm99.bankmonitor.config.ApplicationDependenciesKey
import com.brunodm99.bankmonitor.model.BankSessionManager
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.syncRoutes() {
    post("/api/sync") {
        val session = BankSessionManager.load()

        if (session == null) {
            call.respond(
                HttpStatusCode.ServiceUnavailable,
                mapOf("error" to "No hay ninguna cuenta bancaria autorizada")
            )
            return@post
        }

        val dependencies = application.attributes[ApplicationDependenciesKey]

        val result = dependencies.bankSyncService.synchronize(session.accountUid)

        if (result.success) {
            call.respond(HttpStatusCode.OK, result)
        } else {
            call.respond(HttpStatusCode.InternalServerError, result)
        }
    }
}