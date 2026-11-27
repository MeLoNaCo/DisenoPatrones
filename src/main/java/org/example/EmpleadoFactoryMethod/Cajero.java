package org.example.EmpleadoFactoryMethod;

public class Cajero extends Empleado{
    Cajero (int id, String nombre, String telefono, Cargo cargo) {
        super(id, nombre, telefono, cargo);
    }

    @Override
    public String getFuncion() {
        return "Cocinar";
    }
}
