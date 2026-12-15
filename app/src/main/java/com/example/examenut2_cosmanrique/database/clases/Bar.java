package com.example.examenut2_cosmanrique.database.clases;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "bares")
public class Bar {

    @PrimaryKey(autoGenerate = true)
    public int barId;

    public String nombre;
    public String tapa;
    public String descripcion;
    public double precio;
    public boolean resenado;
    public boolean meGusta;

    public Bar() {

    }

    // Constructor para crear bares desde nuestra aplicación
    @Ignore
    public Bar(String nombre, String tapa, String descripcion,
               double precio, boolean resenado, boolean meGusta) {

        this.nombre = nombre;
        this.tapa = tapa;
        this.descripcion = descripcion;
        this.precio = precio;
        this.resenado = resenado;
        this.meGusta = meGusta;
    }
}