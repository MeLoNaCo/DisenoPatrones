package org.example.command;

public class MarcarListoCommand implements Comando {
    private final PedidoCocina pedido;

    public MarcarListoCommand(PedidoCocina pedido) {
        this.pedido = pedido;
    }

    @Override
    public void ejecutar() {
        pedido.marcarListo();
    }
}
