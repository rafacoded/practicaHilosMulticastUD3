package com.hilos.examenUD3_2324.ej3;

import java.io.Serializable;

public class Fruta implements Serializable {
    private String nombre;        // Gomu Gomu
    private String descripcion;   // permite...
    private String apariencia;    // es una violeta fruta...

    public Fruta(String nombre, String descripcion, String apariencia) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.apariencia = apariencia;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getApariencia() { return apariencia; }
    public void setApariencia(String apariencia) { this.apariencia = apariencia; }
}
