package org.example.repository;

/**
 * Modos de seleccion de base de datos para operar en local o en la nube.
 */
public enum ModoConexion {
    AUTO("Automático (Local -> Nube)"),
    MYSQL_LOCAL("Solo Local (XAMPP MySQL)"),
    SUPABASE_CLOUD("Solo Nube (Supabase Postgres)");

    private final String descripcion;

    ModoConexion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
