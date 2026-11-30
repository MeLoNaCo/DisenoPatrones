# PROYECTO: RestoApp - Sistema de Gestión de Pedidos Multisucursal

## 1. Objetivo Final
Plataforma POS centralizada en Java para cadena de restaurantes multisucursal que estandarice ventas multicanal (Salón, Para llevar, Delivery), combos y personalizaciones con extras, control de stock por sede, cocina KDS, recojo de pedidos y reportes gerenciales por sucursal, aplicando **SOLID**, **GRASP** y los **15 patrones GoF** (UTP).

## 2. Stack Tecnológico
- **Lenguaje / UI:** Java 17+ con Java Swing + FlatLaf 3.4.1 (`AppTheme`), entrada GUI en `org.example.view.MainFrame`.
- **Persistencia Dual:**
  - **Local:** MySQL 8+ (XAMPP / phpMyAdmin) mediante procedimientos almacenados (`sp_*`).
  - **Nube (Respaldo 24/7):** PostgreSQL 14+ en Supabase (*Session Pooler* IPv4/IPv6).
- **Dependencias (`lib/` y `pom.xml`):** `flatlaf-3.4.1`, `mysql-connector-j-8.3.0`, `postgresql-42.7.2`.

## 3. Decisiones Arquitectónicas Clave
- **Persistencia desacoplada (`Abstract Factory` + `DIP`):** `DaoFactory` conmuta dinámicamente entre `MySqlDaoFactory` (respeta los `sp_*` del equipo) y `PostgresDaoFactory` (SQL preparado para Supabase).
- **Auto-Failover (`Singleton` en `ConexionDB`):** En modo `AUTO`, intenta MySQL local en 2s y, si no responde, pasa automáticamente a Supabase Cloud.
- **Modelo de Datos Maestro:** Catálogo `producto`/`categoria` global, `sucursal` real, `inventario` por `(idsucursal, idproducto)`, `pedido` con `idsucursal`, `estado`, `fecha_estado`, `total` y `detalle_pedido` con persistencia de extras `Decorator`.

## 4. Estado Actual
- [x] Integrado al 100% con el último `origin/dev` (`c26fc36`: `Decorator`, `Facade`, `Adapter`, `Command`, `Proxy`, `Bridge`, `State`, `Observer`, `Memento`, `Composite`, `Builder`, `Prototype`).
- [x] Esquema Maestro Unificado actualizado y cargado en vivo en Supabase (`sql/supabase_postgres.sql`) y listo para XAMPP (`sql/xampp_mysql.sql`).
- [x] Flujo completo verificado en vivo contra Supabase: `Sucursales` ➔ `Pedido` (con `Facade` + `Decorator`) ➔ `Cocina` (`Command` + `State` en BD) ➔ `Recoger productos` (`Entregado` en BD) ➔ `Reportes` (por sede + `Adapter`).

## 5. Pendientes Restantes
1. Conectar `InventarioPanel` a la tabla `inventario` ya creada en BD y bloquear agotados en `PedidoPanel`.
2. Evaluar renombrar `PedidoEnPreparación.java` sin tilde y definir o limpiar `org.example.promocion`.

## 6. Convenciones y Rutas Clave
- **Tokens visuales:** `org.example.view.AppTheme` (en `JPanel` usar `border:` de FlatLaf, nunca `borderColor:` ni `gap:`).
- **Configuración BD:** `src/main/resources/db.properties`.
- **Scripts SQL:** `sql/xampp_mysql.sql` (XAMPP) y `sql/supabase_postgres.sql` (Supabase).
