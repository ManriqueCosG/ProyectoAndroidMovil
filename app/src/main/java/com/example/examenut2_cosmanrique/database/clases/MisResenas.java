package com.example.examenut2_cosmanrique.database.clases;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examenut2_cosmanrique.Nueva;
import com.example.examenut2_cosmanrique.R;
import com.example.examenut2_cosmanrique.database.GastroVoteRepositorio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MisResenas extends AppCompatActivity {

    private Toolbar toolbar;
    private Spinner spinnerBares;
    private RecyclerView recyclerMisResenas;
    private TextView tvSinResenas;

    private GastroVoteRepositorio repositorio;
    private List<Bar> listaBaresGlobal = new ArrayList<>();
    private Map<Integer, String> barNombresMap = new HashMap<>();

    private final ActivityResultLauncher<Intent> editarLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    cargarResenasSegunFiltro();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_resenas);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        spinnerBares = findViewById(R.id.spinnerBares);
        recyclerMisResenas = findViewById(R.id.recyclerMisResenas);
        tvSinResenas = findViewById(R.id.tvSinResenas);

        recyclerMisResenas.setLayoutManager(new LinearLayoutManager(this));

        repositorio = new GastroVoteRepositorio(this);

        cargarSpinnerBares();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarResenasSegunFiltro();
    }

    private void cargarSpinnerBares() {
        repositorio.obtenerBares(listaBares -> {
            listaBaresGlobal = listaBares;
            List<String> nombresSpinner = new ArrayList<>();
            nombresSpinner.add("Todos los bares");

            barNombresMap.clear();
            if (listaBares != null) {
                for (Bar b : listaBares) {
                    nombresSpinner.add(b.nombre);
                    barNombresMap.put(b.barId, b.nombre);
                }
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    MisResenas.this,
                    android.R.layout.simple_spinner_item,
                    nombresSpinner
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerBares.setAdapter(adapter);

            spinnerBares.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    cargarResenasSegunFiltro();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        });
    }

    private void cargarResenasSegunFiltro() {
        int posicion = spinnerBares.getSelectedItemPosition();

        if (posicion <= 0) {
            repositorio.obtenerTodasResenas(this::mostrarResenas);
        } else if (listaBaresGlobal != null && (posicion - 1) < listaBaresGlobal.size()) {
            int barId = listaBaresGlobal.get(posicion - 1).barId;
            repositorio.obtenerResenasDeBar(barId, this::mostrarResenas);
        }
    }

    private void mostrarResenas(List<Resena> resenas) {
        if (resenas == null || resenas.isEmpty()) {
            recyclerMisResenas.setVisibility(View.GONE);
            tvSinResenas.setVisibility(View.VISIBLE);
        } else {
            recyclerMisResenas.setVisibility(View.VISIBLE);
            tvSinResenas.setVisibility(View.GONE);

            ResenaAdapter adapter = new ResenaAdapter(resenas, barNombresMap, new ResenaAdapter.OnResenaActionListener() {
                @Override
                public void onEditar(Resena resena) {
                    Intent intent = new Intent(MisResenas.this, Nueva.class);
                    intent.putExtra("resenaId", resena.resenaId);
                    intent.putExtra("barId", resena.barId);
                    intent.putExtra("puntuacion", resena.puntuacion);
                    intent.putExtra("calidad", resena.calidad);
                    intent.putExtra("tamano", resena.tamano);
                    intent.putExtra("comentario", resena.comentario);
                    intent.putExtra("estudiante", resena.estudiante);
                    intent.putExtra("meGusta", resena.meGusta);
                    intent.putExtra("etiquetas", resena.etiquetas);
                    editarLauncher.launch(intent);
                }

                @Override
                public void onBorrar(Resena resena) {
                    confirmarBorrado(resena);
                }
            });

            recyclerMisResenas.setAdapter(adapter);
        }
    }

    private void confirmarBorrado(Resena resena) {
        new AlertDialog.Builder(this)
                .setTitle("¿Borrar reseña?")
                .setMessage("¿Estás seguro de que deseas eliminar esta reseña? Esta acción no se puede deshacer.")
                .setPositiveButton("Sí, borrar", (dialog, which) -> {
                    repositorio.eliminarResena(resena, () -> {
                        Toast.makeText(MisResenas.this, "Reseña eliminada", Toast.LENGTH_SHORT).show();
                        cargarResenasSegunFiltro();
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
