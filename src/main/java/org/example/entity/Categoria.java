package org.example.entity;

public class Categoria {
    private Long id;
    private String nombre;
    private boolean activa;

    public Categoria(Long id, String nombre, boolean activa) {
        this.id = id;
        this.nombre = nombre;
        this.activa = activa;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActiva() {
        return activa;
    }
}
