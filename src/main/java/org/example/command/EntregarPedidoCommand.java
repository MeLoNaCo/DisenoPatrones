package org.example.command;

import org.example.controller.PedidoController;
import org.example.entity.Pedido;

public class EntregarPedidoCommand implements Comando {
    private final Pedido pedido;
    private final PedidoController pedidoController;

    public EntregarPedidoCommand(Pedido pedido) {
        this(pedido, new PedidoController());
    }

    public EntregarPedidoCommand(Pedido pedido, PedidoController pedidoController) {
        this.pedido = pedido;
        this.pedidoController = pedidoController;
    }

    @Override
    public void ejecutar() throws Exception {
        if (pedido == null) {
            return;
        }
        pedido.entregar();
        if (pedido.getId() > 0 && pedidoController != null) {
            pedidoController.PedidoCambiarEstado(pedido);
        }
    }

    @Override
    public String descripcion() {
        return "Entregar Pedido #" + (pedido != null ? pedido.getId() : 0);
    }
}
