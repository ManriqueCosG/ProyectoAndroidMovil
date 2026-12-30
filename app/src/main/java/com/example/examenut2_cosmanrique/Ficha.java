package com.example.examenut2_cosmanrique;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.examenut2_cosmanrique.database.BarConResenas;
import com.example.examenut2_cosmanrique.database.GastroVoteRepositorio;
import com.example.examenut2_cosmanrique.database.clases.Bar;
import com.example.examenut2_cosmanrique.database.clases.Resena;

public class Ficha extends AppCompatActivity {

    TextView tvNombre;
    TextView tvDescripcion;
    TextView tvPrecio;
    TextView tvValoracion;
    TextView tvResumen;
    TextView btnFavorito;

    Button btnLlamar;
    Button btnWeb;
    Button btnComoLlegar;
    Button btnCompartir;
    Button btnEscribirResena;

    int barId = -1;
    String tapaStr = "";
    String precioStr = "";
    String telefonoStr = "912345678";
    String webStr = "https://www.google.com";

    GastroVoteRepositorio repositorio;

    private final ActivityResultLauncher<Intent> resenaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    cargarDatosDesdeBD();
                    comprobarYNotificarRuta();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_ficha);

        repositorio = new GastroVoteRepositorio(this);

        tvNombre = findViewById(R.id.txtNombreProducto);
        tvDescripcion = findViewById(R.id.txtDescripcionProducto);
        tvPrecio = findViewById(R.id.txtPrecioProducto);
        tvValoracion = findViewById(R.id.txtValoracionProducto);
        tvResumen = findViewById(R.id.textView);
        btnFavorito = findViewById(R.id.btnFavorito);

        btnLlamar = findViewById(R.id.btnLlamar);
        btnWeb = findViewById(R.id.btnWeb);
        btnComoLlegar = findViewById(R.id.btnComoLlegar);
        btnCompartir = findViewById(R.id.btnCompartir);
        btnEscribirResena = findViewById(R.id.btnEscribirResena);

        barId = getIntent().getIntExtra("barId", -1);
        String nombreExtra = getIntent().getStringExtra("nombre");
        tapaStr = getIntent().getStringExtra("tapa");
        String descripcionExtra = getIntent().getStringExtra("descripcion");
        precioStr = getIntent().getStringExtra("precio");

        if (nombreExtra != null) tvNombre.setText(nombreExtra);
        if (descripcionExtra != null) tvDescripcion.setText(descripcionExtra);
        if (precioStr != null) tvPrecio.setText(precioStr);

        cargarDatosDesdeBD();

        btnLlamar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + (telefonoStr != null ? telefonoStr : "912345678")));

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No hay aplicación para realizar llamadas", Toast.LENGTH_SHORT).show();
            }
        });

        btnWeb.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(webStr != null ? webStr : "https://www.google.com"));

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No hay navegador web instalado", Toast.LENGTH_SHORT).show();
            }
        });

        btnComoLlegar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(tvNombre.getText().toString())));

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No hay aplicación de mapas instalada", Toast.LENGTH_SHORT).show();
            }
        });

        btnCompartir.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, "¡Echa un vistazo al bar " + tvNombre.getText() + "!");

            Intent chooser = Intent.createChooser(intent, "Compartir con...");

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(chooser);
            } else {
                Toast.makeText(this, "No hay aplicación para compartir", Toast.LENGTH_SHORT).show();
            }
        });

        btnEscribirResena.setOnClickListener(v -> {
            Intent intent = new Intent(Ficha.this, Nueva.class);
            intent.putExtra("barId", barId);
            intent.putExtra("tapa", tapaStr);
            intent.putExtra("precio", precioStr);
            resenaLauncher.launch(intent);
        });
    }

    private void cargarDatosDesdeBD() {
        if (barId == -1) return;

        repositorio.obtenerBarConResenasPorId(barId, barConResenas -> {
            if (barConResenas != null && barConResenas.bar != null) {
                Bar bar = barConResenas.bar;
                tvNombre.setText(bar.nombre);
                tvDescripcion.setText(bar.descripcion);
                tvPrecio.setText(bar.precio);
                if (bar.telefono != null && !bar.telefono.isEmpty()) telefonoStr = bar.telefono;
                if (bar.web != null && !bar.web.isEmpty()) webStr = bar.web;

                btnFavorito.setText(bar.favorito ? "♥" : "♡");

                repositorio.obtenerPuntuacionMedia(barId, media -> {
                    if (media != null && media > 0) {
                        tvValoracion.setText(String.format(java.util.Locale.getDefault(), "★ %.1f", media));
                    } else {
                        tvValoracion.setText("Sin valorar");
                    }
                });

                if (barConResenas.resenas != null && !barConResenas.resenas.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault());

                    for (int i = 0; i < barConResenas.resenas.size(); i++) {
                        Resena r = barConResenas.resenas.get(i);
                        sb.append("Reseña ").append(i + 1).append("\n");
                        sb.append(" Puntuación: ").append(r.puntuacion).append("/5\n");
                        sb.append(" Calidad: ").append(r.calidad).append("/10\n");

                        if (r.tamano != null && !r.tamano.isEmpty()) {
                            sb.append(" Tamaño: ").append(r.tamano).append("\n");
                        }
                        if (r.precioFinal > 0) {
                            sb.append(String.format(java.util.Locale.getDefault(), " Precio final: %.2f €\n", r.precioFinal));
                        }
                        sb.append(" Estudiante: ").append(r.estudiante ? "Sí (10% desc.)" : "No").append("\n");
                        sb.append("️ Me gusta: ").append(r.meGusta ? "Sí" : "No").append("\n");

                        if (r.etiquetas != null && !r.etiquetas.isEmpty()) {
                            sb.append(" Etiquetas: ").append(r.etiquetas).append("\n");
                        }

                        sb.append(" Comentario: ").append(r.comentario != null ? r.comentario : "Sin comentario").append("\n");

                        if (r.fecha > 0) {
                            sb.append(" Fecha: ").append(sdf.format(new java.util.Date(r.fecha))).append("\n");
                        }

                        sb.append("----------------------------\n");
                    }
                    tvResumen.setText(sb.toString().trim());
                } else {
                    tvResumen.setText("Aún no hay reseñas para este bar.");
                }
            }
        });
    }

    private void comprobarYNotificarRuta() {
        SharedPreferences preferences = getSharedPreferences("MisAjustes", MODE_PRIVATE);
        boolean notifActivadas = preferences.getBoolean("notificaciones", true);
        if (!notifActivadas) return;

        repositorio.obtenerBares(listaBares -> {
            repositorio.contarBaresResenados(contadorResenados -> {
                int total = listaBares.size();
                lanzarNotificacion("¡Reseña publicada!", "Llevas " + contadorResenados + " de " + total + " bares", 1);
                if (contadorResenados == total && total > 0) {
                    lanzarNotificacion("¡Ruta completada!", "¡Enhorabuena! Has completado todos los bares de la ruta.", 2);
                }
            });
        });
    }

    private void lanzarNotificacion(String titulo, String texto, int notificationId) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "canal_gastrovote")
                .setSmallIcon(R.drawable.icono_gastrovote)
                .setContentTitle(titulo)
                .setContentText(texto)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(texto))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        try {
            notificationManager.notify(notificationId, builder.build());
        } catch (SecurityException ignored) {}
    }
}
