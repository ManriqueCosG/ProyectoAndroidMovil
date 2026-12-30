
package com.example.examenut2_cosmanrique;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.Context;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.examenut2_cosmanrique.database.GastroVoteRepositorio;
import com.example.examenut2_cosmanrique.database.clases.Bar;
import com.example.examenut2_cosmanrique.database.clases.RutaR;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;

public class Inicio extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tv1;
    private TextView tvTitulo;
    private TextView tvProgreso;
    private TextView tvConexion;
    private ProgressBar progresoRuta;
    private Button btnVerRuta;

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    private GastroVoteRepositorio repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_inicio);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tv1 = findViewById(R.id.tv1);
        tvTitulo = findViewById(R.id.tvTitulo);
        tvProgreso = findViewById(R.id.tvProgreso);
        tvConexion = findViewById(R.id.tvConexion);

        progresoRuta = findViewById(R.id.progresoRuta);

        btnVerRuta = findViewById(R.id.btnVerRuta);

        btnVerRuta.setOnClickListener(v -> {
            Intent intent = new Intent(Inicio.this, RutaR.class);
            startActivity(intent);
        });

        connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        repo = new GastroVoteRepositorio(this);

        crearCanalNotificaciones();
        pedirPermisoNotificaciones();

        Constraints constraints = new Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build();

        PeriodicWorkRequest recordatorioWork =
                new PeriodicWorkRequest.Builder(RecordatorioWorker.class, 1, TimeUnit.DAYS)
                        .setConstraints(constraints)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "RecordatorioRuta",
                ExistingPeriodicWorkPolicy.KEEP,
                recordatorioWork
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        comprobarConexion();
        registrarCambiosConexion();

        SharedPreferences preferences = getSharedPreferences("MisAjustes", MODE_PRIVATE);
        String nombre = preferences.getString("nombre_usuario", "Lucía");

        tv1.setText("¡Hola, " + nombre + "!");

        repo.inicializarBaseDeDatosSiVacia(this, () -> {
            repo.contarBaresResenados(baresCompletados -> {
                repo.obtenerBares(listaBares -> {
                    int totalBares = listaBares.size();
                    tvProgreso.setText("Ruta: " + baresCompletados + " de " + totalBares + " bares");
                    progresoRuta.setMax(totalBares);
                    progresoRuta.setProgress(baresCompletados);
                });
            });
        });
    }



    private void comprobarConexion() {

        Network network = connectivityManager.getActiveNetwork();

        if (network != null) {

            NetworkCapabilities capabilities =
                    connectivityManager.getNetworkCapabilities(network);

            if (capabilities != null &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {

                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {

                    tvConexion.setText("● Conectado por Wi-Fi");
                    tvConexion.setTextColor(Color.parseColor("#388E3C"));

                } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {

                    tvConexion.setText("● Conectado por datos móviles");
                    tvConexion.setTextColor(Color.parseColor("#388E3C"));

                } else {

                    tvConexion.setText("● Conectado a otra red");
                    tvConexion.setTextColor(Color.parseColor("#388E3C"));
                }

            } else {

                tvConexion.setText("● Sin conexión: la web del bar no estará disponible");
                tvConexion.setTextColor(Color.RED);
            }

        } else {

            tvConexion.setText("● Sin conexión: la web del bar no estará disponible");
            tvConexion.setTextColor(Color.RED);
        }
    }

    private void registrarCambiosConexion() {

        if (networkCallback != null) {
            return;
        }

        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();

        networkCallback = new ConnectivityManager.NetworkCallback() {

            @Override
            public void onAvailable(Network network) {
                runOnUiThread(() -> comprobarConexion());
            }

            @Override
            public void onLost(Network network) {
                runOnUiThread(() -> comprobarConexion());
            }

            @Override
            public void onCapabilitiesChanged(Network network,
                                              NetworkCapabilities capabilities) {
                runOnUiThread(() -> comprobarConexion());
            }
        };

        connectivityManager.registerNetworkCallback(request, networkCallback);
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (connectivityManager != null && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
            networkCallback = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.opcion_mis_resenas) {
            Intent intent = new Intent(Inicio.this, com.example.examenut2_cosmanrique.database.clases.MisResenas.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.opcion_favoritos) {
            Intent intent = new Intent(Inicio.this, Favoritos.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.opcion_logros) {
            Intent intent = new Intent(Inicio.this, com.example.examenut2_cosmanrique.database.clases.MisLogros.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.opcion_ajustes) {

            Intent intent = new Intent(Inicio.this, Ajustes.class);
            startActivity(intent);
            return true;


        } else if (id == R.id.opcion_acerca) {

            new AlertDialog.Builder(this)
                    .setTitle("Acerca de GastroVote")
                    .setMessage("Aplicación: GastroVote\nVersión: 1.0.0\nDesarrollador: Cos Manrique")
                    .setIcon(R.drawable.icono_gastrovote)
                    .setPositiveButton("Aceptar", null)
                    .show();

            return true;

        } else if (id == R.id.opcion_compartir) {

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, "¡Descubre la app GastroVote y disfruta de la ruta de la tapa!");
            startActivity(Intent.createChooser(intent, "Compartir GastroVote con..."));

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void crearCanalNotificaciones() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            CharSequence name = "Canal GastroVote";
            String description = "Notificaciones de la ruta de la tapa";
            int importance = android.app.NotificationManager.IMPORTANCE_HIGH;

            android.app.NotificationChannel channel = new android.app.NotificationChannel("canal_gastrovote", name, importance);
            channel.setDescription(description);

            android.app.NotificationManager notificationManager = getSystemService(android.app.NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void pedirPermisoNotificaciones() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
    }
}
