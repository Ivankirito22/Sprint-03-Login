-- FreshMarket · freshmarket_db.sql
-- Importar desde phpMyAdmin (pestaña Importar) o con: mysql -u root < freshmarket_db.sql
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS freshmarket_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE freshmarket_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS lineas_pedido;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS productos;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE productos (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  nombre      VARCHAR(100)  NOT NULL,
  descripcion TEXT,
  categoria   VARCHAR(50)   NOT NULL,
  precio      DECIMAL(10,2) NOT NULL,
  stock       INT           NOT NULL DEFAULT 0,
  imagen_url  VARCHAR(255),
  INDEX idx_categoria (categoria)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pedidos (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  cliente_nombre VARCHAR(100)  NOT NULL,
  direccion      VARCHAR(200),
  total          DECIMAL(10,2) NOT NULL,
  fecha_pedido   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE lineas_pedido (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id       INT           NOT NULL,
  producto_id     INT           NOT NULL,
  cantidad        INT           NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_linea_pedido   FOREIGN KEY (pedido_id)   REFERENCES pedidos(id)   ON DELETE CASCADE,
  CONSTRAINT fk_linea_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO productos (nombre, descripcion, categoria, precio, stock, imagen_url) VALUES
('Leche Entera Asturiana 1L','Brick de leche entera UHT de origen nacional.','Lácteos',1.15,42,'img/leche.png'),
('Yogur Natural Pack 4','Pack de 4 yogures naturales sin azúcar añadido.','Lácteos',1.69,30,'img/yogur.png'),
('Queso Manchego Curado 250g','Cuña de queso manchego curado D.O.','Lácteos',4.95,15,'img/queso.png'),
('Mantequilla sin sal 250g','Mantequilla cremosa sin sal.','Lácteos',2.45,22,'img/mantequilla.png'),
('Aguacate Hass (Malla 500g)','Aguacate maduro listo para consumir.','Frutería',2.89,18,'img/aguacate.png'),
('Manzana Gala 1kg','Manzanas Gala crujientes y dulces.','Frutería',2.19,50,'img/manzana.png'),
('Plátano de Canarias 1kg','Plátano de Canarias IGP.','Frutería',2.35,35,'img/platano.png'),
('Tomate Ramillete 500g','Tomate de ramillete para ensalada.','Frutería',1.79,28,'img/tomate.png'),
('Barra de pan rústico','Pan de masa madre horneado cada mañana.','Panadería',0.95,40,'img/pan_rustico.png'),
('Croissant mantequilla x4','Cuatro croissants de mantequilla.','Panadería',2.29,20,'img/croissant.png'),
('Pan de molde integral','Pan de molde integral 450g.','Panadería',1.65,25,'img/pan_molde.png'),
('Agua mineral 6x1,5L','Pack de 6 botellas de agua mineral natural.','Bebidas',2.58,60,'img/agua.png'),
('Zumo de naranja 1L','Zumo de naranja exprimido, sin conservantes.','Bebidas',2.10,24,'img/zumo.png'),
('Café molido natural 250g','Café molido 100% arábica.','Bebidas',3.49,18,'img/cafe.png'),
('Pasta espagueti 500g','Espaguetis de trigo duro.','Despensa',1.05,70,'img/pasta.png'),
('Aceite de oliva virgen extra 1L','AOVE de primera presión en frío.','Despensa',8.95,12,'img/aceite.png'),
('Huevos camperos docena','Docena de huevos de gallinas camperas.','Despensa',3.15,32,'img/huevos.png');
