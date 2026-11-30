package org.example.promocion;

public class PromoTemporada implements Promocion {
    private final String nombre;
    private final double porcentaje;

    public PromoTemporada() {
        this("Promo Temporada", 0.15);
    }

    public PromoTemporada(String nombre, double porcentaje) {
        this.nombre = nombre;
        this.porcentaje = porcentaje;
    }

    @Override
    public double descuento() {
        return porcentaje;
    }

    @Override
    public String tipoDescuento() {
        return nombre;
    }

    @Override
    public String descripcion() {
        return nombre + " (" + (int)(porcentaje * 100) + "% OFF)";
    }

    @Override
    public boolean esAplicable(String canal) {
        return true;
    }

    @Override
    public String toString() {
        return descripcion();
    }
}
