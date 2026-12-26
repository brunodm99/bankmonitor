package com.brunodm99.bankmonitor.database

object DatabaseSchema {
    fun createTables() {
        DatabaseFactory.connect().use { connection ->
            connection.createStatement().use { statement ->
                statement.execute("""
                    CREATE TABLE IF NOT EXISTS bank_account (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        account_uid VARCHAR(255) NOT NULL UNIQUE,
                        bank_name VARCHAR(100) NOT NULL,
                        currency VARCHAR(3) DEFAULT 'EUR',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """.trimIndent())

                statement.execute("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        account_uid VARCHAR(255) NOT NULL,
                        entry_reference VARCHAR(255),
                        amount DECIMAL(15, 2) NOT NULL,
                        currency VARCHAR(3) NOT NULL,
                        credit_debit_indicator VARCHAR(10),
                        status VARCHAR(30),
                        booking_date DATE,
                        description TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        UNIQUE KEY unique_transaction (
                            account_uid,
                            entry_reference
                        )
                    )
                """.trimIndent())

                statement.execute("""
                    CREATE TABLE IF NOT EXISTS sync_history (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        account_uid VARCHAR(255) NOT NULL,
                        synced_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        transactions_found INT DEFAULT 0,
                        status VARCHAR(30) NOT NULL,
                        error_message TEXT
                    )
                """.trimIndent())

                statement.execute("""
                    CREATE TABLE IF NOT EXISTS app_settings (
                        setting_key VARCHAR(100) PRIMARY KEY,
                        setting_value TEXT
                    )
                """.trimIndent())
            }
        }

        println("Estructura de base de datos preparada.")
    }
}