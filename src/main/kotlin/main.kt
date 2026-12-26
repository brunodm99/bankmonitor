import com.brunodm99.bankmonitor.config.AppConfig
import com.brunodm99.bankmonitor.banking.EnableBankingAuth
import com.brunodm99.bankmonitor.banking.EnableBankingClient
import com.brunodm99.bankmonitor.model.BankSessionManager
import com.brunodm99.bankmonitor.repository.TransactionRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

suspend fun main() {
    val appId = AppConfig.enableBankingAppId
    val privateKeyPath = AppConfig.privateKeyPath

    println("Iniciando BankMonitor...")

    val token = EnableBankingAuth.generateToken(appId, privateKeyPath)
    val httpclient = HttpClient(CIO){
        expectSuccess = false
    }

    httpclient.use { client ->
        val banking = EnableBankingClient(client, token)

        val savedSession = BankSessionManager.load()

        val session = if(
            savedSession != null &&
            banking.isSessionAuthorized(savedSession.sessionId)
        ) {
            println("Reutilizando sesión bancaria existente.")
            savedSession
        } else {
            println("Es necesario autorizar la cuenta.")

            val authorization = banking.startAuthorization()

            val authorizationUrl = Json
                .parseToJsonElement(authorization)
                .jsonObject["url"]!!
                .jsonPrimitive.content

            println("Abre esta URL para autorizar tu cuenta.")
            println(authorizationUrl)
            println("Introduzca el código de estado: ")
            val stateCode = readln()
            println("Introduzca el código: ")
            val code = readln()
            val newSession = banking.completeAuthorization(code, stateCode)
            BankSessionManager.save(newSession)
            println("Autorización completada correctamente.")
            println("Sesión bancaria guardada.")
            newSession
        }

        println("Consultando movimientos...")
        val response = banking.getTransactions(session.accountUid)
        val inserted = TransactionRepository.saveAll(session.accountUid, response.transactions)

        println("Movimientos recibidos: ${response.transactions.size}")
        println("Movimientos nuevos: $inserted")

        println("Leyendo de la base de datos")
        val received = TransactionRepository.findAll(session.accountUid)

        received.take(5).forEach { transaction ->
            println("Fecha: ${transaction.bookingDate}")
            println("Concepto: ${transaction.description}")
            println("Importe: ${transaction.amount} ${transaction.currency}")
        }

    }

    println("BankMonitor finalizado.")

}
