package com.example.listadetareas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import java.util.List;

public class ContactoAdapter extends RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder> {

    private List<Contacto> contactoList;
    private OnItemClickListener listener;

    public ContactoAdapter(List<Contacto> contactoList, OnItemClickListener listener) {
        this.contactoList = contactoList;
        this.listener = listener;
    }

    // Interfaz para manejar clics en los elementos de la lista
    public interface OnItemClickListener {
        void onDeleteClick(Contacto contacto);
        void onUpdateClick(Contacto contacto);
        void onCallClick(Contacto contacto);
        void onMapClick(Contacto contacto);
        void onPlayAudioClick(Contacto contacto);
    }

    @NonNull
    @Override
    public ContactoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contacto, parent, false);
        return new ContactoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactoViewHolder holder, int position) {
        Contacto contacto = contactoList.get(position);
        holder.tvNombre.setText(contacto.getNombre());
        holder.tvTelefono.setText(contacto.getTelefono());
        holder.tvNotaUbicacion.setText(contacto.getNotaUbicacion());

        // Cargar imagen con Glide
        if (contacto.getFotoUrl() != null && !contacto.getFotoUrl().isEmpty()) {
            Glide.with(holder.ivFoto.getContext())
                    .load(contacto.getFotoUrl())
                    .apply(RequestOptions.circleCropTransform())
                    .into(holder.ivFoto);
        } else {
            // Si no hay foto, usar un placeholder
            holder.ivFoto.setImageResource(R.drawable.ic_launcher_background);
        }

        // Configurar listeners para los botones
        holder.btnEliminar.setOnClickListener(v -> listener.onDeleteClick(contacto));
        holder.btnActualizar.setOnClickListener(v -> listener.onUpdateClick(contacto));
        holder.btnLlamar.setOnClickListener(v -> listener.onCallClick(contacto));
        holder.btnUbicacionMapa.setOnClickListener(v -> listener.onMapClick(contacto));
        holder.btnReproducirAudio.setOnClickListener(v -> listener.onPlayAudioClick(contacto));
    }

    @Override
    public int getItemCount() {
        return contactoList.size();
    }

    public class ContactoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFoto;
        TextView tvNombre;
        TextView tvTelefono;
        TextView tvNotaUbicacion;
        ImageButton btnEliminar;
        ImageButton btnActualizar;
        ImageButton btnLlamar;
        ImageButton btnUbicacionMapa;
        ImageButton btnReproducirAudio;

        public ContactoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFoto = itemView.findViewById(R.id.ivFoto);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvTelefono = itemView.findViewById(R.id.tvTelefono);
            tvNotaUbicacion = itemView.findViewById(R.id.tvNotaUbicacion);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            btnActualizar = itemView.findViewById(R.id.btnActualizar);
            btnLlamar = itemView.findViewById(R.id.btnLlamar);
            btnUbicacionMapa = itemView.findViewById(R.id.btnUbicacionMapa);
            btnReproducirAudio = itemView.findViewById(R.id.btnReproducirAudio);
        }
    }
}

