package org.example.imprimir;

public class Documento implements Cloneable{
    private String titulo;
    private String contenido;

    public Documento(String titulo, String contenido) {
        this.titulo = titulo;
        this.contenido = contenido;
    }

    public Documento clone() {
        try {
            return (Documento)super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    public String toString() {
        return "Documento:" + this.titulo + " Contenido:" + this.contenido;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
}