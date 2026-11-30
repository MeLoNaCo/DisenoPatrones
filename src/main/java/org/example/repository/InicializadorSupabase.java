package org.example.repository;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Utilidad de linea de comandos para inicializar o restaurar el Esquema Maestro
 * directamente sobre Supabase PostgreSQL usando las credenciales de db.properties.
 */
public class InicializadorSupabase {
    public static void main(String[] args) {
        try {
            ConexionDB.getInstancia().cambiarModo(ModoConexion.SUPABASE_CLOUD);
            Path rutaSql = Path.of("sql", "supabase_postgres.sql");
            if (!Files.exists(rutaSql)) {
                System.err.println("No se encontró el archivo sql/supabase_postgres.sql");
                System.exit(1);
            }
            String script = Files.readString(rutaSql, StandardCharsets.UTF_8);
            try (Connection cn = ConexionDB.getConnection();
                 Statement st = cn.createStatement()) {
                st.execute(script);
                System.out.println("[OK] Esquema Maestro y datos semilla cargados exitosamente en Supabase.");
            }
        } catch (Exception ex) {
            System.err.println("[ERROR] No se pudo cargar en Supabase: " + ex.getMessage());
            System.err.println("Verifica que el proyecto en Supabase no esté en pausa (Restore project) y que db.properties tenga el host correcto.");
            System.exit(1);
        }
    }
}
