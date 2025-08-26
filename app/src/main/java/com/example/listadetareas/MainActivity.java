package com.example.listadetareas;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    // Constantes para los códigos de solicitud
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int RECORD_AUDIO_REQUEST = 2;
    private static final int LOCATION_PERMISSION_REQUEST = 3;

    // Referencias a los elementos del layout
    private ImageView ivFotoContacto;
    private EditText etNombre, etTelefono, etNota;
    private Button btnSeleccionarFoto, btnGrabarAudio, btnUbicacion, btnGuardar, btnVerLista;

    // Clientes de Firebase
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private FusedLocationProviderClient fusedLocationClient;

    // URIs para la foto y el audio
    private Uri fotoUri;
    private Uri audioUri;
    private double latitud, longitud;

    // Variables para la grabación de audio
    private MediaRecorder mediaRecorder;
    private boolean isRecording = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar las vistas
        ivFotoContacto = findViewById(R.id.ivFotoContacto);
        etNombre = findViewById(R.id.etNombre);
        etTelefono = findViewById(R.id.etTelefono);
        etNota = findViewById(R.id.etNota);
        btnSeleccionarFoto = findViewById(R.id.btnSeleccionarFoto);
        btnGrabarAudio = findViewById(R.id.btnGrabarAudio);
        btnUbicacion = findViewById(R.id.btnUbicacion);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVerLista = findViewById(R.id.btnVerLista);

        // Inicializar Firebase y el cliente de ubicación
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Configurar los clics de los botones
        btnSeleccionarFoto.setOnClickListener(v -> seleccionarFoto());
        btnGrabarAudio.setOnClickListener(v -> grabarAudio());
        btnUbicacion.setOnClickListener(v -> obtenerUbicacion());
        btnGuardar.setOnClickListener(v -> guardarContacto());
        btnVerLista.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ContactListActivity.class);
            startActivity(intent);
        });
    }

    // Método para abrir la galería y seleccionar una foto
    private void seleccionarFoto() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    // Método para iniciar o detener la grabación de audio
    private void grabarAudio() {
        if (!isRecording) {
            // Iniciar la grabación
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_REQUEST);
                return;
            }
            startRecording();
        } else {
            // Detener la grabación
            stopRecording();
        }
    }

    private void startRecording() {
        String fileName = UUID.randomUUID().toString() + ".3gp";
        File audioFile = new File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), fileName);
        audioUri = Uri.fromFile(audioFile);

        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        mediaRecorder.setOutputFile(audioFile.getAbsolutePath());

        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;
            btnGrabarAudio.setText("Detener Grabación");
            Toast.makeText(this, "Grabando...", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Error al iniciar la grabación", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;
            isRecording = false;
            btnGrabarAudio.setText("Grabar Audio");
            Toast.makeText(this, "Grabación finalizada", Toast.LENGTH_SHORT).show();
        }
    }

    // Método para obtener la ubicación GPS (requiere permisos)
    private void obtenerUbicacion() {
        // Verificar permisos de ubicación
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
        } else {
            obtenerUltimaUbicacion();
        }
    }

    // Obtener la última ubicación conocida
    private void obtenerUltimaUbicacion() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permisos de ubicación no concedidos.", Toast.LENGTH_SHORT).show();
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                latitud = location.getLatitude();
                longitud = location.getLongitude();
                Toast.makeText(MainActivity.this, "Ubicación obtenida: " + latitud + ", " + longitud, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Método para guardar el contacto en Firebase
    private void guardarContacto() {
        String nombre = etNombre.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String nota = etNota.getText().toString().trim();

        // Validar que los campos obligatorios no estén vacíos
        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(telefono) || fotoUri == null) {
            Toast.makeText(this, "Nombre, teléfono y foto son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        // Subir la foto a Firebase Storage
        subirArchivoAFirebase(fotoUri, "fotos/", fotoUrl -> {
            // Después de subir la foto, sube el audio si existe
            if (audioUri != null) {
                subirArchivoAFirebase(audioUri, "audios/", audioUrl -> {
                    guardarDatosEnFirestore(nombre, telefono, nota, fotoUrl, audioUrl);
                });
            } else {
                guardarDatosEnFirestore(nombre, telefono, nota, fotoUrl, null);
            }
        });
    }

    private void subirArchivoAFirebase(Uri fileUri, String folder, final OnUrlReadyListener listener) {
        StorageReference fileRef = storage.getReference().child(folder + UUID.randomUUID().toString());
        fileRef.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> {
                    fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        listener.onUrlReady(uri.toString());
                    });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al subir el archivo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private interface OnUrlReadyListener {
        void onUrlReady(String url);
    }

    // Método para guardar los datos en Firestore
    private void guardarDatosEnFirestore(String nombre, String telefono, String nota, String fotoUrl, String audioUrl) {
        // Crear un objeto Map con los datos del contacto
        Map<String, Object> contacto = new HashMap<>();
        contacto.put("nombre", nombre);
        contacto.put("telefono", telefono);
        contacto.put("nota", nota);
        contacto.put("fotoUrl", fotoUrl);
        contacto.put("audioUrl", audioUrl);
        contacto.put("latitud", latitud);
        contacto.put("longitud", longitud);

        // Agregar el documento a la colección "contactos"
        db.collection("contactos")
                .add(contacto)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(MainActivity.this, "Contacto guardado con éxito", Toast.LENGTH_SHORT).show();
                    // Limpiar los campos después de guardar
                    etNombre.setText("");
                    etTelefono.setText("");
                    etNota.setText("");
                    ivFotoContacto.setImageResource(android.R.drawable.ic_menu_camera);
                    fotoUri = null;
                    audioUri = null;
                    latitud = 0.0;
                    longitud = 0.0;
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Error al guardar contacto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Manejar el resultado de la selección de imágenes y la solicitud de permisos
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            fotoUri = data.getData();
            ivFotoContacto.setImageURI(fotoUri);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obtenerUltimaUbicacion();
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == RECORD_AUDIO_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startRecording();
            } else {
                Toast.makeText(this, "Permiso de grabación de audio denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

