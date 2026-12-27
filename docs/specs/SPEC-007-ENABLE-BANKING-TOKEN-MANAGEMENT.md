# SPEC-007 — Enable Banking Token Management

## 1. Objetivo

Implementar una gestión centralizada del JWT utilizado para autenticar las peticiones a Enable Banking.

Actualmente, el JWT se genera al iniciar BankMonitor y tiene una duración de una hora. Esto puede provocar errores de autenticación cuando el token caduca mientras la aplicación continúa ejecutándose.

La nueva implementación debe gestionar automáticamente su generación y renovación.

## 2. Alcance

Esta funcionalidad incluye:

- Generación del JWT mediante la clave privada configurada.
- Gestión centralizada del token.
- Control de la fecha de expiración.
- Renovación automática antes de la caducidad.
- Reutilización del token mientras siga siendo válido.
- Integración con EnableBankingClient.
- Gestión de errores durante la generación del JWT.

## 3. Arquitectura propuesta

Se introduce un componente denominado `EnableBankingTokenProvider`.

Responsabilidades:

- Generar un JWT válido.
- Mantener el token actual en memoria.
- Controlar su fecha de expiración.
- Renovarlo cuando sea necesario.
- Proporcionar el token a los componentes que realizan peticiones HTTP.

### Flujo de funcionamiento

1. EnableBankingClient necesita realizar una petición.
2. Solicita un token a EnableBankingTokenProvider.
3. El proveedor comprueba si existe un token válido.
4. Si el token sigue siendo válido, lo devuelve.
5. Si está próximo a caducar o ya ha caducado, genera uno nuevo.
6. EnableBankingClient utiliza el token obtenido.

## 4. Renovación del JWT

El proveedor debe:

- Evitar utilizar tokens caducados.
- Renovar el token antes de su expiración.
- Utilizar la duración configurada para los JWT de Enable Banking.
- Evitar generar un token nuevo en cada petición.
- Evitar generar varios tokens simultáneamente cuando llegan varias peticiones concurrentes.

La renovación consiste en generar y firmar un nuevo JWT mediante la clave privada existente.

No se contempla utilizar un OAuth refresh token.

## 5. Seguridad

- La clave privada seguirá almacenada fuera del código fuente.
- El JWT permanecerá únicamente en memoria.
- No se almacenarán JWT en MariaDB.
- No se registrará el contenido del JWT en los logs.
- Los errores no deben revelar información sensible.
- No se expondrán tokens mediante endpoints REST.

## 6. Integración

Se integrará