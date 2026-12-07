-- Esquema inicial del inventario de cocina.
-- Cantidades: DECIMAL(12,3) (0,250 kg). Costes: DECIMAL(12,4).

CREATE TABLE zona (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE proveedor (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre   VARCHAR(120) NOT NULL,
    contacto VARCHAR(200) NULL
);

CREATE TABLE producto (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(120)  NOT NULL,
    unidad       VARCHAR(10)   NOT NULL,
    zona_id      BIGINT        NOT NULL,
    proveedor_id BIGINT        NOT NULL,
    stock_minimo DECIMAL(12,3) NOT NULL DEFAULT 0,
    CONSTRAINT fk_producto_zona      FOREIGN KEY (zona_id)      REFERENCES zona (id),
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedor (id),
    CONSTRAINT ck_producto_unidad    CHECK (unidad IN ('KG', 'LITRO', 'UNIDAD')),
    CONSTRAINT ck_producto_minimo    CHECK (stock_minimo >= 0)
);

CREATE TABLE recuento (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE        NOT NULL,
    tipo  VARCHAR(10) NOT NULL,
    CONSTRAINT ck_recuento_tipo CHECK (tipo IN ('MENSUAL', 'RAPIDO')),
    INDEX idx_recuento_fecha (fecha)
);

CREATE TABLE linea_recuento (
    recuento_id BIGINT        NOT NULL,
    producto_id BIGINT        NOT NULL,
    cantidad    DECIMAL(12,3) NOT NULL,
    PRIMARY KEY (recuento_id, producto_id),
    CONSTRAINT fk_linrec_recuento FOREIGN KEY (recuento_id) REFERENCES recuento (id),
    CONSTRAINT fk_linrec_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
    CONSTRAINT ck_linrec_cantidad CHECK (cantidad >= 0)
);

CREATE TABLE compra (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha        DATE   NOT NULL,
    proveedor_id BIGINT NOT NULL,
    CONSTRAINT fk_compra_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedor (id),
    INDEX idx_compra_fecha (fecha)
);

CREATE TABLE linea_compra (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    compra_id      BIGINT        NOT NULL,
    producto_id    BIGINT        NOT NULL,
    cantidad       DECIMAL(12,3) NOT NULL,
    coste_unitario DECIMAL(12,4) NOT NULL,
    CONSTRAINT fk_lincom_compra   FOREIGN KEY (compra_id)   REFERENCES compra (id),
    CONSTRAINT fk_lincom_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
    CONSTRAINT ck_lincom_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_lincom_coste    CHECK (coste_unitario >= 0)
);
