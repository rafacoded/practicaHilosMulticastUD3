package com.hilos;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class SocketServidor {

    public static void main(String[] args) throws IOException {

        int puerto = 6000; // Puerto donde escuchará el servidor
        ServerSocket servidor = null;

        servidor = new ServerSocket(puerto);

        System.out.println("Escuchando en " + servidor.getLocalPort());

        Socket cliente1 = servidor.accept(); // esperando a un cliente
        // realizar acciones con cliente1

        Socket cliente2 = servidor.accept(); // esperando a otro cliente
        // realizar acciones con cliente2

        servidor.close(); // cierro socket servidor
    }
}
