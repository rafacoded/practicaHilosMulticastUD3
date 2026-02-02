package com.hilos;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

public class SocketCliente {

    public static void main(String[] args) throws IOException {

        String host = "localhost";
        int puerto = 6000; // puerto remoto

        // ABRIR SOCKET
        Socket cliente = new Socket(host, puerto); // conecta

        InetAddress i = cliente.getInetAddress();

        System.out.println("Puerto local: " + cliente.getLocalPort());
        System.out.println("Puerto remoto: " + cliente.getPort());
        System.out.println("Host remoto: " + i.getHostName().toString());
        System.out.println("IP Host remoto: " + i.getHostAddress().toString());

        cliente.close(); // cierra el socket
    }
}
