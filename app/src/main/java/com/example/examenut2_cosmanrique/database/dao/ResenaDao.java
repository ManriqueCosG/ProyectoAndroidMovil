package com.example.examenut2_cosmanrique.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.Query;

import com.example.examenut2_cosmanrique.database.clases.Resena;

import java.util.List;

@Dao
public interface ResenaDao {
    @Insert
    long insertar(Resena resena);
    @Update
    void actualizar(Resena resena);
    @Delete
    void eliminar(Resena resena);
    @Query("SELECT * FROM resenas")
    List<Resena> obtenerTodas();
    @Query("SELECT * FROM resenas WHERE barId = :idBar")
    List<Resena> obtenerPorBar(int idBar);
    @Query("DELETE FROM resenas WHERE barId = :idBar")
    void eliminarPorBar(int idBar);
}
