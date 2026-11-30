package org.example.command;

public class IniciarPreparacionCommand implements Comando {
    private final PedidoCocina pedido;

    public IniciarPreparacionCommand(PedidoCocina pedido) {
        this.pedido = pedido;
    }

    @Override
    public void ejecutar() {
        pedido.iniciarPreparacion();
    }
}
