package org.example.observer;

import org.example.entity.Pedido;

public class RegistroPedidoObserver implements PedidoObserver {
    @Override
    public void onPedidoCreado(Pedido pedido) {
        String destino = pedido.getMesa() != null
                ? "Mesa " + pedido.getMesa().getNumero()
                : pedido.getCanalVenta().canal();
        System.out.println("[OBSERVER] Nuevo pedido #" + pedido.getId()
                + " (" + destino + ") con " + pedido.getDetallePedido().size() + " item(s).");
    }
}