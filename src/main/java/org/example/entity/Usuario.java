package org.example.entity;

/**
 * Entidad de cuenta de usuario para autenticación y control de acceso por rol.
 */
public class Usuario {
    private Long id;
    private String username;
    private String passwordHash;
    private String nombreMostrar;
    private RolSistema rol;
    private Long idSucursal;
    private Integer idEmpleado;
    private boolean activo;

    public Usuario() {
        this.rol = RolSistema.CAJERO;
        this.activo = true;
    }

    public Usuario(Long id, String username, String passwordHash, String nombreMostrar,
                   RolSistema rol, Long idSucursal, Integer idEmpleado, boolean activo) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nombreMostrar = nombreMostrar;
        this.rol = rol != null ? rol : RolSistema.CAJERO;
        this.idSucursal = idSucursal;
        this.idEmpleado = idEmpleado;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNombreMostrar() {
        return nombreMostrar;
    }

    public void setNombreMostrar(String nombreMostrar) {
        this.nombreMostrar = nombreMostrar;
    }

    public RolSistema getRol() {
        return rol;
    }

    public void setRol(RolSistema rol) {
        this.rol = rol != null ? rol : RolSistema.CAJERO;
    }

    public Long getIdSucursal() {
        return idSucursal;
    }

    public void setIdSucursal(Long idSucursal) {
        this.idSucursal = idSucursal;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
