package com.hilos.actividad14;

import java.io.Serializable;

@SuppressWarnings("serial")
public class Numeros implements Serializable {
    private static final long serialVersionUID = 1L;

    int numero;
    long cuadrado;
    Long cubo;

    public Numeros(int numero,  long cuadrado, long cubo) {
        this.numero = numero;
        this.cuadrado = cuadrado;
        this.cubo = cubo;
    }

    public Numeros(int numero) {
        this.numero = numero;
    }

    public Numeros() {
        this.numero = 0;
        this.cuadrado = 0;
        this.cubo = 0L;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public long getCuadrado() {
        return cuadrado;
    }

    public void setCuadrado(long cuadrado) {
        this.cuadrado = cuadrado;
    }

    public long getCubo() {
        return cubo;
    }

    public void setCubo(long cubo) {
        this.cubo = cubo;
    }

    @Override
    public String toString() {
        return getNumero() + " - " + getCuadrado() + " - " + getCubo();
    }
}
