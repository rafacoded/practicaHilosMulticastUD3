package com.hilos.examenUD3_2324.ej3;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ClienteOnePiece {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 44444;

    public static void main(String[] args) {

        try (Socket socket = new Socket(HOST, PUERTO)) {

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            int id = in.readInt();
            System.out.println("Conectado. Tu identificador es: " + id);

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.print("\nNombre del personaje a consultar (o * para salir): ");
                String nombre = sc.nextLine().trim();

                out.writeObject(nombre);
                out.flush();

                if (nombre.equals("*")) {
                    System.out.println("Saliendo...");
                    break;
                }

                Object recibido = in.readObject();
                if (!(recibido instanceof PersonajeOnePiece)) {
                    System.out.println("Respuesta inválida del servidor.");
                    continue;
                }

                PersonajeOnePiece p = (PersonajeOnePiece) recibido;

                System.out.println("\n=== PERSONAJE ===");
                System.out.println("Nombre: " + p.getNombre());
                System.out.println("Rol: " + p.getRol());

                if (!p.getNombre().equals("NO EXISTE")) {
                    System.out.print("¿Mostrar fruta? (s/n): ");
                    String r1 = sc.nextLine().trim().toLowerCase();
                    if (r1.equals("s")) mostrarFruta(p.getFrutaDiablo());

                    System.out.print("¿Mostrar barco? (s/n): ");
                    String r2 = sc.nextLine().trim().toLowerCase();
                    if (r2.equals("s")) mostrarBarco(p.getNombreBarco());
                } else {
                    System.out.println("El personaje no existe en el servidor.");
                }
            }

        } catch (Exception e) {
            System.out.println("Error cliente: " + e.getMessage());
        }
    }

    private static void mostrarFruta(Fruta f) {
        if (f == null) {
            System.out.println("Fruta: (no tiene)");
            return;
        }
        System.out.println("\n--- FRUTA ---");
        System.out.println("Nombre: " + f.getNombre());
        System.out.println("Descripción: " + f.getDescripcion());
        System.out.println("Apariencia: " + f.getApariencia());
    }

    private static void mostrarBarco(Barco b) {
        if (b == null) {
            System.out.println("Barco: (no tiene)");
            return;
        }
        System.out.println("\n--- BARCO ---");
        System.out.println("Nombre: " + b.getNombre());
        System.out.println("Tripulantes: " + b.getTripulantes());
        System.out.println("Tipo: " + b.getTipo());
        System.out.println("Altura: " + b.getAltura());
        System.out.println("Longitud: " + b.getLongitud());
    }
}
