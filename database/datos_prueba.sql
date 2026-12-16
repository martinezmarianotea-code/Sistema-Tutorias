-- =====================================================================
--  Datos de prueba para demostración.
--  Ejecutar DESPUÉS de tutorias.sql:  mysql -u root -p < datos_prueba.sql
--
--  Cuentas de tutor creadas aquí (contraseña: tutor123):
--    lgarcia, mlopez, jramirez, acruz
-- =====================================================================

-- Garantiza que los acentos se lean bien sin importar la configuración del cliente.
SET NAMES utf8mb4;

USE tutorias;

INSERT INTO tutor (nombre, apellidos, telefono, correo, especialidad) VALUES
 ('Laura',     'García Hernández', '9711234501', 'laura.garcia@esg3.edu.mx',  'Matemáticas'),
 ('Miguel',    'López Santiago',   '9711234502', 'miguel.lopez@esg3.edu.mx',  'Español'),
 ('Josefina',  'Ramírez Toledo',   '9711234503', 'josefina.ramirez@esg3.edu.mx', 'Orientación Educativa'),
 ('Alberto',   'Cruz Martínez',    '9711234504', 'alberto.cruz@esg3.edu.mx',  'Ciencias (Biología)'),
 ('Patricia',  'Jiménez Ruiz',     '9711234505', 'patricia.jimenez@esg3.edu.mx', 'Historia');

INSERT INTO usuario (nombre_usuario, salt, contrasena, rol, id_tutor) VALUES
 ('lgarcia',  'd4e6f8a1b3c5d7e9f0a2b4c6d8e1f3a5', SHA2(CONCAT('d4e6f8a1b3c5d7e9f0a2b4c6d8e1f3a5', 'tutor123'), 256), 'TUTOR', 1),
 ('mlopez',   'e5f7a9b2c4d6e8f1a3b5c7d9e2f4a6b8', SHA2(CONCAT('e5f7a9b2c4d6e8f1a3b5c7d9e2f4a6b8', 'tutor123'), 256), 'TUTOR', 2),
 ('jramirez', 'f6a8b0c3d5e7f9a2b4c6d8e0f3a5b7c9', SHA2(CONCAT('f6a8b0c3d5e7f9a2b4c6d8e0f3a5b7c9', 'tutor123'), 256), 'TUTOR', 3),
 ('acruz',    'a7b9c1d4e6f8a0b3c5d7e9f1a4b6c8d0', SHA2(CONCAT('a7b9c1d4e6f8a0b3c5d7e9f1a4b6c8d0', 'tutor123'), 256), 'TUTOR', 4);

INSERT INTO estudiante (num_control, nombre, apellidos, semestre, grupo, telefono) VALUES
 ('25001', 'Ana Sofía',   'Martínez López',    1, 'A', '9711100001'),
 ('25002', 'Diego',       'Hernández Cruz',    1, 'A', '9711100002'),
 ('25003', 'Valeria',     'Santiago Pérez',    1, 'B', '9711100003'),
 ('25004', 'Emiliano',    'Toledo Ramírez',    1, 'B', '9711100004'),
 ('24001', 'Ximena',      'Gómez Vásquez',     2, 'A', '9711100005'),
 ('24002', 'Santiago',    'Luis Morales',      2, 'A', '9711100006'),
 ('24003', 'Regina',      'Orozco Jiménez',    2, 'C', '9711100007'),
 ('24004', 'Mateo',       'Castillo Reyes',    2, 'C', '9711100008'),
 ('23001', 'Fernanda',    'Matus Ortiz',       3, 'A', '9711100009'),
 ('23002', 'Leonardo',    'Guerra Antonio',    3, 'B', '9711100010'),
 ('23003', 'Camila',      'Velásquez Ruiz',    3, 'B', '9711100011'),
 ('23004', 'Iker',        'Pineda Carrasco',   3, 'C', '9711100012'),
 ('25005', 'Renata',      'Aquino Domínguez',  1, 'C', '9711100013'),
 ('24005', 'Sebastián',   'Nolasco Fuentes',   2, 'B', '9711100014');

INSERT INTO asignacion (num_control, id_tutor, fecha_asignacion, estado) VALUES
 ('25001', 1, DATE_SUB(CURDATE(), INTERVAL 90 DAY), 'ACTIVA'),      -- 1
 ('25002', 1, DATE_SUB(CURDATE(), INTERVAL 90 DAY), 'ACTIVA'),      -- 2
 ('25003', 2, DATE_SUB(CURDATE(), INTERVAL 85 DAY), 'ACTIVA'),      -- 3
 ('25004', 2, DATE_SUB(CURDATE(), INTERVAL 85 DAY), 'ACTIVA'),      -- 4
 ('24001', 3, DATE_SUB(CURDATE(), INTERVAL 80 DAY), 'ACTIVA'),      -- 5
 ('24002', 3, DATE_SUB(CURDATE(), INTERVAL 80 DAY), 'ACTIVA'),      -- 6
 ('24003', 4, DATE_SUB(CURDATE(), INTERVAL 75 DAY), 'ACTIVA'),      -- 7
 ('23001', 1, DATE_SUB(CURDATE(), INTERVAL 70 DAY), 'ACTIVA'),      -- 8
 ('23002', 4, DATE_SUB(CURDATE(), INTERVAL 70 DAY), 'ACTIVA'),      -- 9
 ('23003', 2, DATE_SUB(CURDATE(), INTERVAL 200 DAY), 'FINALIZADA'), -- 10
 ('23003', 3, DATE_SUB(CURDATE(), INTERVAL 60 DAY), 'ACTIVA');      -- 11

INSERT INTO sesion (id_asignacion, fecha, hora, tema, estado) VALUES
 (1,  DATE_SUB(CURDATE(), INTERVAL 60 DAY), '10:00', 'Diagnóstico inicial y hábitos de estudio', 'REALIZADA'),  -- 1
 (1,  DATE_SUB(CURDATE(), INTERVAL 30 DAY), '10:00', 'Revisión de calificaciones del primer periodo', 'REALIZADA'), -- 2
 (1,  DATE_ADD(CURDATE(), INTERVAL 5 DAY),  '10:00', 'Seguimiento de acuerdos', 'PENDIENTE'),                -- 3
 (2,  DATE_SUB(CURDATE(), INTERVAL 55 DAY), '11:00', 'Diagnóstico inicial', 'REALIZADA'),                     -- 4
 (2,  DATE_ADD(CURDATE(), INTERVAL 6 DAY),  '11:00', 'Técnicas de organización del tiempo', 'PENDIENTE'),     -- 5
 (3,  DATE_SUB(CURDATE(), INTERVAL 50 DAY), '09:00', 'Comprensión lectora', 'REALIZADA'),                     -- 6
 (4,  DATE_SUB(CURDATE(), INTERVAL 45 DAY), '09:30', 'Inasistencias recurrentes', 'REALIZADA'),               -- 7
 (4,  DATE_SUB(CURDATE(), INTERVAL 15 DAY), '09:30', 'Entrevista con padre de familia', 'CANCELADA'),         -- 8
 (5,  DATE_SUB(CURDATE(), INTERVAL 40 DAY), '12:00', 'Orientación vocacional', 'REALIZADA'),                  -- 9
 (6,  DATE_ADD(CURDATE(), INTERVAL 2 DAY),  '12:30', 'Convivencia escolar', 'PENDIENTE'),                     -- 10
 (7,  DATE_SUB(CURDATE(), INTERVAL 35 DAY), '08:30', 'Rendimiento en Ciencias', 'REALIZADA'),                 -- 11
 (8,  DATE_SUB(CURDATE(), INTERVAL 20 DAY), '13:00', 'Preparación para el examen de ingreso', 'REALIZADA'),   -- 12
 (9,  DATE_ADD(CURDATE(), INTERVAL 8 DAY),  '08:00', 'Diagnóstico inicial', 'PENDIENTE'),                     -- 13
 (10, DATE_SUB(CURDATE(), INTERVAL 180 DAY), '10:30', 'Adaptación al grupo', 'REALIZADA'),                    -- 14
 (11, DATE_SUB(CURDATE(), INTERVAL 25 DAY), '11:30', 'Manejo del estrés', 'REALIZADA');                       -- 15

INSERT INTO seguimiento (id_sesion, observaciones, acuerdos, avances, requiere_atencion, fecha_registro) VALUES
 (1,  'La alumna muestra buena disposición, pero no tiene un horario de estudio definido.',
      'Elaborar un horario semanal de estudio y traerlo en la próxima sesión.',
      'Identifica sus materias con mayor dificultad (Matemáticas).', FALSE, DATE_SUB(NOW(), INTERVAL 60 DAY)),
 (2,  'Cumplió con el horario de estudio. Mejoró en Matemáticas.',
      'Mantener el horario y asistir a asesorías los viernes.',
      'Subió su promedio de 7.2 a 8.1.', FALSE, DATE_SUB(NOW(), INTERVAL 30 DAY)),
 (4,  'Se distrae con facilidad y no entrega tareas.',
      'Usar agenda escolar; el tutor revisará semanalmente.',
      'Sin avances todavía; primera sesión.', TRUE, DATE_SUB(NOW(), INTERVAL 55 DAY)),
 (6,  'Dificultad para comprender textos largos.',
      'Lectura diaria de 20 minutos y resumen escrito.',
      'Reconoce ideas principales en textos cortos.', FALSE, DATE_SUB(NOW(), INTERVAL 50 DAY)),
 (7,  'Acumula 9 faltas en el periodo. Refiere problemas de transporte.',
      'Citar a padre de familia y canalizar a Trabajo Social.',
      'Ninguno.', TRUE, DATE_SUB(NOW(), INTERVAL 45 DAY)),
 (9,  'Interesada en el área de salud.',
      'Investigar opciones de bachillerato con área químico-biológica.',
      'Tiene claro su interés vocacional.', FALSE, DATE_SUB(NOW(), INTERVAL 40 DAY)),
 (11, 'Reprobó el primer parcial de Ciencias.',
      'Asesoría con el docente de la materia dos veces por semana.',
      'Entregó trabajos pendientes.', TRUE, DATE_SUB(NOW(), INTERVAL 35 DAY)),
 (12, 'Buen desempeño general.',
      'Resolver una guía de estudio semanal.',
      'Avance del 40 % en la guía.', FALSE, DATE_SUB(NOW(), INTERVAL 20 DAY)),
 (14, 'Se integró bien al grupo tras cambio de escuela.',
      'Participar en actividades del club de lectura.',
      'Adaptación completa.', FALSE, DATE_SUB(NOW(), INTERVAL 180 DAY)),
 (15, 'Presenta ansiedad ante exámenes.',
      'Practicar técnicas de respiración; canalizar con Orientación.',
      'Reconoce las situaciones que le generan estrés.', TRUE, DATE_SUB(NOW(), INTERVAL 25 DAY));
