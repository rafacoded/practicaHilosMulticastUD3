package com.hilos.examenUD3_2324.ej3;

import java.io.Serializable;

public class Barco implements Serializable {
    private String nombre;       // Thousand Sunny
    private String tripulantes;  // Piratas de Sombrero de Paja
    private String tipo;         // bergantin
    private Integer altura;      // 56
    private Integer longitud;    // 39

    public Barco(String nombre, String tripulantes, String tipo, Integer altura, Integer longitud) {
        this.nombre = nombre;
        this.tripulantes = tripulantes;
        this.tipo = tipo;
        this.altura = altura;
        this.longitud = longitud;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTripulantes() { return tripulantes; }
    public void setTripulantes(String tripulantes) { this.tripulantes = tripulantes; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Integer getAltura() { return altura; }
    public void setAltura(Integer altura) { this.altura = altura; }

    public Integer getLongitud() { return longitud; }
    public void setLongitud(Integer longitud) { this.longitud = longitud; }
}
