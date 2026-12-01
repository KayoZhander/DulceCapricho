-- DulceCapricho: usuario microservice
CREATE DATABASE IF NOT EXISTS dulcecapricho_usuario
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE dulcecapricho_usuario;

CREATE TABLE IF NOT EXISTS usuarios (
  id_usuario BIGINT NOT NULL AUTO_INCREMENT,
  primer_nombre VARCHAR(255) NOT NULL,
  segundo_nombre VARCHAR(255) NULL,
  apellido_paterno VARCHAR(255) NOT NULL,
  apellido_materno VARCHAR(255) NOT NULL,
  correo VARCHAR(255) NOT NULL,
  password VARCHAR(255) NOT NULL,
  password_sal VARCHAR(255) NOT NULL,
  direccion VARCHAR(255) NOT NULL,
  fecha_nacimiento DATE NOT NULL,
  fecha_registro DATETIME NOT NULL,
  PRIMARY KEY (id_usuario),
  UNIQUE KEY uk_usuarios_correo (correo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS administradores (
  id_admin BIGINT NOT NULL,
  puede_gestionar_productos BOOLEAN NOT NULL DEFAULT FALSE,
  puede_gestionar_usuarios BOOLEAN NOT NULL DEFAULT FALSE,
  puede_gestionar_administradores BOOLEAN NOT NULL DEFAULT FALSE,
  puede_gestionar_pedidos BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (id_admin),
  CONSTRAINT fk_administradores_usuario
    FOREIGN KEY (id_admin) REFERENCES usuarios (id_usuario)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS carro_item (
  id_item BIGINT NOT NULL AUTO_INCREMENT,
  id_producto BIGINT NOT NULL,
  usuario_id_usuario BIGINT NOT NULL,
  PRIMARY KEY (id_item),
  KEY idx_carro_usuario_producto (usuario_id_usuario, id_producto),
  CONSTRAINT fk_carro_item_usuario
    FOREIGN KEY (usuario_id_usuario) REFERENCES usuarios (id_usuario)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS codigo_recuperacion (
  id_codigo BIGINT NOT NULL,
  codigo VARCHAR(255) NOT NULL,
  codigo_sal VARCHAR(255) NOT NULL,
  vencimiento DATETIME NOT NULL,
  PRIMARY KEY (id_codigo),
  CONSTRAINT fk_codigo_recuperacion_usuario
    FOREIGN KEY (id_codigo) REFERENCES usuarios (id_usuario)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;
