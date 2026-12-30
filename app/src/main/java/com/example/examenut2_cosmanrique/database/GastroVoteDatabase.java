package com.example.examenut2_cosmanrique.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.Room;

import android.content.Context;

import com.example.examenut2_cosmanrique.database.clases.Bar;
import com.example.examenut2_cosmanrique.database.clases.Logro;
import com.example.examenut2_cosmanrique.database.clases.Resena;
import com.example.examenut2_cosmanrique.database.dao.BarDao;
import com.example.examenut2_cosmanrique.database.dao.LogroDao;
import com.example.examenut2_cosmanrique.database.dao.ResenaDao;

@Database(
        entities = {
                Bar.class,
                Resena.class,
                Logro.class
        },
        version = 2
)
public abstract class GastroVoteDatabase extends RoomDatabase {

    public abstract BarDao barDao();
    public abstract ResenaDao resenaDao();
    public abstract LogroDao logroDao();

    private static volatile GastroVoteDatabase instancia;

    public static GastroVoteDatabase getInstance(Context context) {

        if (instancia == null) {

            synchronized (GastroVoteDatabase.class) {

                if (instancia == null) {

                    instancia = Room.databaseBuilder(
                            context.getApplicationContext(),
                            GastroVoteDatabase.class,
                            "gastrovote_database"
                    )
                    .fallbackToDestructiveMigration()
                    .build();

                }
            }
        }

        return instancia;
    }
}
