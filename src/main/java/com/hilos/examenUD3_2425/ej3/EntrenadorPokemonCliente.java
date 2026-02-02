package com.hilos.examenUD3_2425.ej3;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class EntrenadorPokemonCliente {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 44444;

    public static void main(String[] args) {

        try (Socket socket = new Socket(HOST, PUERTO)) {

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            // 1) Recibir ID
            int id = in.readInt();
            System.out.println("Entrenador conectado. Tu identificador es: " + id);

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.print("Introduce numeroPokedex a consultar (o * para salir): ");
                String entrada = sc.nextLine().trim();

                // enviar consulta
                out.writeObject(entrada);
                out.flush();

                if (entrada.equals("*")) {
                    System.out.println("Cerrando entrenador...");
                    break;
                }

                // recibir Pokemon
                Object obj = in.readObject();
                if (!(obj instanceof Pokemon)) {
                    System.out.println("Respuesta inválida del servidor.");
                    continue;
                }

                Pokemon p = (Pokemon) obj;
                mostrarPokemon(p);
                System.out.println();
            }

        } catch (Exception e) {
            System.out.println("Error del cliente: " + e.getMessage());
        }
    }

    private static void mostrarPokemon(Pokemon p) {
        System.out.println("=== DATOS POKEMON ===");

        if (p.getNumeroPokedex() == -1) {
            System.out.println("Pokemon no existe en la pokedex.");
            return;
        }

        System.out.println("numeroPokedex: " + p.getNumeroPokedex());
        System.out.println("nombre: " + p.getNombre());

        if (p.getElemento() != null) {
            System.out.println("elemento: " + p.getElemento().getElemento());
            System.out.println("debilidad: " + p.getElemento().getDebilidad());
        }

        if (p.getAtq() != null) {
            System.out.println("ataque: " + p.getAtq().getAtaque());
            System.out.println("damage: " + p.getAtq().getDamage());
        }
    }
}
