package org.example.adapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptee (Clase externa incompatible): representa el payload JSON/DTO
 * que envian aplicativos externos de delivery como Rappi o PedidosYa.
 */
public class OrdenExternaApp {

    public static class LineaExterna {
        private final String skuNombrePlato;
        private final int unidades;
        private final String notaExtra;

        public LineaExterna(String skuNombrePlato, int unidades, String notaExtra) {
            this.skuNombrePlato = skuNombrePlato;
            this.unidades = unidades;
            this.notaExtra = notaExtra;
        }

        public String getSkuNombrePlato() {
            return skuNombrePlato;
        }

        public int getUnidades() {
            return unidades;
        }

        public String getNotaExtra() {
            return notaExtra;
        }
    }

    private final String plataforma; // Ej: "Rappi", "PedidosYa"
    private final String codigoExterno;
    private final String nombreComensal;
    private final String pasarelaPago; // Ej: "TARJETA_ONLINE", "YAPE"
    private final List<LineaExterna> items = new ArrayList<>();

    public OrdenExternaApp(String plataforma, String codigoExterno, String nombreComensal, String pasarelaPago) {
        this.plataforma = plataforma;
        this.codigoExterno = codigoExterno;
        this.nombreComensal = nombreComensal;
        this.pasarelaPago = pasarelaPago;
    }

    public OrdenExternaApp agregarItem(String skuNombrePlato, int unidades, String notaExtra) {
        items.add(new LineaExterna(skuNombrePlato, unidades, notaExtra));
        return this;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public String getCodigoExterno() {
        return codigoExterno;
    }

    public String getNombreComensal() {
        return nombreComensal;
    }

    public String getPasarelaPago() {
        return pasarelaPago;
    }

    public List<LineaExterna> getItems() {
        return List.copyOf(items);
    }
}
