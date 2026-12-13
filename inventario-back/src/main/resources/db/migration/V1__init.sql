-- Esquema inicial del sistema de inventarios (PostgreSQL).
-- Debe mantenerse consistente con las entidades JPA (ddl-auto: validate).

CREATE TABLE responsable (
    id              BIGSERIAL PRIMARY KEY,
    version         BIGINT       NOT NULL,
    created_at      TIMESTAMP    NOT NULL,
    updated_at      TIMESTAMP    NOT NULL,
    cedula          VARCHAR(20)  NOT NULL,
    codigo_empleado VARCHAR(30),
    nombre          VARCHAR(200) NOT NULL,
    correo          VARCHAR(150),
    dependencia     VARCHAR(200),
    centro_costo    VARCHAR(30),
    ubicacion       VARCHAR(60),
    CONSTRAINT uk_responsable_cedula UNIQUE (cedula)
);

CREATE INDEX idx_responsable_cedula ON responsable (cedula);

CREATE TABLE bien (
    id                    BIGSERIAL PRIMARY KEY,
    version               BIGINT       NOT NULL,
    created_at            TIMESTAMP    NOT NULL,
    updated_at            TIMESTAMP    NOT NULL,
    codigo_activo         VARCHAR(30)  NOT NULL,
    numero_inventario     VARCHAR(30),
    descripcion           VARCHAR(300),
    marca                 VARCHAR(120),
    serial                VARCHAR(120),
    ubicacion             VARCHAR(60),
    centro_costo          VARCHAR(30),
    estado                VARCHAR(20)  NOT NULL,
    responsable_actual_id BIGINT       NOT NULL,
    CONSTRAINT uk_bien_codigo_inventario UNIQUE (codigo_activo, numero_inventario),
    CONSTRAINT fk_bien_responsable FOREIGN KEY (responsable_actual_id) REFERENCES responsable (id)
);

CREATE INDEX idx_bien_numero_inventario ON bien (numero_inventario);
CREATE INDEX idx_bien_responsable ON bien (responsable_actual_id);
CREATE INDEX idx_bien_estado ON bien (estado);

CREATE TABLE traslado (
    id              BIGSERIAL PRIMARY KEY,
    version         BIGINT       NOT NULL,
    created_at      TIMESTAMP    NOT NULL,
    updated_at      TIMESTAMP    NOT NULL,
    numero          VARCHAR(30),
    fecha_solicitud DATE         NOT NULL,
    estado          VARCHAR(20)  NOT NULL,
    origen_id       BIGINT       NOT NULL,
    destino_id      BIGINT       NOT NULL,
    enviado_at      TIMESTAMP,
    completado_at   TIMESTAMP,
    CONSTRAINT fk_traslado_origen FOREIGN KEY (origen_id) REFERENCES responsable (id),
    CONSTRAINT fk_traslado_destino FOREIGN KEY (destino_id) REFERENCES responsable (id)
);

CREATE INDEX idx_traslado_numero ON traslado (numero);
CREATE INDEX idx_traslado_estado ON traslado (estado);

CREATE TABLE traslado_item (
    id                BIGSERIAL PRIMARY KEY,
    version           BIGINT       NOT NULL,
    created_at        TIMESTAMP    NOT NULL,
    updated_at        TIMESTAMP    NOT NULL,
    traslado_id       BIGINT       NOT NULL,
    bien_id           BIGINT,
    codigo_activo     VARCHAR(30)  NOT NULL,
    numero_inventario VARCHAR(30),
    descripcion       VARCHAR(300),
    cantidad          INTEGER      NOT NULL,
    orden             INTEGER,
    CONSTRAINT fk_item_traslado FOREIGN KEY (traslado_id) REFERENCES traslado (id),
    CONSTRAINT fk_item_bien FOREIGN KEY (bien_id) REFERENCES bien (id)
);

CREATE INDEX idx_traslado_item_traslado ON traslado_item (traslado_id);
