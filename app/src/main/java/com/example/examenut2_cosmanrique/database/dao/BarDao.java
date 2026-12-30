package com.example.examenut2_cosmanrique.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.examenut2_cosmanrique.database.BarConResenas;
import com.example.examenut2_cosmanrique.database.clases.Bar;

import java.util.List;

@Dao
public interface BarDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBar(Bar... bars);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Bar bar);

    @Update
    void actualizar(Bar... bars);

    @Delete
    void eliminar(Bar... bars);

    @Query("SELECT * FROM bares")
    List<Bar> obtenerTodos();

    @Query("SELECT * FROM bares WHERE barId = :id")
    Bar obtenerPorId(int id);

    @Query("SELECT * FROM bares WHERE favorito = 1")
    List<Bar> obtenerFavoritos();

    @Query("SELECT COUNT(*) FROM bares")
    int contarBares();

    @Query("SELECT COUNT(*) FROM bares WHERE favorito = 1")
    int contarFavoritos();

    @Query("UPDATE bares SET favorito = :favorito WHERE barId = :barId")
    void actualizarFavorito(int barId, boolean favorito);

    @Transaction
    @Query("SELECT * FROM bares")
    List<BarConResenas> obtenerBaresConResenas();

    @Transaction
    @Query("SELECT * FROM bares WHERE barId = :id")
    BarConResenas obtenerBarConResenasPorId(int id);
}
