---
titulo: Validación de requisitos
indice: secciones
---

## 1. Alcance de esta validación

El autor revisó los requisitos con una lista de control y los contrastó con el producto construido y sus pruebas. **No participó un cliente ni hubo usuarios reales**, así que la validación está incompleta.

| Actividad | Quién | Situación |
|---|---|---|
| Revisión con lista de control | Autor, con apoyo de IA | Hecha |
| Comprobación con prototipo y producto | Autor | Hecha |
| Pruebas de aceptación automatizadas | Pipeline de CI/CD | Hechas |
| Prueba de usabilidad con 5 personas | Compañeros | Pendiente ([#36](https://github.com/ManuelPCMX/ProyectoIntegradorFinal/issues/36)) |
| Aprobación de un cliente real | Coordinación de laboratorios | Pendiente |

## 2. Lista de control

| Criterio | Pregunta | Resultado |
|---|---|---|
| Correcto | ¿Responde a una necesidad o supuesto? | Sí: los 19 citan su origen |
| No ambiguo | ¿Tiene una sola interpretación? | Se corrigieron 3 (sección 3) |
| Completo | ¿Cubre N-01 a N-06? | Sí; además se agregó RF-10 |
| Consistente | ¿Se contradice con otro? | Se resolvieron 4 conflictos (C-01 a C-04) |
| Verificable | ¿Su criterio se puede medir? | Sí; 2 aún no se han medido |
| Factible | ¿Se puede construir con las restricciones? | Sí, después de CC-02 y CC-03 |
| Trazable | ¿Llega a diseño, código y prueba? | Sí: 19 de 19 |

## 3. Hallazgos y correcciones

| Hallazgo | Requisito | Corrección |
|---|---|---|
| El inicio de sesión no tenía criterio propio | RF-10 | Nuevo requisito (CC-01) |
| «Enviar un correo en 5 minutos» no se podía cumplir ni probar sin SMTP | RF-05 | Aviso y mensaje en la misma operación (CC-02) |
| «Exportar a PDF» no decía cómo | RF-08 | Vista de impresión del navegador (CC-03) |
| «30 minutos» no aclaraba si contaba la noche o el domingo | RN-03 | Minutos hábiles según el horario |
| «Ve solo sus propias solicitudes» contradecía la vinculación | RF-06 | Incluye las vinculadas |
| «Contraseñas cifradas» no definía el método | RNF-03 | PBKDF2 con sal única por usuario |

## 4. Criterios de aceptación comprobados

{{aceptacion}}

## 5. Conclusión

Los requisitos funcionales y las reglas de negocio están implementados y verificados con pruebas. De los cinco no funcionales, dos están verificados, uno es parcial y dos siguen sin medirse. Antes de usar el sistema en una institución hay que confirmar los supuestos con la coordinación y hacer la prueba de usabilidad.
