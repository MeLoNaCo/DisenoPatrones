
package org.example.Comportamiento.State;

import org.example.Clases.Pedido;

public interface EstadoPedido {

    void iniciarPreparacion(Pedido pedido);

    void marcarComoListo(Pedido pedido);

    void entregar(Pedido pedido);

    String getNombre();
}
