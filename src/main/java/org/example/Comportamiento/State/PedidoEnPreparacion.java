package org.example.Comportamiento.State;

import org.example.entity.Pedido;

public class PedidoEnPreparacion implements EstadoPedido {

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
