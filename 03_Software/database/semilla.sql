-- SIGSOP-Lab · datos de demostración. Todas las personas, correos y fallas son FICTICIOS.
-- Se cargan solo si la base está vacía y datos.semilla=true.

-- El siguiente identificador continúa después de los datos de abajo.
ALTER TABLE usuarios ALTER COLUMN id RESTART WITH 8;
ALTER TABLE laboratorios ALTER COLUMN id RESTART WITH 4;
ALTER TABLE equipos ALTER COLUMN id RESTART WITH 9;
ALTER TABLE tipos_falla ALTER COLUMN id RESTART WITH 7;
ALTER TABLE historial ALTER COLUMN id RESTART WITH 16;
ALTER TABLE notificaciones ALTER COLUMN id RESTART WITH 12;

INSERT INTO usuarios (id, usuario, nombre, correo, rol, hash_contrasena, activo, intentos_fallidos, bloqueado_hasta) VALUES
    (1, 'admin', 'Administración SIGSOP', 'admin@laboratorios.local', 'ADMINISTRADOR', 'pbkdf2-sha256$600000$OKj5JtwgiA9JKPjGqW8MLg$zvxin7hdVdncU9tDQPRLn6ybrRUGy/ca4C/ikY+Jn1A', TRUE, 0, NULL),
    (2, 'coordinacion', 'Laura Méndez Ruiz', 'coordinacion@laboratorios.local', 'COORDINADOR', 'pbkdf2-sha256$600000$JMKQN3k2JCdfjK3plykNMg$CkglbuwsKhPhma+HpAdMjbv0E7aQIy8Ztd6i6GI2Vr4', TRUE, 0, NULL),
    (3, 'tecnico1', 'Carlos Ortega Pérez', 'tecnico1@laboratorios.local', 'TECNICO', 'pbkdf2-sha256$600000$dTQ5+ZXbrrLR5KZnnvABRw$dU77Kgh9OzvGRuFLy6jCEy+8fQYI4AIjIC8xQQz802M', TRUE, 0, NULL),
    (4, 'tecnico2', 'Ana Ramírez Soto', 'tecnico2@laboratorios.local', 'TECNICO', 'pbkdf2-sha256$600000$2Ux8kssD0sqm91g/Ptw5Sw$IAWweF81jaPxKYieb4X/wncjjWBlMwHUrpbKuFr3vOw', TRUE, 0, NULL),
    (5, 'docente1', 'Jorge Hernández Cruz', 'docente1@laboratorios.local', 'SOLICITANTE', 'pbkdf2-sha256$600000$U1MjIvduLwCHEeNAgWniQQ$/gXaeSUU1bJStsX0WUS6OOSfv/YSc7kn8aaEUQh32Yc', TRUE, 0, NULL),
    (6, 'alumno1', 'Valeria Torres Díaz', 'alumno1@laboratorios.local', 'SOLICITANTE', 'pbkdf2-sha256$600000$FKJjOC8fbkEhDemb1BNa0g$YGeZ5Xyko0Wz3YaoAGnTVGufhgtEhJOsRTGySAt/7Kg', TRUE, 0, NULL),
    (7, 'docente2', 'Roberto Silva Gómez', 'docente2@laboratorios.local', 'SOLICITANTE', 'pbkdf2-sha256$600000$tpiVDFtAZRE0dz+vZkEFGg$3ydrGhtoYJfpKIq5U5Z8GAD7Lc0SjWoYyUp9ZZbP8Ks', TRUE, 0, NULL);

INSERT INTO laboratorios (id, nombre, ubicacion, activo) VALUES
    (1, 'Laboratorio 1', 'Edificio A, planta baja', TRUE),
    (2, 'Laboratorio 2', 'Edificio A, primer piso', TRUE),
    (3, 'Laboratorio de Redes', 'Edificio B, primer piso', TRUE);

INSERT INTO equipos (id, laboratorio_id, codigo, descripcion, activo) VALUES
    (1, 1, 'L1-PC01', 'Equipo de escritorio, fila 1', TRUE),
    (2, 1, 'L1-PC02', 'Equipo de escritorio, fila 1', TRUE),
    (3, 1, 'L1-PROY', 'Proyector del aula', TRUE),
    (4, 2, 'L2-PC12', 'Equipo de escritorio, fila 3', TRUE),
    (5, 2, 'L2-PC13', 'Equipo de escritorio, fila 3', TRUE),
    (6, 2, 'L2-PROY', 'Proyector del aula', TRUE),
    (7, 3, 'LR-SW01', 'Switch de 24 puertos del rack', TRUE),
    (8, 3, 'LR-PC05', 'Equipo de prácticas de redes', TRUE);

INSERT INTO tipos_falla (id, nombre, activo) VALUES
    (1, 'No enciende', TRUE),
    (2, 'Sin conexión a red', TRUE),
    (3, 'Software faltante o con errores', TRUE),
    (4, 'Periférico dañado', TRUE),
    (5, 'Proyector o audio', TRUE),
    (6, 'Otro', TRUE);

INSERT INTO solicitudes (folio, solicitante_id, laboratorio_id, equipo_id, tipo_falla_id, descripcion, afecta_servicio, prioridad, estado, tecnico_id, fecha_registro, fecha_asignacion, fecha_cierre, solucion, cerrada_por_id) VALUES
    ('SOL-2026-0001', 5, 2, 4, 1, 'El equipo L2-PC12 no enciende; el botón de encendido no responde y no hay luz en el gabinete.', FALSE, 'MEDIA', 'CERRADA', 3, TIMESTAMP '2026-12-07 08:15:00', TIMESTAMP '2026-12-07 08:40:00', TIMESTAMP '2026-12-07 10:05:00', 'Se reemplazó el cable de corriente dañado y se verificó el arranque del sistema.', 3),
    ('SOL-2026-0002', 6, 1, NULL, 2, 'Ningún equipo del Laboratorio 1 tiene acceso a internet durante la clase de programación.', TRUE, 'ALTA', 'EN_ATENCION', 4, TIMESTAMP '2026-12-09 09:00:00', TIMESTAMP '2026-12-09 09:45:00', NULL, NULL, NULL),
    ('SOL-2026-0003', 7, 3, 7, 2, 'El switch del rack parpadea en naranja y los equipos de prácticas pierden la conexión.', FALSE, 'MEDIA', 'EN_ESPERA', 3, TIMESTAMP '2026-12-10 11:20:00', TIMESTAMP '2026-12-10 12:00:00', NULL, NULL, NULL),
    ('SOL-2026-0004', 5, 2, 6, 5, 'El proyector del Laboratorio 2 no muestra imagen; la clase de las 16:00 depende de él.', TRUE, 'ALTA', 'ASIGNADA', 4, TIMESTAMP '2026-12-11 15:30:00', TIMESTAMP '2026-12-11 15:50:00', NULL, NULL, NULL),
    ('SOL-2026-0005', 6, 1, 2, 3, 'Falta instalar el IDE de Java en el equipo L1-PC02 para la práctica de la próxima semana.', FALSE, NULL, 'REGISTRADA', NULL, TIMESTAMP '2026-12-14 10:10:00', NULL, NULL, NULL, NULL);

INSERT INTO historial (id, folio, fecha, autor_id, tipo, estado_anterior, estado_nuevo, detalle) VALUES
    (1, 'SOL-2026-0001', TIMESTAMP '2026-12-07 08:15:00', 5, 'REGISTRO', NULL, 'REGISTRADA', 'Solicitud registrada.'),
    (2, 'SOL-2026-0001', TIMESTAMP '2026-12-07 08:40:00', 2, 'ASIGNACION', 'REGISTRADA', 'ASIGNADA', 'Asignada a Carlos Ortega Pérez con prioridad Media.'),
    (3, 'SOL-2026-0001', TIMESTAMP '2026-12-07 09:00:00', 3, 'CAMBIO_ESTADO', 'ASIGNADA', 'EN_ATENCION', 'Se revisa la fuente de poder del equipo.'),
    (4, 'SOL-2026-0001', TIMESTAMP '2026-12-07 10:05:00', 3, 'CIERRE', 'EN_ATENCION', 'CERRADA', 'Se reemplazó el cable de corriente dañado y se verificó el arranque del sistema.'),
    (5, 'SOL-2026-0002', TIMESTAMP '2026-12-09 09:00:00', 6, 'REGISTRO', NULL, 'REGISTRADA', 'Solicitud registrada con impacto: prioridad Alta (RN-03).'),
    (6, 'SOL-2026-0002', TIMESTAMP '2026-12-09 09:10:00', 7, 'VINCULACION', NULL, NULL, 'Roberto Silva Gómez reportó la misma falla y se vinculó a esta solicitud.'),
    (7, 'SOL-2026-0002', TIMESTAMP '2026-12-09 09:45:00', 2, 'ASIGNACION', 'REGISTRADA', 'ASIGNADA', 'Asignada a Ana Ramírez Soto con prioridad Alta.'),
    (8, 'SOL-2026-0002', TIMESTAMP '2026-12-09 10:00:00', 4, 'CAMBIO_ESTADO', 'ASIGNADA', 'EN_ATENCION', 'Se revisa el enlace del laboratorio con el proveedor de internet.'),
    (9, 'SOL-2026-0003', TIMESTAMP '2026-12-10 11:20:00', 7, 'REGISTRO', NULL, 'REGISTRADA', 'Solicitud registrada.'),
    (10, 'SOL-2026-0003', TIMESTAMP '2026-12-10 12:00:00', 2, 'ASIGNACION', 'REGISTRADA', 'ASIGNADA', 'Asignada a Carlos Ortega Pérez con prioridad Media.'),
    (11, 'SOL-2026-0003', TIMESTAMP '2026-12-10 12:30:00', 3, 'CAMBIO_ESTADO', 'ASIGNADA', 'EN_ATENCION', 'Diagnóstico: los puertos 1 a 8 del switch están dañados.'),
    (12, 'SOL-2026-0003', TIMESTAMP '2026-12-10 13:10:00', 3, 'CAMBIO_ESTADO', 'EN_ATENCION', 'EN_ESPERA', 'Se solicitó un switch de reemplazo al almacén.'),
    (13, 'SOL-2026-0004', TIMESTAMP '2026-12-11 15:30:00', 5, 'REGISTRO', NULL, 'REGISTRADA', 'Solicitud registrada con impacto: prioridad Alta (RN-03).'),
    (14, 'SOL-2026-0004', TIMESTAMP '2026-12-11 15:50:00', 2, 'ASIGNACION', 'REGISTRADA', 'ASIGNADA', 'Asignada a Ana Ramírez Soto con prioridad Alta.'),
    (15, 'SOL-2026-0005', TIMESTAMP '2026-12-14 10:10:00', 6, 'REGISTRO', NULL, 'REGISTRADA', 'Solicitud registrada.');

INSERT INTO vinculaciones (folio, usuario_id, fecha) VALUES
    ('SOL-2026-0002', 7, TIMESTAMP '2026-12-09 09:10:00');

INSERT INTO notificaciones (id, usuario_id, folio, fecha, asunto, mensaje, leida) VALUES
    (1, 5, 'SOL-2026-0001', TIMESTAMP '2026-12-07 08:15:00', 'Solicitud SOL-2026-0001 registrada', 'Folio SOL-2026-0001 · estado: Registrada. Su reporte fue recibido y está pendiente de asignación.', TRUE),
    (2, 5, 'SOL-2026-0001', TIMESTAMP '2026-12-07 08:40:00', 'Solicitud SOL-2026-0001 asignada', 'Folio SOL-2026-0001 · estado: Asignada. Un técnico ya es responsable de atender su reporte (prioridad Media).', TRUE),
    (3, 5, 'SOL-2026-0001', TIMESTAMP '2026-12-07 10:05:00', 'Solicitud SOL-2026-0001 cerrada', 'Folio SOL-2026-0001 · estado: Cerrada. Solución registrada: Se reemplazó el cable de corriente dañado y se verificó el arranque del sistema.', TRUE),
    (4, 6, 'SOL-2026-0002', TIMESTAMP '2026-12-09 09:00:00', 'Solicitud SOL-2026-0002 registrada', 'Folio SOL-2026-0002 · estado: Registrada. Su reporte fue recibido y está pendiente de asignación.', TRUE),
    (5, 6, 'SOL-2026-0002', TIMESTAMP '2026-12-09 09:45:00', 'Solicitud SOL-2026-0002 asignada', 'Folio SOL-2026-0002 · estado: Asignada. Un técnico ya es responsable de atender su reporte (prioridad Alta).', FALSE),
    (6, 7, 'SOL-2026-0002', TIMESTAMP '2026-12-09 09:45:00', 'Solicitud SOL-2026-0002 asignada', 'Folio SOL-2026-0002 · estado: Asignada. Un técnico ya es responsable de atender su reporte (prioridad Alta).', FALSE),
    (7, 7, 'SOL-2026-0003', TIMESTAMP '2026-12-10 11:20:00', 'Solicitud SOL-2026-0003 registrada', 'Folio SOL-2026-0003 · estado: Registrada. Su reporte fue recibido y está pendiente de asignación.', TRUE),
    (8, 7, 'SOL-2026-0003', TIMESTAMP '2026-12-10 12:00:00', 'Solicitud SOL-2026-0003 asignada', 'Folio SOL-2026-0003 · estado: Asignada. Un técnico ya es responsable de atender su reporte (prioridad Media).', FALSE),
    (9, 5, 'SOL-2026-0004', TIMESTAMP '2026-12-11 15:30:00', 'Solicitud SOL-2026-0004 registrada', 'Folio SOL-2026-0004 · estado: Registrada. Su reporte fue recibido y está pendiente de asignación.', TRUE),
    (10, 5, 'SOL-2026-0004', TIMESTAMP '2026-12-11 15:50:00', 'Solicitud SOL-2026-0004 asignada', 'Folio SOL-2026-0004 · estado: Asignada. Un técnico ya es responsable de atender su reporte (prioridad Alta).', FALSE),
    (11, 6, 'SOL-2026-0005', TIMESTAMP '2026-12-14 10:10:00', 'Solicitud SOL-2026-0005 registrada', 'Folio SOL-2026-0005 · estado: Registrada. Su reporte fue recibido y está pendiente de asignación.', FALSE);
