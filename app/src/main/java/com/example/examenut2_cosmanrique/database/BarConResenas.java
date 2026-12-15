package com.example.examenut2_cosmanrique.database;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.examenut2_cosmanrique.database.clases.Bar;
import com.example.examenut2_cosmanrique.database.clases.Resena;

import java.util.List;

public class BarConResenas {
    @Embedded
    public Bar bar;

    @Relation(
            parentColumn = "barId",
            entityColumn = "barId"
    )
    public List<Resena> resenas;
}
