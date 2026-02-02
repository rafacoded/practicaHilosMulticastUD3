package com.hilos.actividad14;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

public class Actividad14Servidor {
    public static void main(String[] args) {

        int puerto = 8080;
        System.out.println("Programa Cliente Iniciado");

        try (ServerSocket servidor = new ServerSocket(puerto)) {

            while (true) {
                System.out.println("Esperando cliente...");
                Socket socketCliente = servidor.accept();
                System.out.println("Cliente conectado desde: " + socketCliente.getInetAddress());

                try (Socket cliente = socketCliente;
                     ObjectOutputStream salida = new ObjectOutputStream(cliente.getOutputStream());
                     ObjectInputStream entrada = new ObjectInputStream(cliente.getInputStream())
                ) {

                    salida.flush();

                    Numeros n = (Numeros) entrada.readObject();
                    System.out.println("Recibo número: " + n.getNumero());

                    int num = n.getNumero();
                    n.setCuadrado(num*num);
                    n.setCubo(num*num*num);

                    salida.writeObject(n);
                    salida.flush();
                    System.out.println("Enviada respuesta: cuadrado -> " + n.getCuadrado() + " - Cubo -> " + n.getCubo());


                } catch (EOFException e) {
                    System.err.println("⚠️ El cliente cerró la conexión de golpe (sin terminar).");
                } catch (SocketException e) {
                    System.err.println("🔌 Conexión interrumpida con el cliente: " + e.getMessage());
                } catch (ClassNotFoundException e) {
                    System.err.println("❌ Se recibió un objeto de una clase desconocida: " + e.getMessage());
                } catch (IOException e) {
                    System.err.println("📦 Error de E/S con el cliente: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("💥 Error inesperado con el cliente:");
                    e.printStackTrace();
                }

                System.out.println("👋 Cliente desconectado.\n");

            }

        } catch (BindException e) {
            System.err.println("❌ El puerto " + puerto + " ya está en uso. Cambia el puerto o cierra el proceso.");
        } catch (IOException e) {
            System.err.println("❌ Error al iniciar el servidor: " + e.getMessage());
        }
    }
}
