
package com.example.examenut2_cosmanrique;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class Inicio extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tv1;
    private TextView tvTitulo;
    private TextView tvProgreso;
    private TextView tvConexion;
    private ProgressBar progresoRuta;
    private Button btnVerRuta;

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
            Intent intent = new Intent(Inicio.this, Ruta.class);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        SharedPreferences preferences = getSharedPreferences("MisAjustes", MODE_PRIVATE);
        String nombre = preferences.getString("nombre_usuario", "Lucía");

        tv1.setText("¡Hola, " + nombre + "!");

        SharedPreferences progreso = getSharedPreferences("ProgresoRuta", MODE_PRIVATE);

        String[] nombres = getResources().getStringArray(R.array.bar_nombres);
        int totalBares = nombres.length;

        int baresCompletados = 0;

        for (int i = 0; i < totalBares; i++) {
            if (progreso.getBoolean("bar_" + i, false)) {
                baresCompletados++;
            }
        }

        tvProgreso.setText("Ruta: " + baresCompletados + " de " + totalBares + " bares");

        progresoRuta.setMax(totalBares);
        progresoRuta.setProgress(baresCompletados);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.opcion_ajustes) {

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

}
