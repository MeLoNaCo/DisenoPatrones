
package org.example.Comportamiento.State;

import org.example.Clases.Pedido;

public class PedidoEntregado implements EstadoPedido {

    @Override
    public void iniciarPreparacion(Pedido pedido) {
        // El pedido ya fue entregado.
    }

    @Override
    public void marcarComoListo(Pedido pedido) {
        // El pedido ya fue entregado.
    }

    @Override
    public void entregar(Pedido pedido) {
        // El pedido ya fue entregado.
    }

    @Override
    public String getNombre() {
        return "Entregado";
    }
}
