package com.brunodm99.bankmonitor.database

import com.brunodm99.bankmonitor.config.AppConfig
import java.sql.Connection
import java.sql.DriverManager

object DatabaseFactory {
    fun connect(): Connection {
        val host = AppConfig.dbHost
        val port = AppConfig.dbPort
        val database = AppConfig.dbName
        val user = AppConfig.dbUser
        val password = AppConfig.dbPassword

        val url = "jdbc:mysql://$host:$port/$database"

        return DriverManager.getConnection(url, user, password)
    }

    fun testConnection(): Boolean {
        return try {
            connect().use { connection -> connection.isValid(5) }
        }catch (e: Exception) {
            println("Error conectando con MariDb: ${e.message}")
            false
        }
    }
}