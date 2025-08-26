package com.example.listadetareas;

// Clase modelo para representar una tarea
public class Tarea {

    // Identificador único de la tarea. Firebase lo genera automáticamente,
    // pero lo necesitamos para actualizar o eliminar documentos.
    private String id;

    // El título o descripción de la tarea.
    private String titulo;

    // Un booleano para saber si la tarea ha sido completada o no.
    private boolean completada;

    // Constructor vacío requerido por Firebase Firestore para la deserialización.
    public Tarea() {
    }

    // Constructor para crear una nueva tarea.
    public Tarea(String titulo, boolean completada) {
        this.titulo = titulo;
        this.completada = completada;
    }

    // ----- Getters y Setters para acceder a los atributos -----

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public boolean isCompletada() {
        return completada;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }
}
