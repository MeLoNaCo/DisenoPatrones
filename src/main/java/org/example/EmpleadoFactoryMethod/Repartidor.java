package org.example.EmpleadoFactoryMethod;

public class Repartidor extends Empleado{
    Repartidor (int id, String nombre, String telefono, Cargo cargo) {
        super(id, nombre, telefono, cargo);
    }

    @Override
    public String getFuncion() {
        return "Repartir pedidos";
    }
}
