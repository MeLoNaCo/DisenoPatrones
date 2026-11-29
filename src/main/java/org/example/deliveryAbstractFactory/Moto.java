package org.example.deliveryAbstractFactory;

public class Moto implements Vehiculo{
    @Override
    public String tipo() { return "moto"; }

    @Override
    public int capacidad() { return 6; }          // valor de ejemplo

    @Override
    public double costoEnvio(double distanciaKm) {
        return 3.0 + 1.0 * distanciaKm;           // montos de ejemplo
    }
}