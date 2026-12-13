-- Reintegros de bienes con trazabilidad por número de ticket.
-- Debe mantenerse consistente con las entidades JPA.

CREATE TABLE reintegro (
    id               BIGSERIAL PRIMARY KEY,
    version          BIGINT       NOT NULL,
    created_at       TIMESTAMP    NOT NULL,
    updated_at       TIMESTAMP    NOT NULL,
    responsable_id   BIGINT       NOT NULL,
    fecha_solicitud  DATE         NOT NULL,
    telefono         VARCHAR(40),
    ubicacion_fisica VARCHAR(60),
    estado           VARCHAR(20)  NOT NULL,
    numero_ticket    VARCHAR(60),
    formalizado_at   TIMESTAMP,
    CONSTRAINT fk_reintegro_responsable FOREIGN KEY (responsable_id) REFERENCES responsable (id)
);

CREATE INDEX idx_reintegro_responsable ON reintegro (responsable_id);
CREATE INDEX idx_reintegro_estado ON reintegro (estado);

CREATE TABLE reintegro_item (
    id                BIGSERIAL PRIMARY KEY,
    version           BIGINT       NOT NULL,
    created_at        TIMESTAMP    NOT NULL,
    updated_at        TIMESTAMP    NOT NULL,
    reintegro_id      BIGINT       NOT NULL,
    bien_id           BIGINT,
    codigo_activo     VARCHAR(30)  NOT NULL,
    numero_inventario VARCHAR(30),
    descripcion       VARCHAR(300),
    marca             VARCHAR(120),
    serial            VARCHAR(120),
    ubicacion         VARCHAR(60),
    orden             INTEGER,
    CONSTRAINT fk_reintegro_item_reintegro FOREIGN KEY (reintegro_id) REFERENCES reintegro (id),
    CONSTRAINT fk_reintegro_item_bien FOREIGN KEY (bien_id) REFERENCES bien (id)
);

CREATE INDEX idx_reintegro_item_reintegro ON reintegro_item (reintegro_id);
