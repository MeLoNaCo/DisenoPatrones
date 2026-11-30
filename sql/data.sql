-- ============================================================
-- Datos de ejemplo para las tablas de script.sql
-- Ejecutar DESPUES de script.sql, sobre una base vacia.
-- Los ids los genera AUTO_INCREMENT (identity): los procedimientos
-- de insertar de producto y pedido los devuelven por parametro OUT,
-- y el resto se lee con LAST_INSERT_ID(). Ningun CALL devuelve
-- result sets (evita el error #2014 de phpMyAdmin).
-- ============================================================

SET NAMES utf8mb4;

START TRANSACTION;

-- ------------------------------------------------------------
-- Categorias (las 5 que usa ComboBuilder)
-- ------------------------------------------------------------
CALL sp_categoria_insertar('entrada', 1);
SET @cat_entrada = LAST_INSERT_ID();

CALL sp_categoria_insertar('principal', 1);
SET @cat_principal = LAST_INSERT_ID();

CALL sp_categoria_insertar('acompañamiento', 1);
SET @cat_acompanamiento = LAST_INSERT_ID();

CALL sp_categoria_insertar('bebida', 1);
SET @cat_bebida = LAST_INSERT_ID();

CALL sp_categoria_insertar('postre', 1);
SET @cat_postre = LAST_INSERT_ID();

-- ------------------------------------------------------------
-- Productos simples (minimo 2 por categoria)
-- ------------------------------------------------------------
CALL sp_producto_insertar('Tequeños', @cat_entrada, 8.50, 0, @p_tequenos);
CALL sp_producto_insertar('Ensalada César', @cat_entrada, 12.00, 0, @p_cesar);
CALL sp_producto_insertar('Sopa Criolla', @cat_entrada, 10.00, 0, @p_sopa);

CALL sp_producto_insertar('Lomo Saltado', @cat_principal, 28.00, 0, @p_lomo);
CALL sp_producto_insertar('Ají de Gallina', @cat_principal, 24.00, 0, @p_aji);
CALL sp_producto_insertar('Pollo a la Brasa 1/4', @cat_principal, 22.00, 0, @p_pollo);

CALL sp_producto_insertar('Papas Fritas', @cat_acompanamiento, 9.00, 0, @p_papas);
CALL sp_producto_insertar('Arroz Blanco', @cat_acompanamiento, 5.00, 0, @p_arroz);

CALL sp_producto_insertar('Chicha Morada', @cat_bebida, 6.50, 0, @p_chicha);
CALL sp_producto_insertar('Inca Kola', @cat_bebida, 5.00, 0, @p_inca);
CALL sp_producto_insertar('Limonada', @cat_bebida, 6.00, 0, @p_limonada);

CALL sp_producto_insertar('Suspiro Limeño', @cat_postre, 9.50, 0, @p_suspiro);
CALL sp_producto_insertar('Tres Leches', @cat_postre, 10.50, 0, @p_tresleches);

-- ------------------------------------------------------------
-- Combo (fila de producto con es_combo = 1 + sus items)
-- ------------------------------------------------------------
CALL sp_producto_insertar('Combo Personal', @cat_principal, 35.00, 1, @combo_personal);

CALL sp_combo_detalle_insertar(@combo_personal, @p_tequenos, 1);
CALL sp_combo_detalle_insertar(@combo_personal, @p_lomo, 1);
CALL sp_combo_detalle_insertar(@combo_personal, @p_chicha, 1);

-- ------------------------------------------------------------
-- Cargos (nombres exactos que reconoce EmpleadoFactory)
-- ------------------------------------------------------------
CALL sp_cargo_insertar('mesero', 1200.00);
SET @cargo_mesero = LAST_INSERT_ID();

CALL sp_cargo_insertar('cocinero', 1500.00);
SET @cargo_cocinero = LAST_INSERT_ID();

CALL sp_cargo_insertar('cajero', 1300.00);
SET @cargo_cajero = LAST_INSERT_ID();

CALL sp_cargo_insertar('repartidor', 1100.00);
SET @cargo_repartidor = LAST_INSERT_ID();

-- ------------------------------------------------------------
-- Empleados
-- ------------------------------------------------------------
CALL sp_empleado_insertar('Ana Torres', '987654321', @cargo_mesero);
CALL sp_empleado_insertar('Bruno Díaz', '976543210', @cargo_cocinero);
CALL sp_empleado_insertar('Carla Ruiz', '965432109', @cargo_cajero);
CALL sp_empleado_insertar('Diego Paz', '954321098', @cargo_repartidor);

-- ------------------------------------------------------------
-- Clientes
-- ------------------------------------------------------------
CALL sp_cliente_insertar('Luis Ramos', '912345678');
SET @cli_luis = LAST_INSERT_ID();

CALL sp_cliente_insertar('María Flores', '923456789');
SET @cli_maria = LAST_INSERT_ID();

CALL sp_cliente_insertar('Jorge Salas', '934567890');
SET @cli_jorge = LAST_INSERT_ID();

-- ------------------------------------------------------------
-- Pedidos y sus detalles
-- ------------------------------------------------------------
CALL sp_pedido_insertar(@cli_luis, 'local', 'Sin descuento', 'Efectivo', @pedido_1);
CALL sp_pedido_detalle_insertar(@pedido_1, @p_lomo, 2);
CALL sp_pedido_detalle_insertar(@pedido_1, @p_chicha, 2);

CALL sp_pedido_insertar(@cli_maria, 'Delivery', 'Primera compra', 'Yape', @pedido_2);
CALL sp_pedido_detalle_insertar(@pedido_2, @combo_personal, 1);
CALL sp_pedido_detalle_insertar(@pedido_2, @p_suspiro, 1);

COMMIT;
