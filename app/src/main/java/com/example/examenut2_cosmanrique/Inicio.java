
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

        // CARGAR EL XML DE LA VISTA
        setContentView(R.layout.activity_inicio);

        // CONFIGURAR TOOLBAR
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // RECUPERAR ELEMENTOS DEL XML
        tv1 = findViewById(R.id.tv1);
        tvTitulo = findViewById(R.id.tvTitulo);
        tvProgreso = findViewById(R.id.tvProgreso);
        tvConexion = findViewById(R.id.tvConexion);

        progresoRuta = findViewById(R.id.progresoRuta);

        btnVerRuta = findViewById(R.id.btnVerRuta);

        // EVENTO DEL BOTÓN VER RUTA
        btnVerRuta.setOnClickListener(v -> {
            Intent intent = new Intent(Inicio.this, Ruta.class);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        // LEER EL NOMBRE GUARDADO EN SHAREDPREFERENCES
        SharedPreferences preferences = getSharedPreferences("MisAjustes", MODE_PRIVATE);
        String nombre = preferences.getString("nombre_usuario", "Lucía");

        tv1.setText("¡Hola, " + nombre + "!");

        // RECUPERAR EL PROGRESO DE LA RUTA
        SharedPreferences progreso = getSharedPreferences("ProgresoRuta", MODE_PRIVATE);

        // OBTENER EL NUMERO TOTAL DE BARES
        String[] nombres = getResources().getStringArray(R.array.bar_nombres);
        int totalBares = nombres.length;

        // CONTAR LOS BARES RESEÑADOS
        int baresCompletados = 0;

        for (int i = 0; i < totalBares; i++) {
            if (progreso.getBoolean("bar_" + i, false)) {
                baresCompletados++;
            }
        }

        // ACTUALIZAR EL TEXTO DEL PROGRESO
        tvProgreso.setText("Ruta: " + baresCompletados + " de " + totalBares + " bares");

        // ACTUALIZAR LA BARRA DE PROGRESO
        progresoRuta.setMax(totalBares);
        progresoRuta.setProgress(baresCompletados);
    }

    // CREAR EL MENU DE LA TOOLBAR
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_principal, menu);
        return true;
    }

    // CONTROLAR LAS OPCIONES DEL MENU
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.opcion_ajustes) {

            // NAVEGAR A LA ACTIVIDAD AJUSTES
            Intent intent = new Intent(Inicio.this, Ajustes.class);
            startActivity(intent);
            return true;

        } else if (id == R.id.opcion_acerca) {

            // MOSTRAR DIALOGO DE INFORMACION CON ALERTDIALOG
            new AlertDialog.Builder(this)
                    .setTitle("Acerca de GastroVote")
                    .setMessage("Aplicación: GastroVote\nVersión: 1.0.0\nDesarrollador: Cos Manrique")
                    .setIcon(R.drawable.icono_gastrovote)
                    .setPositiveButton("Aceptar", null)
                    .show();

            return true;

        } else if (id == R.id.opcion_compartir) {

            // INTENT IMPLICITO PARA COMPARTIR
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, "¡Descubre la app GastroVote y disfruta de la ruta de la tapa!");
            startActivity(Intent.createChooser(intent, "Compartir GastroVote con..."));

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
