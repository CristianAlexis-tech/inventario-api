-- Cocina de ejemplo con DATOS SIMULADOS (no son de ningún negocio real).
-- Solo se carga con el perfil "demo".

INSERT INTO zona (id, nombre) VALUES (1, 'A mano'), (2, 'Rack'), (3, 'Cámara');

INSERT INTO proveedor (id, nombre, contacto) VALUES
  (1, 'Distribuciones Sur', '600 000 001'),
  (2, 'Carnes Luis',        '600 000 002'),
  (3, 'Frutas Pepe',        '600 000 003');

INSERT INTO producto (id, nombre, unidad, zona_id, proveedor_id, stock_minimo) VALUES
  ( 1, 'Macarrones',               'KG',     2, 1,  5),
  ( 2, 'Espaguetis',               'KG',     2, 1,  5),
  ( 3, 'Arroz',                    'KG',     2, 1, 10),
  ( 4, 'Tomate triturado (lata)',  'UNIDAD', 2, 1, 12),
  ( 5, 'Atún en aceite (lata)',    'UNIDAD', 2, 1, 10),
  ( 6, 'Garbanzos cocidos (bote)', 'UNIDAD', 2, 1,  8),
  ( 7, 'Aceite de oliva',          'LITRO',  1, 1, 10),
  ( 8, 'Sal',                      'KG',     1, 1,  2),
  ( 9, 'Pechuga de pollo',         'KG',     3, 2,  8),
  (10, 'Carne picada de ternera',  'KG',     3, 2,  6),
  (11, 'Lomo de cerdo',            'KG',     3, 2,  5),
  (12, 'Chorizo',                  'KG',     3, 2,  2),
  (13, 'Patatas',                  'KG',     2, 3, 25),
  (14, 'Cebollas',                 'KG',     2, 3, 10),
  (15, 'Tomates',                  'KG',     3, 3,  8),
  (16, 'Lechuga',                  'UNIDAD', 3, 3, 10),
  (17, 'Pimientos rojos',          'KG',     3, 3,  4),
  (18, 'Ajos',                     'KG',     1, 3,  1);

-- Compras de octubre (cuentan para el "gasto del mes anterior" del informe de noviembre).
INSERT INTO compra (id, fecha, proveedor_id) VALUES (1, '2026-10-06', 1), (2, '2026-10-08', 2);
INSERT INTO linea_compra (compra_id, producto_id, cantidad, coste_unitario) VALUES
  (1, 1, 10, 1.10), (1, 3, 20, 1.30), (1, 7, 15, 6.40),
  (2, 9, 25, 6.10), (2, 10, 15, 7.30);

-- Recuento mensual de fin de octubre (inicial del informe de noviembre).
INSERT INTO recuento (id, fecha, tipo) VALUES (1, '2026-10-31', 'MENSUAL');
INSERT INTO linea_recuento (recuento_id, producto_id, cantidad) VALUES
  (1, 1, 8), (1, 2, 6), (1, 3, 15), (1, 4, 20), (1, 5, 14), (1, 6, 10), (1, 7, 12), (1, 8, 3),
  (1, 9, 10), (1, 10, 7), (1, 11, 6), (1, 12, 2.5),
  (1, 13, 30), (1, 14, 12), (1, 15, 9), (1, 16, 12), (1, 17, 5), (1, 18, 1.5);

-- Compras de noviembre.
INSERT INTO compra (id, fecha, proveedor_id) VALUES
  (3, '2026-11-05', 1), (4, '2026-11-06', 2), (5, '2026-11-07', 3), (6, '2026-11-20', 2), (7, '2026-11-21', 3);
INSERT INTO linea_compra (compra_id, producto_id, cantidad, coste_unitario) VALUES
  (3, 1, 10, 1.10), (3, 2, 10, 1.15), (3, 3, 20, 1.30), (3, 4, 24, 0.85), (3, 5, 12, 1.90), (3, 6, 12, 0.95), (3, 7, 20, 6.50),
  (4, 9, 15, 6.20), (4, 10, 10, 7.40), (4, 11, 10, 6.80), (4, 12, 3, 9.50),
  (5, 13, 25, 0.70), (5, 14, 10, 0.90), (5, 15, 8, 1.80), (5, 16, 15, 0.75), (5, 17, 8, 2.40), (5, 18, 1, 4.50),
  (6, 9, 15, 6.30), (6, 10, 10, 7.40),
  (7, 13, 25, 0.70), (7, 14, 10, 0.95), (7, 15, 7, 1.75), (7, 16, 15, 0.75);

-- Recuento mensual de fin de noviembre (final del informe de noviembre).
INSERT INTO recuento (id, fecha, tipo) VALUES (2, '2026-11-30', 'MENSUAL');
INSERT INTO linea_recuento (recuento_id, producto_id, cantidad) VALUES
  (2, 1, 6), (2, 2, 7), (2, 3, 12), (2, 4, 14), (2, 5, 9), (2, 6, 8), (2, 7, 9), (2, 8, 2.5),
  (2, 9, 6.5), (2, 10, 4.25), (2, 11, 3.5), (2, 12, 1.75),
  (2, 13, 22), (2, 14, 8), (2, 15, 6), (2, 16, 8), (2, 17, 3), (2, 18, 0.75);

-- Recuento rápido de diciembre: solo algunos productos (para el pedido sugerido).
INSERT INTO recuento (id, fecha, tipo) VALUES (3, '2026-12-03', 'RAPIDO');
INSERT INTO linea_recuento (recuento_id, producto_id, cantidad) VALUES
  (3, 9, 3.5), (3, 13, 12), (3, 16, 4);
