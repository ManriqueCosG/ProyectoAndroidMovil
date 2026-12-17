package com.example.examenut2_cosmanrique.database.clases;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.examenut2_cosmanrique.R;

import java.util.List;

public class BarAdapter extends RecyclerView.Adapter<BarAdapter.ViewHolder> {

    private List<Bar> localDataSet;

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre;
        TextView tvTapa;

        public ViewHolder(View view) {
            super(view);

            tvNombre = view.findViewById(R.id.txtNombreProducto);
            tvTapa = view.findViewById(R.id.txtDescripcionProducto);
        }
    }

    public BarAdapter(List<Bar> dataSet) {
        localDataSet = dataSet;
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
    }

    @Override
    public int getItemCount() {
        return localDataSet.size();
    }
}