
package com.example.examenut2_cosmanrique;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class Ruta extends AppCompatActivity {

    public static final String CHANNEL_ID = "canal_gastrovote";

    // LISTA DE BARES
    ArrayList<Bar> bares = new ArrayList<>();

    // ELEMENTOS DE LA INTERFAZ
    Toolbar toolbar;
    RecyclerView recyclerRuta;
    BarRutaAdapter adapter;

    private final ActivityResultLauncher<Intent> fichaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                    int pos = result.getData().getIntExtra("position", -1);
                    boolean resenado = result.getData().getBooleanExtra("resenado", false);
                    boolean meGusta = result.getData().getBooleanExtra("meGusta", false);

                    if (pos >= 0 && pos < bares.size()) {

                        Bar bar = bares.get(pos);
                        bar.resenado = resenado;
                        bar.meGusta = meGusta;

                        adapter.notifyItemChanged(pos);

                        SharedPreferences progreso = getSharedPreferences("ProgresoRuta", MODE_PRIVATE);

                        progreso.edit()
                                .putBoolean("bar_" + pos, resenado)
                                .putBoolean("favorito_" + pos, meGusta)
                                .apply();

                        SharedPreferences preferences = getSharedPreferences("MisAjustes", MODE_PRIVATE);
                        boolean notifActivadas = preferences.getBoolean("notificaciones", true);

                        if (notifActivadas) {

                            int contadorResenados = 0;

                            for (Bar b : bares) {
                                if (b.resenado) {
                                    contadorResenados++;
                                }
                            }

                            lanzarNotificacion(
                                    "¡Reseña publicada!",
                                    "Llevas " + contadorResenados + " de " + bares.size() + " bares",
                                    1
                            );

                            if (contadorResenados == bares.size()) {
                                lanzarNotificacion(
                                        "¡Ruta completada!",
                                        "¡Enhorabuena! Has completado todos los bares de la ruta.",
                                        2
                                );
                            }
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_ruta);

        crearCanalNotificaciones();
        pedirPermisoNotificaciones();

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerRuta = findViewById(R.id.recyclerRuta);

        cargarBares();

        recyclerRuta.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new BarRutaAdapter(bares, (bar, position) -> {

            Intent intent = new Intent(Ruta.this, Ficha.class);

            intent.putExtra("position", position);
            intent.putExtra("nombre", bar.nombre);
            intent.putExtra("tapa", bar.tapa);
            intent.putExtra("descripcion", bar.descripcion);
            intent.putExtra("precio", bar.precio);
            intent.putExtra("resenado", bar.resenado);
            intent.putExtra("meGusta", bar.meGusta);

            fichaLauncher.launch(intent);
        });

        recyclerRuta.setAdapter(adapter);
    }

    private void crearCanalNotificaciones() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            CharSequence name = "Canal GastroVote";
            String description = "Notificaciones de la ruta de la tapa";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void pedirPermisoNotificaciones() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
    }

    private void lanzarNotificacion(String titulo, String texto, int notificationId) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.icono_gastrovote)
                .setContentTitle(titulo)
                .setContentText(texto)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(texto))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        try {
            notificationManager.notify(notificationId, builder.build());
        } catch (SecurityException ignored) {
        }
    }

    private void cargarBares() {

        String[] nombres = getResources().getStringArray(R.array.bar_nombres);
        String[] tapas = getResources().getStringArray(R.array.bar_tapas);
        String[] descripciones = getResources().getStringArray(R.array.bar_descripciones);
        String[] precios = getResources().getStringArray(R.array.bar_precios);

        SharedPreferences progreso = getSharedPreferences("ProgresoRuta", MODE_PRIVATE);

        for (int i = 0; i < nombres.length; i++) {

            Bar bar = new Bar(
                    nombres[i],
                    tapas[i],
                    descripciones[i],
                    precios[i]
            );

            bar.resenado = progreso.getBoolean("bar_" + i, false);
            bar.meGusta = progreso.getBoolean("favorito_" + i, false);

            bares.add(bar);
        }
    }
}
