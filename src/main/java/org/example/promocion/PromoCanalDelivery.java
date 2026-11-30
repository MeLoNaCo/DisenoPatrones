package org.example.promocion;

public class PromoCanalDelivery implements Promocion {
    private final double porcentaje;

    public PromoCanalDelivery() {
        this(0.10);
    }

    public PromoCanalDelivery(double porcentaje) {
        this.porcentaje = porcentaje;
    }

    @Override
    public double descuento() {
        return porcentaje;
    }

    @Override
    public String tipoDescuento() {
        return "Promo Exclusiva Delivery";
    }

    @Override
    public String descripcion() {
        return "Promo Delivery (" + (int)(porcentaje * 100) + "% OFF)";
    }

    @Override
    public boolean esAplicable(String canal) {
        return canal != null && canal.equalsIgnoreCase("Delivery");
    }

    @Override
    public String toString() {
        return descripcion();
    }
}
