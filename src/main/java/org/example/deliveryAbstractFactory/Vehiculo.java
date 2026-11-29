package org.example.deliveryAbstractFactory;

public interface Vehiculo {
    String tipo();
    int capacidad();                         // máximo de ítems que puede llevar
    double costoEnvio(double distanciaKm);

    default boolean puedeLlevar(int cantidadItems) {
        return cantidadItems <= capacidad();
    }
}
