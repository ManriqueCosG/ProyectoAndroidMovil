package com.example.examenut2_cosmanrique.database.clases;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examenut2_cosmanrique.Ficha;
import com.example.examenut2_cosmanrique.R;
import com.example.examenut2_cosmanrique.database.GastroVoteRepositorio;

public class RutaR extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GastroVoteRepositorio repositorio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ruta_r);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.my_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        repositorio = new GastroVoteRepositorio(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarListaBares();
    }

    private void cargarListaBares() {
        repositorio.obtenerBares(listaBares -> {
            BarAdapter adaptador = new BarAdapter(listaBares, bar -> {
                Intent intent = new Intent(RutaR.this, Ficha.class);
                intent.putExtra("barId", bar.barId);
                intent.putExtra("nombre", bar.nombre);
                intent.putExtra("tapa", bar.tapa);
                intent.putExtra("descripcion", bar.descripcion);
                intent.putExtra("precio", bar.precio);
                intent.putExtra("resenado", bar.resenado);
                intent.putExtra("favorito", bar.favorito);
                startActivity(intent);
            });
            recyclerView.setAdapter(adaptador);
        });
    }
}
