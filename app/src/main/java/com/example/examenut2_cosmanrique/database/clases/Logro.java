package com.example.examenut2_cosmanrique.database.clases;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "logros")
public class Logro {

    @PrimaryKey(autoGenerate = true)
    public int logroId;

    public String nombre;
    public String descripcion;
    public boolean conseguido;
    public long fecha;

    public Logro() {
    }

    @Ignore
    public Logro(String nombre, String descripcion, boolean conseguido) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.conseguido = conseguido;
        this.fecha = 0;
    }

    @Ignore
    public Logro(String nombre, String descripcion, boolean conseguido, long fecha) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.conseguido = conseguido;
        this.fecha = fecha;
    }
}
