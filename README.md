# RestoApp - Sistema de Gestión de Pedidos (Diseño de Patrones)

Sistema POS gastronómico multisucursal en **Java Swing + FlatLaf**, con arquitectura desacoplada multi-motor que soporta tanto **MySQL Local (XAMPP)** como **PostgreSQL en la Nube (Supabase)** mediante **Abstract Factory (`DaoFactory`)** y **Singleton con Auto-Failover (`ConexionDB`)**.

---

## 🚀 Cómo Ejecutar y Configurar la Base de Datos

El sistema cuenta con **detección automática (`db.mode=AUTO`)** en `src/main/resources/db.properties`:
1. Al iniciar, intenta conectarse a **MySQL Local (XAMPP)** en menos de 2 segundos.
2. Si XAMPP está apagado o falla, **conmuta automáticamente a Supabase (PostgreSQL Cloud)**.
3. También puedes cambiar de motor en vivo desde el botón indicador superior derecho de la ventana (`● MySQL Local` / `☁ Supabase Cloud`).

### Opción A: Usar en Local con XAMPP (MySQL / phpMyAdmin)
1. Enciende **Apache** y **MySQL** en XAMPP.
2. Abre `http://localhost/phpmyadmin`, ve a la pestaña **Importar** y selecciona el archivo:
   - `sql/xampp_mysql.sql`
3. Ejecuta la aplicación; conectará automáticamente a `restaurante_db` usando la familia `MySqlDaoFactory` (Stored Procedures).

### Opción B: Usar en la Nube con Supabase (PostgreSQL)
1. La conexión en la nube ya está preconfigurada mediante el *Session Pooler IPv4* en `src/main/resources/db.properties`.
2. Para recargar el esquema maestro y datos semilla desde cero, puedes ejecutar el script `sql/supabase_postgres.sql` en el SQL Editor de Supabase o correr la clase `org.example.repository.InicializadorSupabase`.

---

## 🛠️ Compilación y Ejecución Rápida

```bash
# 1. Compilar todo el proyecto
mkdir -p bin
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src/main/java -name "*.java")
cp -r src/main/resources/* bin/

# 2. Abrir Interfaz Gráfica POS (MainFrame)
java -cp "bin:lib/*" org.example.view.MainFrame

# (Opcional) Ejecutar demostración de patrones en consola (Main)
java -cp "bin:lib/*" org.example.Main
```
