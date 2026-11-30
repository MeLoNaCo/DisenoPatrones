package org.example.empleadoFactoryMethod;

public class Cocinero extends Empleado{
    Cocinero (int id, String nombre, String telefono, Cargo cargo) {
        super(id, nombre, telefono, cargo);
    }

    @Override
    public String getFuncion() {
        return "Cocinar";
    }

}
