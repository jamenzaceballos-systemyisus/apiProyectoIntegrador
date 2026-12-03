-- =========================================================
-- PROYECTO INTEGRADOR - PROGRAMACIÓN V
-- Sistema de Gestión de Torneos Deportivos Universitarios
-- Base de Datos PostgreSQL
-- =========================================================

-- =========================================================
-- Módulo de Seguridad - Sistema de Torneos Deportivos
-- PostgreSQL (sin tipos ENUM; validación de estados en código)
-- =========================================================

CREATE TABLE IF NOT EXISTS rol (
    id_rol BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    descripcion VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    id_rol BIGINT NOT NULL,
    id_jugador BIGINT,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

INSERT INTO rol (nombre, descripcion) VALUES
('ROLE_ADMIN', 'Administrador del sistema'),
('ROLE_ARBITRO', 'Árbitro de partidos'),
('ROLE_ESTUDIANTE', 'Estudiante/jugador')
ON CONFLICT (nombre) DO NOTHING;

-- =========================================================
-- Módulo de Negocio - Sistema de Torneos Deportivos
-- =========================================================

CREATE TABLE IF NOT EXISTS equipo (
    id_equipo BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    facultad_programa VARCHAR(150),
    cupo_maximo_jugadores INT NOT NULL CHECK (cupo_maximo_jugadores > 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS jugador (
    id_jugador BIGSERIAL PRIMARY KEY,
    id_equipo BIGINT NOT NULL,
    cedula VARCHAR(20) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    posicion VARCHAR(50),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_jugador_equipo FOREIGN KEY (id_equipo) REFERENCES equipo(id_equipo)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_usuario_jugador'
    ) THEN
        ALTER TABLE usuario
            ADD CONSTRAINT fk_usuario_jugador FOREIGN KEY (id_jugador) REFERENCES jugador(id_jugador)
            ON DELETE SET NULL ON UPDATE CASCADE;
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS torneo (
    id_torneo BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    disciplina VARCHAR(50) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PLANIFICADO',
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_fechas_torneo CHECK (fecha_fin > fecha_inicio)
);

CREATE TABLE IF NOT EXISTS partido (
    id_partido BIGSERIAL PRIMARY KEY,
    id_torneo BIGINT NOT NULL,
    id_equipo_local BIGINT NOT NULL,
    id_equipo_visitante BIGINT NOT NULL,
    id_arbitro BIGINT,
    fecha_partido TIMESTAMP NOT NULL,
    marcador_local INT,
    marcador_visitante INT,
    estado VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADO',
    CONSTRAINT fk_partido_torneo FOREIGN KEY (id_torneo) REFERENCES torneo(id_torneo)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_partido_equipo_local FOREIGN KEY (id_equipo_local) REFERENCES equipo(id_equipo)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_partido_equipo_visitante FOREIGN KEY (id_equipo_visitante) REFERENCES equipo(id_equipo)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_partido_arbitro FOREIGN KEY (id_arbitro) REFERENCES usuario(id_usuario)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_equipos_distintos CHECK (id_equipo_local <> id_equipo_visitante)
);

CREATE TABLE IF NOT EXISTS inscripcion_jugador (
    id_inscripcion BIGSERIAL PRIMARY KEY,
    id_jugador BIGINT NOT NULL,
    id_torneo BIGINT NOT NULL,
    dorsal INT NOT NULL,
    fecha_inscripcion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'INSCRITO',
    CONSTRAINT fk_inscripcion_jugador FOREIGN KEY (id_jugador) REFERENCES jugador(id_jugador)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_inscripcion_torneo FOREIGN KEY (id_torneo) REFERENCES torneo(id_torneo)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT uq_jugador_torneo UNIQUE (id_jugador, id_torneo)
);

CREATE TABLE IF NOT EXISTS notificacion (
    id_notificacion BIGSERIAL PRIMARY KEY,
    tipo VARCHAR(50) NOT NULL,
    titulo VARCHAR(150),
    mensaje VARCHAR(500) NOT NULL,
    destinatario VARCHAR(120) DEFAULT 'GENERAL',
    leida BOOLEAN DEFAULT FALSE,
    id_referencia BIGINT,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_jugador_equipo ON jugador(id_equipo);
CREATE INDEX IF NOT EXISTS idx_partido_torneo ON partido(id_torneo);
CREATE INDEX IF NOT EXISTS idx_partido_equipo_local ON partido(id_equipo_local);
CREATE INDEX IF NOT EXISTS idx_partido_equipo_visitante ON partido(id_equipo_visitante);
CREATE INDEX IF NOT EXISTS idx_inscripcion_jugador ON inscripcion_jugador(id_jugador);
CREATE INDEX IF NOT EXISTS idx_inscripcion_torneo ON inscripcion_jugador(id_torneo);
CREATE INDEX IF NOT EXISTS idx_notificacion_destinatario ON notificacion(destinatario);
