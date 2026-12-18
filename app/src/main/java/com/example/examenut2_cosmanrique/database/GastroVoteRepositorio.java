
package com.example.examenut2_cosmanrique.database;

import android.content.Context;
import android.os.Looper;
import android.os.Handler; // IMPORTANTE: Handler de Android

import com.example.examenut2_cosmanrique.database.clases.Bar;
import com.example.examenut2_cosmanrique.database.clases.Resena;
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
    // OPERACIONES CON BAR Y RESEÑA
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

    // Guarda una reseña para un bar existente y actualiza el bar a reseñado
    public void guardarResenaParaBar(final int barId, final Resena resena, final Runnable alTerminar) {
        executor.execute(() -> {
            resena.barId = barId;
            resenaDao.insertar(resena);

            Bar bar = barDao.obtenerPorId(barId);
            if (bar != null) {
                bar.resenado = true;
                barDao.actualizar(bar);
            }

            handler.post(alTerminar);
        });
    }

    // Crea un bar nuevo y le asigna la reseña creada
    public void crearBarConResena(final Bar bar, final Resena resena, final Runnable alTerminar) {
        executor.execute(() -> {
            long idGenerado = barDao.insert(bar);
            bar.barId = (int) idGenerado;
            bar.resenado = true;
            barDao.actualizar(bar);

            resena.barId = (int) idGenerado;
            resenaDao.insertar(resena);

            handler.post(alTerminar);
        });
    }

    // Obtener bares con sus reseñas correspondientes
    public void obtenerBaresConResenas(Consumer<List<BarConResenas>> callback) {
        executor.execute(() -> {
            List<BarConResenas> lista = barDao.obtenerBaresConResenas();
            handler.post(() -> callback.accept(lista));
        });
    }
}
