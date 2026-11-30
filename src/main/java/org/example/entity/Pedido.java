
package org.example.entity;

import org.example.Comportamiento.State.EstadoPedido;
import org.example.Comportamiento.State.PedidoPendiente;
import org.example.CanalVenta.CanalVenta;
import org.example.Descuento.Descuento;
import org.example.Descuento.SinDescuento;
import org.example.Pago.MetodoPago;

import java.util.ArrayList;
import java.util.List;

public class Pedido implements Cloneable {

    private int id;
    private Cliente cliente;
    private List<DetallePedido> detallePedido;
    private CanalVenta canalVenta;
    private Descuento descuento;
    private MetodoPago metodoPago;
    private EstadoPedido estado;

    public Pedido(int id, Cliente cliente, List<DetallePedido> detallePedido,
                  CanalVenta canalVenta, Descuento descuento, MetodoPago metodoPago) {

        this.id = id;
        this.cliente = cliente;
        this.detallePedido = detallePedido;
        this.canalVenta = canalVenta;
        this.descuento = descuento;
        this.metodoPago = metodoPago;

        this.estado = new PedidoPendiente();
    }

    @Override
    public Pedido clone() {
        try {
            Pedido copia = (Pedido) super.clone();

            copia.id = 0;

            List<DetallePedido> detallesCopia = new ArrayList<>();
            for (DetallePedido d : this.detallePedido) {
                detallesCopia.add(d.clone());
            }

            copia.detallePedido = detallesCopia;
            copia.descuento = new SinDescuento();
            copia.estado = new PedidoPendiente();

            return copia;

        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<DetallePedido> getDetallePedido() {
        return detallePedido;
    }

    public void setDetallePedido(List<DetallePedido> detallePedido) {
        this.detallePedido = detallePedido;
    }

    public CanalVenta getCanalVenta() {
        return canalVenta;
    }

    public void setCanalVenta(CanalVenta canalVenta) {
        this.canalVenta = canalVenta;
    }

    public Descuento getDescuento() {
        return descuento;
    }

    public void setDescuento(Descuento descuento) {
        this.descuento = descuento;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void iniciarPreparacion() {
        estado.iniciarPreparacion(this);
    }

    public void marcarComoListo() {
        estado.marcarComoListo(this);
    }

    public void entregar() {
        estado.entregar(this);
    }

    public String getNombreEstado() {
        return estado.getNombre();
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "id: " + getId() +
                ", cliente: " + cliente.getNombre() +
                ", detallePedido: " + getDetallePedido() +
                ", canalVenta: " + canalVenta.canal() +
                ", descuento: " + descuento.tipoDescuento() +
                ", metodoPago: " + metodoPago.metodo() +
                '}';
    }
}
