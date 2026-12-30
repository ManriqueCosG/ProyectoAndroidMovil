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

    @Insert
    void insertarTodos(Logro... logros);

    @Update
    void actualizar(Logro logro);

    @Delete
    void eliminar(Logro logro);

    @Query("SELECT * FROM logros")
    List<Logro> obtenerTodos();

    @Query("SELECT * FROM logros WHERE conseguido = 1")
    List<Logro> obtenerConseguidos();

    @Query("SELECT COUNT(*) FROM logros")
    int contarLogros();

    @Query("UPDATE logros SET conseguido = 1, fecha = :fecha WHERE logroId = :id")
    void marcarConseguido(int id, long fecha);
}
