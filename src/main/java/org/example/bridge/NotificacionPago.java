package org.example.bridge;

import org.example.entity.Pedido;
import org.example.notificaciones.Notificacion;

public class NotificacionPago extends NotificacionBridge {

    public NotificacionPago(Notificacion canal) {
        super(canal);
    }

    @Override
    public void notificar(String destino, Pedido pedido) {
        String metodo = pedido.getMetodoPago() != null ? pedido.getMetodoPago().metodo() : "sin método";
        canal.enviar(destino, "Pago (" + metodo + ") confirmado para el pedido #" + pedido.getId() + ".");
    }
}