---
titulo: Patrones y calidad interna
---

## 1. Patrón State: el ciclo de vida de una solicitud

### Problema

Una solicitud pasa por cinco estados y cada uno admite operaciones distintas. En la versión 0.9.0 esas reglas estaban repartidas en seis `switch`: cuatro en `ServicioSolicitudes` y dos en `ControladorSolicitudes`. Agregar un estado obligaba a encontrar y modificar los seis, y la pantalla podía ofrecer una acción que el servicio rechazaba.

### Solución

| Participante | Clase | Ubicación |
|---|---|---|
| Contexto | `Solicitud` | [Solicitud.java](../../03_Software/src/main/java/sigsop/dominio/Solicitud.java) |
| Estado | `EstadoDeSolicitud` | [EstadoDeSolicitud.java](../../03_Software/src/main/java/sigsop/dominio/EstadoDeSolicitud.java) |
| Estados concretos | `Registrada`, `Asignada`, `EnAtencion`, `EnEspera`, `Cerrada` | Clases anidadas en el mismo archivo |
| Relación con el dato guardado | `EstadoSolicitud.comportamiento()` | [EstadoSolicitud.java](../../03_Software/src/main/java/sigsop/dominio/EstadoSolicitud.java) |

![Estructura del patrón State](../04_Diseno_de_Software/Diagramas_UML/11_patron_state.png)

La solicitud delega en su estado actual:

```java
public TipoEvento asignar(long tecnico, Prioridad nueva, LocalDateTime momento) {
    return estado.comportamiento().asignar(this, tecnico, nueva, momento);
}
```

Cada estado declara solo lo que admite. Lo que no declara se rechaza:

```java
static final class EnAtencion extends ConTecnico {
    @Override
    public Set<EstadoSolicitud> destinosDelTecnico() {
        return Set.of(EstadoSolicitud.EN_ESPERA);
    }
}
```

![Estados y transiciones que implementa el patrón](../04_Diseno_de_Software/Diagramas_UML/07_estados_solicitud.png)

### Por qué este patrón

Una tabla de transiciones habría resuelto los cambios de estado, pero no las diferencias de comportamiento: asignar una solicitud registrada guarda la fecha y cambia el estado; asignar una que ya está en atención solo cambia al responsable. State reúne la regla y su efecto. El costo son más clases y un paso más al leer el código.

## 2. Otros patrones en el código

| Patrón | Ubicación | Qué aporta |
|---|---|---|
| Observer | [PublicadorDeEventos](../../03_Software/src/main/java/sigsop/notificaciones/PublicadorDeEventos.java) | El servicio publica un hecho sin conocer a quién avisa. Si un oyente falla, los demás continúan |
| Repository | [RepositorioSolicitudes](../../03_Software/src/main/java/sigsop/persistencia/RepositorioSolicitudes.java) | Las reglas no conocen el SQL; las pruebas usan la versión en memoria. En la 1.1.0 se cambiaron los archivos por una base de datos sin tocar el dominio |
| Factory | [FabricaDeRepositorios](../../03_Software/src/main/java/sigsop/persistencia/FabricaDeRepositorios.java) | `persistencia.tipo` elige la familia de repositorios |
| Decorator | [Filtros](../../03_Software/src/main/java/sigsop/web/Filtros.java) | Cada ruta se envuelve con autenticación, rol y CSRF |

```java
.agregar("POST", "/solicitudes/{folio}/asignar",
         conRol(conCsrf(solicitudes::asignar), Rol.COORDINADOR))
```

## 3. Acoplamiento y cohesión

Las métricas provienen de `metricas-v1.0.0.tsv`, generado por el pipeline. «Importaciones» cuenta las clases internas que usa cada componente.

### ServicioSolicitudes

| Aspecto | Evaluación |
|---|---|
| Responsabilidad | Casos de uso CU-01 a CU-05 |
| Dependencias | 4 interfaces o clases por constructor y 20 importaciones internas |
| Tamaño | 231 líneas, 14 métodos y 42 puntos de decisión |
| Cohesión | Media-alta: todo gira en torno a la solicitud, aunque la validación del registro es extensa |
| Acoplamiento | Medio: depende de abstracciones de persistencia, pero conoce muchos tipos del dominio |
| Mejora | Extraer la validación de `registrar` a una clase propia; hoy concentra cerca de 40 líneas |

### ControladorSolicitudes

| Aspecto | Evaluación |
|---|---|
| Responsabilidad | Traducir formularios y mostrar listas, detalle y acciones |
| Dependencias | 17 importaciones internas, sobre todo del dominio |
| Tamaño | 356 líneas, 24 métodos y 70 puntos de decisión; es la clase más grande |
| Cohesión | Media: mezcla la atención de rutas con la generación de HTML |
| Acoplamiento | Medio-alto: recibe el `Contenedor` completo en lugar de los servicios que usa |
| Mejora | Separar las vistas en otra clase y recibir solo los servicios necesarios |

### PublicadorDeEventos

| Aspecto | Evaluación |
|---|---|
| Responsabilidad | Entregar un hecho a los oyentes |
| Dependencias | Ninguna fuera de su paquete |
| Tamaño | 22 líneas, 2 métodos y 2 puntos de decisión |
| Cohesión | Alta: una sola tarea |
| Acoplamiento | Bajo: solo conoce la interfaz `OyenteDeSolicitudes` |
| Mejora | Reintentar o guardar los avisos fallidos; hoy solo se anotan en el registro |

### EstadoDeSolicitud

| Aspecto | Evaluación |
|---|---|
| Responsabilidad | Reglas de cada etapa |
| Dependencias | Solo el dominio |
| Tamaño | 96 líneas, 10 métodos y 4 puntos de decisión |
| Cohesión | Alta |
| Acoplamiento | Estrecho con `Solicitud`, propio del patrón y limitado al paquete |
| Mejora | Si aparecen más estados, pasar cada uno a su archivo |

### Dependencias entre paquetes

No hay ciclos y `sigsop.dominio` no depende de nadie. El punto por mejorar es `web → dominio` (45 importaciones): las vistas usan las entidades directamente. Objetos de presentación reducirían ese vínculo, con el costo de más código.

## 4. Refactorización: de seis switch a State

| Dato | Valor |
|---|---|
| Tarea y cambio | [#13](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/13), [PR #32](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/pull/32) |
| Prueba previa | Commit [c05c122](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/commit/c05c122): CP-43 y CP-47 describen el comportamiento actual |
| Refactorización | Commit [a887fe9](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/commit/a887fe9): 6 archivos, 307 líneas agregadas y 112 eliminadas |

### Antes

```java
boolean permitido = switch (anterior) {
    case ASIGNADA -> nuevo == EstadoSolicitud.EN_ATENCION;
    case EN_ATENCION -> nuevo == EstadoSolicitud.EN_ESPERA;
    case EN_ESPERA -> nuevo == EstadoSolicitud.EN_ATENCION;
    case REGISTRADA, CERRADA -> false;
};
if (!permitido) {
    throw new OperacionNoPermitida("No se puede pasar de «" + anterior.etiqueta() + "» a «"
            + (nuevo == null ? "?" : nuevo.etiqueta()) + "».");
}
s.setEstado(nuevo);
```

### Después

```java
EstadoSolicitud anterior = s.getEstado();
s.cambiarEstado(nuevo);
solicitudes.guardar(s);
```

### Medición

| Clase | Líneas antes | Líneas después | Decisiones antes | Decisiones después |
|---|---|---|---|---|
| `ServicioSolicitudes` | 269 | 231 | 55 | 42 |
| `ControladorSolicitudes` | 371 | 356 | 72 | 70 |
| `Solicitud` | 58 | 80 | 4 | 4 |
| `EstadoDeSolicitud` | No existía | 96 | No existía | 4 |
| Todo el sistema | 3785 | 3850 | | |

El sistema creció 65 líneas. La mejora no está en el tamaño, sino en que las reglas de estado pasaron de seis lugares a uno. Además, los `set` de `Solicitud` dejaron de ser públicos: ya no se puede cambiar su estado sin pasar por las reglas.

### Regresión

CP-43 recorre los 5 estados con 8 operaciones (40 combinaciones) y compara resultado, historial y mensaje. CP-47 revisa las acciones que ofrece la pantalla a cada rol.

| Momento | Resultado | Evidencia |
|---|---|---|
| Antes de refactorizar | 43 de 43 | [regresion-antes.txt](evidencias/regresion-antes.txt) |
| Después, sin modificar pruebas | 43 de 43 | [regresion-despues.txt](evidencias/regresion-despues.txt) |
| En CI | 43 de 43 | [Ejecución 49823552917](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/actions/runs/49823552917) |

## 5. Relación con los principios de diseño

| Principio | Cómo se aplica | Dónde no se cumple del todo |
|---|---|---|
| Responsabilidad única | Estados, horario, cifrado y avisos tienen su propia clase | `ControladorSolicitudes` atiende rutas y genera HTML |
| Abierto/cerrado | Un nuevo canal de aviso es un oyente más | Un nuevo estado también exige su valor en `EstadoSolicitud` |
| Sustitución de Liskov | Los repositorios en memoria y en base de datos implementan la misma interfaz y son intercambiables | La versión en memoria no deshace los cambios si algo falla |
| Segregación de interfaces | Un repositorio por tipo de dato | `Contenedor` expone todos los servicios a los controladores |
| Inversión de dependencias | Los servicios reciben interfaces y el reloj | `HttpServer` se usa directamente en la capa web |

## 6. Análisis estático

`javac` compila con todos los avisos tratados como error. CodeQL no reporta vulnerabilidades de seguridad. Quedan 3 avisos de calidad abiertos:

- **2 en `ServicioSolicitudes.registrar`** (posible valor nulo). Se revisaron y son falsos positivos: si falta un dato, el método termina antes con un error de validación. Extraer la validación también los eliminaría.
- **1 sobre conversión de números** en `RepositorioSolicitudesEnMemoria`, que solo se usa en pruebas y demostraciones. El número sale de un folio generado por el propio sistema.

Los otros 3 avisos de conversión que había en la 1.0.1 correspondían a la lectura de los TSV y se resolvieron en la 1.1.0, junto con MEJ-01 ([#30](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/30)).
