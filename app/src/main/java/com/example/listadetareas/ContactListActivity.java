package com.example.listadetareas;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class ContactListActivity extends AppCompatActivity implements ContactoAdapter.OnItemClickListener {

    private RecyclerView rvContactos;
    private ContactoAdapter adapter;
    private List<Contacto> contactosList;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_list);

        // Se usa el ID correcto 'rvContactos' que está en el layout XML
        rvContactos = findViewById(R.id.rvContactos);
        rvContactos.setLayoutManager(new LinearLayoutManager(this));
        contactosList = new ArrayList<>();
        // Se asegura que el objeto anónimo implemente todos los métodos de la interfaz
        adapter = new ContactoAdapter(contactosList, this);
        rvContactos.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        // Configurar el FloatingActionButton para agregar contactos
        View fabAddContact = findViewById(R.id.fabAddContact);
        fabAddContact.setOnClickListener(v -> {
            // Aquí puedes lanzar la actividad para crear un nuevo contacto
            Toast.makeText(this, "Añadir nuevo contacto", Toast.LENGTH_SHORT).show();
        });

        cargarContactos();
    }

    private void cargarContactos() {
        db.collection("contactos").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    contactosList.clear();
                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        Contacto contacto = document.toObject(Contacto.class);
                        if (contacto != null) {
                            contacto.setId(document.getId());
                            contactosList.add(contacto);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar contactos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onDeleteClick(Contacto contacto) {
        // Mostrar diálogo de confirmación para eliminar
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Contacto")
                .setMessage("¿Estás seguro de que quieres eliminar este contacto?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    eliminarContacto(contacto);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void eliminarContacto(Contacto contacto) {
        // Eliminar archivos de Firebase Storage si existen
        if (contacto.getFotoUrl() != null && !contacto.getFotoUrl().isEmpty()) {
            StorageReference fotoRef = storage.getReferenceFromUrl(contacto.getFotoUrl());
            fotoRef.delete();
        }
        if (contacto.getAudioUrl() != null && !contacto.getAudioUrl().isEmpty()) {
            StorageReference audioRef = storage.getReferenceFromUrl(contacto.getAudioUrl());
            audioRef.delete();
        }

        // Eliminar el documento de Firestore
        db.collection("contactos").document(contacto.getId()).delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Contacto eliminado correctamente", Toast.LENGTH_SHORT).show();
                    cargarContactos(); // Volver a cargar la lista
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al eliminar contacto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onUpdateClick(Contacto contacto) {
        // Implementar la lógica para actualizar el contacto
        // Esto podría abrir una nueva actividad o un diálogo para editar
        Toast.makeText(this, "Función de actualizar aún no implementada", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCallClick(Contacto contacto) {
        // Mostrar diálogo de confirmación para llamar
        new AlertDialog.Builder(this)
                .setTitle("Realizar Llamada")
                .setMessage("¿Deseas llamar a " + contacto.getNombre() + "?")
                .setPositiveButton("Llamar", (dialog, which) -> {
                    realizarLlamada(contacto.getTelefono());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void realizarLlamada(String numero) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + numero));
        startActivity(intent);
    }

    @Override
    public void onMapClick(Contacto contacto) {
        // Abrir Google Maps con la ubicación
        if (contacto.getLatitud() != 0.0 && contacto.getLongitud() != 0.0) {
            String uri = "geo:" + contacto.getLatitud() + "," + contacto.getLongitud() + "?q=" + contacto.getLatitud() + "," + contacto.getLongitud() + "(" + contacto.getNombre() + ")";
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Toast.makeText(this, "No se encontró una aplicación de mapas", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Ubicación no disponible para este contacto", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPlayAudioClick(Contacto contacto) {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (contacto.getAudioUrl() != null && !contacto.getAudioUrl().isEmpty()) {
            mediaPlayer = new MediaPlayer();
            try {
                mediaPlayer.setDataSource(contacto.getAudioUrl());
                mediaPlayer.prepareAsync();
                mediaPlayer.setOnPreparedListener(mp -> mp.start());
                mediaPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    mediaPlayer = null;
                });
            } catch (Exception e) {
                Toast.makeText(this, "Error al reproducir el audio: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "No hay audio para reproducir", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}