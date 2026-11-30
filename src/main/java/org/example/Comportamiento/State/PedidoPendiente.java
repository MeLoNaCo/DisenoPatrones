
package org.example.Comportamiento.State;

import org.example.entity.Pedido;

public class PedidoPendiente implements EstadoPedido {

    @Override
    public void iniciarPreparacion(Pedido pedido) {
        pedido.setEstado(new PedidoEnPreparación());
    }

    @Override
    public void marcarComoListo(Pedido pedido) {
    }

    @Override
    public void entregar(Pedido pedido) {
    }

    @Override
    public String getNombre() {
        return "Pendiente";
    }
}
