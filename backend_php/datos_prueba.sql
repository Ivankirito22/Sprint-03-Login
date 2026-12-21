-- FreshMarket · datos_prueba.sql (OPCIONAL, solo para probar casos límite)
-- Importar DESPUÉS de freshmarket_db.sql. Añade productos pensados para las pruebas:
--   Galletas       -> stock 1   (solo se puede comprar una unidad)
--   Refresco       -> stock 0   (no debe aparecer en el catálogo)
--   Producto barato-> 0,01 €    (redondeo)
--   Producto caro  -> 9999,99 € (importes grandes)
--   Producto sin imagen -> imagen vacía (debe salir el icono por defecto)
SET NAMES utf8mb4;
USE freshmarket_db;
INSERT INTO productos (nombre, descripcion, categoria, precio, stock, imagen_url) VALUES
('Galletas','Galletas de prueba con stock 1.','Panadería',2.50,1,'img/croissant.png'),
('Refresco','Producto de prueba sin stock.','Bebidas',1.35,0,'img/zumo.png'),
('Producto barato','Producto de prueba a 0,01 €.','Pruebas',0.01,100,NULL),
('Producto caro','Producto de prueba a 9999,99 €.','Pruebas',9999.99,1,NULL);
