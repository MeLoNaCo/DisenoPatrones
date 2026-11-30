package org.example.command;

import org.example.controller.PedidoController;
import org.example.entity.Pedido;

public class MarcarListoCommand implements Comando {
    private final Pedido pedido;
    private final PedidoController pedidoController;

    public MarcarListoCommand(Pedido pedido) {
        this(pedido, new PedidoController());
    }

    public MarcarListoCommand(Pedido pedido, PedidoController pedidoController) {
        this.pedido = pedido;
        this.pedidoController = pedidoController;
    }

    @Override
    public void ejecutar() throws Exception {
        if (pedido == null) {
            return;
        }
        pedido.marcarComoListo();
        if (pedido.getId() > 0 && pedidoController != null) {
            pedidoController.PedidoCambiarEstado(pedido);
        }
    }

    @Override
    public String descripcion() {
        return "Marcar listo Pedido #" + (pedido != null ? pedido.getId() : 0);
    }
}
