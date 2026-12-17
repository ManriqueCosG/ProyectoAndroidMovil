
package com.example.examenut2_cosmanrique.database;

import android.content.Context;
import android.os.Looper;
import android.os.Handler; // IMPORTANTE: Handler de Android

import com.example.examenut2_cosmanrique.database.clases.Bar;
import com.example.examenut2_cosmanrique.database.dao.BarDao;
import com.example.examenut2_cosmanrique.database.dao.LogroDao;
import com.example.examenut2_cosmanrique.database.dao.ResenaDao;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class GastroVoteRepositorio {

    // Cada DAO permite acceder a las operaciones de su tabla
    private final BarDao barDao;
    private final ResenaDao resenaDao;
    private final LogroDao logroDao;

    // ExecutorService: ejecuta las operaciones de Room
    // en un hilo secundario para no bloquear la interfaz.
    private final ExecutorService executor;

    // Handler: permite enviar tareas al hilo principal.
    private final Handler handler;


    public GastroVoteRepositorio(Context context) {

        // Obtenemos la instancia única de nuestra base de datos.
        GastroVoteDatabase db =
                GastroVoteDatabase.getInstance(context);

        // Obtenemos los DAO de cada tabla.
        barDao = db.barDao();
        resenaDao = db.resenaDao();
        logroDao = db.logroDao();

        // Creamos un hilo secundario para las consultas.
        executor = Executors.newSingleThreadExecutor();

        // Asociamos el Handler al hilo principal de Android.
        handler = new Handler(Looper.getMainLooper());
    }


    // --------------------------------
    // OPERACIONES CON BAR
    // --------------------------------

    // Método para obtener todos los bares.
    // Consumer<List<Bar>> permite devolver una lista de bares
    // cuando la consulta haya terminado.

    public void obtenerBares(Consumer<List<Bar>> callback) {

        // Ejecutamos la consulta en segundo plano.
        executor.execute(() -> {

            // Consultamos todos los bares mediante el DAO.
            List<Bar> lista = barDao.obtenerTodos();

            // Enviamos el resultado al hilo principal.
            // callback.accept(lista) entrega la lista a quien llamó.
            handler.post(() -> callback.accept(lista));

        });
    }

    public void obtenerBarId(final int id, Consumer<Bar> callback) {
        executor.execute(() -> {
            Bar seleccionado = barDao.obtenerPorId(id);
            handler.post(() -> callback.accept(seleccionado));

        });
    }

    public void insertarBar(final Bar bar, final Runnable alTerminar) {
        executor.execute(() -> {
            barDao.insertBar(bar);
            handler.post(alTerminar);

        });
    }
















}
