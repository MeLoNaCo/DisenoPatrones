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
