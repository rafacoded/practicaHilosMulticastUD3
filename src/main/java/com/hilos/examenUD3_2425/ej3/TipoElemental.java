package com.hilos.examenUD3_2425.ej3;

import java.io.Serializable;

public class TipoElemental implements Serializable {

    private String elemento;   // agua, planta, fuego
    private String debilidad;  // agua<planta<fuego<agua

    public TipoElemental(String elemento, String debilidad) {
        this.elemento = elemento;
        this.debilidad = debilidad;
    }

    public String getElemento() {
        return elemento;
    }

    public void setElemento(String elemento) {
        this.elemento = elemento;
    }

    public String getDebilidad() {
        return debilidad;
    }

    public void setDebilidad(String debilidad) {
        this.debilidad = debilidad;
    }
}
