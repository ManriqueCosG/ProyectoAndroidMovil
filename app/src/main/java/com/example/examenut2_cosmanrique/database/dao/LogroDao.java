package com.example.examenut2_cosmanrique.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.Query;

import com.example.examenut2_cosmanrique.database.clases.Logro;

import java.util.List;

@Dao
public interface LogroDao {
    @Insert
    long insertar(Logro logro);
    @Update
    void actualizar(Logro logro);
    @Delete
    void eliminar(Logro logro);
    @Query("SELECT * FROM logros")
    List<Logro> obtenerTodos();
    @Query("SELECT * FROM logros WHERE desbloqueado = 1")
    List<Logro> obtenerDesbloqueados();
    @Query("UPDATE logros SET desbloqueado = 1 WHERE logroId = :id")
    void desbloquear(int id);
}
