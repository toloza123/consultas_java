-- ============================================================
--  SCRIPT DE ACTUALIZACIÓN - consultasmedicas v2
--  Ejecutar sobre la base de datos existente
-- ============================================================

USE consultasmedicas;

-- ─────────────────────────────────────────────────────────────
-- 1. TABLA: medicos  →  añadir campos nuevos
-- ─────────────────────────────────────────────────────────────
ALTER TABLE medicos
    ADD COLUMN IF NOT EXISTS telefono       VARCHAR(20)  NULL,
    ADD COLUMN IF NOT EXISTS correo         VARCHAR(150) NULL,
    ADD COLUMN IF NOT EXISTS horario_inicio VARCHAR(5)   NULL COMMENT 'Formato HH:mm  ej: 08:00',
    ADD COLUMN IF NOT EXISTS horario_fin    VARCHAR(5)   NULL COMMENT 'Formato HH:mm  ej: 17:00',
    ADD COLUMN IF NOT EXISTS activo         TINYINT(1)   NOT NULL DEFAULT 1;

-- ─────────────────────────────────────────────────────────────
-- 2. TABLA: lecturas_biometricas  →  añadir campos nuevos
-- ─────────────────────────────────────────────────────────────
ALTER TABLE lecturas_biometricas
    ADD COLUMN IF NOT EXISTS notas     VARCHAR(500) NULL,
    ADD COLUMN IF NOT EXISTS id_medico BIGINT       NULL,
    ADD CONSTRAINT IF NOT EXISTS fk_lectura_medico
        FOREIGN KEY (id_medico) REFERENCES medicos(id)
        ON DELETE SET NULL;

-- ─────────────────────────────────────────────────────────────
-- 3. DATOS INICIALES: usuarios (admin + médico de prueba)
-- ─────────────────────────────────────────────────────────────

-- Admin  (contraseña: admin123)
INSERT INTO usuarios (nombre, correo, contrasena, rol, activo, fecha_registro)
SELECT 'Administrador', 'admin@consultasmedicas.com',
       '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
       'ROLE_ADMIN', 1, NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE correo = 'admin@consultasmedicas.com'
);

-- Médico de prueba  (contraseña: medico123)
INSERT INTO usuarios (nombre, correo, contrasena, rol, activo, fecha_registro)
SELECT 'Dr. Carlos López', 'medico@consultasmedicas.com',
       '$2a$10$TKh8H1.PfJAMelh3bMqRF.AxFrQoAJnpqKKhfLMulrMjvW4SuYZpS',
       'ROLE_MEDICO', 1, NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE correo = 'medico@consultasmedicas.com'
);

-- Paciente de prueba  (contraseña: paciente123)
INSERT INTO usuarios (nombre, correo, contrasena, rol, activo, fecha_registro)
SELECT 'María García', 'paciente@consultasmedicas.com',
       '$2a$10$ixlPY3AAd4ty1l6E2IsQ9OL8ntg6c7ZnDB22lMBR2gKe6vgM75uyG',
       'ROLE_PACIENTE', 1, NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE correo = 'paciente@consultasmedicas.com'
);

-- ─────────────────────────────────────────────────────────────
-- 4. DATOS INICIALES: médicos con todos los campos nuevos
-- ─────────────────────────────────────────────────────────────
INSERT INTO medicos (nombre, especialidad, telefono, correo, horario_inicio, horario_fin, activo)
SELECT 'Dr. Carlos López',    'Cardiología',   '3001112233', 'medico@consultasmedicas.com', '08:00', '16:00', 1
WHERE NOT EXISTS (SELECT 1 FROM medicos WHERE correo = 'medico@consultasmedicas.com');

INSERT INTO medicos (nombre, especialidad, telefono, correo, horario_inicio, horario_fin, activo)
SELECT 'Dra. Ana Martínez',   'Pediatría',     '3012223344', 'ana.martinez@clinica.com',    '07:00', '15:00', 1
WHERE NOT EXISTS (SELECT 1 FROM medicos WHERE correo = 'ana.martinez@clinica.com');

INSERT INTO medicos (nombre, especialidad, telefono, correo, horario_inicio, horario_fin, activo)
SELECT 'Dr. Pedro Gómez',     'Neurología',    '3023334455', 'pedro.gomez@clinica.com',     '09:00', '17:00', 1
WHERE NOT EXISTS (SELECT 1 FROM medicos WHERE correo = 'pedro.gomez@clinica.com');

INSERT INTO medicos (nombre, especialidad, telefono, correo, horario_inicio, horario_fin, activo)
SELECT 'Dra. Laura Herrera',  'Dermatología',  '3034445566', 'laura.herrera@clinica.com',   '08:00', '14:00', 1
WHERE NOT EXISTS (SELECT 1 FROM medicos WHERE correo = 'laura.herrera@clinica.com');

INSERT INTO medicos (nombre, especialidad, telefono, correo, horario_inicio, horario_fin, activo)
SELECT 'Dr. Andrés Vargas',   'Ortopedia',     '3045556677', 'andres.vargas@clinica.com',   '10:00', '18:00', 1
WHERE NOT EXISTS (SELECT 1 FROM medicos WHERE correo = 'andres.vargas@clinica.com');

-- ─────────────────────────────────────────────────────────────
-- 5. VERIFICACIÓN FINAL
-- ─────────────────────────────────────────────────────────────
SELECT '=== USUARIOS ===' AS info;
SELECT id, nombre, correo, rol, activo FROM usuarios ORDER BY rol;

SELECT '=== MEDICOS ===' AS info;
SELECT id, nombre, especialidad, horario_inicio, horario_fin, activo FROM medicos;

-- ─────────────────────────────────────────────────────────────
-- CREDENCIALES DE ACCESO
-- ─────────────────────────────────────────────────────────────
/*
  ROL ADMIN
    Correo    : admin@consultasmedicas.com
    Contraseña: admin123

  ROL MEDICO
    Correo    : medico@consultasmedicas.com
    Contraseña: medico123

  ROL PACIENTE
    Correo    : paciente@consultasmedicas.com
    Contraseña: paciente123
*/

-- ─────────────────────────────────────────────────────────────
-- 6. TABLA: citas  →  añadir campo tomada (v3)
-- ─────────────────────────────────────────────────────────────
ALTER TABLE citas
    ADD COLUMN IF NOT EXISTS tomada TINYINT(1) NOT NULL DEFAULT 0 COMMENT '1 = cita atendida/tomada';

-- ─────────────────────────────────────────────────────────────
-- 7. TABLA: lecturas_biometricas → añadir campos para v3
--    - notas_campo : comentario específico por lectura
--    - id_sesion   : agrupa lecturas de la misma consulta
-- ─────────────────────────────────────────────────────────────
ALTER TABLE lecturas_biometricas
    ADD COLUMN IF NOT EXISTS notas_campo VARCHAR(500) NULL
        COMMENT 'Comentario específico del médico para este campo biométrico',
    ADD COLUMN IF NOT EXISTS id_sesion   BIGINT NOT NULL DEFAULT 0
        COMMENT 'Agrupa todas las lecturas tomadas en la misma consulta';

-- Para registros existentes asignar un id_sesion único por fila
-- (cada lectura antigua queda como su propia "sesión")
UPDATE lecturas_biometricas SET id_sesion = id WHERE id_sesion = 0;
