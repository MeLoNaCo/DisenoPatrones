-- ============================================================================
-- RestoApp - Esquema Maestro Unificado para MySQL 8.0+ / XAMPP (phpMyAdmin)
-- Soporta Sucursales, Reportes, State (estado + fecha_estado) y Decorator (extras)
-- Compatible 1:1 con el esquema en la nube de Supabase (PostgreSQL)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS restaurante_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE restaurante_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS encuesta_reclamo;
DROP TABLE IF EXISTS historial_estado;
DROP TABLE IF EXISTS reparto;
DROP TABLE IF EXISTS pago;
DROP TABLE IF EXISTS detalle_pedido;
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS mesa;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS empleado;
DROP TABLE IF EXISTS cargo;
DROP TABLE IF EXISTS inventario;
DROP TABLE IF EXISTS combo_detalle;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS categoria;
DROP TABLE IF EXISTS sucursal;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. sucursal
CREATE TABLE sucursal (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    ciudad VARCHAR(80) NOT NULL DEFAULT 'Lima',
    direccion VARCHAR(200) NOT NULL,
    terminal VARCHAR(30) NOT NULL DEFAULT 'Terminal #01',
    activa TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- 2. categoria
CREATE TABLE categoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- 3. producto
CREATE TABLE producto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    idcategoria BIGINT NOT NULL,
    precio DECIMAL(10,2) NOT NULL DEFAULT 0,
    es_combo TINYINT(1) NOT NULL DEFAULT 0,
    descripcion VARCHAR(300) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (idcategoria) REFERENCES categoria(id)
) ENGINE=InnoDB;

-- 4. combo_detalle
CREATE TABLE combo_detalle (
    idcombo BIGINT NOT NULL,
    idproducto BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    PRIMARY KEY (idcombo, idproducto),
    CONSTRAINT fk_combo_detalle_combo FOREIGN KEY (idcombo) REFERENCES producto(id) ON DELETE CASCADE,
    CONSTRAINT fk_combo_detalle_producto FOREIGN KEY (idproducto) REFERENCES producto(id)
) ENGINE=InnoDB;

-- 5. inventario
CREATE TABLE inventario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    idsucursal BIGINT NOT NULL,
    idproducto BIGINT NOT NULL,
    stock_actual INT NOT NULL DEFAULT 25,
    stock_minimo INT NOT NULL DEFAULT 5,
    disponible TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uq_inventario_sucursal_producto (idsucursal, idproducto),
    CONSTRAINT fk_inventario_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id) ON DELETE CASCADE,
    CONSTRAINT fk_inventario_producto FOREIGN KEY (idproducto) REFERENCES producto(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. cargo
CREATE TABLE cargo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    salario_base DECIMAL(10,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- 7. empleado
CREATE TABLE empleado (
    id INT NOT NULL AUTO_INCREMENT,
    idsucursal BIGINT NULL DEFAULT 1,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    idcargo BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_empleado_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id),
    CONSTRAINT fk_empleado_cargo FOREIGN KEY (idcargo) REFERENCES cargo(id)
) ENGINE=InnoDB;

-- 8. cliente
CREATE TABLE cliente (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- 9. mesa
CREATE TABLE mesa (
    id BIGINT NOT NULL AUTO_INCREMENT,
    idsucursal BIGINT NOT NULL DEFAULT 1,
    numero INT NOT NULL,
    capacidad INT NOT NULL DEFAULT 4,
    idempleado INT NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    estado VARCHAR(30) NOT NULL DEFAULT 'LIBRE',
    PRIMARY KEY (id),
    UNIQUE KEY uk_mesa_numero (numero),
    CONSTRAINT fk_mesa_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id),
    CONSTRAINT fk_mesa_idempleado FOREIGN KEY (idempleado) REFERENCES empleado(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 10. pedido
CREATE TABLE pedido (
    id INT NOT NULL AUTO_INCREMENT,
    idsucursal BIGINT NOT NULL DEFAULT 1,
    idmesa BIGINT NULL,
    canal VARCHAR(30) NOT NULL,
    descuento VARCHAR(50) NOT NULL DEFAULT 'Sin descuento',
    metodo_pago VARCHAR(30) NOT NULL DEFAULT 'Efectivo',
    estado VARCHAR(30) NOT NULL DEFAULT 'Pendiente',
    fecha_estado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_pedido_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id),
    CONSTRAINT fk_pedido_mesa FOREIGN KEY (idmesa) REFERENCES mesa(id)
) ENGINE=InnoDB;

-- 11. detalle_pedido (Con PK propia para soportar items decorados con extras)
CREATE TABLE detalle_pedido (
    id BIGINT NOT NULL AUTO_INCREMENT,
    idpedido INT NOT NULL,
    idproducto BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NULL,
    costo_extra DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    modificaciones VARCHAR(255) NULL,
    nota_cocina VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (idproducto) REFERENCES producto(id)
) ENGINE=InnoDB;

-- 12. pago
CREATE TABLE pago (
    id BIGINT NOT NULL AUTO_INCREMENT,
    idpedido INT NOT NULL,
    metodo_pago VARCHAR(30) NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    estado_pago VARCHAR(20) NOT NULL DEFAULT 'PAGADO',
    referencia_unica VARCHAR(80) NOT NULL,
    fecha_pago TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_pago_pedido (idpedido),
    UNIQUE KEY uq_pago_ref (referencia_unica),
    CONSTRAINT fk_pago_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 13. reparto
CREATE TABLE reparto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    idpedido INT NOT NULL,
    idrepartidor INT NULL,
    plataforma_externa VARCHAR(60) NULL,
    direccion_entrega VARCHAR(220) NOT NULL,
    estado_envio VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE_ASIGNACION',
    fecha_entrega TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_reparto_pedido (idpedido),
    CONSTRAINT fk_reparto_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_reparto_repartidor FOREIGN KEY (idrepartidor) REFERENCES empleado(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 14. historial_estado
CREATE TABLE historial_estado (
    id BIGINT NOT NULL AUTO_INCREMENT,
    idpedido INT NOT NULL,
    estado VARCHAR(30) NOT NULL,
    area VARCHAR(30) NOT NULL,
    idempleado INT NULL,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_historial_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_historial_empleado FOREIGN KEY (idempleado) REFERENCES empleado(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 15. encuesta_reclamo
CREATE TABLE encuesta_reclamo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    idpedido INT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    calificacion INT NULL,
    comentario VARCHAR(500) NULL,
    estado_atencion VARCHAR(20) NOT NULL DEFAULT 'REGISTRADO',
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_encuesta_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 16. usuario (Credenciales y roles de acceso POS)
CREATE TABLE usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(60) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nombre_mostrar VARCHAR(120) NOT NULL,
    rol VARCHAR(30) NOT NULL DEFAULT 'CAJERO',
    idsucursal BIGINT NULL,
    idempleado INT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_username (username),
    CONSTRAINT fk_usuario_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id) ON DELETE SET NULL,
    CONSTRAINT fk_usuario_empleado FOREIGN KEY (idempleado) REFERENCES empleado(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_pedido_sucursal_fecha ON pedido (idsucursal, fecha_creacion);
CREATE INDEX idx_pedido_estado ON pedido (estado);

-- ============================================================================
-- PROCEDIMIENTOS ALMACENADOS MYSQL (Para familia MySqlDaoFactory)
-- ============================================================================

DROP PROCEDURE IF EXISTS sp_sucursal_insertar;
DROP PROCEDURE IF EXISTS sp_sucursal_actualizar;
DROP PROCEDURE IF EXISTS sp_sucursal_eliminar;
DROP PROCEDURE IF EXISTS sp_sucursal_buscar;
DROP PROCEDURE IF EXISTS sp_sucursal_listar;

DROP PROCEDURE IF EXISTS sp_categoria_insertar;
DROP PROCEDURE IF EXISTS sp_categoria_actualizar;
DROP PROCEDURE IF EXISTS sp_categoria_eliminar;
DROP PROCEDURE IF EXISTS sp_categoria_buscar;
DROP PROCEDURE IF EXISTS sp_categoria_listar;

DROP PROCEDURE IF EXISTS sp_cargo_insertar;
DROP PROCEDURE IF EXISTS sp_cargo_actualizar;
DROP PROCEDURE IF EXISTS sp_cargo_eliminar;
DROP PROCEDURE IF EXISTS sp_cargo_buscar;
DROP PROCEDURE IF EXISTS sp_cargo_listar;

DROP PROCEDURE IF EXISTS sp_cliente_insertar;
DROP PROCEDURE IF EXISTS sp_cliente_actualizar;
DROP PROCEDURE IF EXISTS sp_cliente_eliminar;
DROP PROCEDURE IF EXISTS sp_cliente_buscar;
DROP PROCEDURE IF EXISTS sp_cliente_listar;

DROP PROCEDURE IF EXISTS sp_producto_insertar;
DROP PROCEDURE IF EXISTS sp_producto_actualizar;
DROP PROCEDURE IF EXISTS sp_producto_eliminar;
DROP PROCEDURE IF EXISTS sp_producto_buscar;
DROP PROCEDURE IF EXISTS sp_producto_listar;
DROP PROCEDURE IF EXISTS sp_combo_detalle_insertar;
DROP PROCEDURE IF EXISTS sp_combo_detalle_listar;

DROP PROCEDURE IF EXISTS sp_empleado_insertar;
DROP PROCEDURE IF EXISTS sp_empleado_actualizar;
DROP PROCEDURE IF EXISTS sp_empleado_eliminar;
DROP PROCEDURE IF EXISTS sp_empleado_buscar;
DROP PROCEDURE IF EXISTS sp_empleado_listar;

DROP PROCEDURE IF EXISTS sp_mesa_crear_o_reactivar;
DROP PROCEDURE IF EXISTS sp_mesa_desactivar;
DROP PROCEDURE IF EXISTS sp_mesa_asignar_mesero;
DROP PROCEDURE IF EXISTS sp_mesa_actualizar;
DROP PROCEDURE IF EXISTS sp_mesa_buscar;
DROP PROCEDURE IF EXISTS sp_mesa_listar;
DROP PROCEDURE IF EXISTS sp_mesa_listar_activas;
DROP PROCEDURE IF EXISTS sp_mesa_eliminar;

DROP PROCEDURE IF EXISTS sp_pedido_insertar;
DROP PROCEDURE IF EXISTS sp_pedido_actualizar;
DROP PROCEDURE IF EXISTS sp_pedido_eliminar;
DROP PROCEDURE IF EXISTS sp_pedido_buscar;
DROP PROCEDURE IF EXISTS sp_pedido_listar;
DROP PROCEDURE IF EXISTS sp_pedido_listar_por_estado;
DROP PROCEDURE IF EXISTS sp_pedido_cambiar_estado;
DROP PROCEDURE IF EXISTS sp_pedido_detalle_insertar;
DROP PROCEDURE IF EXISTS sp_pedido_detalle_listar;

DELIMITER $$

-- Sucursal SPs
CREATE PROCEDURE sp_sucursal_insertar(IN p_nombre VARCHAR(120), IN p_ciudad VARCHAR(80),
                                      IN p_direccion VARCHAR(200), IN p_terminal VARCHAR(30), IN p_activa TINYINT)
BEGIN
    INSERT INTO sucursal (nombre, ciudad, direccion, terminal, activa)
    VALUES (p_nombre, p_ciudad, p_direccion, p_terminal, p_activa);
END$$

CREATE PROCEDURE sp_sucursal_actualizar(IN p_id BIGINT, IN p_nombre VARCHAR(120), IN p_ciudad VARCHAR(80),
                                        IN p_direccion VARCHAR(200), IN p_terminal VARCHAR(30), IN p_activa TINYINT)
BEGIN
    UPDATE sucursal
    SET nombre = p_nombre, ciudad = p_ciudad, direccion = p_direccion, terminal = p_terminal, activa = p_activa
    WHERE id = p_id;
END$$

CREATE PROCEDURE sp_sucursal_eliminar(IN p_id BIGINT)
BEGIN
    UPDATE sucursal SET activa = 0 WHERE id = p_id;
END$$

CREATE PROCEDURE sp_sucursal_buscar(IN p_id BIGINT)
BEGIN
    SELECT id, nombre, ciudad, direccion, terminal, activa FROM sucursal WHERE id = p_id;
END$$

CREATE PROCEDURE sp_sucursal_listar()
BEGIN
    SELECT id, nombre, ciudad, direccion, terminal, activa FROM sucursal ORDER BY id;
END$$

-- Categoria SPs
CREATE PROCEDURE sp_categoria_insertar(IN p_nombre VARCHAR(100), IN p_activa TINYINT)
BEGIN
    INSERT INTO categoria (nombre, activa) VALUES (p_nombre, p_activa);
END$$

CREATE PROCEDURE sp_categoria_actualizar(IN p_id BIGINT, IN p_nombre VARCHAR(100), IN p_activa TINYINT)
BEGIN
    UPDATE categoria SET nombre = p_nombre, activa = p_activa WHERE id = p_id;
END$$

CREATE PROCEDURE sp_categoria_eliminar(IN p_id BIGINT)
BEGIN
    UPDATE categoria SET activa = 0 WHERE id = p_id;
END$$

CREATE PROCEDURE sp_categoria_buscar(IN p_id BIGINT)
BEGIN
    SELECT id, nombre, activa FROM categoria WHERE id = p_id;
END$$

CREATE PROCEDURE sp_categoria_listar()
BEGIN
    SELECT id, nombre, activa FROM categoria ORDER BY id;
END$$

-- Cargo SPs
CREATE PROCEDURE sp_cargo_insertar(IN p_nombre VARCHAR(50), IN p_salario_base DECIMAL(10,2))
BEGIN
    INSERT INTO cargo (nombre, salario_base) VALUES (p_nombre, p_salario_base);
END$$

CREATE PROCEDURE sp_cargo_actualizar(IN p_id BIGINT, IN p_nombre VARCHAR(50), IN p_salario_base DECIMAL(10,2))
BEGIN
    UPDATE cargo SET nombre = p_nombre, salario_base = p_salario_base WHERE id = p_id;
END$$

CREATE PROCEDURE sp_cargo_eliminar(IN p_id BIGINT)
BEGIN
    DELETE FROM cargo WHERE id = p_id;
END$$

CREATE PROCEDURE sp_cargo_buscar(IN p_id BIGINT)
BEGIN
    SELECT id, nombre, salario_base FROM cargo WHERE id = p_id;
END$$

CREATE PROCEDURE sp_cargo_listar()
BEGIN
    SELECT id, nombre, salario_base FROM cargo ORDER BY id;
END$$

-- Cliente SPs
CREATE PROCEDURE sp_cliente_insertar(IN p_nombre VARCHAR(100), IN p_telefono VARCHAR(20))
BEGIN
    INSERT INTO cliente (nombre, telefono) VALUES (p_nombre, p_telefono);
END$$

CREATE PROCEDURE sp_cliente_actualizar(IN p_id INT, IN p_nombre VARCHAR(100), IN p_telefono VARCHAR(20))
BEGIN
    UPDATE cliente SET nombre = p_nombre, telefono = p_telefono WHERE id = p_id;
END$$

CREATE PROCEDURE sp_cliente_eliminar(IN p_id INT)
BEGIN
    DELETE FROM cliente WHERE id = p_id;
END$$

CREATE PROCEDURE sp_cliente_buscar(IN p_id INT)
BEGIN
    SELECT id, nombre, telefono FROM cliente WHERE id = p_id;
END$$

CREATE PROCEDURE sp_cliente_listar()
BEGIN
    SELECT id, nombre, telefono FROM cliente ORDER BY id;
END$$

-- Producto y Combo SPs
CREATE PROCEDURE sp_producto_insertar(IN p_nombre VARCHAR(120), IN p_idcategoria BIGINT,
                                      IN p_precio DECIMAL(10,2), IN p_es_combo TINYINT,
                                      OUT p_id BIGINT)
BEGIN
    INSERT INTO producto (nombre, idcategoria, precio, es_combo)
    VALUES (p_nombre, p_idcategoria, p_precio, p_es_combo);
    SET p_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_producto_actualizar(IN p_id BIGINT, IN p_nombre VARCHAR(120), IN p_idcategoria BIGINT,
                                        IN p_precio DECIMAL(10,2), IN p_es_combo TINYINT)
BEGIN
    UPDATE producto SET nombre = p_nombre, idcategoria = p_idcategoria, precio = p_precio, es_combo = p_es_combo
    WHERE id = p_id;
    DELETE FROM combo_detalle WHERE idcombo = p_id;
END$$

CREATE PROCEDURE sp_producto_eliminar(IN p_id BIGINT)
BEGIN
    DELETE FROM combo_detalle WHERE idcombo = p_id;
    DELETE FROM producto WHERE id = p_id;
END$$

CREATE PROCEDURE sp_producto_buscar(IN p_id BIGINT)
BEGIN
    SELECT p.id, p.nombre, p.precio, c.id AS idcategoria, c.nombre AS categoria, c.activa, p.es_combo
    FROM producto p INNER JOIN categoria c ON p.idcategoria = c.id
    WHERE p.id = p_id;
END$$

CREATE PROCEDURE sp_producto_listar()
BEGIN
    SELECT p.id, p.nombre, p.precio, c.id AS idcategoria, c.nombre AS categoria, c.activa, p.es_combo
    FROM producto p INNER JOIN categoria c ON p.idcategoria = c.id
    ORDER BY p.id;
END$$

CREATE PROCEDURE sp_combo_detalle_insertar(IN p_idcombo BIGINT, IN p_idproducto BIGINT, IN p_cantidad INT)
BEGIN
    INSERT INTO combo_detalle (idcombo, idproducto, cantidad) VALUES (p_idcombo, p_idproducto, p_cantidad);
END$$

CREATE PROCEDURE sp_combo_detalle_listar(IN p_idcombo BIGINT)
BEGIN
    SELECT p.id, p.nombre, p.precio, c.id AS idcategoria, c.nombre AS categoria, c.activa, d.cantidad
    FROM combo_detalle d
    INNER JOIN producto p ON d.idproducto = p.id
    INNER JOIN categoria c ON p.idcategoria = c.id
    WHERE d.idcombo = p_idcombo
    ORDER BY p.id;
END$$

-- Empleado SPs
CREATE PROCEDURE sp_empleado_insertar(IN p_nombre VARCHAR(100), IN p_telefono VARCHAR(20), IN p_idcargo BIGINT)
BEGIN
    INSERT INTO empleado (nombre, telefono, idcargo) VALUES (p_nombre, p_telefono, p_idcargo);
END$$

CREATE PROCEDURE sp_empleado_actualizar(IN p_id INT, IN p_nombre VARCHAR(100), IN p_telefono VARCHAR(20),
                                        IN p_idcargo BIGINT)
BEGIN
    UPDATE empleado SET nombre = p_nombre, telefono = p_telefono, idcargo = p_idcargo WHERE id = p_id;
END$$

CREATE PROCEDURE sp_empleado_eliminar(IN p_id INT)
BEGIN
    DELETE FROM empleado WHERE id = p_id;
END$$

CREATE PROCEDURE sp_empleado_buscar(IN p_id INT)
BEGIN
    SELECT e.id, e.nombre, e.telefono, c.id AS idcargo, c.nombre AS cargo, c.salario_base
    FROM empleado e INNER JOIN cargo c ON e.idcargo = c.id
    WHERE e.id = p_id;
END$$

CREATE PROCEDURE sp_empleado_listar()
BEGIN
    SELECT e.id, e.nombre, e.telefono, c.id AS idcargo, c.nombre AS cargo, c.salario_base
    FROM empleado e INNER JOIN cargo c ON e.idcargo = c.id
    ORDER BY e.id;
END$$

-- Mesa SPs
CREATE PROCEDURE sp_mesa_crear_o_reactivar(IN p_capacidad INT)
BEGIN
    DECLARE v_id BIGINT DEFAULT NULL;
    DECLARE v_numero INT DEFAULT NULL;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT id, numero INTO v_id, v_numero
    FROM mesa
    WHERE activa = 0
    ORDER BY numero ASC
    LIMIT 1
    FOR UPDATE;

    IF v_id IS NOT NULL THEN
        UPDATE mesa
        SET activa = 1, idempleado = NULL, estado = 'LIBRE'
        WHERE id = v_id;
    ELSE
        SELECT numero INTO v_numero
        FROM mesa
        ORDER BY numero DESC
        LIMIT 1
        FOR UPDATE;

        IF v_numero IS NULL THEN
            SET v_numero = 1;
        ELSE
            SET v_numero = v_numero + 1;
        END IF;

        INSERT INTO mesa (numero, capacidad, idempleado, activa, estado)
        VALUES (v_numero, IF(p_capacidad IS NULL OR p_capacidad <= 0, 4, p_capacidad), NULL, 1, 'LIBRE');

        SET v_id = LAST_INSERT_ID();
    END IF;

    COMMIT;

    SELECT id, numero, capacidad, idempleado, activa, estado
    FROM mesa
    WHERE id = v_id;
END$$

CREATE PROCEDURE sp_mesa_desactivar(IN p_id BIGINT)
BEGIN
    UPDATE mesa SET activa = 0, idempleado = NULL, estado = 'LIBRE' WHERE id = p_id;
END$$

CREATE PROCEDURE sp_mesa_asignar_mesero(IN p_idmesa BIGINT, IN p_idempleado INT)
BEGIN
    DECLARE v_activa TINYINT DEFAULT NULL;
    DECLARE v_cargo VARCHAR(50) DEFAULT NULL;

    SELECT activa INTO v_activa FROM mesa WHERE id = p_idmesa;
    IF v_activa IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La mesa no existe.';
    END IF;
    IF v_activa = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La mesa está inactiva.';
    END IF;

    SELECT c.nombre INTO v_cargo
    FROM empleado e INNER JOIN cargo c ON e.idcargo = c.id
    WHERE e.id = p_idempleado;

    IF v_cargo IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El empleado no existe.';
    END IF;
    IF LOWER(TRIM(v_cargo)) <> 'mesero' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El empleado no tiene cargo de mesero.';
    END IF;

    UPDATE mesa SET idempleado = p_idempleado WHERE id = p_idmesa;
END$$

CREATE PROCEDURE sp_mesa_actualizar(IN p_id BIGINT, IN p_capacidad INT, IN p_estado VARCHAR(30))
BEGIN
    UPDATE mesa SET capacidad = p_capacidad, estado = p_estado WHERE id = p_id;
END$$

CREATE PROCEDURE sp_mesa_buscar(IN p_id BIGINT)
BEGIN
    SELECT id, numero, capacidad, idempleado, activa, estado FROM mesa WHERE id = p_id;
END$$

CREATE PROCEDURE sp_mesa_listar()
BEGIN
    SELECT id, numero, capacidad, idempleado, activa, estado FROM mesa ORDER BY numero;
END$$

CREATE PROCEDURE sp_mesa_listar_activas()
BEGIN
    SELECT id, numero, capacidad, idempleado, activa, estado FROM mesa WHERE activa = 1 ORDER BY numero;
END$$

CREATE PROCEDURE sp_mesa_eliminar(IN p_id BIGINT)
BEGIN
    CALL sp_mesa_desactivar(p_id);
END$$

-- Pedido SPs (Con idsucursal, estado, fecha_estado, total y Decorator en detalle_pedido)
CREATE PROCEDURE sp_pedido_insertar(IN p_idsucursal BIGINT, IN p_idmesa BIGINT, IN p_canal VARCHAR(30),
                                    IN p_descuento VARCHAR(50), IN p_metodo_pago VARCHAR(30),
                                    IN p_estado VARCHAR(30), IN p_total DECIMAL(10,2), OUT p_id INT)
BEGIN
    IF p_idmesa IS NOT NULL THEN
        IF NOT EXISTS (SELECT 1 FROM mesa WHERE id = p_idmesa AND activa = 1) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La mesa indicada no existe o está inactiva.';
        END IF;
    END IF;

    INSERT INTO pedido (idsucursal, idmesa, canal, descuento, metodo_pago, estado, fecha_estado, total)
    VALUES (IFNULL(p_idsucursal, 1), p_idmesa, p_canal, p_descuento, p_metodo_pago,
            IFNULL(p_estado, 'Pendiente'), NOW(), IFNULL(p_total, 0));
    SET p_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_pedido_actualizar(IN p_id INT, IN p_idsucursal BIGINT, IN p_idmesa BIGINT,
                                      IN p_canal VARCHAR(30), IN p_descuento VARCHAR(50),
                                      IN p_metodo_pago VARCHAR(30), IN p_total DECIMAL(10,2))
BEGIN
    IF p_idmesa IS NOT NULL THEN
        IF NOT EXISTS (SELECT 1 FROM mesa WHERE id = p_idmesa AND activa = 1) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La mesa indicada no existe o está inactiva.';
        END IF;
    END IF;

    UPDATE pedido
    SET idsucursal = IFNULL(p_idsucursal, idsucursal),
        idmesa = p_idmesa,
        canal = p_canal,
        descuento = p_descuento,
        metodo_pago = p_metodo_pago,
        total = IFNULL(p_total, total)
    WHERE id = p_id;
    DELETE FROM detalle_pedido WHERE idpedido = p_id;
END$$

CREATE PROCEDURE sp_pedido_cambiar_estado(IN p_id INT, IN p_estado VARCHAR(30))
BEGIN
    UPDATE pedido SET estado = p_estado, fecha_estado = NOW() WHERE id = p_id;
    INSERT INTO historial_estado (idpedido, estado, area) VALUES (p_id, p_estado, 'SISTEMA');
END$$

CREATE PROCEDURE sp_pedido_eliminar(IN p_id INT)
BEGIN
    DELETE FROM detalle_pedido WHERE idpedido = p_id;
    DELETE FROM pedido WHERE id = p_id;
END$$

CREATE PROCEDURE sp_pedido_buscar(IN p_id INT)
BEGIN
    SELECT p.id, p.idsucursal, p.idmesa, m.numero AS mesa_numero, p.canal, p.descuento,
           p.metodo_pago, p.estado, p.fecha_estado, p.total, p.fecha_creacion
    FROM pedido p LEFT JOIN mesa m ON p.idmesa = m.id
    WHERE p.id = p_id;
END$$

CREATE PROCEDURE sp_pedido_listar()
BEGIN
    SELECT p.id, p.idsucursal, p.idmesa, m.numero AS mesa_numero, p.canal, p.descuento,
           p.metodo_pago, p.estado, p.fecha_estado, p.total, p.fecha_creacion
    FROM pedido p LEFT JOIN mesa m ON p.idmesa = m.id
    ORDER BY p.id;
END$$

CREATE PROCEDURE sp_pedido_listar_por_estado(IN p_estado VARCHAR(30))
BEGIN
    SELECT p.id, p.idsucursal, p.idmesa, m.numero AS mesa_numero, p.canal, p.descuento,
           p.metodo_pago, p.estado, p.fecha_estado, p.total, p.fecha_creacion
    FROM pedido p LEFT JOIN mesa m ON p.idmesa = m.id
    WHERE LOWER(p.estado) = LOWER(p_estado)
    ORDER BY p.id;
END$$

CREATE PROCEDURE sp_pedido_detalle_insertar(IN p_idpedido INT, IN p_idproducto BIGINT,
                                            IN p_cantidad INT, IN p_precio_unitario DECIMAL(10,2),
                                            IN p_costo_extra DECIMAL(10,2), IN p_modificaciones VARCHAR(255))
BEGIN
    INSERT INTO detalle_pedido (idpedido, idproducto, cantidad, precio_unitario, costo_extra, modificaciones)
    VALUES (p_idpedido, p_idproducto, p_cantidad, p_precio_unitario, IFNULL(p_costo_extra, 0), p_modificaciones);
END$$

CREATE PROCEDURE sp_pedido_detalle_listar(IN p_idpedido INT)
BEGIN
    SELECT p.id, p.nombre, p.precio AS precio_base,
           COALESCE(d.precio_unitario, p.precio) AS precio,
           COALESCE(d.costo_extra, 0) AS costo_extra,
           d.modificaciones,
           c.id AS idcategoria, c.nombre AS categoria, c.activa, d.cantidad
    FROM detalle_pedido d
    INNER JOIN producto p ON d.idproducto = p.id
    INNER JOIN categoria c ON p.idcategoria = c.id
    WHERE d.idpedido = p_idpedido
    ORDER BY d.id;
END$$

-- Usuario SPs
CREATE PROCEDURE sp_usuario_buscar_por_username(IN p_username VARCHAR(60))
BEGIN
    SELECT id, username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo
    FROM usuario
    WHERE LOWER(TRIM(username)) = LOWER(TRIM(p_username));
END$$

CREATE PROCEDURE sp_usuario_listar()
BEGIN
    SELECT id, username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo
    FROM usuario
    ORDER BY id;
END$$

CREATE PROCEDURE sp_usuario_insertar(IN p_username VARCHAR(60), IN p_password_hash VARCHAR(255),
                                     IN p_nombre_mostrar VARCHAR(120), IN p_rol VARCHAR(30),
                                     IN p_idsucursal BIGINT, IN p_idempleado INT, IN p_activo TINYINT(1))
BEGIN
    INSERT INTO usuario (username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo)
    VALUES (LOWER(TRIM(p_username)), p_password_hash, TRIM(p_nombre_mostrar), UPPER(TRIM(p_rol)),
            p_idsucursal, p_idempleado, p_activo);
END$$

CREATE PROCEDURE sp_usuario_actualizar_estado(IN p_id BIGINT, IN p_activo TINYINT(1))
BEGIN
    UPDATE usuario SET activo = p_activo WHERE id = p_id;
END$$

DELIMITER ;

-- ============================================================================
-- DATOS SEMILLA (INSERT DIRECTO - COMPATIBLE CON PHPMYADMIN)
-- ============================================================================

INSERT INTO sucursal (id, nombre, ciudad, direccion, terminal, activa) VALUES
(1, 'Sucursal Centro', 'Lima', 'Av. Principal #450, Centro Histórico', 'Terminal #01', 1),
(2, 'Sucursal Norte - Mall Plaza', 'Lima', 'C.C. Mall Plaza, Nivel 2, Local 210, Los Olivos', 'Terminal #02', 1),
(3, 'Sucursal Costanera', 'Lima', 'Paseo del Mar #120, Miraflores', 'Terminal #03', 1),
(4, 'Sucursal Sur - Arequipa', 'Arequipa', 'Calle Mercaderes #310, Cercado', 'Terminal #04', 1);

INSERT INTO categoria (id, nombre, activa) VALUES
(1, 'entrada', 1),
(2, 'principal', 1),
(3, 'acompañamiento', 1),
(4, 'bebida', 1),
(5, 'postre', 1);

INSERT INTO producto (id, nombre, idcategoria, precio, es_combo, descripcion) VALUES
(1, 'Tequeños de Queso', 1, 8.50, 0, '6 unidades con guacamole artesanal'),
(2, 'Ensalada César', 1, 12.00, 0, 'Lechuga romana, crutones, parmesano y pollo'),
(3, 'Sopa Criolla', 1, 10.00, 0, 'Sopa tradicional con cabello de ángel y huevo'),
(4, 'Lomo Saltado', 2, 28.00, 0, 'Carne flameada al wok con cebolla, tomate y papas'),
(5, 'Ají de Gallina', 2, 24.00, 0, 'Pechuga deshilachada en crema de ají amarillo'),
(6, 'Pollo a la Brasa 1/4', 2, 22.00, 0, '1/4 de pollo con papas fritas y ensalada'),
(7, 'Papas Fritas', 3, 9.00, 0, 'Porción personal de papas crocantes'),
(8, 'Arroz Blanco', 3, 5.00, 0, 'Porción de arroz graneado'),
(9, 'Chicha Morada', 4, 6.50, 0, 'Vaso de chicha morada natural 500ml'),
(10, 'Inca Kola', 4, 5.00, 0, 'Botella personal 500ml'),
(11, 'Limonada Frozen', 4, 7.00, 0, 'Limonada frappé con hierbabuena'),
(12, 'Suspiro Limeño', 5, 9.50, 0, 'Dulce tradicional con merengue al oporto'),
(13, 'Tres Leches', 5, 10.50, 0, 'Bizcocho húmedo bañado en tres leches'),
(14, 'Combo Personal Criollo', 2, 35.00, 1, 'Tequeños + Lomo Saltado + Chicha Morada'),
(15, 'Combo Familiar Brasa', 2, 68.00, 1, '2 Pollos 1/4 + 2 Papas Fritas + 2 Inca Kola + Suspiro');

INSERT INTO combo_detalle (idcombo, idproducto, cantidad) VALUES
(14, 1, 1),
(14, 4, 1),
(14, 9, 1),
(15, 6, 2),
(15, 7, 2),
(15, 10, 2),
(15, 12, 1);

INSERT INTO inventario (idsucursal, idproducto, stock_actual, stock_minimo, disponible)
SELECT s.id, p.id,
       CASE WHEN p.id = 6 AND s.id = 2 THEN 0 ELSE 30 END,
       5,
       CASE WHEN p.id = 6 AND s.id = 2 THEN 0 ELSE 1 END
FROM sucursal s CROSS JOIN producto p;

INSERT INTO cargo (id, nombre, salario_base) VALUES
(1, 'mesero', 1200.00),
(2, 'cocinero', 1500.00),
(3, 'cajero', 1300.00),
(4, 'repartidor', 1100.00);

INSERT INTO empleado (id, idsucursal, nombre, telefono, idcargo) VALUES
(1, 1, 'Ana Torres', '987654321', 1),
(2, 1, 'Bruno Díaz', '976543210', 2),
(3, 1, 'Carla Ruiz', '965432109', 3),
(4, 1, 'Diego Paz', '954321098', 4),
(5, 2, 'Lucía Mendoza', '945112233', 1),
(6, 3, 'Marco Salazar', '934887766', 1);

INSERT INTO cliente (id, nombre, telefono) VALUES
(1, 'Luis Ramos', '912345678'),
(2, 'María Flores', '923456789'),
(3, 'Jorge Salas', '934567890');

INSERT INTO mesa (id, idsucursal, numero, capacidad, idempleado, activa, estado) VALUES
(1, 1, 1, 4, 1, 1, 'LIBRE'),
(2, 1, 2, 4, 1, 1, 'LIBRE'),
(3, 1, 3, 6, 5, 1, 'LIBRE'),
(4, 1, 4, 2, NULL, 1, 'LIBRE'),
(5, 2, 5, 4, 5, 1, 'LIBRE'),
(6, 3, 6, 6, 6, 1, 'LIBRE');

INSERT INTO pedido (id, idsucursal, idmesa, canal, descuento, metodo_pago, estado, fecha_estado, total, fecha_creacion) VALUES
(1, 1, 1, 'local', 'Sin descuento', 'Efectivo', 'Entregado', DATE_SUB(NOW(), INTERVAL 90 MINUTE), 69.00, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(2, 1, NULL, 'Delivery', 'Sin descuento', 'Yape', 'Listo para entrega', DATE_SUB(NOW(), INTERVAL 8 MINUTE), 47.00, DATE_SUB(NOW(), INTERVAL 35 MINUTE)),
(3, 1, NULL, 'Para llevar', 'Sin descuento', 'Tarjeta', 'Listo para entrega', DATE_SUB(NOW(), INTERVAL 5 MINUTE), 36.50, DATE_SUB(NOW(), INTERVAL 20 MINUTE)),
(4, 2, 5, 'local', 'Sin descuento', 'Tarjeta', 'Entregado', DATE_SUB(NOW(), INTERVAL 2 HOUR), 68.00, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(5, 2, NULL, 'Delivery', 'Primera compra', 'Yape', 'Listo para entrega', DATE_SUB(NOW(), INTERVAL 12 MINUTE), 53.00, DATE_SUB(NOW(), INTERVAL 40 MINUTE)),
(6, 3, 6, 'local', 'Sin descuento', 'Efectivo', 'Entregado', DATE_SUB(NOW(), INTERVAL 60 MINUTE), 62.00, DATE_SUB(NOW(), INTERVAL 90 MINUTE)),
(7, 1, 2, 'local', 'Sin descuento', 'Tarjeta', 'Entregado', DATE_SUB(NOW(), INTERVAL 3 DAY), 92.00, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(8, 4, NULL, 'Delivery', 'Sin descuento', 'Efectivo', 'Entregado', DATE_SUB(NOW(), INTERVAL 12 DAY), 75.00, DATE_SUB(NOW(), INTERVAL 12 DAY));

INSERT INTO detalle_pedido (idpedido, idproducto, cantidad, precio_unitario, costo_extra, modificaciones) VALUES
(1, 4, 2, 28.00, 0.00, NULL),
(1, 9, 2, 6.50, 0.00, NULL),
(2, 14, 1, 36.50, 1.50, 'Empaque especial'),
(2, 13, 1, 10.50, 0.00, NULL),
(3, 14, 1, 36.50, 1.50, 'Empaque especial'),
(4, 15, 1, 68.00, 0.00, NULL),
(5, 5, 2, 24.00, 0.00, NULL),
(5, 10, 1, 5.00, 0.00, NULL),
(6, 4, 1, 28.00, 0.00, NULL),
(6, 6, 1, 22.00, 0.00, NULL),
(6, 2, 1, 12.00, 0.00, NULL),
(7, 15, 1, 68.00, 0.00, NULL),
(7, 5, 1, 24.00, 0.00, NULL),
(8, 14, 2, 35.00, 0.00, NULL),
(8, 10, 1, 5.00, 0.00, NULL);

INSERT INTO historial_estado (idpedido, estado, area, idempleado) VALUES
(1, 'Pendiente', 'POS', 1),
(1, 'En preparación', 'COCINA', 2),
(1, 'Entregado', 'SALON', 1),
(2, 'Pendiente', 'POS', NULL),
(2, 'Listo para entrega', 'COCINA', 2);

-- Usuarios semilla (contraseñas con hash PBKDF2: admin->admin123, cajero/mesero/cocinero->1234)
INSERT INTO usuario (username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo) VALUES
('admin', 'pbkdf2:Qc3n2Pl4dBjXsXHRsiHLyQ==:x6YkWiP+f8vQNaSmWL3byMXUyJHa+B0LWlYTrz8EGpE=', 'Administrador', 'ADMIN', NULL, NULL, 1),
('cajero', 'pbkdf2:x/wNMaUwGxCs40yx6m9mGQ==:jcmd1pjebkW0cUdK/I8sY9DGAisZ2NA7zI1M03O+E68=', 'Carla Ruiz', 'CAJERO', 1, 3, 1),
('mesero', 'pbkdf2:J1D1SvAdWfon/kZFbVJhKg==:lZz6/F350m3DfKDkLS1uk37WL/XV+P62P+Yx2vhR31I=', 'Ana Torres', 'MESERO', 1, 1, 1),
('cocinero', 'pbkdf2:4jKmKL85NGBhpeb4DYRk1A==:/zzKcJyOYxL5Vmr1fCK0MViHgsx3sq6b9/0t4FkV/vE=', 'Bruno Díaz', 'COCINERO', 1, 2, 1);
