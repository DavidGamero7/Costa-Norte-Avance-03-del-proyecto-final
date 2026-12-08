-- Ampliación del catálogo de Costa Norte sobre la base V3.
START TRANSACTION;

UPDATE categorias SET nombre = 'Platos' WHERE nombre = 'Category 1';
UPDATE categorias SET nombre = 'Bebidas' WHERE nombre = 'Category 2';
UPDATE categorias SET nombre = 'Postres' WHERE nombre = 'Category 3';

UPDATE productos p JOIN (
  SELECT 'Lomo Saltado Clásico' nombre, 'lomo-saltado.png' archivo UNION ALL
  SELECT 'Ceviche Mixto Tradicional', 'ceviche-mixto.png' UNION ALL
  SELECT 'Pisco Sour Clásico', 'pisco-sour.png' UNION ALL
  SELECT 'Suspiro a la Limeña', 'suspiro-limeno.png'
) fotos ON fotos.nombre = p.nombre
SET p.imagen_url = CONCAT('/images/menu/', fotos.archivo)
WHERE p.imagen_url IS NULL OR p.imagen_url = '' OR p.imagen_url LIKE 'https://images.unsplash.com/%';

INSERT INTO productos (nombre, descripcion, precio, categoria_id, stock, disponible, imagen_url)
SELECT n.nombre, n.descripcion, n.precio, c.id, n.stock, TRUE, CONCAT('/images/menu/', n.archivo)
FROM (
  SELECT 'Tiradito al ají amarillo' nombre, 'Láminas de pescado con crema de ají amarillo, limón y choclo.' descripcion, 36.00 precio, 'Platos' categoria, 18 stock, 'tiradito-amarillo.jpg' archivo UNION ALL
  SELECT 'Pulpo a la parrilla', 'Pulpo dorado a la parrilla con papas y chimichurri de cilantro.', 52.00, 'Platos', 15, 'pulpo-parrilla.jpg' UNION ALL
  SELECT 'Chicha morada', 'Maíz morado, piña, canela y un toque de limón. Servida con hielo.', 9.00, 'Bebidas', 40, 'chicha-morada.jpg' UNION ALL
  SELECT 'Refresco de maracuyá', 'Maracuyá fresco con su pulpa, servido bien frío.', 10.00, 'Bebidas', 35, 'maracuya.jpg'
) n JOIN categorias c ON c.nombre = n.categoria
WHERE NOT EXISTS (SELECT 1 FROM productos p WHERE p.nombre = n.nombre);

INSERT INTO mesas (numero, capacidad, ubicacion, estado)
SELECT n.numero, n.capacidad, n.ubicacion, 'LIBRE' FROM (
  SELECT 'MESA-04' numero, 4 capacidad, 'SALON_PRINCIPAL' ubicacion UNION ALL
  SELECT 'MESA-05', 2, 'SALON_PRINCIPAL' UNION ALL
  SELECT 'MESA-06', 4, 'TERRAZA' UNION ALL
  SELECT 'MESA-07', 4, 'TERRAZA' UNION ALL
  SELECT 'MESA-08', 6, 'TERRAZA'
) n WHERE NOT EXISTS (SELECT 1 FROM mesas m WHERE m.numero = n.numero);

COMMIT;
