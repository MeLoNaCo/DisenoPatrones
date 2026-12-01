-- ============================================================================
-- RestoApp - Esquema Maestro Unificado para PostgreSQL 14+ / Supabase
-- Soporta Sucursales, Reportes, State (estado + fecha_estado) y Decorator (extras)
-- ============================================================================

DROP TABLE IF EXISTS usuario CASCADE;
DROP TABLE IF EXISTS encuesta_reclamo CASCADE;
DROP TABLE IF EXISTS historial_estado CASCADE;
DROP TABLE IF EXISTS reparto CASCADE;
DROP TABLE IF EXISTS pago CASCADE;
DROP TABLE IF EXISTS detalle_pedido CASCADE;
DROP TABLE IF EXISTS pedido CASCADE;
DROP TABLE IF EXISTS mesa CASCADE;
DROP TABLE IF EXISTS cliente CASCADE;
DROP TABLE IF EXISTS empleado CASCADE;
DROP TABLE IF EXISTS cargo CASCADE;
DROP TABLE IF EXISTS inventario CASCADE;
DROP TABLE IF EXISTS combo_detalle CASCADE;
DROP TABLE IF EXISTS producto CASCADE;
DROP TABLE IF EXISTS categoria CASCADE;
DROP TABLE IF EXISTS sucursal CASCADE;

-- 1. sucursal
CREATE TABLE sucursal (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    ciudad VARCHAR(80) NOT NULL DEFAULT 'Lima',
    direccion VARCHAR(200) NOT NULL,
    terminal VARCHAR(30) NOT NULL DEFAULT 'Terminal #01',
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

-- 2. categoria
CREATE TABLE categoria (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

-- 3. producto (Catalogo maestro global)
CREATE TABLE producto (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    idcategoria BIGINT NOT NULL,
    precio NUMERIC(10,2) NOT NULL DEFAULT 0,
    es_combo INT NOT NULL DEFAULT 0,
    descripcion VARCHAR(300) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (idcategoria) REFERENCES categoria(id)
);

-- 4. combo_detalle
CREATE TABLE combo_detalle (
    idcombo BIGINT NOT NULL,
    idproducto BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    PRIMARY KEY (idcombo, idproducto),
    CONSTRAINT fk_combo_detalle_combo FOREIGN KEY (idcombo) REFERENCES producto(id) ON DELETE CASCADE,
    CONSTRAINT fk_combo_detalle_producto FOREIGN KEY (idproducto) REFERENCES producto(id)
);

-- 5. inventario (Stock por sucursal)
CREATE TABLE inventario (
    id BIGSERIAL PRIMARY KEY,
    idsucursal BIGINT NOT NULL,
    idproducto BIGINT NOT NULL,
    stock_actual INT NOT NULL DEFAULT 25,
    stock_minimo INT NOT NULL DEFAULT 5,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_inventario_sucursal_producto UNIQUE (idsucursal, idproducto),
    CONSTRAINT fk_inventario_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id) ON DELETE CASCADE,
    CONSTRAINT fk_inventario_producto FOREIGN KEY (idproducto) REFERENCES producto(id) ON DELETE CASCADE
);

-- 6. cargo
CREATE TABLE cargo (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    salario_base NUMERIC(10,2) NOT NULL DEFAULT 0
);

-- 7. empleado
CREATE TABLE empleado (
    id SERIAL PRIMARY KEY,
    idsucursal BIGINT NULL DEFAULT 1,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    idcargo BIGINT NOT NULL,
    CONSTRAINT fk_empleado_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id),
    CONSTRAINT fk_empleado_cargo FOREIGN KEY (idcargo) REFERENCES cargo(id)
);

-- 8. cliente
CREATE TABLE cliente (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20)
);

-- 9. mesa
CREATE TABLE mesa (
    id BIGSERIAL PRIMARY KEY,
    idsucursal BIGINT NOT NULL DEFAULT 1,
    numero INT NOT NULL,
    capacidad INT NOT NULL DEFAULT 4,
    idempleado INT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    estado VARCHAR(30) NOT NULL DEFAULT 'LIBRE',
    CONSTRAINT uk_mesa_numero UNIQUE (numero),
    CONSTRAINT fk_mesa_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id),
    CONSTRAINT fk_mesa_idempleado FOREIGN KEY (idempleado) REFERENCES empleado(id) ON DELETE SET NULL
);

-- 10. pedido (Con idsucursal, estado, fecha_estado, total y fecha_creacion)
CREATE TABLE pedido (
    id SERIAL PRIMARY KEY,
    idsucursal BIGINT NOT NULL DEFAULT 1,
    idmesa BIGINT NULL,
    canal VARCHAR(30) NOT NULL,
    descuento VARCHAR(50) NOT NULL DEFAULT 'Sin descuento',
    metodo_pago VARCHAR(30) NOT NULL DEFAULT 'Efectivo',
    estado VARCHAR(30) NOT NULL DEFAULT 'Pendiente',
    fecha_estado TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total NUMERIC(10,2) NOT NULL DEFAULT 0.00,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pedido_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id),
    CONSTRAINT fk_pedido_mesa FOREIGN KEY (idmesa) REFERENCES mesa(id)
);

-- 11. detalle_pedido (Con PK propia para permitir mismo producto con/sin extras Decorator)
CREATE TABLE detalle_pedido (
    id BIGSERIAL PRIMARY KEY,
    idpedido INT NOT NULL,
    idproducto BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    precio_unitario NUMERIC(10,2) NULL,
    costo_extra NUMERIC(10,2) NOT NULL DEFAULT 0.00,
    modificaciones VARCHAR(255) NULL,
    nota_cocina VARCHAR(255) NULL,
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (idproducto) REFERENCES producto(id)
);

-- 12. pago
CREATE TABLE pago (
    id BIGSERIAL PRIMARY KEY,
    idpedido INT NOT NULL UNIQUE,
    metodo_pago VARCHAR(30) NOT NULL,
    monto NUMERIC(10,2) NOT NULL,
    estado_pago VARCHAR(20) NOT NULL DEFAULT 'PAGADO',
    referencia_unica VARCHAR(80) NOT NULL UNIQUE,
    fecha_pago TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pago_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE
);

-- 13. reparto
CREATE TABLE reparto (
    id BIGSERIAL PRIMARY KEY,
    idpedido INT NOT NULL UNIQUE,
    idrepartidor INT NULL,
    plataforma_externa VARCHAR(60) NULL,
    direccion_entrega VARCHAR(220) NOT NULL,
    estado_envio VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE_ASIGNACION',
    fecha_entrega TIMESTAMP NULL,
    CONSTRAINT fk_reparto_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_reparto_repartidor FOREIGN KEY (idrepartidor) REFERENCES empleado(id) ON DELETE SET NULL
);

-- 14. historial_estado
CREATE TABLE historial_estado (
    id BIGSERIAL PRIMARY KEY,
    idpedido INT NOT NULL,
    estado VARCHAR(30) NOT NULL,
    area VARCHAR(30) NOT NULL,
    idempleado INT NULL,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historial_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_historial_empleado FOREIGN KEY (idempleado) REFERENCES empleado(id) ON DELETE SET NULL
);

-- 15. encuesta_reclamo
CREATE TABLE encuesta_reclamo (
    id BIGSERIAL PRIMARY KEY,
    idpedido INT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    calificacion INT NULL,
    comentario VARCHAR(500) NULL,
    estado_atencion VARCHAR(20) NOT NULL DEFAULT 'REGISTRADO',
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_encuesta_pedido FOREIGN KEY (idpedido) REFERENCES pedido(id) ON DELETE CASCADE
);

-- 16. usuario (Credenciales y roles de acceso POS)
CREATE TABLE usuario (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nombre_mostrar VARCHAR(120) NOT NULL,
    rol VARCHAR(30) NOT NULL DEFAULT 'CAJERO',
    idsucursal BIGINT NULL,
    idempleado INT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_usuario_sucursal FOREIGN KEY (idsucursal) REFERENCES sucursal(id) ON DELETE SET NULL,
    CONSTRAINT fk_usuario_empleado FOREIGN KEY (idempleado) REFERENCES empleado(id) ON DELETE SET NULL
);

CREATE INDEX idx_pedido_sucursal_fecha ON pedido (idsucursal, fecha_creacion);
CREATE INDEX idx_pedido_estado ON pedido (estado);

-- ============================================================================
-- DATOS SEMILLA (SEED DATA)
-- ============================================================================

INSERT INTO sucursal (nombre, ciudad, direccion, terminal, activa) VALUES
('Sucursal Centro', 'Lima', 'Av. Principal #450, Centro Histórico', 'Terminal #01', TRUE),
('Sucursal Norte - Mall Plaza', 'Lima', 'C.C. Mall Plaza, Nivel 2, Local 210, Los Olivos', 'Terminal #02', TRUE),
('Sucursal Costanera', 'Lima', 'Paseo del Mar #120, Miraflores', 'Terminal #03', TRUE),
('Sucursal Sur - Arequipa', 'Arequipa', 'Calle Mercaderes #310, Cercado', 'Terminal #04', TRUE);

INSERT INTO categoria (nombre, activa) VALUES
('entrada', TRUE),
('principal', TRUE),
('acompañamiento', TRUE),
('bebida', TRUE),
('postre', TRUE);

INSERT INTO producto (nombre, idcategoria, precio, es_combo, descripcion) VALUES
('Tequeños de Queso', 1, 8.50, 0, '6 unidades con guacamole artesanal'),
('Ensalada César', 1, 12.00, 0, 'Lechuga romana, crutones, parmesano y pollo'),
('Sopa Criolla', 1, 10.00, 0, 'Sopa tradicional con cabello de ángel y huevo'),
('Lomo Saltado', 2, 28.00, 0, 'Carne flameada al wok con cebolla, tomate y papas'),
('Ají de Gallina', 2, 24.00, 0, 'Pechuga deshilachada en crema de ají amarillo'),
('Pollo a la Brasa 1/4', 2, 22.00, 0, '1/4 de pollo con papas fritas y ensalada'),
('Papas Fritas', 3, 9.00, 0, 'Porción personal de papas crocantes'),
('Arroz Blanco', 3, 5.00, 0, 'Porción de arroz graneado'),
('Chicha Morada', 4, 6.50, 0, 'Vaso de chicha morada natural 500ml'),
('Inca Kola', 4, 5.00, 0, 'Botella personal 500ml'),
('Limonada Frozen', 4, 7.00, 0, 'Limonada frappé con hierbabuena'),
('Suspiro Limeño', 5, 9.50, 0, 'Dulce tradicional con merengue al oporto'),
('Tres Leches', 5, 10.50, 0, 'Bizcocho húmedo bañado en tres leches'),
('Combo Personal Criollo', 2, 35.00, 1, 'Tequeños + Lomo Saltado + Chicha Morada'),
('Combo Familiar Brasa', 2, 68.00, 1, '2 Pollos 1/4 + 2 Papas Fritas + 2 Inca Kola + Suspiro');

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
       CASE WHEN p.id = 6 AND s.id = 2 THEN FALSE ELSE TRUE END
FROM sucursal s CROSS JOIN producto p;

INSERT INTO cargo (nombre, salario_base) VALUES
('mesero', 1200.00),
('cocinero', 1500.00),
('cajero', 1300.00),
('repartidor', 1100.00);

INSERT INTO empleado (idsucursal, nombre, telefono, idcargo) VALUES
(1, 'Ana Torres', '987654321', 1),
(1, 'Bruno Díaz', '976543210', 2),
(1, 'Carla Ruiz', '965432109', 3),
(1, 'Diego Paz', '954321098', 4),
(2, 'Lucía Mendoza', '945112233', 1),
(3, 'Marco Salazar', '934887766', 1);

INSERT INTO cliente (nombre, telefono) VALUES
('Luis Ramos', '912345678'),
('María Flores', '923456789'),
('Jorge Salas', '934567890');

INSERT INTO mesa (idsucursal, numero, capacidad, idempleado, activa, estado) VALUES
(1, 1, 4, 1, TRUE, 'LIBRE'),
(1, 2, 4, 1, TRUE, 'LIBRE'),
(1, 3, 6, 5, TRUE, 'LIBRE'),
(1, 4, 2, NULL, TRUE, 'LIBRE'),
(2, 5, 4, 5, TRUE, 'LIBRE'),
(3, 6, 6, 6, TRUE, 'LIBRE');

-- Pedidos semilla distribuidos por Sucursal, Estado (Pendiente, En preparación, Listo para entrega, Entregado) y Fecha
INSERT INTO pedido (idsucursal, idmesa, canal, descuento, metodo_pago, estado, fecha_estado, total, fecha_creacion) VALUES
(1, 1, 'local', 'Sin descuento', 'Efectivo', 'Entregado', CURRENT_TIMESTAMP - INTERVAL '90 minutes', 69.00, CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(1, NULL, 'Delivery', 'Sin descuento', 'Yape', 'Listo para entrega', CURRENT_TIMESTAMP - INTERVAL '8 minutes', 47.00, CURRENT_TIMESTAMP - INTERVAL '35 minutes'),
(1, NULL, 'Para llevar', 'Sin descuento', 'Tarjeta', 'Listo para entrega', CURRENT_TIMESTAMP - INTERVAL '5 minutes', 36.50, CURRENT_TIMESTAMP - INTERVAL '20 minutes'),
(2, 5, 'local', 'Sin descuento', 'Tarjeta', 'Entregado', CURRENT_TIMESTAMP - INTERVAL '2 hours', 68.00, CURRENT_TIMESTAMP - INTERVAL '3 hours'),
(2, NULL, 'Delivery', 'Primera compra', 'Yape', 'Listo para entrega', CURRENT_TIMESTAMP - INTERVAL '12 minutes', 53.00, CURRENT_TIMESTAMP - INTERVAL '40 minutes'),
(3, 6, 'local', 'Sin descuento', 'Efectivo', 'Entregado', CURRENT_TIMESTAMP - INTERVAL '60 minutes', 62.00, CURRENT_TIMESTAMP - INTERVAL '90 minutes'),
(1, 2, 'local', 'Sin descuento', 'Tarjeta', 'Entregado', CURRENT_TIMESTAMP - INTERVAL '3 days', 92.00, CURRENT_TIMESTAMP - INTERVAL '3 days'),
(4, NULL, 'Delivery', 'Sin descuento', 'Efectivo', 'Entregado', CURRENT_TIMESTAMP - INTERVAL '12 days', 75.00, CURRENT_TIMESTAMP - INTERVAL '12 days');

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
('admin', 'pbkdf2:Qc3n2Pl4dBjXsXHRsiHLyQ==:x6YkWiP+f8vQNaSmWL3byMXUyJHa+B0LWlYTrz8EGpE=', 'Administrador', 'ADMIN', NULL, NULL, TRUE),
('cajero', 'pbkdf2:x/wNMaUwGxCs40yx6m9mGQ==:jcmd1pjebkW0cUdK/I8sY9DGAisZ2NA7zI1M03O+E68=', 'Carla Ruiz', 'CAJERO', 1, 3, TRUE),
('mesero', 'pbkdf2:J1D1SvAdWfon/kZFbVJhKg==:lZz6/F350m3DfKDkLS1uk37WL/XV+P62P+Yx2vhR31I=', 'Ana Torres', 'MESERO', 1, 1, TRUE),
('cocinero', 'pbkdf2:4jKmKL85NGBhpeb4DYRk1A==:/zzKcJyOYxL5Vmr1fCK0MViHgsx3sq6b9/0t4FkV/vE=', 'Bruno Díaz', 'COCINERO', 1, 2, TRUE);
