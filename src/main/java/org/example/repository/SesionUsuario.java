package org.example.repository;

import org.example.controller.SucursalController;
import org.example.controller.UsuarioController;
import org.example.entity.RolSistema;
import org.example.entity.Sucursal;
import org.example.entity.Usuario;
import org.example.proxy.RolUsuario;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mantiene la sesión del usuario autenticado en RestoApp POS
 * validando credenciales contra la base de datos activa (MySQL Local o Supabase Cloud)
 * y resolviendo permisos por rol en la interfaz.
 */
public class SesionUsuario {

    private static final Map<RolSistema, Set<String>> PESTANAS_POR_ROL = new EnumMap<>(RolSistema.class);

    static {
        PESTANAS_POR_ROL.put(RolSistema.ADMIN, Set.of(
                "Sucursales", "Pedido", "Mesas", "Cocina",
                "Inventario", "Recoger productos", "Mantenimiento", "Reportes"
        ));
        PESTANAS_POR_ROL.put(RolSistema.CAJERO, Set.of(
                "Pedido", "Mesas", "Recoger productos", "Inventario"
        ));
        PESTANAS_POR_ROL.put(RolSistema.MESERO, Set.of(
                "Mesas", "Pedido", "Recoger productos"
        ));
        PESTANAS_POR_ROL.put(RolSistema.COCINERO, Set.of(
                "Cocina", "Inventario"
        ));
    }

    private static volatile SesionUsuario instancia;
    private Usuario usuarioActivo;

    private SesionUsuario() {
    }

    public static SesionUsuario getInstancia() {
        if (instancia == null) {
            synchronized (SesionUsuario.class) {
                if (instancia == null) {
                    instancia = new SesionUsuario();
                }
            }
        }
        return instancia;
    }

    /**
     * Autentica al usuario contra la BD activa (MySQL Local / Supabase Cloud vía DaoFactory).
     *
     * @return el usuario autenticado o {@code null} si las credenciales no son válidas.
     */
    public Usuario autenticar(String username, String password) throws Exception {
        UsuarioController controller = new UsuarioController();
        Usuario encontrado = controller.autenticar(username, password);
        if (encontrado == null) {
            return null;
        }
        synchronized (this) {
            this.usuarioActivo = encontrado;
        }
        sincronizarSucursalAsignada(encontrado);
        return encontrado;
    }

    private void sincronizarSucursalAsignada(Usuario usuario) {
        if (usuario.getIdSucursal() == null) {
            return;
        }
        try {
            List<Sucursal> activas = new SucursalController().SucursalListarActivas();
            for (Sucursal s : activas) {
                if (s.getId() != null && s.getId().equals(usuario.getIdSucursal())) {
                    SesionSucursal.getInstancia().setSucursalActiva(s);
                    return;
                }
            }
        } catch (Exception ignored) {
            // Si no se puede consultar la sucursal ahora, se mantiene la sede actual de SesionSucursal
        }
    }

    public synchronized Usuario getUsuarioActivo() {
        return usuarioActivo;
    }

    public synchronized boolean haySesionActiva() {
        return usuarioActivo != null;
    }

    public synchronized RolSistema getRolSistemaActivo() {
        return usuarioActivo != null ? usuarioActivo.getRol() : RolSistema.ADMIN;
    }

    public synchronized RolUsuario getRolActivo() {
        return usuarioActivo != null ? usuarioActivo.getRol().getRolProxy() : RolUsuario.INVITADO;
    }

    public synchronized boolean tieneAccesoPestana(String tabName) {
        if (usuarioActivo == null) {
            return true;
        }
        Set<String> permitidas = PESTANAS_POR_ROL.get(usuarioActivo.getRol());
        return permitidas != null && permitidas.contains(tabName);
    }

    public synchronized String getPestanaInicial() {
        if (usuarioActivo == null) {
            return "Sucursales";
        }
        switch (usuarioActivo.getRol()) {
            case CAJERO:
                return "Pedido";
            case MESERO:
                return "Mesas";
            case COCINERO:
                return "Cocina";
            case ADMIN:
            default:
                return "Sucursales";
        }
    }

    public synchronized boolean puedeEditarInventario() {
        return usuarioActivo == null || usuarioActivo.getRol() == RolSistema.ADMIN;
    }

    public synchronized void cerrarSesion() {
        this.usuarioActivo = null;
    }
}
