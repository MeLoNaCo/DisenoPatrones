package org.example.entity;

import org.example.empleadoFactoryMethod.Empleado;

public class Mesa {
    private final Long id;
    private final int numero;
    private final int capacidad;
    private Empleado mesero;        // quien la atiende
    private EstadoMesa estado;
    private boolean activa;

    public Mesa(Long id, int numero, int capacidad) {
        if (capacidad <= 0) throw new IllegalArgumentException("Capacidad inválida");
        this.id = id;
        this.numero = numero;
        this.capacidad = capacidad;
        this.estado = EstadoMesa.LIBRE;
        this.activa = true;
    }

    public boolean admite(int personas) {
        return personas <= capacidad;
    }

    public boolean estaDisponible() {
        return estado == EstadoMesa.LIBRE;
    }

    public void asignarMesero(Empleado mesero) {
        this.mesero = mesero;
    }

    public Long getId() {
        return id;
    }

    public int getNumero() {
        return numero;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public Empleado getMesero() {
        return mesero;
    }

    public void setMesero(Empleado mesero) {
        this.mesero = mesero;
    }

    public EstadoMesa getEstado() {
        return estado;
    }

    public void setEstado(EstadoMesa estado) {
        this.estado = estado;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
