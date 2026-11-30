package org.example.entity;

import org.example.Comportamiento.State.EstadoPedido;
import org.example.Comportamiento.State.PedidoPendiente;
import org.example.canalVenta.CanalVenta;
import org.example.canalVenta.Local;
import org.example.descuento.Descuento;
import org.example.descuento.SinDescuento;
import org.example.pago.MetodoPago;
import org.example.repository.SesionSucursal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido implements Cloneable {

    private int id;
    private Long idSucursal;
    private List<DetallePedido> detallePedido;
    private CanalVenta canalVenta;
    private Descuento descuento;
    private MetodoPago metodoPago;
    private Mesa mesa;
    private EstadoPedido estado;
    private LocalDateTime fechaEstado;
    private BigDecimal total;
    private LocalDateTime fechaCreacion;

    public Pedido(int id, List<DetallePedido> detallePedido, CanalVenta canalVenta,
                  Descuento descuento, MetodoPago metodoPago) {
        this.id = id;
        this.idSucursal = SesionSucursal.getInstancia().getIdSucursalActiva();
        this.detallePedido = detallePedido;
        this.canalVenta = canalVenta;
        this.descuento = descuento;
        this.metodoPago = metodoPago;
        this.estado = new PedidoPendiente();
        this.fechaEstado = LocalDateTime.now();
        this.fechaCreacion = LocalDateTime.now();
        this.total = calcularMontoFinal();
    }

    /**
     * Calcula el monto total del pedido incluyendo extras de Decorator y aplicando descuento.
     */
    public BigDecimal calcularMontoFinal() {
        if (detallePedido == null || detallePedido.isEmpty()) {
            return total != null ? total : BigDecimal.ZERO;
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetallePedido d : detallePedido) {
            if (d != null && d.getProducto() != null) {
                subtotal = subtotal.add(d.getSubtotal());
            }
        }
        double pctDescuento = descuento != null ? descuento.descuento() : 0.0;
        if (pctDescuento > 0) {
            BigDecimal rebaja = subtotal.multiply(BigDecimal.valueOf(pctDescuento));
            subtotal = subtotal.subtract(rebaja);
        }
        return subtotal.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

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
            copia.mesa = null;
            copia.fechaEstado = LocalDateTime.now();
            copia.fechaCreacion = LocalDateTime.now();
            copia.total = copia.calcularMontoFinal();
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

    public Long getIdSucursal() {
        return idSucursal != null ? idSucursal : SesionSucursal.getInstancia().getIdSucursalActiva();
    }

    public void setIdSucursal(Long idSucursal) {
        this.idSucursal = idSucursal;
    }

    public List<DetallePedido> getDetallePedido() {
        return detallePedido;
    }

    public void setDetallePedido(List<DetallePedido> detallePedido) {
        this.detallePedido = detallePedido;
        this.total = calcularMontoFinal();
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
        this.total = calcularMontoFinal();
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

    public LocalDateTime getFechaEstado() {
        return fechaEstado != null ? fechaEstado : fechaCreacion;
    }

    public void setFechaEstado(LocalDateTime fechaEstado) {
        this.fechaEstado = fechaEstado;
    }

    public BigDecimal getTotal() {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            total = calcularMontoFinal();
        }
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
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
                ", idSucursal: " + getIdSucursal() +
                ", detallePedido: " + getDetallePedido() +
                ", canalVenta: " + canalVenta.canal() +
                (mesa != null ? ", mesa: " + mesa.getNumero() : "") +
                ", descuento: " + descuento.tipoDescuento() +
                ", metodoPago: " + metodoPago.metodo() +
                ", estado: " + getNombreEstado() +
                ", total: " + getTotal() +
                '}';
    }
}
