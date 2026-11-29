package org.example.memento;

import java.util.ArrayDeque;
import java.util.Deque;

public class PedidoCaretaker {
    private final Deque<PedidoMemento> historial = new ArrayDeque<>();
    private final int maxHistorial;

    public PedidoCaretaker() {
        this(20);
    }

    public PedidoCaretaker(int maxHistorial) {
        this.maxHistorial = maxHistorial;
    }

    public void guardar(PedidoMemento memento) {
        if (memento == null) {
            return;
        }
        if (historial.size() >= maxHistorial) {
            historial.removeLast();
        }
        historial.push(memento);
    }

    public PedidoMemento deshacer() {
        return historial.isEmpty() ? null : historial.pop();
    }

    public boolean hayHistorial() {
        return !historial.isEmpty();
    }

    public int cantidad() {
        return historial.size();
    }

    public void limpiar() {
        historial.clear();
    }
}