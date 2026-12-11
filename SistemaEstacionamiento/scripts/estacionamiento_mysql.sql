-- =====================================================================
-- Sistema de Administración de Estacionamiento - Base de datos (MySQL 8)
-- Crea la base de datos estacionamiento, sus tablas y datos iniciales.
-- Patrón de tabla única.
-- =====================================================================

DROP DATABASE IF EXISTS estacionamiento;
CREATE DATABASE estacionamiento CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE estacionamiento;

-- Catálogo de tipos de vehículo
CREATE TABLE tipo_vehiculo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_vehiculo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_vehiculo_descripcion UNIQUE (descripcion)
);

-- Vehículos registrados.
-- cantidad_puertas se usa solo para automóviles;
-- cilindrada se usa solo para motocicletas.
CREATE TABLE vehiculo (
    id                     INT          NOT NULL AUTO_INCREMENT,
    id_tipo                INT          NOT NULL,
    patente                VARCHAR(20)  NOT NULL,
    marca                  VARCHAR(50)  NOT NULL,
    modelo                 VARCHAR(50)  NOT NULL,
    horas_estacionamiento  INT          NOT NULL,
    cantidad_puertas       INT          NULL,
    cilindrada             INT          NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (id),
    CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_vehiculo (id_tipo),
    CONSTRAINT ck_vehiculo_horas CHECK (horas_estacionamiento > 0)
);

-- Datos iniciales
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (1, 'Automovil');
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (2, 'Motocicleta');
