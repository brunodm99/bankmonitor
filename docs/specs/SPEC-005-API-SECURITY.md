# SPEC-005: API Security

## 1. Objetivo

Definir el mecanismo de autenticación y protección de los endpoints de BankMonitor.

La API utiliza autenticación mediante API Key para impedir el acceso no autorizado a las operaciones bancarias.

## 2. Mecanismo de autenticación

Se utiliza el sistema de autenticación de Ktor mediante un proveedor personalizado.

La autenticación se realiza mediante una clave privada compartida entre el backend y los clientes autorizados.

## 3. Configuración

La clave se almacena como variable de entorno en el archivo project.env.

Variable:

```env
BANKMONITOR_API_KEY=clave_privada
```

La clave:

- No debe incluirse en el repositorio Git.
- No debe aparecer en los registros de la aplicación.
- No debe enviarse en parámetros de URL.
- Debe mantenerse privada.

El archivo project.env debe estar incluido en `.gitignore`.

## 4. Cabecera HTTP

Todas las peticiones a endpoints protegidos deben incluir:

```http
X-API-Key: clave_privada
```

El backend recupera el valor de esta cabecera y lo compara con la clave configurada.

## 5. Implementación

La autenticación se implementa en:

```text
config/ApiKeyAuthentication.kt
```

Se utiliza el proveedor personalizado `api-key` de Ktor.

La comparación de claves utiliza:

```kotlin
MessageDigest.isEqual()
```

Esto permite realizar una comparación resistente a ataques de temporización.

## 6. Endpoints protegidos

Los siguientes endpoints requieren autenticación:

| Método | Endpoint | Protección |
|---|---|---|
| GET | /api/transactions | API Key |
| POST | /api/sync | API Key |

El endpoint de estado:

| Método | Endpoint | Protección |
|---|---|---|
| GET | / | Público |

## 7. Respuestas de autenticación

### 7.1. Clave ausente

Si el cliente no proporciona la cabecera X-API-Key:

```http
HTTP/1.1 401 Unauthorized
```

### 7.2. Clave incorrecta

Si la clave proporcionada no coincide con la configurada:

```http
HTTP/1.1 401 Unauthorized
```

Respuesta JSON:

```json
{
  "error": "API Key inválida o ausente"
}
```

### 7.3. Clave correcta

Si la clave es válida, Ktor permite continuar con la ejecución de la ruta solicitada.

## 8. Configuración de Ktor

La autenticación se registra mediante:

```kotlin
configureSecurity()
```

Las rutas protegidas se agrupan mediante:

```kotlin
authenticate("api-key") {
    transactionRoutes()
    syncRoutes()
}
```

Esto evita implementar comprobaciones individuales en cada controlador.

## 9. Consideraciones de seguridad

- La API Key debe mantenerse fuera del código fuente.
- No se deben publicar claves en GitHub.
- Las comunicaciones externas deben utilizar HTTPS.
- No se debe exponer el backend directamente a Internet sin protección.
- Los clientes deben almacenar la clave de forma segura.
- No se deben registrar cabeceras de autenticación.
- Las respuestas de error no deben revelar información interna.

La autenticación mediante API Key identifica a los clientes que poseen la clave compartida, pero no proporciona identidades o permisos individuales.

## 10. Evolución futura

Se podrán incorporar mecanismos adicionales si las necesidades del proyecto cambian:

- Rotación de API Keys.
- Revocación de claves.
- Diferentes claves para distintos clientes.
- Limitación de peticiones (Rate Limiting).
- Registro de accesos.
- Restricciones adicionales de red.