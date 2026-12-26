# SPEC-004: REST API

## 1. Objetivo

Definir la arquitectura y el funcionamiento de la API REST de BankMonitor.

La aplicación funciona exclusivamente como backend, permitiendo que clientes externos consuman sus funcionalidades mediante peticiones HTTP.

No se contempla implementar una interfaz gráfica dentro del backend.

## 2. Tecnologías

- Kotlin
- Ktor Server
- Ktor Netty
- Kotlinx Serialization
- MySQL
- JDBC
- Gradle

## 3. Arquitectura

La aplicación sigue una arquitectura organizada por responsabilidades:

```text
com.brunodm99.bankmonitor/
├── Application.kt
├── Routing.kt
├── banking/
├── config/
│   ├── AppConfig.kt
│   ├── ApplicationDependencies.kt
│   └── ApiKeyAuthentication.kt
├── controller/
│   ├── TransactionController.kt
│   └── SyncController.kt
├── database/
├── dto/
│   └── TransactionResponseDto.kt
├── model/
├── repository/
└── service/
    └── BankSyncService.kt
```

### Responsabilidades

- Application: inicialización de la aplicación.
- Routing: configuración de rutas HTTP.
- Config: configuración y dependencias.
- Controller: gestión de peticiones HTTP.
- DTO: objetos destinados a las respuestas de la API.
- Repository: acceso a la base de datos.
- Service: lógica de negocio.
- Banking: comunicación con Enable Banking.

## 4. Inicialización

Ktor utiliza `EngineMain` como punto de entrada.

El módulo principal realiza las siguientes operaciones:

1. Comprueba la conexión con MySQL.
2. Inicializa el esquema de base de datos.
3. Genera la autorización JWT necesaria para Enable Banking.
4. Inicializa HttpClient.
5. Construye EnableBankingClient.
6. Inicializa BankSyncService.
7. Registra las dependencias de la aplicación.
8. Configura la autenticación.
9. Registra las rutas.

El cliente HTTP se cierra cuando Ktor detiene la aplicación.

## 5. Serialización

La API utiliza Kotlinx Serialization mediante el plugin ContentNegotiation de Ktor.

Las respuestas de tipo JSON se generan automáticamente.

Los DTO permiten separar los modelos internos de los objetos expuestos por la API.

### TransactionResponseDto

Representa una transacción devuelta al cliente.

Propiedades:

| Propiedad | Tipo |
|---|---|
| id | Long |
| amount | String |
| currency | String |
| creditDebitIndicator | String? |
| status | String? |
| bookingDate | String? |
| description | String? |

El importe se representa mediante String para conservar su precisión decimal.

## 6. Endpoints

### 6.1. Estado de la API

**GET /**

Comprueba que el backend está funcionando.

Respuesta:

```text
BankMonitor API is running
```

Este endpoint es público.

### 6.2. Consultar transacciones

**GET /api/transactions**

Obtiene las transacciones almacenadas en MySQL correspondientes a la única cuenta bancaria autorizada.

El identificador de cuenta se recupera mediante BankSessionManager.

No es necesario proporcionar accountUid en la petición.

Respuesta correcta:

- HTTP 200 OK
- Array JSON de TransactionResponseDto.

### 6.3. Sincronizar transacciones

**POST /api/sync**

Solicita una sincronización manual con Enable Banking.

Flujo:

1. Recupera la sesión bancaria.
2. Comprueba que existe una cuenta autorizada.
3. Ejecuta BankSyncService.synchronize().
4. Obtiene las transacciones del banco.
5. Guarda las transacciones nuevas en MySQL.
6. Registra el resultado en el historial de sincronización.
7. Devuelve el resultado al cliente.

Si no existe una sesión bancaria, devuelve HTTP 503 Service Unavailable.

Si la sincronización termina correctamente, devuelve HTTP 200 OK.

Si falla, devuelve HTTP 500 Internal Server Error.

### 6.4. SyncResult

Representa el resultado de una sincronización.

| Propiedad | Tipo | Descripción |
|---|---|---|
| received | Int | Movimientos recibidos |
| inserted | Int | Movimientos insertados |
| success | Boolean | Resultado de la operación |
| message | String | Mensaje descriptivo |

## 7. Gestión de dependencias

ApplicationDependencies centraliza las dependencias compartidas:

- HttpClient.
- EnableBankingClient.
- BankSyncService.

Se almacenan en los atributos de Application mediante ApplicationDependenciesKey.

Los controladores acceden a estas dependencias a través de la instancia de Application.

## 8. Cuenta bancaria

BankMonitor está diseñado inicialmente para trabajar con una única cuenta bancaria.

No se implementa selección de cuentas ni gestión de múltiples cuentas.

El identificador accountUid se obtiene de la sesión bancaria almacenada.

## 9. Restricciones

- El backend no incluye frontend.
- No se implementa gestión de múltiples cuentas.
- Las operaciones bancarias se realizan mediante Enable Banking.
- Los datos de transacciones se almacenan en MySQL.
- Los endpoints bancarios requieren autenticación mediante API Key.

## 10. Evolución futura

Quedan pendientes:

- Gestión de errores global mediante StatusPages.
- Sincronización automática periódica.
- Sincronización al abrir el panel de un cliente.
- Callback de Enable Banking.
- Despliegue definitivo.
- Posibilidad de ampliar la API con nuevos endpoints.