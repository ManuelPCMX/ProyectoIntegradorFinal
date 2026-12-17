---
titulo: Diccionario de datos
indice: secciones
---

## 1. Convenciones

Cada tabla es un archivo TSV en UTF-8 cuya primera fila contiene los nombres de las columnas. Los tabuladores y los saltos de línea del texto se guardan escapados.

| Elemento | Formato |
|---|---|
| Clave primaria (PK) | Entero positivo asignado por el sistema, salvo el folio |
| Fecha | `AAAA-MM-DDThh:mm`, con segundos si existen, en la hora local del servidor |
| Booleano | `1` verdadero, `0` falso |
| Vacío | Sin valor |

![Modelo entidad-relación](entidad_relacion.png)

### Del modelo lógico al físico

| Modelo lógico | Archivo |
|---|---|
| USUARIO | `usuarios.tsv` |
| LABORATORIO | `laboratorios.tsv` |
| EQUIPO | `equipos.tsv` |
| TIPO_FALLA | `tipos_falla.tsv` |
| SOLICITUD | `solicitudes.tsv` |
| EVENTO_HISTORIAL | `historial.tsv` |
| VINCULACION | `vinculaciones.tsv` |
| NOTIFICACION | `notificaciones.tsv` |

En los archivos, la clave de cada tabla se llama `id` y las referencias usan el sufijo `_id`. Un TSV no comprueba las referencias: la aplicación las valida al capturar.

![Modelo lógico relacional](modelo_logico.png)

## 2. usuarios.tsv

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | Entero, PK | Sí | Identificador |
| usuario | Texto, único | Sí | Nombre con el que inicia sesión |
| nombre | Texto | Sí | Nombre completo |
| correo | Texto | Sí | Correo para los avisos |
| rol | Lista | Sí | `SOLICITANTE`, `TECNICO`, `COORDINADOR` o `ADMINISTRADOR` |
| hash_contrasena | Texto | Sí | `pbkdf2-sha256$iteraciones$sal$hash`; nunca la contraseña |
| activo | Booleano | Sí | `0` impide iniciar sesión |
| intentos_fallidos | Entero | Sí | Vuelve a 0 al entrar |
| bloqueado_hasta | Fecha | No | Fin del bloqueo por intentos fallidos |

## 3. laboratorios.tsv

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | Entero, PK | Sí | Identificador |
| nombre | Texto | Sí | Nombre visible |
| ubicacion | Texto | No | Edificio y piso |
| activo | Booleano | Sí | `0` deja de ofrecerse al registrar |

## 4. equipos.tsv

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | Entero, PK | Sí | Identificador |
| laboratorio_id | Entero, FK | Sí | Laboratorio al que pertenece |
| codigo | Texto | Sí | Etiqueta del equipo, por ejemplo `L1-PC01` |
| descripcion | Texto | No | Tipo o ubicación |
| activo | Booleano | Sí | `0` deja de ofrecerse |

## 5. tipos_falla.tsv

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | Entero, PK | Sí | Identificador |
| nombre | Texto | Sí | Por ejemplo, «No enciende» |
| activo | Booleano | Sí | `0` deja de ofrecerse |

## 6. solicitudes.tsv

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| folio | Texto, PK | Sí | `SOL-AAAA-NNNN`; consecutivo por año |
| solicitante_id | Entero, FK | Sí | Usuario que registró |
| laboratorio_id | Entero, FK | Sí | Laboratorio de la falla |
| equipo_id | Entero, FK | No | Vacío significa «sin equipo específico» |
| tipo_falla_id | Entero, FK | Sí | Tipo de falla |
| descripcion | Texto | Sí | De 10 a 1000 caracteres |
| afecta_servicio | Booleano | Sí | Indicador de impacto; `1` obliga prioridad Alta |
| prioridad | Lista | No | `ALTA`, `MEDIA` o `BAJA`; vacía hasta asignar, salvo con impacto |
| estado | Lista | Sí | `REGISTRADA`, `ASIGNADA`, `EN_ATENCION`, `EN_ESPERA` o `CERRADA` |
| tecnico_id | Entero, FK | No | Técnico responsable; uno solo (RN-02) |
| fecha_registro | Fecha | Sí | Momento del registro |
| fecha_asignacion | Fecha | No | Primera asignación; una reasignación no la cambia |
| fecha_cierre | Fecha | No | Momento del cierre |
| solucion | Texto | No | Obligatoria al cerrar, 10 caracteres o más (RN-04) |
| cerrada_por_id | Entero, FK | No | Usuario que cerró |

## 7. historial.tsv

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | Entero, PK | Sí | Identificador |
| folio | Texto, FK | Sí | Solicitud |
| fecha | Fecha | Sí | Momento del evento |
| autor_id | Entero, FK | Sí | Usuario que actuó |
| tipo | Lista | Sí | `REGISTRO`, `VINCULACION`, `ASIGNACION`, `REASIGNACION`, `CAMBIO_ESTADO`, `COMENTARIO` o `CIERRE` |
| estado_anterior | Lista | No | Estado antes del evento |
| estado_nuevo | Lista | No | Estado después del evento |
| detalle | Texto | No | Comentario o explicación |

Las filas del historial solo se agregan; la aplicación no las modifica ni las borra.

## 8. vinculaciones.tsv

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| folio | Texto, FK | Sí | Solicitud existente |
| usuario_id | Entero, FK | Sí | Persona que reportó la misma falla; sin repetirse por folio |
| fecha | Fecha | Sí | Momento de la vinculación |

## 9. notificaciones.tsv

| Columna | Tipo | Obligatorio | Descripción y reglas |
|---|---|---|---|
| id | Entero, PK | Sí | Identificador |
| usuario_id | Entero, FK | Sí | Destinatario |
| folio | Texto, FK | Sí | Solicitud |
| fecha | Fecha | Sí | Momento del aviso |
| asunto | Texto | Sí | Título |
| mensaje | Texto | Sí | Folio, estado y explicación |
| leida | Booleano | Sí | `1` si ya se marcó como leída |

## 10. Otros archivos

`correos-salientes.txt` es el buzón de salida: cada aviso se agrega como texto. No es una tabla y puede vaciarse sin afectar al sistema.
