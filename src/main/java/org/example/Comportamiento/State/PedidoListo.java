
package org.example.Comportamiento.State;

import org.example.entity.Pedido;

public class PedidoListo implements EstadoPedido {

    @Override
    public void iniciarPreparacion(Pedido pedido) {
        // El pedido ya está listo.
    }

    @Override
    public void marcarComoListo(Pedido pedido) {
        // El pedido ya está listo.
    }

    @Override
    public void entregar(Pedido pedido) {
        pedido.setEstado(new PedidoEntregado());
    }

    @Override
    public String getNombre() {
        return "Listo para entrega";
    }
}
