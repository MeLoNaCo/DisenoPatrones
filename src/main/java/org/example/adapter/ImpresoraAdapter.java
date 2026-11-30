package org.example.adapter;

import org.example.imprimir.Documento;
import org.example.imprimir.Imprimir;

/** Adapta la interfaz de ImpresoraAntigua a la interfaz Imprimir del sistema. */
public class ImpresoraAdapter implements Imprimir {
    private final ImpresoraAntigua impresoraAntigua;
    private final Documento documento;

    public ImpresoraAdapter(Documento documento, ImpresoraAntigua impresoraAntigua) {
        if (documento == null || impresoraAntigua == null) {
            throw new IllegalArgumentException("El documento y la impresora son obligatorios.");
        }
        this.documento = documento;
        this.impresoraAntigua = impresoraAntigua;
    }

    @Override
    public void imprimir() {
        impresoraAntigua.imprimirTexto(documento.toString());
    }
}
