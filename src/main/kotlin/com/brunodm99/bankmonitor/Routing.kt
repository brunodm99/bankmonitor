package com.brunodm99.bankmonitor

import com.brunodm99.bankmonitor.controller.syncRoutes
import com.brunodm99.bankmonitor.controller.transactionRoutes
import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respondText
import io.ktor.server.routing.routing
import io.ktor.server.routing.get

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("BankMonitor API is running.")
        }

        authenticate("api-key"){
            transactionRoutes()
            syncRoutes()
        }
    }
}