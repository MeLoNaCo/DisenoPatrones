package org.example.entity;

import java.math.BigDecimal;

public class ItemInventario {
    private Long id;
    private Long idSucursal;
    private Long idProducto;
    private String nombreProducto;
    private String categoria;
    private int stockActual;
    private int stockMinimo;
    private boolean disponible;
    private BigDecimal precio;

    public ItemInventario() {}

    public ItemInventario(Long id, Long idSucursal, Long idProducto, String nombreProducto,
                          String categoria, int stockActual, int stockMinimo, boolean disponible, BigDecimal precio) {
        this.id = id;
        this.idSucursal = idSucursal;
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.categoria = categoria;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.disponible = disponible;
        this.precio = precio;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdSucursal() { return idSucursal; }
    public void setIdSucursal(Long idSucursal) { this.idSucursal = idSucursal; }

    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public String getEstadoStock() {
        if (stockActual <= 0) return "Agotado";
        if (stockActual <= stockMinimo) return "Bajo";
        return "Óptimo";
    }
}
