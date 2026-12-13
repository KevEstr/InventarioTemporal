-- Reclamaciones: aviso de bienes en poder de un tercero que figuran a nombre de otro
-- responsable. Debe mantenerse consistente con las entidades JPA.

CREATE TABLE reclamacion (
    id                     BIGSERIAL PRIMARY KEY,
    version                BIGINT       NOT NULL,
    created_at             TIMESTAMP    NOT NULL,
    updated_at             TIMESTAMP    NOT NULL,
    responsable_origen_id  BIGINT       NOT NULL,
    reclamante_id          BIGINT,
    reclamante_nombre      VARCHAR(200) NOT NULL,
    reclamante_cedula      VARCHAR(20),
    reclamante_correo      VARCHAR(150),
    reclamante_ubicacion   VARCHAR(60),
    observaciones          VARCHAR(500),
    estado                 VARCHAR(20)  NOT NULL,
    traslado_id            BIGINT,
    atendida_at            TIMESTAMP,
    CONSTRAINT fk_reclamacion_origen FOREIGN KEY (responsable_origen_id) REFERENCES responsable (id),
    CONSTRAINT fk_reclamacion_reclamante FOREIGN KEY (reclamante_id) REFERENCES responsable (id),
    CONSTRAINT fk_reclamacion_traslado FOREIGN KEY (traslado_id) REFERENCES traslado (id)
);

CREATE INDEX idx_reclamacion_origen ON reclamacion (responsable_origen_id);
CREATE INDEX idx_reclamacion_estado ON reclamacion (estado);

CREATE TABLE reclamacion_item (
    id                BIGSERIAL PRIMARY KEY,
    version           BIGINT       NOT NULL,
    created_at        TIMESTAMP    NOT NULL,
    updated_at        TIMESTAMP    NOT NULL,
    reclamacion_id    BIGINT       NOT NULL,
    bien_id           BIGINT,
    codigo_activo     VARCHAR(30)  NOT NULL,
    numero_inventario VARCHAR(30),
    descripcion       VARCHAR(300),
    orden             INTEGER,
    CONSTRAINT fk_recitem_reclamacion FOREIGN KEY (reclamacion_id) REFERENCES reclamacion (id),
    CONSTRAINT fk_recitem_bien FOREIGN KEY (bien_id) REFERENCES bien (id)
);

CREATE INDEX idx_reclamacion_item_reclamacion ON reclamacion_item (reclamacion_id);
