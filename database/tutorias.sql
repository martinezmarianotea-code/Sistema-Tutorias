-- =====================================================================
--  Sistema de Gestión y Control de Tutorías
--  Escuela Secundaria General Salina Cruz No. 3
--
--  Script de creación de la base de datos (MySQL 8 / MariaDB 10.5+).
--  Ejecutar completo:  mysql -u root -p < tutorias.sql
-- =====================================================================

-- Garantiza que los acentos se lean bien sin importar la configuración del cliente.
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS tutorias;
CREATE DATABASE tutorias
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE tutorias;

-- ---------------------------------------------------------------------
--  ESTUDIANTE: beneficiario de la tutoría (no tiene cuenta de acceso)
-- ---------------------------------------------------------------------
CREATE TABLE estudiante (
    num_control  VARCHAR(20)  NOT NULL,
    nombre       VARCHAR(60)  NOT NULL,
    apellidos    VARCHAR(80)  NOT NULL,
    semestre     TINYINT      NOT NULL,
    grupo        VARCHAR(5)   NOT NULL,
    telefono     VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_estudiante PRIMARY KEY (num_control),
    CONSTRAINT ck_estudiante_semestre CHECK (semestre BETWEEN 1 AND 12)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  TUTOR: docente responsable de dar tutoría
-- ---------------------------------------------------------------------
CREATE TABLE tutor (
    id_tutor      INT          NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(60)  NOT NULL,
    apellidos     VARCHAR(80)  NOT NULL,
    telefono      VARCHAR(10)  NOT NULL,
    correo        VARCHAR(100) NOT NULL,
    especialidad  VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_tutor PRIMARY KEY (id_tutor),
    CONSTRAINT uq_tutor_correo UNIQUE (correo)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  ASIGNACION: relaciona un estudiante con su tutor
-- ---------------------------------------------------------------------
CREATE TABLE asignacion (
    id_asignacion     INT          NOT NULL AUTO_INCREMENT,
    num_control       VARCHAR(20)  NOT NULL,
    id_tutor          INT          NOT NULL,
    fecha_asignacion  DATE         NOT NULL,
    estado            ENUM('ACTIVA','INACTIVA','FINALIZADA') NOT NULL DEFAULT 'ACTIVA',
    CONSTRAINT pk_asignacion PRIMARY KEY (id_asignacion),
    CONSTRAINT fk_asignacion_estudiante FOREIGN KEY (num_control)
        REFERENCES estudiante (num_control) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_asignacion_tutor FOREIGN KEY (id_tutor)
        REFERENCES tutor (id_tutor) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE INDEX ix_asignacion_estado ON asignacion (estado);

-- ---------------------------------------------------------------------
--  SESION: reunión de tutoría programada o realizada
-- ---------------------------------------------------------------------
CREATE TABLE sesion (
    id_sesion      INT           NOT NULL AUTO_INCREMENT,
    id_asignacion  INT           NOT NULL,
    fecha          DATE          NOT NULL,
    hora           TIME          NOT NULL,
    tema           VARCHAR(150)  NOT NULL,
    estado         ENUM('PENDIENTE','REALIZADA','CANCELADA') NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT pk_sesion PRIMARY KEY (id_sesion),
    CONSTRAINT fk_sesion_asignacion FOREIGN KEY (id_asignacion)
        REFERENCES asignacion (id_asignacion) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE INDEX ix_sesion_fecha ON sesion (fecha, hora);

-- ---------------------------------------------------------------------
--  SEGUIMIENTO: observaciones, acuerdos y avances de una sesión
-- ---------------------------------------------------------------------
CREATE TABLE seguimiento (
    id_seguimiento     INT        NOT NULL AUTO_INCREMENT,
    id_sesion          INT        NOT NULL,
    observaciones      TEXT       NOT NULL,
    acuerdos           TEXT       NOT NULL,
    avances            TEXT       NOT NULL,
    requiere_atencion  BOOLEAN    NOT NULL DEFAULT FALSE,
    fecha_registro     TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_seguimiento PRIMARY KEY (id_seguimiento),
    CONSTRAINT fk_seguimiento_sesion FOREIGN KEY (id_sesion)
        REFERENCES sesion (id_sesion) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  USUARIO: cuentas de acceso al sistema
--  La contraseña se guarda como SHA-256(salt + contraseña), nunca en claro.
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id_usuario      INT          NOT NULL AUTO_INCREMENT,
    nombre_usuario  VARCHAR(40)  NOT NULL,
    contrasena      CHAR(64)     NOT NULL,
    salt            CHAR(32)     NOT NULL,
    rol             ENUM('DIRECTOR','COORDINADOR','SERVICIOS_ESCOLARES','TUTOR') NOT NULL,
    estado          ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    id_tutor        INT          NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_nombre UNIQUE (nombre_usuario),
    CONSTRAINT uq_usuario_tutor UNIQUE (id_tutor),
    CONSTRAINT fk_usuario_tutor FOREIGN KEY (id_tutor)
        REFERENCES tutor (id_tutor) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Cuentas iniciales (cambiar las contraseñas después del primer acceso)
--    admin        / admin123        → Servicios Escolares
--    coordinador  / coord123        → Coordinador de Tutorías
--    director     / director123     → Director
-- ---------------------------------------------------------------------
INSERT INTO usuario (nombre_usuario, salt, contrasena, rol) VALUES
 ('admin',       'a1f3c5e7b9d2f4a6c8e0b1d3f5a7c9e1', SHA2(CONCAT('a1f3c5e7b9d2f4a6c8e0b1d3f5a7c9e1', 'admin123'),    256), 'SERVICIOS_ESCOLARES'),
 ('coordinador', 'b2e4d6f8a0c1e3b5d7f9a2c4e6b8d0f1', SHA2(CONCAT('b2e4d6f8a0c1e3b5d7f9a2c4e6b8d0f1', 'coord123'),    256), 'COORDINADOR'),
 ('director',    'c3d5f7a9b1e2c4d6f8a0b3e5c7d9f1a2', SHA2(CONCAT('c3d5f7a9b1e2c4d6f8a0b3e5c7d9f1a2', 'director123'), 256), 'DIRECTOR');
