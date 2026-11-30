package org.example.entity;

import org.example.Estructural.Decorator.DetallePedidoBase;
import org.example.Estructural.Decorator.ItemPedido;

import java.math.BigDecimal;
import java.util.function.UnaryOperator;

public class DetallePedido implements Cloneable {
    Producto producto;
    private int cantidad;
    private ItemPedido itemDecorado;

    public DetallePedido(Producto producto, int cantidad){
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public DetallePedido(ItemPedido itemDecorado) {
        if (itemDecorado == null) {
            throw new IllegalArgumentException("El item decorado es obligatorio.");
        }
        this.producto = itemDecorado.getProductoBase();
        this.cantidad = itemDecorado.getCantidad();
        this.itemDecorado = itemDecorado;
    }

    @Override
    public DetallePedido clone() {
        try {
            return (DetallePedido) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    public ItemPedido getItemDecorado() {
        return itemDecorado != null ? itemDecorado : new DetallePedidoBase(producto, Math.max(cantidad, 1));
    }

    public void setItemDecorado(ItemPedido itemDecorado) {
        this.itemDecorado = itemDecorado;
        if (itemDecorado != null) {
            this.producto = itemDecorado.getProductoBase();
        }
    }

    public void aplicarExtra(UnaryOperator<ItemPedido> decorador) {
        if (decorador == null) {
            throw new IllegalArgumentException("El decorador es obligatorio.");
        }
        this.itemDecorado = decorador.apply(getItemDecorado());
    }

    public void limpiarExtras() {
        this.itemDecorado = null;
    }

    public boolean tieneExtras() {
        return itemDecorado != null;
    }

    public String getDescripcion() {
        return getItemDecorado().getDescripcion();
    }

    public BigDecimal getPrecioUnitario() {
        return getItemDecorado().getPrecioUnitario();
    }

    public BigDecimal getSubtotal() {
        return getPrecioUnitario().multiply(BigDecimal.valueOf(cantidad));
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
        this.itemDecorado = null;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    @Override
    public String toString() {
        return "DetallePedido{" +
                "producto: " + getDescripcion() +
                ", precio: " + getPrecioUnitario() +
                ", cantidad=" + getCantidad()+
                '}';
    }
}
