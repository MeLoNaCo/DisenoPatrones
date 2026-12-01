package org.example.entity;

import org.example.proxy.RolUsuario;

/**
 * Roles operativos de acceso al sistema POS RestoApp.
 */
public enum RolSistema {
    ADMIN("Administrador", RolUsuario.ADMIN),
    CAJERO("Cajero", RolUsuario.EMPLEADO),
    MESERO("Mesero", RolUsuario.EMPLEADO),
    COCINERO("Cocinero", RolUsuario.EMPLEADO);

    private final String etiqueta;
    private final RolUsuario rolProxy;

    RolSistema(String etiqueta, RolUsuario rolProxy) {
        this.etiqueta = etiqueta;
        this.rolProxy = rolProxy;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public RolUsuario getRolProxy() {
        return rolProxy;
    }

    public static RolSistema fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return CAJERO;
        }
        try {
            return RolSistema.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return CAJERO;
        }
    }
}
