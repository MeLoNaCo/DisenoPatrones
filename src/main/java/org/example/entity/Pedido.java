
package org.example.entity;

import org.example.Comportamiento.State.EstadoPedido;
import org.example.Comportamiento.State.PedidoPendiente;
import org.example.canalVenta.CanalVenta;
import org.example.canalVenta.Local;
import org.example.descuento.Descuento;
import org.example.descuento.SinDescuento;
import org.example.pago.MetodoPago;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido implements Cloneable {

    private int id;
    private List<DetallePedido> detallePedido;
    private CanalVenta canalVenta;
    private Descuento descuento;
    private MetodoPago metodoPago;
    private Mesa mesa;
    private EstadoPedido estado;
    private LocalDateTime fechaEstado;

    public Pedido(int id, List<DetallePedido> detallePedido, CanalVenta canalVenta,
                  Descuento descuento, MetodoPago metodoPago) {
        this.id = id;
        this.detallePedido = detallePedido;
        this.canalVenta = canalVenta;
        this.descuento = descuento;
        this.metodoPago = metodoPago;

        this.estado = new PedidoPendiente();
    }

    /**
     * Valida la relación canal/mesa: el canal salón exige una mesa activa;
     * los demás canales no pueden llevar mesa.
     */
    public void validar() {
        if (canalVenta == null) {
            throw new IllegalStateException("Debe indicar el canal de venta del pedido.");
        }
        boolean esSalon = canalVenta instanceof Local
                || "local".equalsIgnoreCase(canalVenta.canal() == null ? "" : canalVenta.canal().trim());
        if (esSalon) {
            if (mesa == null) {
                throw new IllegalStateException("El canal salón requiere una mesa de destino.");
            }
            if (!mesa.isActiva()) {
                throw new IllegalStateException("La mesa de destino está inactiva.");
            }
        } else if (mesa != null) {
            throw new IllegalStateException("Solo el canal salón puede tener mesa de destino.");
        }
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

            // El clon es un pedido nuevo: no hereda la mesa del original
            copia.mesa = null;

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

    public Mesa getMesa() {
        return mesa;
    }

    public void setMesa(Mesa mesa) {
        this.mesa = mesa;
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

    public LocalDateTime getFechaEstado() {
        return fechaEstado;
    }

    public void setFechaEstado(LocalDateTime fechaEstado) {
        this.fechaEstado = fechaEstado;
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "id: " + getId() +
                ", detallePedido: " + getDetallePedido() +
                ", canalVenta: " + canalVenta.canal() +
                (mesa != null ? ", mesa: " + mesa.getNumero() : "") +
                ", descuento: " + descuento.tipoDescuento() +
                ", metodoPago: " + metodoPago.metodo() +
                '}';
    }
}