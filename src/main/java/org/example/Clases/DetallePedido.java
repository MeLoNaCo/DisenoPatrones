package org.example.Clases;

public class DetallePedido implements Cloneable {
    Producto producto;
    private int cantidad;

    public DetallePedido(Producto producto, int cantidad){
        this.producto = producto;
        this.cantidad = cantidad;
    }

    @Override
    public DetallePedido clone() {
        try {
            return (DetallePedido) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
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
                "producto: " + producto.getNombre() +
                ", precio: " + producto.getPrecio() +
                ", cantidad=" + getCantidad()+
                '}';
    }
}
