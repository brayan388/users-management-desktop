USE guarderia;

-- =========================================
-- 1. GUARDERIA
-- =========================================
INSERT INTO guarderia
(id_guarderia, nombre, telefono, direccion)
VALUES
(1, 'Guarderia Infantil', '6051234567', 'Cartagena - Bolivar');

-- =========================================
-- 2. NINOS
-- =========================================
INSERT INTO nino
(id_nino, numero_matricula, nombre, apellido,
 fecha_nacimiento, fecha_ingreso, fecha_baja, direccion)
VALUES
(1, 1001, 'Sofia', 'Martinez',
 '2021-04-12', '2025-01-15', NULL, 'Cartagena - Bolivar'),
(2, 1002, 'Juan', 'Perez',
 '2020-08-20', '2025-02-01', NULL, 'Cartagena - Bolivar'),
(3, 1003, 'Maria', 'Lopez',
 '2022-03-10', '2025-03-01', '2026-10-15', 'Cartagena - Bolivar');

-- =========================================
-- 3. RESPONSABLES DE PAGO
-- =========================================
INSERT INTO responsable_pago
(id_responsable, dni, nombre, apellido, direccion,
 telefono, numero_cuenta_bancaria)
VALUES
(1, '123456789', 'Carlos', 'Martinez',
 'Cartagena - Bolivar', '3001234567', '00123456789'),
(2, '987654321', 'Laura', 'Perez',
 'Cartagena - Bolivar', '3019876543', '00987654321');

-- =========================================
-- 4. ACUDIENTES
-- =========================================
INSERT INTO acudiente
(id_acudiente, dni, nombre, apellido, direccion, telefono)
VALUES
(1, '111222333', 'Ana', 'Martinez',
 'Cartagena - Bolivar', '3021112233'),
(2, '444555666', 'Pedro', 'Perez',
 'Cartagena - Bolivar', '3034445566'),
(3, '777888999', 'Lucia', 'Lopez',
 'Cartagena - Bolivar', '3047778899');

-- =========================================
-- 5. MENUS
-- =========================================
INSERT INTO menu
(id_menu, fecha, descripcion)
VALUES
(1, '2026-11-15', 'Menu saludable'),
(2, '2026-11-16', 'Menu infantil');

-- =========================================
-- 6. PLATOS
-- =========================================
INSERT INTO plato
(id_plato, nombre, descripcion, precio)
VALUES
(1, 'Arroz con pollo', 'Arroz acompañado de pollo', 12000.00),
(2, 'Tortilla de huevo', 'Tortilla preparada con huevo', 8000.00),
(3, 'Ensalada de frutas', 'Frutas frescas variadas', 6000.00);

-- =========================================
-- 7. INGREDIENTES
-- =========================================
INSERT INTO ingrediente
(id_ingrediente, nombre)
VALUES
(1, 'Leche'),
(2, 'Arroz'),
(3, 'Pollo'),
(4, 'Huevo'),
(5, 'Manzana'),
(6, 'Banano');

-- =========================================
-- 8. ALERGIAS
-- =========================================
INSERT INTO alergia
(id_alergia, nombre, descripcion)
VALUES
(1, 'Alergia a la leche', 'Reaccion alergica a productos lacteos'),
(2, 'Alergia al huevo', 'Reaccion alergica al huevo');

-- =========================================
-- 9. COSTOS DE GUARDERIA
-- =========================================
INSERT INTO costo_guarderia
(id_costo, costo_fijo_mensual, fecha_inicio_vigencia,
 fecha_fin_vigencia, id_guarderia)
VALUES
(1, 150000.00, '2026-01-01', NULL, 1);

-- =========================================
-- 10. RELACION NINO - RESPONSABLE
-- =========================================
INSERT INTO nino_responsable
(id_nino, id_responsable, responsable_pago, autorizado_recoger)
VALUES
(1, 1, TRUE, TRUE),
(2, 2, TRUE, TRUE),
(3, 1, FALSE, TRUE);

-- =========================================
-- 11. RELACION NINO - ACUDIENTE
-- =========================================
INSERT INTO nino_acudiente
(id_nino, id_acudiente, parentesco)
VALUES
(1, 1, 'Madre'),
(2, 2, 'Padre'),
(3, 3, 'Madre');

-- =========================================
-- 12. RELACION MENU - PLATO
-- =========================================
INSERT INTO menu_plato
(id_menu, id_plato)
VALUES
(1, 1),
(1, 3),
(2, 2);

-- =========================================
-- 13. RELACION PLATO - INGREDIENTE
-- =========================================
INSERT INTO plato_ingrediente
(id_plato, id_ingrediente)
VALUES
(1, 2),
(1, 3),
(2, 4),
(3, 5),
(3, 6);

-- =========================================
-- 14. CONSUMOS
-- =========================================
INSERT INTO consumo
(id_consumo, fecha, observacion, id_nino, id_menu)
VALUES
(1, '2026-11-15', 'Consumo del menu saludable', 1, 1),
(2, '2026-11-15', 'Consumo del menu saludable', 2, 1),
(3, '2026-11-16', 'Consumo del menu infantil', 1, 2);

-- =========================================
-- 15. DETALLE DE CONSUMOS
-- =========================================
INSERT INTO consumo_plato
(id_consumo, id_plato, cantidad, precio_unitario)
VALUES
(1, 1, 1, 12000.00),
(1, 3, 1, 6000.00),
(2, 1, 1, 12000.00),
(2, 3, 1, 6000.00),
(3, 2, 1, 8000.00);

-- =========================================
-- 16. RELACION NINO - ALERGIA
-- =========================================
INSERT INTO nino_alergia
(id_nino, id_alergia)
VALUES
(1, 1),
(2, 2);