package com.example.listadetareas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    // Lista de tareas que se mostrarán
    private List<Tarea> listaTareas;

    // Interface para manejar los eventos de clic en los elementos
    private OnItemClickListener listener;

    // Interface para los clics
    public interface OnItemClickListener {
        void onCheckClick(Tarea tarea, boolean isChecked);
        void onDeleteClick(Tarea tarea);
    }

    // Constructor del adaptador
    public TareaAdapter(List<Tarea> listaTareas, OnItemClickListener listener) {
        this.listaTareas = listaTareas;
        this.listener = listener;
    }

    // Crea nuevos ViewHolder
    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Infla el layout del item de tarea
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    // Asigna los datos a cada elemento de la lista
    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tareaActual = listaTareas.get(position);
        holder.tvTituloTarea.setText(tareaActual.getTitulo());
        holder.cbTareaCompletada.setChecked(tareaActual.isCompletada());

        // Manejar el clic en el CheckBox para marcar/desmarcar
        holder.cbTareaCompletada.setOnClickListener(v -> {
            boolean isChecked = ((CheckBox) v).isChecked();
            if (listener != null) {
                listener.onCheckClick(tareaActual, isChecked);
            }
        });

        // Manejar el clic en el botón de eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(tareaActual);
            }
        });
    }

    // Devuelve el número de elementos en la lista
    @Override
    public int getItemCount() {
        return listaTareas.size();
    }

    // Clase interna ViewHolder que contiene las vistas del layout item_tarea.xml
    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        public TextView tvTituloTarea;
        public CheckBox cbTareaCompletada;
        public ImageButton btnEliminar;

        public TareaViewHolder(View itemView) {
            super(itemView);
            tvTituloTarea = itemView.findViewById(R.id.tvTituloTarea);
            cbTareaCompletada = itemView.findViewById(R.id.cbTareaCompletada);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}
