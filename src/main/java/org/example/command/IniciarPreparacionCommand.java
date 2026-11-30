package org.example.command;

import org.example.controller.PedidoController;
import org.example.entity.Pedido;

public class IniciarPreparacionCommand implements Comando {
    private final Pedido pedido;
    private final PedidoController pedidoController;

    public IniciarPreparacionCommand(Pedido pedido) {
        this(pedido, new PedidoController());
    }

    public IniciarPreparacionCommand(Pedido pedido, PedidoController pedidoController) {
        this.pedido = pedido;
        this.pedidoController = pedidoController;
    }

    @Override
    public void ejecutar() throws Exception {
        if (pedido == null) {
            return;
        }
        pedido.iniciarPreparacion();
        if (pedido.getId() > 0 && pedidoController != null) {
            pedidoController.PedidoCambiarEstado(pedido);
        }
    }

    @Override
    public String descripcion() {
        return "Iniciar preparación de Pedido #" + (pedido != null ? pedido.getId() : 0);
    }
}
