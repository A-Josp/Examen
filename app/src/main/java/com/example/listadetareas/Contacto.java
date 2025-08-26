package com.example.listadetareas;

public class Contacto {
    private String id;
    private String nombre;
    private String telefono;
    private String notaUbicacion;
    private String fotoUrl;
    private String audioUrl;
    private double latitud;
    private double longitud;

    public Contacto() {
        // Constructor vacío requerido por Firebase
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getNotaUbicacion() {
        return notaUbicacion;
    }

    public void setNotaUbicacion(String notaUbicacion) {
        this.notaUbicacion = notaUbicacion;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }
}