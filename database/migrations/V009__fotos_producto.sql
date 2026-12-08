CREATE TABLE IF NOT EXISTS producto_fotos (
    producto_id BIGINT PRIMARY KEY,
    version VARCHAR(36) NOT NULL,
    contenido MEDIUMBLOB NOT NULL,
    CONSTRAINT fk_foto_producto FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE
) ENGINE=InnoDB;
