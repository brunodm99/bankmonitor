package com.brunodm99.bankmonitor.banking

import kotlin.concurrent.Volatile

class EnableBankingTokenProvider(
    private val appId: String,
    private val privateKeyPath: String,
) {
    companion object {
        private const val RENEWAL_MARGIN_SECONDS = 300L
    }

    @Volatile
    private var currentToken: String? = null

    @Volatile
    private var expirationTime: Long = 0

    fun getToken(): String {
        val now = System.currentTimeMillis() / 1000
        val cachedToken = currentToken

        if(cachedToken != null &&
            now < expirationTime - RENEWAL_MARGIN_SECONDS
        ) {
            return cachedToken
        }

        synchronized(this) {
            val currentTime = System.currentTimeMillis() / 1000
            val token = currentToken

            if(token != null &&
                currentTime < expirationTime - RENEWAL_MARGIN_SECONDS
            ) {
                return token
            }

            val newToken = EnableBankingAuth.generateToken(appId, privateKeyPath)

            currentToken = newToken
            expirationTime = currentTime + EnableBankingAuth.TOKEN_LIETIME_SECONDS

            return newToken
        }
    }
}