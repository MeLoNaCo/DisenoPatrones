package org.example.command;

public class EntregarPedidoCommand implements Comando {
    private final PedidoCocina pedido;

    public EntregarPedidoCommand(PedidoCocina pedido) {
        this.pedido = pedido;
    }

    @Override
    public void ejecutar() {
        pedido.entregar();
    }
}
