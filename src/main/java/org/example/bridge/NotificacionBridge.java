package org.example.bridge;

import org.example.entity.Pedido;
import org.example.notificaciones.Notificacion;

public abstract class NotificacionBridge {
    protected final Notificacion canal;

    protected NotificacionBridge(Notificacion canal) {
        if (canal == null) {
            throw new IllegalArgumentException("El canal de notificación no puede ser nulo.");
        }
        this.canal = canal;
    }

    public abstract void notificar(String destino, Pedido pedido);
}