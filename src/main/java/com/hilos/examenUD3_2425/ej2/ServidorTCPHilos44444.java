package com.hilos.examenUD3_2425.ej2;

import java.io.*;
import java.net.*;

public class ServidorTCPHilos44444 {

    private static final int PUERTO = 44444;

    public static void main(String[] args) {
        System.out.println("Servidor iniciando...");

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {

            while (true) {
                Socket cliente = serverSocket.accept();
                Thread t = new Thread(new ManejadorCliente(cliente));
                t.start();
            }

        } catch (IOException e) {
            System.out.println("Error en servidor: " + e.getMessage());
        }
    }

    static class ManejadorCliente implements Runnable {
        private final Socket socket;

        ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            InetAddress ip = socket.getInetAddress();
            int puertoRemoto = socket.getPort();
            System.out.println("=>Conecta IP /" + ip.getHostAddress() + ", Puerto remoto: " + puertoRemoto);

            try (
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
                    PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)
            ) {
                String linea;
                while ((linea = in.readLine()) != null) {
                    if (linea.equals("*")) {
                        break;
                    }
                    out.println(linea.toUpperCase());
                }

            } catch (IOException e) {
                // Si el cliente se va “a lo bruto”, igual salta error de E/S.
                // Lo tratamos como desconexión.
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("=>Desconecta IP /" + ip.getHostAddress() + ", Puerto remoto: " + puertoRemoto);
            }
        }
    }
}
