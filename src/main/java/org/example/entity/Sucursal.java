package org.example.entity;

/**
 * Entidad que representa una sede fisica de la cadena (tabla 'sucursal').
 */
public class Sucursal {
    private Long id;
    private String nombre;
    private String ciudad;
    private String direccion;
    private String terminal;
    private boolean activa;

    public Sucursal() {
        this.ciudad = "Lima";
        this.terminal = "Terminal #01";
        this.activa = true;
    }

    public Sucursal(Long id, String nombre, String ciudad, String direccion, String terminal, boolean activa) {
        this.id = id;
        this.nombre = nombre;
        this.ciudad = ciudad != null ? ciudad : "Lima";
        this.direccion = direccion;
        this.terminal = terminal != null ? terminal : "Terminal #01";
        this.activa = activa;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
