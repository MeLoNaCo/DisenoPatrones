package org.example.deliveryAbstractFactory;

public class Carro implements Vehiculo{
    @Override
    public String tipo() { return "carro"; }

    @Override
    public int capacidad() { return 20; }         // valor de ejemplo

    @Override
    public double costoEnvio(double distanciaKm) {
        return 6.0 + 1.5 * distanciaKm;           // montos de ejemplo
    }
}