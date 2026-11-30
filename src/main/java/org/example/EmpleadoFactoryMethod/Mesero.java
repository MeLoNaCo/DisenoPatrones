package org.example.EmpleadoFactoryMethod;

public class Mesero extends Empleado{
    Mesero(int id, String nombre, String telefono, Cargo cargo) {
        super(id, nombre, telefono, cargo);
    }

    @Override
    public String getFuncion() { return "Atender mesas y cobrar"; }
}