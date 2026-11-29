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
