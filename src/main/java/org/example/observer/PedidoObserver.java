package org.example.observer;

import org.example.entity.Pedido;

public interface PedidoObserver {
    void onPedidoCreado(Pedido pedido);
}