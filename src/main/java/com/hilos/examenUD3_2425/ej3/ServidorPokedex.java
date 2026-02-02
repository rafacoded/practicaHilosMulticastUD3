package com.hilos.examenUD3_2425.ej3;

import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ServidorPokedex {

    private static final int PUERTO = 44444;

    private static final Pokemon[] POKEDEX = new Pokemon[] {
            new Pokemon(1, "Bulbasaur",
                    new TipoElemental("planta", "fuego"),
                    new Ataque("Látigo Cepa", 45)),

            new Pokemon(4, "Charmander",
                    new TipoElemental("fuego", "agua"),
                    new Ataque("Ascuas", 40)),

            new Pokemon(7, "Squirtle",
                    new TipoElemental("agua", "planta"),
                    new Ataque("Pistola Agua", 40))
    };

    private static final AtomicInteger contadorIds = new AtomicInteger(1);

    public static void main(String[] args) {
        System.out.println("Pokedex (Servidor) iniciando en puerto " + PUERTO + "...");

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {

            while (true) {
                Socket cliente = serverSocket.accept();
                int idCliente = contadorIds.getAndIncrement();

                Thread t = new Thread(new ManejadorCliente(cliente, idCliente));
                t.start();
            }

        } catch (IOException e) {
            System.out.println("Error del servidor: " + e.getMessage());
        }
    }

    private static Pokemon buscarPokemon(int numero) {
        for (Pokemon p : POKEDEX) {
            if (p.getNumeroPokedex() == numero) return p;
        }

        // Pokemon “no existe”
        return new Pokemon(
                -1,
                "NO EXISTE",
                new TipoElemental("desconocido", "desconocido"),
                new Ataque("sin ataque", 0)
        );
    }

    static class ManejadorCliente implements Runnable {
        private final Socket socket;
        private final int idCliente;

        ManejadorCliente(Socket socket, int idCliente) {
            this.socket = socket;
            this.idCliente = idCliente;
        }

        @Override
        public void run() {
            String ip = socket.getInetAddress().getHostAddress();
            int puertoRemoto = socket.getPort();

            System.out.println("=>Conecta entrenador #" + idCliente + " IP /" + ip + ", Puerto remoto: " + puertoRemoto);

            try {
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                out.flush();
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                // 1) Nada más conectar: enviar ID al cliente
                out.writeInt(idCliente);
                out.flush();

                // 2) Bucle de consultas
                while (true) {
                    Object recibido = in.readObject(); // esperamos String
                    if (!(recibido instanceof String)) {
                        // si envía algo raro, devolvemos “no existe”
                        out.writeObject(buscarPokemon(-999));
                        out.flush();
                        continue;
                    }

                    String consulta = ((String) recibido).trim();

                    if (consulta.equals("*")) {
                        break;
                    }

                    try {
                        int num = Integer.parseInt(consulta);
                        Pokemon encontrado = buscarPokemon(num);
                        out.writeObject(encontrado);
                        out.flush();
                    } catch (NumberFormatException nfe) {
                        // si mete letras, devolvemos “no existe” también
                        out.writeObject(buscarPokemon(-999));
                        out.flush();
                    }
                }

            } catch (EOFException eof) {
                // Cliente cerró sin avisar
            } catch (Exception e) {
                System.out.println("Error con entrenador #" + idCliente + ": " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("=>Desconecta entrenador #" + idCliente + " IP /" + ip + ", Puerto remoto: " + puertoRemoto);
            }
        }
    }
}
