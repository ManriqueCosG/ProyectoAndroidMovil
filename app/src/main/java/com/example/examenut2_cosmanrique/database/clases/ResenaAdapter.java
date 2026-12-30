package com.example.examenut2_cosmanrique.database.clases;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examenut2_cosmanrique.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ResenaAdapter extends RecyclerView.Adapter<ResenaAdapter.ResenaViewHolder> {

    public interface OnResenaActionListener {
        void onEditar(Resena resena);
        void onBorrar(Resena resena);
    }

    private List<Resena> listaResenas;
    private Map<Integer, String> barNombresMap;
    private OnResenaActionListener listener;

    public ResenaAdapter(List<Resena> listaResenas, Map<Integer, String> barNombresMap, OnResenaActionListener listener) {
        this.listaResenas = listaResenas;
        this.barNombresMap = barNombresMap;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ResenaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resena, parent, false);
        return new ResenaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ResenaViewHolder holder, int position) {
        Resena r = listaResenas.get(position);

        String nombreBar = barNombresMap.containsKey(r.barId) ? barNombresMap.get(r.barId) : "Bar #" + r.barId;
        holder.txtNombreBar.setText(nombreBar);

        holder.txtPuntuacion.setText("★ " + r.puntuacion + "/5");

        String detalles = "";
        if (r.tamano != null && !r.tamano.isEmpty()) {
            detalles += "Tamaño: " + r.tamano;
        }
        if (r.precioFinal > 0) {
            if (!detalles.isEmpty()) detalles += " | ";
            detalles += String.format(Locale.getDefault(), "Precio: %.2f €", r.precioFinal);
        }
        if (r.etiquetas != null && !r.etiquetas.isEmpty()) {
            if (!detalles.isEmpty()) detalles += "\n";
            detalles += "Etiquetas: " + r.etiquetas;
        }
        holder.txtDetalles.setText(detalles);

        holder.txtComentario.setText(r.comentario != null ? r.comentario : "");

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String fechaTexto = r.fecha > 0 ? sdf.format(new Date(r.fecha)) : "";
        holder.txtFecha.setText(fechaTexto);

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                mostrarMenuOpciones(v, r);
            }
            return true;
        });
    }

    private void mostrarMenuOpciones(View view, Resena resena) {
        androidx.appcompat.widget.PopupMenu popup = new androidx.appcompat.widget.PopupMenu(view.getContext(), view);
        popup.getMenu().add("Editar reseña");
        popup.getMenu().add("Borrar reseña");

        popup.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Editar reseña")) {
                if (listener != null) listener.onEditar(resena);
                return true;
            } else if (item.getTitle().equals("Borrar reseña")) {
                if (listener != null) listener.onBorrar(resena);
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return listaResenas != null ? listaResenas.size() : 0;
    }

    public static class ResenaViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombreBar, txtPuntuacion, txtDetalles, txtComentario, txtFecha;

        public ResenaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombreBar = itemView.findViewById(R.id.txtNombreBarResena);
            txtPuntuacion = itemView.findViewById(R.id.txtPuntuacionResena);
            txtDetalles = itemView.findViewById(R.id.txtDetallesResena);
            txtComentario = itemView.findViewById(R.id.txtComentarioResena);
            txtFecha = itemView.findViewById(R.id.txtFechaResena);
        }
    }
}
