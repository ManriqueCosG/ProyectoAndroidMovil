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

    @Query("SELECT * FROM resenas ORDER BY fecha DESC")
    List<Resena> obtenerTodas();

    @Query("SELECT * FROM resenas WHERE barId = :idBar ORDER BY fecha DESC")
    List<Resena> obtenerPorBar(int idBar);

    @Query("SELECT * FROM resenas WHERE resenaId = :id")
    Resena obtenerPorId(int id);

    @Query("DELETE FROM resenas WHERE barId = :idBar")
    void eliminarPorBar(int idBar);

    @Query("DELETE FROM resenas WHERE resenaId = :id")
    void eliminarPorId(int id);

    @Query("SELECT AVG(puntuacion) FROM resenas WHERE barId = :idBar")
    Float obtenerPuntuacionMedia(int idBar);

    @Query("SELECT COUNT(DISTINCT barId) FROM resenas")
    int contarBaresDistintosResenados();

    @Query("SELECT COUNT(*) FROM resenas")
    int contarTotalResenas();
}
