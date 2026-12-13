-- Cuentas de usuario y ajuste de la cédula del responsable a opcional.
-- La identidad de dominio pasa a basarse en el identificador del responsable,
-- vinculado a la cuenta de usuario.

-- 1) La cédula deja de ser obligatoria y única (las cuentas se registran sin ella).
ALTER TABLE responsable ALTER COLUMN cedula DROP NOT NULL;
ALTER TABLE responsable DROP CONSTRAINT IF EXISTS uk_responsable_cedula;

CREATE INDEX IF NOT EXISTS idx_responsable_correo ON responsable (correo);

-- 2) Tabla de cuentas de usuario.
CREATE TABLE usuario (
    id              BIGSERIAL PRIMARY KEY,
    version         BIGINT       NOT NULL,
    created_at      TIMESTAMP    NOT NULL,
    updated_at      TIMESTAMP    NOT NULL,
    correo          VARCHAR(150) NOT NULL,
    password_hash   VARCHAR(100) NOT NULL,
    nombres         VARCHAR(120) NOT NULL,
    apellidos       VARCHAR(120) NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    responsable_id  BIGINT       NOT NULL,
    CONSTRAINT uk_usuario_correo UNIQUE (correo),
    CONSTRAINT fk_usuario_responsable FOREIGN KEY (responsable_id) REFERENCES responsable (id)
);

CREATE INDEX idx_usuario_correo ON usuario (correo);
