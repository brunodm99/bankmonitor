package com.brunodm99.bankmonitor.config

import io.github.cdimascio.dotenv.dotenv

object AppConfig {
    private val env = dotenv {
        directory = "./"
        filename = "project.env"
        ignoreIfMissing = true
    }


    private fun get(key: String): String =
        System.getenv(key) ?: env[key]
        ?: error("Missing environment variable: $key")

    val dbHost = get("DB_HOST")
    val dbPort = get("DB_PORT").toInt()
    val dbName = get("DB_NAME")
    val dbUser = get("DB_USER")
    val dbPassword = get("DB_PASSWORD")

    val enableBankingAppId = get("ENABLE_BANKING_APP_ID")
    val privateKeyPath = get("ENABLE_BANKING_PRIVATE_KEY_PATH")

    val apiKey = get("BANKMONITOR_API_KEY")
}