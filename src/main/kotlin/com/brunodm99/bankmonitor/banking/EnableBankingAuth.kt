package com.brunodm99.bankmonitor.banking

import java.io.File
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Base64
import kotlin.io.readText
import kotlin.text.replace
import kotlin.text.toByteArray
import kotlin.text.trimIndent

object EnableBankingAuth {
    const val TOKEN_LIETIME_SECONDS = 3600L

    fun generateToken(appId: String, privateKeyPath: String): String {
        val pem = File(privateKeyPath).readText()

        val keyContent = pem
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replace(Regex("\\s"), "")

        val keyBytes = Base64.getDecoder().decode(keyContent)

        val privateKey = KeyFactory.getInstance("RSA")
            .generatePrivate(PKCS8EncodedKeySpec(keyBytes))

        // Cabecera JWT
        val header = """
            {"typ":"JWT","alg":"RS256","kid":"$appId"}
        """.trimIndent()

        // Contenido JWT
        val now = System.currentTimeMillis() / 1000

        val payload = """
            {"is":"enablebanking.com","aud":"api.enablebanking.com","iat":"$now","exp":"${now + TOKEN_LIETIME_SECONDS}"}
        """.trimIndent()

        val encoder = Base64.getUrlEncoder().withoutPadding()
        val encodedHeader = encoder.encodeToString(header.toByteArray())
        val encodedPayload = encoder.encodeToString(payload.toByteArray())

        val unsignedToken = "$encodedHeader.$encodedPayload"

        //Firma RSA SHA-256
        val signer = Signature.getInstance("SHA256withRSA")
        signer.initSign(privateKey)
        signer.update(unsignedToken.toByteArray())

        val signature = encoder.encodeToString(signer.sign())

        return "$unsignedToken.$signature"
    }
}