
package org.example.Comportamiento.State;

import org.example.Clases.Pedido;

public class PedidoEnPreparación implements EstadoPedido {

    @Override
    public void iniciarPreparacion(Pedido pedido) {
    }

    @Override
    public void marcarComoListo(Pedido pedido) {
        pedido.setEstado(new PedidoListo());
    }

    @Override
    public void entregar(Pedido pedido) {
    }

    @Override
    public String getNombre() {
        return "En preparación";
    }
}
