package com.hilos.examenUD3_2324.ej3;

import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ServidorOnePiece {

    private static final int PUERTO = 44444;
    private static final AtomicInteger contadorIds = new AtomicInteger(1);

    private static final PersonajeOnePiece[] PERSONAJES = inicializar();

    public static void main(String[] args) {
        System.out.println("Servidor One Piece iniciando en puerto " + PUERTO + "...");

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            while (true) {
                Socket cliente = serverSocket.accept();
                int id = contadorIds.getAndIncrement();
                new Thread(new HiloCliente(cliente, id)).start();
            }
        } catch (IOException e) {
            System.out.println("Error servidor: " + e.getMessage());
        }
    }

    private static PersonajeOnePiece[] inicializar() {
        Barco sunny = new Barco("Thousand Sunny", "Piratas de Sombrero de Paja", "bergantin", 56, 39);
        Barco mobyDick = new Barco("Moby Dick", "Piratas de Barbablanca", "galeon", 72, 160);

        Fruta gomu = new Fruta("Gomu Gomu",
                "Permite al consumidor obtener un cuerpo con las propiedades de la goma.",
                "Fruta esférica violeta con remolinos.");

        Fruta gura = new Fruta("Gura Gura",
                "Permite crear vibraciones y terremotos devastadores.",
                "Fruta clara con patrones en espiral.");

        PersonajeOnePiece luffy = new PersonajeOnePiece("Luffy", "capitan", gomu, sunny);
        PersonajeOnePiece whitebeard = new PersonajeOnePiece("Barbablanca", "capitan", gura, mobyDick);
        PersonajeOnePiece zoro = new PersonajeOnePiece("Zoro", "combatiente", null, sunny);

        return new PersonajeOnePiece[]{ luffy, whitebeard, zoro };
    }

    private static PersonajeOnePiece buscarPorNombre(String nombre) {
        for (PersonajeOnePiece p : PERSONAJES) {
            if (p.getNombre() != null && p.getNombre().equalsIgnoreCase(nombre)) {
                return p;
            }
        }
        return personajeNoExiste();
    }

    private static PersonajeOnePiece personajeNoExiste() {
        return new PersonajeOnePiece(
                "NO EXISTE",
                "NO EXISTE",
                new Fruta("NO EXISTE", "NO EXISTE", "NO EXISTE"),
                new Barco("NO EXISTE", "NO EXISTE", "NO EXISTE", 0, 0)
        );
    }

    static class HiloCliente implements Runnable {
        private final Socket socket;
        private final int id;

        HiloCliente(Socket socket, int id) {
            this.socket = socket;
            this.id = id;
        }

        @Override
        public void run() {
            String ip = socket.getInetAddress().getHostAddress();
            int puertoRemoto = socket.getPort();

            System.out.println("=>Conecta Cliente #" + id + " IP /" + ip + ", Puerto remoto: " + puertoRemoto);

            try {
                // Orden IMPORTANTE: primero ObjectOutputStream y flush
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                out.flush();
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                // Enviar ID al conectar
                out.writeInt(id);
                out.flush();

                // Bucle de consultas
                while (true) {
                    Object obj = in.readObject();

                    if (!(obj instanceof String)) {
                        out.writeObject(personajeNoExiste());
                        out.flush();
                        continue;
                    }

                    String consulta = ((String) obj).trim();
                    if (consulta.equals("*")) {
                        break;
                    }

                    PersonajeOnePiece respuesta = buscarPorNombre(consulta);
                    out.writeObject(respuesta);
                    out.flush();
                }

            } catch (EOFException eof) {
                // Cliente se fue sin mandar "*"
            } catch (Exception e) {
                System.out.println("Error con Cliente #" + id + ": " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("=>Desconecta Cliente #" + id + " IP /" + ip + ", Puerto remoto: " + puertoRemoto);
            }
        }
    }
}
