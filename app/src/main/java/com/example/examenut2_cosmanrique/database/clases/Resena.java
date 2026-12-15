package com.example.examenut2_cosmanrique.database.clases;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.Ignore;

@Entity(
        tableName = "resenas",
        foreignKeys = {
                @ForeignKey(
                        entity = Bar.class,
                        parentColumns = "barId",
                        childColumns = "barId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {@Index("barId")}
)
public class Resena {

    @PrimaryKey(autoGenerate = true)
    public int resenaId;

    // Clave foránea que identifica al bar
    public int barId;

    public int puntuacion;
    public int calidad;
    public String tamano;
    public boolean estudiante;
    public String comentario;
    public long fecha;

    // Constructor vacío para Room
    public Resena() {
    }

    // Constructor para crear reseñas
    @Ignore
    public Resena(int barId, int puntuacion, int calidad,
                  String tamano, boolean estudiante,
                  String comentario, long fecha) {

        this.barId = barId;
        this.puntuacion = puntuacion;
        this.calidad = calidad;
        this.tamano = tamano;
        this.estudiante = estudiante;
        this.comentario = comentario;
        this.fecha = fecha;
    }
}

