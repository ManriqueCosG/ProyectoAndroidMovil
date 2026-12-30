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
    public String precio;
    public String direccion;
    public String telefono;
    public String web;
    public boolean resenado;
    public boolean favorito;

    public Bar() {
    }

    @Ignore
    public Bar(String nombre, String tapa, String descripcion,
               String precio, boolean resenado, boolean favorito) {
        this.nombre = nombre;
        this.tapa = tapa;
        this.descripcion = descripcion;
        this.precio = precio;
        this.resenado = resenado;
        this.favorito = favorito;
    }

    @Ignore
    public Bar(int barId, String nombre, String tapa, String descripcion,
               String precio, String direccion, String telefono, String web, boolean favorito) {
        this.barId = barId;
        this.nombre = nombre;
        this.tapa = tapa;
        this.descripcion = descripcion;
        this.precio = precio;
        this.direccion = direccion;
        this.telefono = telefono;
        this.web = web;
        this.resenado = false;
        this.favorito = favorito;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTapa() {
        return tapa;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getPrecio() {
        return precio;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getWeb() {
        return web;
    }
}
