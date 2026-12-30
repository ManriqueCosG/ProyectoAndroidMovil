package com.example.examenut2_cosmanrique.database.clases;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.examenut2_cosmanrique.R;

import java.util.List;

public class BarAdapter extends RecyclerView.Adapter<BarAdapter.ViewHolder> {

    public interface OnBarClickListener {
        void onBarClick(Bar bar);
    }

    private List<Bar> localDataSet;
    private OnBarClickListener listener;

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre;
        TextView tvTapa;
        TextView btnFavorito;
        TextView txtValoracionProducto;

        public ViewHolder(View view) {
            super(view);

            tvNombre = view.findViewById(R.id.txtNombreProducto);
            tvTapa = view.findViewById(R.id.txtDescripcionProducto);
            btnFavorito = view.findViewById(R.id.btnFavorito);
            txtValoracionProducto = view.findViewById(R.id.txtValoracionProducto);
        }
    }

    public BarAdapter(List<Bar> dataSet) {
        localDataSet = dataSet;
    }

    public BarAdapter(List<Bar> dataSet, OnBarClickListener listener) {
        localDataSet = dataSet;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {

        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.item_bar_ruta, viewGroup, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {

        Bar bar = localDataSet.get(position);

        viewHolder.tvNombre.setText(bar.getNombre());
        viewHolder.tvTapa.setText(bar.getTapa());

        viewHolder.btnFavorito.setVisibility(bar.favorito ? View.VISIBLE : View.GONE);
        viewHolder.txtValoracionProducto.setVisibility(bar.resenado ? View.VISIBLE : View.GONE);

        viewHolder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBarClick(bar);
            }
        });
    }

    @Override
    public int getItemCount() {
        return localDataSet.size();
    }
}
