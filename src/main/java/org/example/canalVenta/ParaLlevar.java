package org.example.canalVenta;

/**
 * Canal de venta para recojo en tienda (Para llevar).
 */
public class ParaLlevar implements CanalVenta {
    @Override
    public String canal() {
        return "Para llevar";
    }
}
