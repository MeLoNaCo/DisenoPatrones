package org.example.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Contiene los indicadores y desgloses calculados desde la BD para ReportesPanel.
 */
public class ResumenReporte {

    public enum Periodo {
        HOY,
        SEMANA,
        MES,
        TODO
    }

    public static class ItemProductoVendido {
        private final String nombreProducto;
        private final int cantidadVendida;
        private final BigDecimal montoTotal;

        public ItemProductoVendido(String nombreProducto, int cantidadVendida, BigDecimal montoTotal) {
            this.nombreProducto = nombreProducto;
            this.cantidadVendida = cantidadVendida;
            this.montoTotal = montoTotal != null ? montoTotal : BigDecimal.ZERO;
        }

        public String getNombreProducto() {
            return nombreProducto;
        }

        public int getCantidadVendida() {
            return cantidadVendida;
        }

        public BigDecimal getMontoTotal() {
            return montoTotal;
        }
    }

    public static class ItemVentaCanal {
        private final String canal;
        private final int cantidadPedidos;
        private final BigDecimal montoTotal;

        public ItemVentaCanal(String canal, int cantidadPedidos, BigDecimal montoTotal) {
            this.canal = canal;
            this.cantidadPedidos = cantidadPedidos;
            this.montoTotal = montoTotal != null ? montoTotal : BigDecimal.ZERO;
        }

        public String getCanal() {
            return canal;
        }

        public int getCantidadPedidos() {
            return cantidadPedidos;
        }

        public BigDecimal getMontoTotal() {
            return montoTotal;
        }
    }

    private BigDecimal ventasTotales = BigDecimal.ZERO;
    private int totalPedidos = 0;
    private BigDecimal ticketPromedio = BigDecimal.ZERO;
    private int mesasAtendidas = 0;
    private List<ItemProductoVendido> productosMasVendidos = new ArrayList<>();
    private List<ItemVentaCanal> ventasPorCanal = new ArrayList<>();

    public BigDecimal getVentasTotales() {
        return ventasTotales;
    }

    public void setVentasTotales(BigDecimal ventasTotales) {
        this.ventasTotales = ventasTotales != null ? ventasTotales : BigDecimal.ZERO;
    }

    public int getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(int totalPedidos) {
        this.totalPedidos = totalPedidos;
    }

    public BigDecimal getTicketPromedio() {
        return ticketPromedio;
    }

    public void setTicketPromedio(BigDecimal ticketPromedio) {
        this.ticketPromedio = ticketPromedio != null ? ticketPromedio : BigDecimal.ZERO;
    }

    public int getMesasAtendidas() {
        return mesasAtendidas;
    }

    public void setMesasAtendidas(int mesasAtendidas) {
        this.mesasAtendidas = mesasAtendidas;
    }

    public List<ItemProductoVendido> getProductosMasVendidos() {
        return productosMasVendidos;
    }

    public void setProductosMasVendidos(List<ItemProductoVendido> productosMasVendidos) {
        this.productosMasVendidos = productosMasVendidos != null ? productosMasVendidos : new ArrayList<>();
    }

    public List<ItemVentaCanal> getVentasPorCanal() {
        return ventasPorCanal;
    }

    public void setVentasPorCanal(List<ItemVentaCanal> ventasPorCanal) {
        this.ventasPorCanal = ventasPorCanal != null ? ventasPorCanal : new ArrayList<>();
    }
}
