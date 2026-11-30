package org.example.bridge;

import org.example.entity.Pedido;
import org.example.notificaciones.Notificacion;

public class NotificacionPedido extends NotificacionBridge {

    public NotificacionPedido(Notificacion canal) {
        super(canal);
    }

    @Override
    public void notificar(String destino, Pedido pedido) {
        String nombreCanal = pedido.getCanalVenta() != null ? pedido.getCanalVenta().canal() : "sin canal";
        String infoMesa = pedido.getMesa() != null ? " en mesa #" + pedido.getMesa().getNumero() : "";
        canal.enviar(destino, "Pedido #" + pedido.getId() + " registrado por canal " + nombreCanal + infoMesa + ".");
    }
}