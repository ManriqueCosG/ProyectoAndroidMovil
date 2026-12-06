package com.example.examenut2_cosmanrique;

public class Bar {

    String nombre;
    String tapa;
    String descripcion;
    String precio;
    boolean resenado;
    boolean meGusta;

    public Bar(String nombre, String tapa, String descripcion, String precio) {
        this.nombre = nombre;
        this.tapa = tapa;
        this.descripcion = descripcion;
        this.precio = precio;
        this.resenado = false;
        this.meGusta = false;
    }
}
