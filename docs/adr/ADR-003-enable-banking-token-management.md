# ADR-003 — Enable Banking Token Management

- **Estado:** Aceptado
- **Fecha:** 2026-12-27

## 1. Contexto

Actualmente, `EnableBankingAuth` genera un JWT al iniciar la aplicación.

El token tiene una duración limitada de una hora. Como BankMonitor está diseñado para funcionar de forma continua, depender de un token generado exclusivamente durante el arranque puede provocar fallos de autenticación cuando expire.

Es necesario centralizar la gestión del JWT y controlar su ciclo de vida.

## 2. Decisión

Se implementará un componente `EnableBankingTokenProvider` responsable de gestionar el JWT utilizado por Enable Banking.

El proveedor:

- Mantendrá el token actual en memoria.
- Controlará su fecha de expiración.
- Reutilizará el token mientras sea válido.
- Generará uno nuevo antes de que expire.
- Gestionará las peticiones concurrentes para evitar renovaciones duplicadas.

La generación del JWT seguirá utilizando la clave privada y el mecanismo de firma existentes en `EnableBankingAuth`.

## 3. Alternativas consideradas

### A. Generar un JWT en cada petición

**Descartada.**

Generaría trabajo innecesario y aumentaría el número de operaciones de firma.

### B. Generar el JWT únicamente al arrancar

**Descartada.**

No permite mantener el servicio funcionando indefinidamente sin reiniciarlo.

### C. Implementar un proveedor centralizado de tokens

**Seleccionada.**

Permite reutilizar tokens válidos, controlar su expiración y centralizar la renovación.

## 4. Consecuencias

### Positivas

- Mayor estabilidad del servicio.
- Renovación transparente para EnableBankingClient.
- Menos operaciones de firma innecesarias.
- Gestión centralizada del ciclo de vida del JWT.
- Compatible con la arquitectura actual de BankMonitor.

### Negativas

- Se introduce un componente adicional.
- Es necesario gestionar correctamente la concurrencia.
- La generación del JWT pasa a depender de un proveedor compartido.

## 5. Seguridad

- El JWT solo se almacenará en memoria.
- La clave privada seguirá fuera del repositorio.
- No se registrará el contenido del token.
- No se expondrá el token mediante la API REST.