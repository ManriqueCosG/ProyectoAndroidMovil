package com.example.examenut2_cosmanrique.database.clases;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "logros")
public class Logro {

    @PrimaryKey(autoGenerate = true)
    public int logroId;

    public String nombre;
    public String descripcion;
    public boolean desbloqueado;

    // Constructor vacío para Room
    public Logro() {
    }

    // Constructor para crear logros
    @Ignore
    public Logro(String nombre, String descripcion,
                 boolean desbloqueado) {

        this.nombre = nombre;
        this.descripcion = descripcion;
        this.desbloqueado = desbloqueado;
    }
}

