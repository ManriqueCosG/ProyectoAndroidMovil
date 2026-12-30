package com.example.examenut2_cosmanrique.database;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.example.examenut2_cosmanrique.database.clases.Bar;
import com.example.examenut2_cosmanrique.database.clases.Logro;
import com.example.examenut2_cosmanrique.database.clases.Resena;
import com.example.examenut2_cosmanrique.database.dao.BarDao;
import com.example.examenut2_cosmanrique.database.dao.LogroDao;
import com.example.examenut2_cosmanrique.database.dao.ResenaDao;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class GastroVoteRepositorio {

    private final Context context;
    private final BarDao barDao;
    private final ResenaDao resenaDao;
    private final LogroDao logroDao;

    private final ExecutorService executor;
    private final Handler handler;

    public GastroVoteRepositorio(Context context) {
        this.context = context.getApplicationContext();
        GastroVoteDatabase db = GastroVoteDatabase.getInstance(context);
        barDao = db.barDao();
        resenaDao = db.resenaDao();
        logroDao = db.logroDao();

        executor = Executors.newSingleThreadExecutor();
        handler = new Handler(Looper.getMainLooper());
    }

    // --------------------------------
    // CARGA INICIAL DESDE JSON Y LOGROS
    // --------------------------------

    public void inicializarBaseDeDatosSiVacia(Context context, Runnable alTerminar) {
        executor.execute(() -> {
            try {
                if (barDao.contarBares() == 0) {
                    List<Bar> baresJson = leerBaresJson(context);
                    for (Bar b : baresJson) {
                        barDao.insertBar(b);
                    }
                }

                if (logroDao.contarLogros() == 0) {
                    logroDao.insertarTodos(
                            new Logro("Primer bocado", "1 reseña publicada", false),
                            new Logro("Crítico gastronómico", "Reseñas en 3 bares distintos", false),
                            new Logro("Corazón tapero", "3 bares favoritos", false),
                            new Logro("Ruta completada", "Reseñas en los 8 bares", false)
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (alTerminar != null) {
                handler.post(alTerminar);
            }
        });
    }

    private List<Bar> leerBaresJson(Context context) throws IOException, JSONException {
        InputStream is = context.getAssets().open("bares.json");
        byte[] bytes = new byte[is.available()];
        is.read(bytes);
        is.close();
        JSONArray array = new JSONArray(new String(bytes, StandardCharsets.UTF_8));
        List<Bar> bares = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.getJSONObject(i);
            bares.add(new Bar(
                    o.getInt("id"),
                    o.getString("nombre"),
                    o.getString("tapa"),
                    o.getString("descripcion"),
                    String.format(java.util.Locale.getDefault(), "%.2f €", o.getDouble("precio")),
                    o.getString("direccion"),
                    o.getString("telefono"),
                    o.getString("web"),
                    false
            ));
        }
        return bares;
    }

    // --------------------------------
    // OPERACIONES CON BARES
    // --------------------------------

    public void obtenerBares(Consumer<List<Bar>> callback) {
        executor.execute(() -> {
            List<Bar> lista = barDao.obtenerTodos();
            handler.post(() -> callback.accept(lista));
        });
    }

    public void obtenerBaresFavoritos(Consumer<List<Bar>> callback) {
        executor.execute(() -> {
            List<Bar> lista = barDao.obtenerFavoritos();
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
            if (alTerminar != null) handler.post(alTerminar);
        });
    }

    public void marcarFavorito(int barId, boolean favorito, Runnable alTerminar) {
        executor.execute(() -> {
            barDao.actualizarFavorito(barId, favorito);
            comprobarLogrosInterno();
            if (alTerminar != null) handler.post(alTerminar);
        });
    }

    public void obtenerBarConResenasPorId(int barId, Consumer<BarConResenas> callback) {
        executor.execute(() -> {
            BarConResenas result = barDao.obtenerBarConResenasPorId(barId);
            handler.post(() -> callback.accept(result));
        });
    }

    public void obtenerBaresConResenas(Consumer<List<BarConResenas>> callback) {
        executor.execute(() -> {
            List<BarConResenas> lista = barDao.obtenerBaresConResenas();
            handler.post(() -> callback.accept(lista));
        });
    }

    // --------------------------------
    // OPERACIONES CON RESEÑAS
    // --------------------------------

    public void guardarResenaParaBar(final int barId, final Resena resena, final Runnable alTerminar) {
        executor.execute(() -> {
            resena.barId = barId;
            resenaDao.insertar(resena);

            Bar bar = barDao.obtenerPorId(barId);
            if (bar != null) {
                bar.resenado = true;
                bar.favorito = resena.meGusta;
                barDao.actualizar(bar);
            }

            comprobarLogrosInterno();

            if (alTerminar != null) handler.post(alTerminar);
        });
    }

    public void crearBarConResena(final Bar bar, final Resena resena, final Runnable alTerminar) {
        executor.execute(() -> {
            long idGenerado = barDao.insert(bar);
            bar.barId = (int) idGenerado;
            bar.resenado = true;
            bar.favorito = resena.meGusta;
            barDao.actualizar(bar);

            resena.barId = (int) idGenerado;
            resenaDao.insertar(resena);

            comprobarLogrosInterno();

            if (alTerminar != null) handler.post(alTerminar);
        });
    }

    public void obtenerTodasResenas(Consumer<List<Resena>> callback) {
        executor.execute(() -> {
            List<Resena> lista = resenaDao.obtenerTodas();
            handler.post(() -> callback.accept(lista));
        });
    }

    public void obtenerResenasDeBar(int barId, Consumer<List<Resena>> callback) {
        executor.execute(() -> {
            List<Resena> lista = resenaDao.obtenerPorBar(barId);
            handler.post(() -> callback.accept(lista));
        });
    }

    public void obtenerResenaPorId(int id, Consumer<Resena> callback) {
        executor.execute(() -> {
            Resena resena = resenaDao.obtenerPorId(id);
            handler.post(() -> callback.accept(resena));
        });
    }

    public void actualizarResena(Resena resena, Runnable alTerminar) {
        executor.execute(() -> {
            resenaDao.actualizar(resena);

            Bar bar = barDao.obtenerPorId(resena.barId);
            if (bar != null) {
                bar.favorito = resena.meGusta;
                barDao.actualizar(bar);
            }

            comprobarLogrosInterno();
            if (alTerminar != null) handler.post(alTerminar);
        });
    }

    public void eliminarResena(Resena resena, Runnable alTerminar) {
        executor.execute(() -> {
            int barId = resena.barId;
            resenaDao.eliminar(resena);

            // Si el bar ya no tiene reseñas, marcar resenado = false
            List<Resena> restantes = resenaDao.obtenerPorBar(barId);
            if (restantes == null || restantes.isEmpty()) {
                Bar bar = barDao.obtenerPorId(barId);
                if (bar != null) {
                    bar.resenado = false;
                    barDao.actualizar(bar);
                }
            }

            comprobarLogrosInterno();

            if (alTerminar != null) handler.post(alTerminar);
        });
    }

    public void obtenerPuntuacionMedia(int barId, Consumer<Float> callback) {
        executor.execute(() -> {
            Float media = resenaDao.obtenerPuntuacionMedia(barId);
            handler.post(() -> callback.accept(media != null ? media : 0f));
        });
    }

    public void contarBaresResenados(Consumer<Integer> callback) {
        executor.execute(() -> {
            int count = resenaDao.contarBaresDistintosResenados();
            handler.post(() -> callback.accept(count));
        });
    }

    // --------------------------------
    // OPERACIONES CON LOGROS
    // --------------------------------

    public void obtenerLogros(Consumer<List<Logro>> callback) {
        executor.execute(() -> {
            List<Logro> lista = logroDao.obtenerTodos();
            handler.post(() -> callback.accept(lista));
        });
    }

    public void comprobarLogros(Consumer<List<Logro>> callback) {
        executor.execute(() -> {
            List<Logro> nuevos = comprobarLogrosInterno();
            if (callback != null) {
                handler.post(() -> callback.accept(nuevos));
            }
        });
    }

    private List<Logro> comprobarLogrosInterno() {
        int totalResenas = resenaDao.contarTotalResenas();
        int baresDistintos = resenaDao.contarBaresDistintosResenados();
        int favoritos = barDao.contarFavoritos();
        long ahora = System.currentTimeMillis();

        List<Logro> nuevosDesbloqueados = new ArrayList<>();
        List<Logro> logros = logroDao.obtenerTodos();
        for (Logro logro : logros) {
            boolean conseguir = false;
            if (logro.nombre.contains("Primer bocado") && totalResenas >= 1) {
                conseguir = true;
            } else if (logro.nombre.contains("Crítico gastronómico") && baresDistintos >= 3) {
                conseguir = true;
            } else if (logro.nombre.contains("Corazón tapero") && favoritos >= 3) {
                conseguir = true;
            } else if (logro.nombre.contains("Ruta completada") && baresDistintos >= 8) {
                conseguir = true;
            }

            if (conseguir && !logro.conseguido) {
                logroDao.marcarConseguido(logro.logroId, ahora);
                logro.conseguido = true;
                logro.fecha = ahora;
                nuevosDesbloqueados.add(logro);

                final String nombreLogro = logro.nombre;
                handler.post(() ->
                        Toast.makeText(context, "¡Logro conseguido: " + nombreLogro + "! 🏆", Toast.LENGTH_SHORT).show()
                );
            }
        }
        return nuevosDesbloqueados;
    }
}
