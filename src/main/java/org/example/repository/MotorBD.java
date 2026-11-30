package org.example.repository;

/**
 * Motores de base de datos soportados por la capa de persistencia.
 */
public enum MotorBD {
    MYSQL("MySQL Local (XAMPP)"),
    POSTGRESQL("PostgreSQL Cloud (Supabase)");

    private final String etiqueta;

    MotorBD(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
