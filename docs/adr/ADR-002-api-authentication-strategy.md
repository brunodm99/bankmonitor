# ADR-002: API Authentication Strategy

- **Status:** Accepted
- **Date:** 2026-12-26

## Context

BankMonitor expone una API REST que permite consultar movimientos bancarios y ejecutar sincronizaciones con Enable Banking.

Estos endpoints proporcionan acceso a información financiera personal y deben estar protegidos frente a accesos no autorizados.

La aplicación está diseñada inicialmente para uso personal y tendrá un número reducido de clientes autorizados.

Se necesita un mecanismo de autenticación sencillo, que no requiera implementar un sistema completo de usuarios, contraseñas o gestión de sesiones.

## Decision

Se utilizará autenticación mediante API Key compartida.

La implementación utilizará el sistema de autenticación de Ktor mediante un proveedor personalizado.

La clave:

- Se almacenará en la variable de entorno `BANKMONITOR_API_KEY`.
- Se enviará mediante la cabecera HTTP `X-API-Key`.
- Se comparará mediante `MessageDigest.isEqual()`.
- No se almacenará en el repositorio Git.
- Será obligatoria para todos los endpoints que expongan información bancaria o permitan ejecutar operaciones.

El endpoint de estado de la aplicación permanecerá público.

## Protected Endpoints

| Method | Endpoint | Authentication |
|---|---|---|
| GET | / | Public |
| GET | /api/transactions | API Key |
| POST | /api/sync | API Key |

## Alternatives Considered

### JWT Authentication

Permite utilizar tokens firmados con información adicional y establecer mecanismos de expiración.

Se descarta inicialmente porque introduce complejidad innecesaria para una aplicación personal con pocos clientes.

### OAuth2

Proporciona mecanismos estandarizados de autorización y delegación de acceso.

Se descarta porque no existe actualmente la necesidad de gestionar múltiples usuarios o aplicaciones externas.

### HTTP Basic Authentication

Permite autenticar mediante usuario y contraseña.

Se descarta porque requiere gestionar credenciales de usuario y no aporta ventajas relevantes frente a una API Key para el escenario actual.

## Consequences

### Positive

- Implementación sencilla.
- Integración nativa con Ktor.
- No requiere base de datos de usuarios.
- Configuración mediante variables de entorno.
- Protección centralizada de los endpoints.

### Negative

- Todos los clientes autorizados comparten inicialmente la misma clave.
- La revocación implica cambiar la clave configurada.
- No permite identificar individualmente a cada cliente.
- No proporciona permisos diferenciados.

## Security Considerations

- Las comunicaciones externas deberán utilizar HTTPS.
- La clave nunca deberá aparecer en URLs, logs o repositorios.
- Las peticiones sin clave válida recibirán HTTP 401.
- No se considerará la API Key un sustituto de otras medidas de seguridad de red.
- Se podrá incorporar rotación de claves, rate limiting o autenticación más avanzada en el futuro.

## Future Considerations

Si BankMonitor evoluciona hacia múltiples usuarios o clientes independientes, se evaluará la migración a un sistema de autenticación con identidades y permisos individuales.