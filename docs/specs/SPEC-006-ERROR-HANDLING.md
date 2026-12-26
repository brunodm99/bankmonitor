# SPEC-006: Global Error Handling

## 1. Objetivo

Definir un mecanismo centralizado de gestión de errores HTTP en BankMonitor mediante el plugin StatusPages de Ktor.

El objetivo es proporcionar respuestas JSON uniformes, evitar la exposición de información interna y facilitar el diagnóstico de errores.

## 2. Tecnologías

- Kotlin
- Ktor Server
- Ktor StatusPages
- Kotlinx Serialization

## 3. Arquitectura

La gestión de errores será responsabilidad de un componente centralizado dentro de la configuración de Ktor.

Archivo previsto:

```text
config/StatusPagesConfig.kt
```

La configuración se registrará durante la inicialización de `Application`.

Los controladores no deberán implementar manualmente el tratamiento de excepciones generales.

## 4. Tipos de errores

Se contemplan las siguientes categorías:

| Categoría | Código HTTP | Descripción |
|---|---|---|
| Error de validación | 400 | Petición incorrecta |
| No autenticado | 401 | API Key ausente o incorrecta |
| Recurso inexistente | 404 | Endpoint o recurso no encontrado |
| Conflicto | 409 | Operación incompatible con el estado actual |
| Error interno | 500 | Error inesperado del servidor |
| Servicio no disponible | 503 | Dependencia externa no disponible |

Los códigos específicos se utilizarán cuando corresponda al tipo de error.

## 5. Formato de respuesta

Las respuestas de error utilizarán JSON.

Formato:

```json
{
  "error": {
    "code": "INTERNAL_SERVER_ERROR",
    "message": "Se ha producido un error interno"
  }
}
```

Propiedades:

| Propiedad | Tipo | Descripción |
|---|---|---|
| code | String | Código identificativo del error |
| message | String | Mensaje descriptivo seguro |

## 6. Gestión de excepciones

StatusPages gestionará las excepciones no controladas que se produzcan durante el procesamiento de peticiones.

La implementación deberá:

1. Identificar el tipo de excepción.
2. Determinar el código HTTP correspondiente.
3. Generar una respuesta JSON uniforme.
4. Registrar información técnica mediante el sistema de logging.
5. Evitar exponer trazas, rutas internas o detalles de implementación.

Las excepciones de cancelación de corrutinas no deberán tratarse como errores internos ordinarios.

## 7. Seguridad

- No se devolverán stack traces al cliente.
- No se expondrán credenciales ni API Keys.
- No se expondrán tokens de Enable Banking.
- No se devolverán mensajes internos de excepciones externas sin filtrar.
- Los registros deberán evitar información bancaria sensible.
- Los errores de autenticación mantendrán HTTP 401.

## 8. Integración con Ktor

Se utilizará el plugin StatusPages.

La configuración se instalará durante la inicialización de la aplicación.

Los controladores podrán seguir devolviendo respuestas HTTP específicas cuando el error sea conocido y controlado.

StatusPages actuará como mecanismo centralizado para las excepciones no gestionadas.

## 9. Logging

Los errores deberán registrarse utilizando el sistema de logging existente.

Se distinguirán:

- Errores esperados de negocio.
- Errores de comunicación con servicios externos.
- Errores inesperados de aplicación.

No se registrarán claves de autenticación, tokens ni información bancaria confidencial.

## 10. Criterios de aceptación

La funcionalidad se considerará terminada cuando:

- StatusPages esté instalado correctamente.
- Los errores inesperados devuelvan HTTP 500.
- Las respuestas de error tengan un formato JSON uniforme.
- No se expongan trazas internas.
- Los errores de autenticación sigan devolviendo HTTP 401.
- La aplicación continúe funcionando correctamente cuando no se produzcan errores.
- La compilación y las pruebas correspondientes finalicen correctamente.
