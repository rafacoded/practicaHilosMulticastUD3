package com.hilos.examenUD3_2425.ej1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.DatagramPacket;
import java.nio.charset.StandardCharsets;

public class ClienteChatMulticast extends JFrame {

    private static final String MULTICAST_IP = "230.0.0.1";
    private static final int PORT = 50000;

    private JTextArea areaMensajes;
    private JButton btnSalir;

    private volatile boolean running = true;

    private MulticastSocket socket;
    private InetAddress grupo;

    private String nombre;

    public ClienteChatMulticast() {
        super("Cliente CHAT UDP Multicast");

        nombre = JOptionPane.showInputDialog(this, "Introduce tu nombre:", "Nombre",
                JOptionPane.QUESTION_MESSAGE);
        if (nombre == null || nombre.trim().isEmpty()) {
            nombre = "Anon";
        }
        nombre = nombre.trim();

        areaMensajes = new JTextArea(14, 45);
        areaMensajes.setEditable(false);
        areaMensajes.setLineWrap(true);
        areaMensajes.setWrapStyleWord(true);

        btnSalir = new JButton("Salir");
        btnSalir.addActionListener(e -> cerrar());

        setLayout(new BorderLayout(8, 8));
        add(new JLabel("Mensajes recibidos del servidor (" + nombre + "):"), BorderLayout.NORTH);
        add(new JScrollPane(areaMensajes), BorderLayout.CENTER);
        add(btnSalir, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
            }
        });

        iniciarRed();
        iniciarHiloRecepcion();
    }

    private void iniciarRed() {
        try {
            grupo = InetAddress.getByName(MULTICAST_IP);
            socket = new MulticastSocket(PORT);
            socket.joinGroup(grupo); // (deprecated en Java nuevos, pero suele ser lo que piden en clase)
            log("Conectado a grupo " + MULTICAST_IP + ":" + PORT);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error iniciando cliente: " + ex.getMessage(),
                    "ERROR", JOptionPane.ERROR_MESSAGE);
            cerrar();
        }
    }

    private void iniciarHiloRecepcion() {
        Thread receptor = new Thread(() -> {
            byte[] buffer = new byte[2048];

            while (running) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet); // bloqueante

                    String msg = new String(packet.getData(), packet.getOffset(),
                            packet.getLength(), StandardCharsets.UTF_8);

                    // Mostramos en GUI (en el EDT)
                    SwingUtilities.invokeLater(() -> log("SERVIDOR: " + msg));

                } catch (Exception ex) {
                    if (running) {
                        SwingUtilities.invokeLater(() -> log("ERROR recibiendo: " + ex.getMessage()));
                    }
                    break;
                }
            }
        }, "Hilo-Receptor-Multicast");

        receptor.setDaemon(true);
        receptor.start();
    }

    private void log(String s) {
        areaMensajes.append(s + "\n");
        areaMensajes.setCaretPosition(areaMensajes.getDocument().getLength());
    }

    private void cerrar() {
        running = false;

        try {
            if (socket != null) {
                try {
                    if (grupo != null) socket.leaveGroup(grupo);
                } catch (Exception ignored) {}
                socket.close();
            }
        } catch (Exception ignored) {}

        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteChatMulticast().setVisible(true));
    }
}
