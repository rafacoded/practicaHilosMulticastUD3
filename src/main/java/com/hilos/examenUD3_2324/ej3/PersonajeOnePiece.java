package com.hilos.examenUD3_2324.ej3;

import java.io.Serializable;

public class PersonajeOnePiece implements Serializable {
    private String nombre;       // Luffy
    private String rol;          // capitan
    private Fruta frutaDiablo;   // Gomu Gomu
    private Barco nombreBarco;   // Thousand Sunny

    public PersonajeOnePiece(String nombre, String rol, Fruta frutaDiablo, Barco nombreBarco) {
        this.nombre = nombre;
        this.rol = rol;
        this.frutaDiablo = frutaDiablo;
        this.nombreBarco = nombreBarco;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Fruta getFrutaDiablo() { return frutaDiablo; }
    public void setFrutaDiablo(Fruta frutaDiablo) { this.frutaDiablo = frutaDiablo; }

    public Barco getNombreBarco() { return nombreBarco; }
    public void setNombreBarco(Barco nombreBarco) { this.nombreBarco = nombreBarco; }
}
