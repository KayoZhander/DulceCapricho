-- DulceCapricho: productos microservice
CREATE DATABASE IF NOT EXISTS dulcecapricho_productos
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE dulcecapricho_productos;

CREATE TABLE IF NOT EXISTS productos (
  id_producto BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  descripcion VARCHAR(1000) NOT NULL,
  precio INT NOT NULL,
  categoria VARCHAR(30) NOT NULL,
  imagen VARCHAR(500) NULL,
  PRIMARY KEY (id_producto),
  CONSTRAINT chk_productos_categoria
    CHECK (categoria IN ('Frutales', 'Especiales', 'Individuales')),
  CONSTRAINT chk_productos_precio
    CHECK (precio > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS promociones (
  id_promocion BIGINT NOT NULL AUTO_INCREMENT,
  nombre_promocion VARCHAR(120) NOT NULL,
  fecha_inicio DATETIME NOT NULL,
  fecha_fin DATETIME NOT NULL,
  PRIMARY KEY (id_promocion),
  CONSTRAINT chk_promociones_fechas
    CHECK (fecha_fin >= fecha_inicio)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS promocion_producto (
  id_promocion_producto BIGINT NOT NULL AUTO_INCREMENT,
  id_promocion BIGINT NOT NULL,
  id_producto BIGINT NOT NULL,
  descuento INT NOT NULL,
  PRIMARY KEY (id_promocion_producto),
  UNIQUE KEY uk_promocion_producto (id_promocion, id_producto),
  CONSTRAINT fk_promocion_producto_promocion
    FOREIGN KEY (id_promocion) REFERENCES promociones (id_promocion)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_promocion_producto_producto
    FOREIGN KEY (id_producto) REFERENCES productos (id_producto)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT chk_promocion_producto_descuento
    CHECK (descuento BETWEEN 1 AND 100)
) ENGINE=InnoDB;
