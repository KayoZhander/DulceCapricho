-- DulceCapricho: pedidos microservice
CREATE DATABASE IF NOT EXISTS dulcecapricho_pedidos
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE dulcecapricho_pedidos;

CREATE TABLE IF NOT EXISTS pedidos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  usuario_id BIGINT NOT NULL,
  direccion_entrega VARCHAR(255) NOT NULL,
  observaciones VARCHAR(255) NULL,
  estado VARCHAR(30) NOT NULL,
  total DECIMAL(12,2) NOT NULL,
  fecha_pedido DATETIME NOT NULL,
  fecha_actualizacion DATETIME NULL,
  PRIMARY KEY (id),
  CONSTRAINT chk_pedidos_estado
    CHECK (estado IN ('PENDIENTE', 'PAGADO', 'EN_PREPARACION', 'EN_CAMINO', 'ENTREGADO', 'CANCELADO')),
  CONSTRAINT chk_pedidos_total
    CHECK (total >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_pedidos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  producto_id BIGINT NOT NULL,
  nombre_producto VARCHAR(255) NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(12,2) NOT NULL,
  subtotal DECIMAL(12,2) NOT NULL,
  pedido_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_detalle_pedido
    FOREIGN KEY (pedido_id) REFERENCES pedidos (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT chk_detalle_cantidad
    CHECK (cantidad > 0),
  CONSTRAINT chk_detalle_precios
    CHECK (precio_unitario >= 0 AND subtotal >= 0),
  KEY idx_detalle_pedidos_pedido (pedido_id),
  KEY idx_detalle_pedidos_producto (producto_id)
) ENGINE=InnoDB;
