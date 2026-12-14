-- =====================================================================
-- DSY1102 - Evaluación Final Transversal - Caso 03: Servicios técnicos (taller de bicicletas)
-- Motor: SQLite
-- Estrategia de herencia: UNA SOLA TABLA (single table)
--   * columnas comunes: id, codigo, nombre
--   * columna discriminadora: tipo  ('DIAGNOSTICO' | 'REPARACION')
--   * columnas específicas opcionales: precio_fijo (Diagnostico),
--                                      tarifa_hora (Reparacion)
-- La aplicación ejecuta este mismo CREATE TABLE al iniciar (ConexionBD),
-- así que este script sirve para crear la base a mano y cargar datos de ejemplo.
-- Uso: sqlite3 servicios_tecnicos.db < sql/script.sql
-- =====================================================================

DROP TABLE IF EXISTS servicio_tecnico;

CREATE TABLE servicio_tecnico (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,            -- clave primaria
    codigo       TEXT    NOT NULL UNIQUE,                      -- código único del servicio
    nombre       TEXT    NOT NULL,                             -- texto descriptivo
    tipo         TEXT    NOT NULL
                 CHECK (tipo IN ('DIAGNOSTICO', 'REPARACION')), -- permite reconstruir la subclase
    precio_fijo  NUMERIC NULL CHECK (precio_fijo IS NULL OR precio_fijo > 0),
    tarifa_hora  NUMERIC NULL CHECK (tarifa_hora IS NULL OR tarifa_hora > 0),
    -- Cada tipo usa solo su columna específica
    CHECK ( (tipo = 'DIAGNOSTICO' AND precio_fijo IS NOT NULL AND tarifa_hora IS NULL)
         OR (tipo = 'REPARACION'  AND tarifa_hora IS NOT NULL AND precio_fijo IS NULL) )
);

-- Datos de ejemplo
INSERT INTO servicio_tecnico (codigo, nombre, tipo, precio_fijo, tarifa_hora) VALUES
    ('A-01', 'Diagnóstico general de bicicleta', 'DIAGNOSTICO', 12000, NULL),
    ('A-02', 'Revisión de frenos',               'DIAGNOSTICO',  8000, NULL),
    ('A-03', 'Revisión de transmisión',          'DIAGNOSTICO',  9900, NULL),
    ('B-01', 'Cambio de cadena y piñones',       'REPARACION',   NULL, 8000),
    ('B-02', 'Centrado de ruedas',               'REPARACION',   NULL, 10500),
    ('B-03', 'Mantención de suspensión',         'REPARACION',   NULL, 14000);

-- Consultas de verificación
SELECT id, codigo, nombre, tipo,
       CASE tipo WHEN 'DIAGNOSTICO' THEN precio_fijo ELSE tarifa_hora END AS monto
FROM servicio_tecnico
ORDER BY codigo;
