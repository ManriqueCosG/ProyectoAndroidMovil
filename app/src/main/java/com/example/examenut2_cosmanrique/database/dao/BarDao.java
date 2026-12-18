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
    public void insertBar(Bar... bars);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public long insert(Bar bar);

    @Update
    public void actualizar (Bar... bars);
    @Delete
    public void deleteUsers(Bar... users);
    @Query("Select * from bares")
    List<Bar> obtenerTodos();
    @Query("Select * from bares where barId =:id")
    Bar obtenerPorId(int id);
    @Transaction
    @Query("SELECT * FROM bares")
    List<BarConResenas> obtenerBaresConResenas();

}
