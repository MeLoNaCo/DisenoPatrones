CREATE TABLE IF NOT EXISTS categoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id)
);

DELIMITER $$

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

DELIMITER ;

-- ============================================================
-- cargo / cliente / producto / empleado / combo_detalle / pedido
-- ============================================================

CREATE TABLE IF NOT EXISTS cargo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    salario_base DECIMAL(10,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS cliente (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS producto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    idcategoria BIGINT NOT NULL,
    precio DECIMAL(10,2) NOT NULL DEFAULT 0,
    es_combo TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (idcategoria) REFERENCES categoria(id)
);

CREATE TABLE IF NOT EXISTS empleado (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    idcargo BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_empleado_cargo FOREIGN KEY (idcargo) REFERENCES cargo(id)
);

CREATE TABLE IF NOT EXISTS combo_detalle (
    idcombo BIGINT NOT NULL,
    idproducto BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    PRIMARY KEY (idcombo, idproducto),
    CONSTRAINT fk_combo_detalle_combo FOREIGN KEY (idcombo) REFERENCES producto(id),
    CONSTRAINT fk_combo_detalle_producto FOREIGN KEY (idproducto) REFERENCES producto(id)
);

CREATE TABLE IF NOT EXISTS pedido (
    id INT NOT NULL AUTO_INCREMENT,
    idcliente INT NOT NULL,
    canal VARCHAR(20) NOT NULL,
    descuento VARCHAR(50) NOT NULL,
    metodo_pago VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (idcliente) REFERENCES cliente(id)
);

CREATE TABLE IF NOT EXISTS detalle_pedido (
    idpedido INT NOT NULL,
    idproducto BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    PRIMARY KEY (idpedido, idproducto),
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (idproducto) REFERENCES producto(id)
);

DELIMITER $$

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

CREATE PROCEDURE sp_producto_insertar(IN p_nombre VARCHAR(100), IN p_idcategoria BIGINT,
                                      IN p_precio DECIMAL(10,2), IN p_es_combo TINYINT,
                                      OUT p_id BIGINT)
BEGIN
    INSERT INTO producto (nombre, idcategoria, precio, es_combo)
    VALUES (p_nombre, p_idcategoria, p_precio, p_es_combo);
    SET p_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_producto_actualizar(IN p_id BIGINT, IN p_nombre VARCHAR(100), IN p_idcategoria BIGINT,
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

CREATE PROCEDURE sp_pedido_insertar(IN p_idcliente INT, IN p_canal VARCHAR(20), IN p_descuento VARCHAR(50),
                                    IN p_metodo_pago VARCHAR(20), OUT p_id INT)
BEGIN
    INSERT INTO pedido (idcliente, canal, descuento, metodo_pago)
    VALUES (p_idcliente, p_canal, p_descuento, p_metodo_pago);
    SET p_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_pedido_actualizar(IN p_id INT, IN p_idcliente INT, IN p_canal VARCHAR(20),
                                      IN p_descuento VARCHAR(50), IN p_metodo_pago VARCHAR(20))
BEGIN
    UPDATE pedido SET idcliente = p_idcliente, canal = p_canal, descuento = p_descuento, metodo_pago = p_metodo_pago
    WHERE id = p_id;
    DELETE FROM detalle_pedido WHERE idpedido = p_id;
END$$

CREATE PROCEDURE sp_pedido_eliminar(IN p_id INT)
BEGIN
    DELETE FROM detalle_pedido WHERE idpedido = p_id;
    DELETE FROM pedido WHERE id = p_id;
END$$

CREATE PROCEDURE sp_pedido_buscar(IN p_id INT)
BEGIN
    SELECT p.id, p.idcliente, cl.nombre AS cliente, cl.telefono, p.canal, p.descuento, p.metodo_pago
    FROM pedido p INNER JOIN cliente cl ON p.idcliente = cl.id
    WHERE p.id = p_id;
END$$

CREATE PROCEDURE sp_pedido_listar()
BEGIN
    SELECT p.id, p.idcliente, cl.nombre AS cliente, cl.telefono, p.canal, p.descuento, p.metodo_pago
    FROM pedido p INNER JOIN cliente cl ON p.idcliente = cl.id
    ORDER BY p.id;
END$$

CREATE PROCEDURE sp_pedido_detalle_insertar(IN p_idpedido INT, IN p_idproducto BIGINT, IN p_cantidad INT)
BEGIN
    INSERT INTO detalle_pedido (idpedido, idproducto, cantidad) VALUES (p_idpedido, p_idproducto, p_cantidad);
END$$

CREATE PROCEDURE sp_pedido_detalle_listar(IN p_idpedido INT)
BEGIN
    SELECT p.id, p.nombre, p.precio, c.id AS idcategoria, c.nombre AS categoria, c.activa, d.cantidad
    FROM detalle_pedido d
    INNER JOIN producto p ON d.idproducto = p.id
    INNER JOIN categoria c ON p.idcategoria = c.id
    WHERE d.idpedido = p_idpedido
    ORDER BY p.id;
END$$

DELIMITER ;

-- ============================================================
-- mesa
-- ============================================================

CREATE TABLE IF NOT EXISTS mesa (
    id BIGINT NOT NULL AUTO_INCREMENT,
    numero INT NOT NULL,
    capacidad INT NOT NULL,
    idmesero INT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'LIBRE',
    PRIMARY KEY (id),
    CONSTRAINT fk_mesa_empleado FOREIGN KEY (idmesero) REFERENCES empleado(id)
);

DELIMITER $$

CREATE PROCEDURE sp_mesa_insertar(IN p_numero INT, IN p_capacidad INT,
                                  IN p_idmesero INT, IN p_estado VARCHAR(30))
BEGIN
    INSERT INTO mesa (numero, capacidad, idmesero, estado)
    VALUES (p_numero, p_capacidad, p_idmesero, p_estado);
END$$

CREATE PROCEDURE sp_mesa_actualizar(IN p_id BIGINT, IN p_numero INT, IN p_capacidad INT,
                                    IN p_idmesero INT, IN p_estado VARCHAR(30))
BEGIN
    UPDATE mesa SET numero = p_numero, capacidad = p_capacidad, idmesero = p_idmesero, estado = p_estado
    WHERE id = p_id;
END$$

CREATE PROCEDURE sp_mesa_eliminar(IN p_id BIGINT)
BEGIN
    DELETE FROM mesa WHERE id = p_id;
END$$

CREATE PROCEDURE sp_mesa_buscar(IN p_id BIGINT)
BEGIN
    SELECT id, numero, capacidad, idmesero, estado FROM mesa WHERE id = p_id;
END$$

CREATE PROCEDURE sp_mesa_listar()
BEGIN
    SELECT id, numero, capacidad, idmesero, estado FROM mesa ORDER BY id;
END$$

DELIMITER ;

-- ============================================================
-- BLOQUE NUEVO: MESAS (activa, idempleado, crear/reactivar, asignar)
-- Ejecutar solo este bloque.
-- ============================================================

CREATE TABLE IF NOT EXISTS mesa (
    id BIGINT NOT NULL AUTO_INCREMENT,
    numero INT NOT NULL,
    capacidad INT NOT NULL DEFAULT 4,
    idempleado INT NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    estado VARCHAR(30) NOT NULL DEFAULT 'LIBRE',
    PRIMARY KEY (id),
    UNIQUE KEY uk_mesa_numero (numero),
    CONSTRAINT fk_mesa_idempleado FOREIGN KEY (idempleado) REFERENCES empleado(id)
);

DROP PROCEDURE IF EXISTS sp_mesa_insertar;
DROP PROCEDURE IF EXISTS sp_mesa_actualizar;
DROP PROCEDURE IF EXISTS sp_mesa_eliminar;
DROP PROCEDURE IF EXISTS sp_mesa_buscar;
DROP PROCEDURE IF EXISTS sp_mesa_listar;
DROP PROCEDURE IF EXISTS sp_mesa_crear_o_reactivar;
DROP PROCEDURE IF EXISTS sp_mesa_desactivar;
DROP PROCEDURE IF EXISTS sp_mesa_asignar_mesero;
DROP PROCEDURE IF EXISTS sp_mesa_listar_activas;
DROP PROCEDURE IF EXISTS sp_mesa_migrar;

DELIMITER $$

CREATE PROCEDURE sp_mesa_migrar()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mesa' AND COLUMN_NAME = 'activa') THEN
        ALTER TABLE mesa ADD COLUMN activa TINYINT(1) NOT NULL DEFAULT 1;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mesa' AND COLUMN_NAME = 'idempleado') THEN
        ALTER TABLE mesa ADD COLUMN idempleado INT NULL;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mesa' AND COLUMN_NAME = 'estado') THEN
        ALTER TABLE mesa ADD COLUMN estado VARCHAR(30) NOT NULL DEFAULT 'LIBRE';
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.COLUMNS
               WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mesa' AND COLUMN_NAME = 'idmesero') THEN
        UPDATE mesa SET idempleado = idmesero WHERE idempleado IS NULL;
    END IF;

    UPDATE mesa m
    LEFT JOIN empleado e ON m.idempleado = e.id
    SET m.idempleado = NULL
    WHERE m.idempleado IS NOT NULL AND e.id IS NULL;

    IF NOT EXISTS (SELECT 1 FROM information_schema.STATISTICS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mesa' AND INDEX_NAME = 'uk_mesa_numero') THEN
        ALTER TABLE mesa ADD UNIQUE KEY uk_mesa_numero (numero);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
                   WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'mesa' AND CONSTRAINT_NAME = 'fk_mesa_idempleado') THEN
        ALTER TABLE mesa ADD CONSTRAINT fk_mesa_idempleado FOREIGN KEY (idempleado) REFERENCES empleado(id);
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
               WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'mesa' AND CONSTRAINT_NAME = 'fk_mesa_empleado') THEN
        ALTER TABLE mesa DROP FOREIGN KEY fk_mesa_empleado;
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.COLUMNS
               WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mesa' AND COLUMN_NAME = 'idmesero') THEN
        ALTER TABLE mesa DROP COLUMN idmesero;
    END IF;
END$$

DELIMITER ;

CALL sp_mesa_migrar();
DROP PROCEDURE sp_mesa_migrar;

DELIMITER $$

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
    FROM empleado e
    INNER JOIN cargo c ON e.idcargo = c.id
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

DELIMITER ;

-- ============================================================
-- BLOQUE NUEVO: PEDIDO (sin cliente, con mesa de destino)
-- Ejecutar solo este bloque.
-- ============================================================

DROP PROCEDURE IF EXISTS sp_pedido_migrar;

DELIMITER $$

CREATE PROCEDURE sp_pedido_migrar()
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
               WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'pedido'
                 AND CONSTRAINT_NAME = 'fk_pedido_cliente') THEN
        ALTER TABLE pedido DROP FOREIGN KEY fk_pedido_cliente;
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.COLUMNS
               WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pedido' AND COLUMN_NAME = 'idcliente') THEN
        ALTER TABLE pedido DROP COLUMN idcliente;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pedido' AND COLUMN_NAME = 'idmesa') THEN
        ALTER TABLE pedido ADD COLUMN idmesa BIGINT NULL;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
                   WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'pedido'
                     AND CONSTRAINT_NAME = 'fk_pedido_mesa') THEN
        ALTER TABLE pedido ADD CONSTRAINT fk_pedido_mesa FOREIGN KEY (idmesa) REFERENCES mesa(id);
    END IF;
END$$

DELIMITER ;

CALL sp_pedido_migrar();
DROP PROCEDURE sp_pedido_migrar;

DROP PROCEDURE IF EXISTS sp_pedido_insertar;
DROP PROCEDURE IF EXISTS sp_pedido_actualizar;
DROP PROCEDURE IF EXISTS sp_pedido_buscar;
DROP PROCEDURE IF EXISTS sp_pedido_listar;

DELIMITER $$

CREATE PROCEDURE sp_pedido_insertar(IN p_idmesa BIGINT, IN p_canal VARCHAR(20), IN p_descuento VARCHAR(50),
                                    IN p_metodo_pago VARCHAR(20), OUT p_id INT)
BEGIN
    IF p_idmesa IS NOT NULL THEN
        IF NOT EXISTS (SELECT 1 FROM mesa WHERE id = p_idmesa AND activa = 1) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La mesa indicada no existe o está inactiva.';
        END IF;
    END IF;

    INSERT INTO pedido (idmesa, canal, descuento, metodo_pago)
    VALUES (p_idmesa, p_canal, p_descuento, p_metodo_pago);
    SET p_id = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_pedido_actualizar(IN p_id INT, IN p_idmesa BIGINT, IN p_canal VARCHAR(20),
                                      IN p_descuento VARCHAR(50), IN p_metodo_pago VARCHAR(20))
BEGIN
    IF p_idmesa IS NOT NULL THEN
        IF NOT EXISTS (SELECT 1 FROM mesa WHERE id = p_idmesa AND activa = 1) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La mesa indicada no existe o está inactiva.';
        END IF;
    END IF;

    UPDATE pedido SET idmesa = p_idmesa, canal = p_canal, descuento = p_descuento, metodo_pago = p_metodo_pago
    WHERE id = p_id;
    DELETE FROM detalle_pedido WHERE idpedido = p_id;
END$$

CREATE PROCEDURE sp_pedido_buscar(IN p_id INT)
BEGIN
    SELECT p.id, p.idmesa, m.numero AS mesa_numero, p.canal, p.descuento, p.metodo_pago
    FROM pedido p LEFT JOIN mesa m ON p.idmesa = m.id
    WHERE p.id = p_id;
END$$

CREATE PROCEDURE sp_pedido_listar()
BEGIN
    SELECT p.id, p.idmesa, m.numero AS mesa_numero, p.canal, p.descuento, p.metodo_pago
    FROM pedido p LEFT JOIN mesa m ON p.idmesa = m.id
    ORDER BY p.id;
END$$

-- ============================================================
-- BLOQUE NUEVO: Pedido con estado (columna estado + fecha_estado)
-- ============================================================

DROP PROCEDURE IF EXISTS sp_pedido_migrar_estado;
DROP PROCEDURE IF EXISTS sp_pedido_cambiar_estado;
DROP PROCEDURE IF EXISTS sp_pedido_listar_por_estado;
DROP PROCEDURE IF EXISTS sp_pedido_buscar;
DROP PROCEDURE IF EXISTS sp_pedido_listar;

DELIMITER $$

CREATE PROCEDURE sp_pedido_migrar_estado()
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pedido' AND COLUMN_NAME = 'estado') THEN
        ALTER TABLE pedido ADD COLUMN estado VARCHAR(30) NOT NULL DEFAULT 'Pendiente';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pedido' AND COLUMN_NAME = 'fecha_estado') THEN
        ALTER TABLE pedido ADD COLUMN fecha_estado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;
    END IF;
END$$

DELIMITER ;

CALL sp_pedido_migrar_estado();
DROP PROCEDURE sp_pedido_migrar_estado;

DELIMITER $$

CREATE PROCEDURE sp_pedido_cambiar_estado(IN p_id INT, IN p_estado VARCHAR(30))
BEGIN
    UPDATE pedido SET estado = p_estado, fecha_estado = NOW() WHERE id = p_id;
END$$

CREATE PROCEDURE sp_pedido_listar_por_estado(IN p_estado VARCHAR(30))
BEGIN
    SELECT p.id, p.idmesa, m.numero AS mesa_numero, p.canal, p.descuento, p.metodo_pago,
           p.estado, p.fecha_estado
    FROM pedido p
    LEFT JOIN mesa m ON p.idmesa = m.id
    WHERE LOWER(p.estado) = LOWER(p_estado)
    ORDER BY p.id;
END$$

CREATE PROCEDURE sp_pedido_buscar(IN p_id INT)
BEGIN
    SELECT p.id, p.idmesa, m.numero AS mesa_numero, p.canal, p.descuento, p.metodo_pago,
           p.estado, p.fecha_estado
    FROM pedido p
    LEFT JOIN mesa m ON p.idmesa = m.id
    WHERE p.id = p_id;
END$$

CREATE PROCEDURE sp_pedido_listar()
BEGIN
    SELECT p.id, p.idmesa, m.numero AS mesa_numero, p.canal, p.descuento, p.metodo_pago,
           p.estado, p.fecha_estado
    FROM pedido p
    LEFT JOIN mesa m ON p.idmesa = m.id
    ORDER BY p.id;
END$$

DELIMITER ;
