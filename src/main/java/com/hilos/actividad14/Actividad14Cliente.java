package com.hilos.actividad14;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;
import java.util.Scanner;


public class Actividad14Cliente {
    public static void main(String[] args) throws IOException, ClassNotFoundException {

        String host = "localhost";
        int puerto = 8080;

        System.out.println("Programa Cliente Iniciado");

        try (Socket cliente = new Socket()){

            cliente.connect(new InetSocketAddress(host, puerto), 3000);

            try (ObjectOutputStream out = new ObjectOutputStream(cliente.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(cliente.getInputStream());
                Scanner sc = new Scanner(System.in)
            ) {

                out.flush();

                System.out.println("Introduce el número deseado: ");
                int numero = sc.nextInt();

                Numeros n = new Numeros(numero);

                out.writeObject(n);
                out.flush();
                System.out.println("Numero enviado: " + n.getNumero());

                try {
                    Numeros respuesta = (Numeros) in.readObject();

                    System.out.println("📥 Respuesta del servidor:");
                    System.out.println("Número: " + respuesta.getNumero());
                    System.out.println("Cuadrado: " + respuesta.getCuadrado());
                    System.out.println("Cubo: " + respuesta.getCubo());

                } catch (EOFException e) {
                    System.err.println("⚠️ El servidor cerró la conexión sin enviar respuesta.");

                } catch (ClassNotFoundException e) {
                    System.err.println("❌ Clase desconocida recibida del servidor.");

                }
            }

        } catch (ConnectException e) {
            System.err.println("❌ No se pudo conectar: el servidor no está iniciado o no acepta conexiones.");
            System.err.println("Detalle: " + e.getMessage());

        } catch (SocketTimeoutException e) {
            System.err.println("⏳ Timeout: el servidor tarda demasiado en responder o no es accesible.");
            System.err.println("Detalle: " + e.getMessage());

        } catch (EOFException e) {
            System.err.println("⚠️ La conexión se cerró inesperadamente (el servidor o el cliente terminó de golpe).");
            System.err.println("Detalle: " + e.getMessage());

        } catch (SocketException e) {
            System.err.println("🔌 Problema de red/conexión (se cortó el socket, reset, etc.).");
            System.err.println("Detalle: " + e.getMessage());

        } catch (IOException e) {
            System.err.println("📦 Error de E/S (streams, socket, etc.).");
            System.err.println("Detalle: " + e.getMessage());

        } catch (Exception e) {
            System.err.println("💥 Error inesperado.");
            e.printStackTrace();
        }
    }
}




