package org.example.observer;

import org.example.entity.Pedido;

import java.util.ArrayList;
import java.util.List;

public class PedidoSubject {
    private final List<PedidoObserver> observadores = new ArrayList<>();

    public void suscribir(PedidoObserver observer) {
        if (observer != null && !observadores.contains(observer)) {
            observadores.add(observer);
        }
    }

    public void desuscribir(PedidoObserver observer) {
        observadores.remove(observer);
    }

    public void notificarPedidoCreado(Pedido pedido) {
        for (PedidoObserver observer : new ArrayList<>(observadores)) {
            observer.onPedidoCreado(pedido);
        }
    }
}
