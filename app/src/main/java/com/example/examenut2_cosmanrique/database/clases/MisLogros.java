package com.example.examenut2_cosmanrique.database.clases;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examenut2_cosmanrique.R;
import com.example.examenut2_cosmanrique.database.GastroVoteRepositorio;

public class MisLogros extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerLogros;
    private GastroVoteRepositorio repositorio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_logros);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerLogros = findViewById(R.id.recyclerLogros);
        recyclerLogros.setLayoutManager(new GridLayoutManager(this, 2));

        repositorio = new GastroVoteRepositorio(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarLogros();
    }

    private void cargarLogros() {
        repositorio.obtenerLogros(listaLogros -> {
            LogroAdapter adapter = new LogroAdapter(listaLogros);
            recyclerLogros.setAdapter(adapter);
        });
    }
}
