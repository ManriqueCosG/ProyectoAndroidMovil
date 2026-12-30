package com.example.examenut2_cosmanrique.database.clases;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.example.examenut2_cosmanrique.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LogroAdapter extends RecyclerView.Adapter<LogroAdapter.LogroViewHolder> {

    private List<Logro> listaLogros;

    public LogroAdapter(List<Logro> listaLogros) {
        this.listaLogros = listaLogros;
    }

    @NonNull
    @Override
    public LogroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_logro, parent, false);
        return new LogroViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull LogroViewHolder holder, int position) {
        Logro logro = listaLogros.get(position);

        holder.txtNombre.setText(logro.nombre);
        holder.txtDescripcion.setText(logro.descripcion);

        if (logro.conseguido) {
            holder.cardLogro.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.fondo_tarjeta));
            holder.txtIcono.setText("🏆");
            holder.txtIcono.setAlpha(1.0f);
            holder.txtNombre.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.color_principal));

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            String fechaTexto = logro.fecha > 0 ? sdf.format(new Date(logro.fecha)) : "";
            holder.txtFecha.setText("Conseguido: " + fechaTexto);
            holder.txtFecha.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.texto_principal));
        } else {
            holder.cardLogro.setCardBackgroundColor(Color.parseColor("#E2DDD8"));
            holder.txtIcono.setText("🔒");
            holder.txtIcono.setAlpha(0.4f);
            holder.txtNombre.setTextColor(Color.parseColor("#888888"));
            holder.txtFecha.setText("Pendiente");
            holder.txtFecha.setTextColor(Color.parseColor("#888888"));
        }
    }

    @Override
    public int getItemCount() {
        return listaLogros != null ? listaLogros.size() : 0;
    }

    public static class LogroViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView cardLogro;
        TextView txtIcono, txtNombre, txtDescripcion, txtFecha;

        public LogroViewHolder(@NonNull View itemView) {
            super(itemView);
            cardLogro = itemView.findViewById(R.id.cardLogro);
            txtIcono = itemView.findViewById(R.id.txtIconoLogro);
            txtNombre = itemView.findViewById(R.id.txtNombreLogro);
            txtDescripcion = itemView.findViewById(R.id.txtDescripcionLogro);
            txtFecha = itemView.findViewById(R.id.txtFechaLogro);
        }
    }
}
