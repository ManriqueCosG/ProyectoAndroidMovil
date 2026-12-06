package com.example.examenut2_cosmanrique;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class BarRutaAdapter extends RecyclerView.Adapter<BarRutaAdapter.BarViewHolder> {

    public interface OnBarClickListener {
        void onBarClick(Bar bar, int position);
    }

    ArrayList<Bar> bares;
    OnBarClickListener listener;

    public BarRutaAdapter(ArrayList<Bar> bares) {
        this.bares = bares;
    }

    public BarRutaAdapter(ArrayList<Bar> bares, OnBarClickListener listener) {
        this.bares = bares;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bar_ruta, parent, false);
        return new BarViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull BarViewHolder holder, int position) {
        Bar barActual = bares.get(position);

        holder.txtNombreProducto.setText(barActual.nombre);
        holder.txtDescripcionProducto.setText(barActual.tapa);

        // MOSTRAR U OCULTAR CORAZÓN (ME GUSTA) Y CHECK (RESEÑADO)
        holder.btnFavorito.setVisibility(barActual.meGusta ? View.VISIBLE : View.GONE);
        holder.txtValoracionProducto.setVisibility(barActual.resenado ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBarClick(barActual, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bares.size();
    }

    public static class BarViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombreProducto;
        TextView txtDescripcionProducto;
        TextView btnFavorito;
        TextView txtValoracionProducto;

        public BarViewHolder(@NonNull View itemView) {
            super(itemView);

            txtNombreProducto = itemView.findViewById(R.id.txtNombreProducto);
            txtDescripcionProducto = itemView.findViewById(R.id.txtDescripcionProducto);
            btnFavorito = itemView.findViewById(R.id.btnFavorito);
            txtValoracionProducto = itemView.findViewById(R.id.txtValoracionProducto);
        }
    }
}
