---
titulo: Diccionario de datos
indice: secciones
---

## 1. Convenciones

Las ocho tablas están en una base de datos relacional H2, en el archivo `datos/sigsop.mv.db`. Su definición es `03_Software/database/esquema.sql`.

| Elemento | Formato |
|---|---|
| Clave primaria (PK) | `BIGINT` asignado por la base, salvo el folio |
| Clave foránea (FK) | La base rechaza una referencia inexistente |
| `TIMESTAMP` | Fecha y hora local del servidor |
| `BOOLEAN` | `TRUE` o `FALSE` |
| `VARCHAR(n)` | Texto de hasta n caracteres; sin n, sin límite propio |
| No obligatorio | Admite `NULL` |

![Modelo entidad-relación](entidad_relacion.png)

### Del modelo lógico al físico

| Modelo lógico | Tabla |
|---|---|
| USUARIO | `usuarios` |
| LABORATORIO | `laboratorios` |
| EQUIPO | `equipos` |
| TIPO_FALLA | `tipos_falla` |
| SOLICITUD | `solicitudes` |
| EVENTO_HISTORIAL | `historial` |
| VINCULACION | `vinculaciones` |
| NOTIFICACION | `notificaciones` |

La clave de cada tabla se llama `id` y las referencias usan el sufijo `_id`. La aplicación valida los datos al capturarlos y la base vuelve a comprobar las referencias, las listas de valores y las reglas RN-02, RN-03 y RN-04.

![Modelo lógico relacional](modelo_logico.png)

## 2. usuarios

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | BIGINT, PK | Sí | Identificador |
| usuario | VARCHAR(30), único | Sí | Nombre con el que inicia sesión |
| nombre | VARCHAR(80) | Sí | Nombre completo |
| correo | VARCHAR(320) | Sí | Correo para los avisos |
| rol | VARCHAR(20) | Sí | `SOLICITANTE`, `TECNICO`, `COORDINADOR` o `ADMINISTRADOR` |
| hash_contrasena | VARCHAR(255) | Sí | `pbkdf2-sha256$iteraciones$sal$hash`; nunca la contraseña |
| activo | BOOLEAN | Sí | `FALSE` impide iniciar sesión |
| intentos_fallidos | INTEGER | Sí | Vuelve a 0 al entrar |
| bloqueado_hasta | TIMESTAMP | No | Fin del bloqueo por intentos fallidos |

## 3. laboratorios

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | BIGINT, PK | Sí | Identificador |
| nombre | VARCHAR(60) | Sí | Nombre visible |
| ubicacion | VARCHAR | No | Edificio y piso |
| activo | BOOLEAN | Sí | `FALSE` deja de ofrecerse al registrar |

## 4. equipos

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | BIGINT, PK | Sí | Identificador |
| laboratorio_id | BIGINT, FK | Sí | Laboratorio al que pertenece |
| codigo | VARCHAR(60) | Sí | Etiqueta del equipo, por ejemplo `L1-PC01` |
| descripcion | VARCHAR | No | Tipo o ubicación |
| activo | BOOLEAN | Sí | `FALSE` deja de ofrecerse |

## 5. tipos_falla

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | BIGINT, PK | Sí | Identificador |
| nombre | VARCHAR(60) | Sí | Por ejemplo, «No enciende» |
| activo | BOOLEAN | Sí | `FALSE` deja de ofrecerse |

## 6. solicitudes

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| folio | VARCHAR(20), PK | Sí | `SOL-AAAA-NNNN`; consecutivo por año |
| solicitante_id | BIGINT, FK | Sí | Usuario que registró |
| laboratorio_id | BIGINT, FK | Sí | Laboratorio de la falla |
| equipo_id | BIGINT, FK | No | Vacío significa «sin equipo específico» |
| tipo_falla_id | BIGINT, FK | Sí | Tipo de falla |
| descripcion | VARCHAR(1000) | Sí | De 10 a 1000 caracteres |
| afecta_servicio | BOOLEAN | Sí | Indicador de impacto; `TRUE` obliga prioridad Alta |
| prioridad | VARCHAR(10) | No | `ALTA`, `MEDIA` o `BAJA`; vacía hasta asignar, salvo con impacto |
| estado | VARCHAR(15) | Sí | `REGISTRADA`, `ASIGNADA`, `EN_ATENCION`, `EN_ESPERA` o `CERRADA` |
| tecnico_id | BIGINT, FK | No | Técnico responsable; uno solo (RN-02) |
| fecha_registro | TIMESTAMP | Sí | Momento del registro |
| fecha_asignacion | TIMESTAMP | No | Primera asignación; una reasignación no la cambia |
| fecha_cierre | TIMESTAMP | No | Momento del cierre |
| solucion | VARCHAR | No | Obligatoria al cerrar, 10 caracteres o más (RN-04) |
| cerrada_por_id | BIGINT, FK | No | Usuario que cerró |

## 7. historial

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | BIGINT, PK | Sí | Identificador |
| folio | VARCHAR(20), FK | Sí | Solicitud |
| fecha | TIMESTAMP | Sí | Momento del evento |
| autor_id | BIGINT, FK | Sí | Usuario que actuó |
| tipo | VARCHAR(15) | Sí | `REGISTRO`, `VINCULACION`, `ASIGNACION`, `REASIGNACION`, `CAMBIO_ESTADO`, `COMENTARIO` o `CIERRE` |
| estado_anterior | VARCHAR(15) | No | Estado antes del evento |
| estado_nuevo | VARCHAR(15) | No | Estado después del evento |
| detalle | VARCHAR | No | Comentario o explicación |

Las filas del historial solo se agregan; la aplicación no las modifica ni las borra.

## 8. vinculaciones

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| folio | VARCHAR(20), PK, FK | Sí | Solicitud existente |
| usuario_id | BIGINT, PK, FK | Sí | Persona que reportó la misma falla; sin repetirse por folio |
| fecha | TIMESTAMP | Sí | Momento de la vinculación |

## 9. notificaciones

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | BIGINT, PK | Sí | Identificador |
| usuario_id | BIGINT, FK | Sí | Destinatario |
| folio | VARCHAR(20), FK | Sí | Solicitud |
| fecha | TIMESTAMP | Sí | Momento del aviso |
| asunto | VARCHAR | Sí | Título |
| mensaje | VARCHAR | Sí | Folio, estado y explicación |
| leida | BOOLEAN | Sí | `TRUE` si ya se marcó como leída |

## 10. Otros archivos

`correos-salientes.txt` es el buzón de salida: cada aviso se agrega como texto. No es una tabla y puede vaciarse sin afectar al sistema.

Los archivos `.tsv` son de las versiones 1.0.x. La 1.1.0 los copia a la base en el primer inicio y solo los vuelve a escribir al exportar los datos para regresar a la 1.0.1. Tienen las mismas tablas y columnas.
