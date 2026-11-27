package org.example.EmpleadoFactoryMethod;

public class EmpleadoFactory {
    public static Empleado crearEmpleado(int id, String nombre, String telefono, Cargo cargo) {
        if (cargo == null) {
            throw new IllegalArgumentException("El cargo es requerido");
        }

        switch (cargo.getNombre().trim().toLowerCase()) {
            case "mesero":
                return new Mesero(id, nombre, telefono, cargo);
            case "cocinero":
                return new Cocinero(id, nombre, telefono, cargo);
            case "cajero":
                return new Cajero(id, nombre, telefono, cargo);
            case "repartidor":
                return new Repartidor(id, nombre, telefono, cargo);
            default:
                throw new IllegalArgumentException("Cargo no soportado: " + cargo.getNombre());
        }
    }
}