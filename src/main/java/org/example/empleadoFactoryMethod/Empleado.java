package org.example.empleadoFactoryMethod;

import org.example.entity.Persona;

public abstract class Empleado extends Persona {
    private Cargo cargo;

    public Empleado(int id, String nombre, String telefono, Cargo cargo) {
        super(id, nombre, telefono);
        this.cargo = cargo;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public void setCargo(Cargo cargo) {
        this.cargo = cargo;
    }

    public double getSueldo() {
        return cargo.getSalarioBase();
    }

    public abstract String getFuncion();

}