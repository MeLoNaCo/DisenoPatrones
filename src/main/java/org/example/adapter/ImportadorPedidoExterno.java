package org.example.adapter;

import org.example.entity.Pedido;
import org.example.entity.Producto;
import java.util.List;

/**
 * Target del Patron Adapter: contrato esperado por nuestro POS para importar pedidos externos.
 */
public interface ImportadorPedidoExterno {
    Pedido convertirAPedido(List<Producto> catalogoGlobal);
}
