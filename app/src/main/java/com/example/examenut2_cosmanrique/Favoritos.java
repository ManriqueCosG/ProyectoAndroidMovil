package com.example.examenut2_cosmanrique;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examenut2_cosmanrique.database.GastroVoteRepositorio;
import com.example.examenut2_cosmanrique.database.clases.BarAdapter;

public class Favoritos extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerFavoritos;
    private TextView tvSinFavoritos;
    private GastroVoteRepositorio repositorio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favoritos);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerFavoritos = findViewById(R.id.recyclerFavoritos);
        tvSinFavoritos = findViewById(R.id.tvSinFavoritos);
        recyclerFavoritos.setLayoutManager(new LinearLayoutManager(this));

        repositorio = new GastroVoteRepositorio(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarFavoritos();
    }

    private void cargarFavoritos() {
        repositorio.obtenerBaresFavoritos(listaBares -> {
            if (listaBares == null || listaBares.isEmpty()) {
                recyclerFavoritos.setVisibility(View.GONE);
                tvSinFavoritos.setVisibility(View.VISIBLE);
            } else {
                recyclerFavoritos.setVisibility(View.VISIBLE);
                tvSinFavoritos.setVisibility(View.GONE);

                BarAdapter adaptador = new BarAdapter(listaBares, bar -> {
                    Intent intent = new Intent(Favoritos.this, Ficha.class);
                    intent.putExtra("barId", bar.barId);
                    intent.putExtra("nombre", bar.nombre);
                    intent.putExtra("tapa", bar.tapa);
                    intent.putExtra("descripcion", bar.descripcion);
                    intent.putExtra("precio", bar.precio);
                    intent.putExtra("resenado", bar.resenado);
                    intent.putExtra("favorito", bar.favorito);
                    startActivity(intent);
                });
                recyclerFavoritos.setAdapter(adaptador);
            }
        });
    }
}
