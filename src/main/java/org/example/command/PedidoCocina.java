package org.example.command;

/** Receptor: representa la orden sobre la que se ejecutan las acciones de cocina. */
public class PedidoCocina {
    private final String numeroPedido;

    public PedidoCocina(String numeroPedido) {
        if (numeroPedido == null || numeroPedido.isBlank()) {
            throw new IllegalArgumentException("El numero de pedido es obligatorio.");
        }
        this.numeroPedido = numeroPedido;
    }

    public void iniciarPreparacion() {
        System.out.println("Pedido " + numeroPedido + ": preparacion iniciada.");
    }

    public void marcarListo() {
        System.out.println("Pedido " + numeroPedido + ": marcado como listo.");
    }

    public void entregar() {
        System.out.println("Pedido " + numeroPedido + ": entregado al cliente.");
    }

    public String getNumeroPedido() {
        return numeroPedido;
    }
}
