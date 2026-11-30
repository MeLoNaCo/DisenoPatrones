package org.example.repository;

import org.example.entity.Sucursal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Mantiene la sucursal activa seleccionada en la terminal POS
 * para vincular pedidos y filtrar vistas automaticamente.
 */
public class SesionSucursal {

    private static volatile SesionSucursal instancia;
    private Sucursal sucursalActiva;
    private final List<Consumer<Sucursal>> listeners = new ArrayList<>();

    private SesionSucursal() {
        // Sede inicial por defecto hasta que se cargue de BD o el usuario cambie de sede
        this.sucursalActiva = new Sucursal(
                1L,
                "Sucursal Centro",
                "Lima",
                "Av. Principal #450, Centro Histórico",
                "Terminal #01",
                true
        );
    }

    public static SesionSucursal getInstancia() {
        if (instancia == null) {
            synchronized (SesionSucursal.class) {
                if (instancia == null) {
                    instancia = new SesionSucursal();
                }
            }
        }
        return instancia;
    }

    public synchronized Sucursal getSucursalActiva() {
        return sucursalActiva;
    }

    public synchronized Long getIdSucursalActiva() {
        return sucursalActiva != null && sucursalActiva.getId() != null ? sucursalActiva.getId() : 1L;
    }

    public void setSucursalActiva(Sucursal nueva) {
        if (nueva == null) {
            return;
        }
        List<Consumer<Sucursal>> copiaListeners;
        synchronized (this) {
            this.sucursalActiva = nueva;
            copiaListeners = new ArrayList<>(listeners);
        }
        for (Consumer<Sucursal> listener : copiaListeners) {
            listener.accept(nueva);
        }
    }

    public synchronized void suscribirCambio(Consumer<Sucursal> listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
}
