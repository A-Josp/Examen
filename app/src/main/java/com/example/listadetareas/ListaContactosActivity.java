package com.example.listadetareas;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Activity que muestra la lista de contactos en un RecyclerView.
 * Se encarga de la conexión con Firestore para obtener los datos en tiempo real.
 * Implementa la interfaz OnItemClickListener para manejar las interacciones del usuario.
 */
public class ListaContactosActivity extends AppCompatActivity implements ContactoAdapter.OnItemClickListener {

    private static final String TAG = "ListaContactosActivity";

    private RecyclerView rvContactos;
    private ContactoAdapter contactoAdapter;
    private List<Contacto> listaContactos;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Iniciando la actividad.");

        try {
            setContentView(R.layout.activity_contact_list);
            Log.d(TAG, "onCreate: Layout establecido.");

            // Inicializar vistas del layout
            rvContactos = findViewById(R.id.rvContactos);
            View fabAddContact = findViewById(R.id.fabAddContact);

            // Verificar que las vistas existan. Un error aquí causaría un cierre inesperado.
            if (rvContactos == null) {
                Log.e(TAG, "onCreate: RecyclerView con id rvContactos no encontrado en el layout.");
                Toast.makeText(this, "Error: RecyclerView no encontrado.", Toast.LENGTH_LONG).show();
                return;
            }
            if (fabAddContact == null) {
                Log.e(TAG, "onCreate: FloatingActionButton con id fabAddContact no encontrado en el layout.");
                Toast.makeText(this, "Error: Botón para agregar no encontrado.", Toast.LENGTH_LONG).show();
                return;
            }

            // Inicializar Firebase
            db = FirebaseFirestore.getInstance();
            storage = FirebaseStorage.getInstance();
            Log.d(TAG, "onCreate: Instancias de Firebase obtenidas correctamente.");

            // Inicializar la lista y el adaptador
            listaContactos = new ArrayList<>();
            contactoAdapter = new ContactoAdapter(listaContactos, this);

            // Configurar el RecyclerView
            rvContactos.setLayoutManager(new LinearLayoutManager(this));
            rvContactos.setAdapter(contactoAdapter);
            Log.d(TAG, "onCreate: RecyclerView y adaptador configurados.");

            // Configurar el listener para el botón de añadir contacto
            fabAddContact.setOnClickListener(v -> {
                Log.d(TAG, "onClick: Botón de añadir contacto presionado.");
                // Lógica para ir a la actividad de crear un nuevo contacto
                Toast.makeText(this, "Añadir nuevo contacto", Toast.LENGTH_SHORT).show();
                // Opcional: Iniciar la actividad de creación de contacto
                // Intent intent = new Intent(this, ProveedorActivity.class);
                // startActivity(intent);
            });

            // Iniciar la carga de contactos desde Firestore
            cargarContactos();

        } catch (Exception e) {
            // Este catch genérico captura cualquier excepción durante la inicialización de la actividad.
            Log.e(TAG, "Error fatal durante la inicialización de la actividad", e);
            Toast.makeText(this, "Error fatal: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Carga y escucha los cambios en la colección 'contactos' de Firestore en tiempo real.
     */
    private void cargarContactos() {
        Log.d(TAG, "cargarContactos: Intentando cargar contactos de Firestore.");
        db.collection("contactos")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error al cargar contactos: " + error.getMessage(), error);
                        Toast.makeText(this, "Error al cargar contactos: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        Log.d(TAG, "Datos de Firestore recibidos. Procesando cambios...");
                        listaContactos.clear();
                        for (DocumentChange dc : value.getDocumentChanges()) {
                            try {
                                // Asegúrate de que la clase Contacto tiene un constructor público vacío.
                                Contacto contacto = dc.getDocument().toObject(Contacto.class);
                                contacto.setId(dc.getDocument().getId()); // Asignamos el ID del documento
                                listaContactos.add(contacto);
                            } catch (Exception e) {
                                // Captura errores de deserialización (ej. si falta el constructor vacío)
                                Log.e(TAG, "Error al convertir documento a objeto Contacto: " + e.getMessage(), e);
                                Toast.makeText(this, "Error de datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        }

                        // Ordenamos la lista localmente por nombre para una mejor visualización
                        Collections.sort(listaContactos, (c1, c2) -> c1.getNombre().compareToIgnoreCase(c2.getNombre()));

                        contactoAdapter.notifyDataSetChanged();
                        Log.d(TAG, "Lista de contactos actualizada. Total: " + listaContactos.size());
                    }
                });
    }

    // Métodos de la interfaz ContactoAdapter.OnItemClickListener

    @Override
    public void onPlayAudioClick(Contacto contacto) {
        if (contacto.getId() == null) {
            Log.e(TAG, "onPlayAudioClick: ID de contacto nulo.");
            Toast.makeText(this, "Error: Contacto no válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Lógica para reproducir el audio del contacto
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
                Log.d(TAG, "Reproduciendo audio desde URL: " + contacto.getAudioUrl());
            } catch (Exception e) {
                Log.e(TAG, "Error al reproducir el audio", e);
                Toast.makeText(this, "Error al reproducir el audio: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Log.d(TAG, "No hay URL de audio para este contacto.");
            Toast.makeText(this, "No hay audio para este contacto", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMapClick(Contacto contacto) {
        if (contacto.getId() == null) {
            Log.e(TAG, "onMapClick: ID de contacto nulo.");
            Toast.makeText(this, "Error: Contacto no válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Lógica para abrir Google Maps con la ubicación del contacto
        if (contacto.getLatitud() != 0.0 && contacto.getLongitud() != 0.0) {
            String uri = "geo:" + contacto.getLatitud() + "," + contacto.getLongitud() + "?q=" + contacto.getLatitud() + "," + contacto.getLongitud() + "(" + contacto.getNombre() + ")";
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Log.e(TAG, "onMapClick: Google Maps no está instalado.");
                Toast.makeText(this, "Google Maps no está instalado", Toast.LENGTH_SHORT).show();
            }
        } else {
            Log.d(TAG, "onMapClick: Latitud o longitud no disponible.");
            Toast.makeText(this, "Ubicación no disponible para este contacto", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDeleteClick(Contacto contacto) {
        if (contacto.getId() == null) {
            Log.e(TAG, "onDeleteClick: ID de contacto nulo.");
            Toast.makeText(this, "Error: Contacto no válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Diálogo de confirmación para eliminar
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Contacto")
                .setMessage("¿Estás seguro de que quieres eliminar este contacto?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    eliminarContacto(contacto);
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onUpdateClick(Contacto contacto) {
        if (contacto.getId() == null) {
            Log.e(TAG, "onUpdateClick: ID de contacto nulo.");
            Toast.makeText(this, "Error: Contacto no válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Lógica de actualización
        Toast.makeText(this, "Función de actualizar aún no implementada", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCallClick(Contacto contacto) {
        if (contacto.getId() == null) {
            Log.e(TAG, "onCallClick: ID de contacto nulo.");
            Toast.makeText(this, "Error: Contacto no válido.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Diálogo de confirmación para llamar
        new AlertDialog.Builder(this)
                .setTitle("Realizar Llamada")
                .setMessage("¿Deseas llamar a " + contacto.getNombre() + "?")
                .setPositiveButton("Llamar", (dialog, which) -> {
                    realizarLlamada(contacto.getTelefono());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Elimina el contacto de Firestore y sus archivos asociados en Storage.
     */
    private void eliminarContacto(Contacto contacto) {
        Log.d(TAG, "eliminarContacto: Intentando eliminar contacto con ID: " + contacto.getId());

        // Eliminar archivos de Firebase Storage si existen
        if (contacto.getFotoUrl() != null && !contacto.getFotoUrl().isEmpty()) {
            storage.getReferenceFromUrl(contacto.getFotoUrl()).delete()
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "eliminarContacto: Foto eliminada correctamente."))
                    .addOnFailureListener(e -> Log.e(TAG, "eliminarContacto: Error al eliminar foto", e));
        }
        if (contacto.getAudioUrl() != null && !contacto.getAudioUrl().isEmpty()) {
            storage.getReferenceFromUrl(contacto.getAudioUrl()).delete()
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "eliminarContacto: Audio eliminado correctamente."))
                    .addOnFailureListener(e -> Log.e(TAG, "eliminarContacto: Error al eliminar audio", e));
        }

        // Eliminar el documento de Firestore
        db.collection("contactos").document(contacto.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ListaContactosActivity.this, "Contacto eliminado correctamente", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "eliminarContacto: Documento de Firestore eliminado.");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ListaContactosActivity.this, "Error al eliminar contacto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "eliminarContacto: Error al eliminar el documento", e);
                });
    }

    /**
     * Inicia una llamada telefónica a un número específico.
     */
    private void realizarLlamada(String numero) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + numero));
        try {
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "realizarLlamada: Error al iniciar la actividad de llamada", e);
            Toast.makeText(this, "Error al intentar llamar: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        Log.d(TAG, "onDestroy: Actividad destruida.");
    }
}
