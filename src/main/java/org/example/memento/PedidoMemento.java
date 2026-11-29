package org.example.memento;

import org.example.canalVenta.CanalVenta;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PedidoMemento {
    private final List<DetallePedido> detalles;
    private final CanalVenta canalVenta;
    private final Mesa mesa;
    private final String horaCaptura;

    public PedidoMemento(List<DetallePedido> detalles, CanalVenta canalVenta, Mesa mesa) {
        List<DetallePedido> copia = new ArrayList<>();
        if (detalles != null) {
            for (DetallePedido d : detalles) {
                copia.add(d.clone());
            }
        }
        this.detalles = Collections.unmodifiableList(copia);
        this.canalVenta = canalVenta;
        this.mesa = mesa;
        this.horaCaptura = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public List<DetallePedido> getDetalles() {
        List<DetallePedido> copia = new ArrayList<>();
        for (DetallePedido d : detalles) {
            copia.add(d.clone());
        }
        return copia;
    }

    public CanalVenta getCanalVenta() {
        return canalVenta;
    }

    public Mesa getMesa() {
        return mesa;
    }

    public String getHoraCaptura() {
        return horaCaptura;
    }
}