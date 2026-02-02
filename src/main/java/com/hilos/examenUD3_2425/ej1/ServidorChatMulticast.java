package com.hilos.examenUD3_2425.ej1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class ServidorChatMulticast extends JFrame {

    // Puedes cambiar esto si tu profe usa otra IP/puerto
    private static final String MULTICAST_IP = "230.0.0.1";
    private static final int PORT = 50000;

    private JTextField txtMensaje;
    private JTextArea areaLog;

    private DatagramSocket socket;
    private InetAddress grupo;

    public ServidorChatMulticast() {
        super("Servidor CHAT UDP Multicast");

        txtMensaje = new JTextField();
        areaLog = new JTextArea(12, 40);
        areaLog.setEditable(false);
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);

        JButton btnEnviar = new JButton("Enviar");
        JButton btnSalir = new JButton("Salir");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(btnEnviar);
        panelBotones.add(btnSalir);

        setLayout(new BorderLayout(8, 8));
        add(new JLabel("Mensaje a enviar al grupo:"), BorderLayout.NORTH);
        add(txtMensaje, BorderLayout.CENTER);
        add(new JScrollPane(areaLog), BorderLayout.SOUTH);

        // Mejor layout: separo input y log
        JPanel panelCentro = new JPanel(new BorderLayout(8, 8));
        panelCentro.add(txtMensaje, BorderLayout.NORTH);
        panelCentro.add(new JScrollPane(areaLog), BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        // Eventos
        btnEnviar.addActionListener(e -> enviar());
        txtMensaje.addActionListener(e -> enviar());
        btnSalir.addActionListener(e -> cerrar());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
            }
        });

        // Inicializar red
        try {
            socket = new DatagramSocket(); // para ENVIAR
            grupo = InetAddress.getByName(MULTICAST_IP);
            log("Servidor listo. Enviando a " + MULTICAST_IP + ":" + PORT);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error iniciando servidor: " + ex.getMessage(),
                    "ERROR", JOptionPane.ERROR_MESSAGE);
            cerrar();
        }
    }

    private void enviar() {
        if (socket == null || grupo == null) return;

        String mensaje = txtMensaje.getText().trim();
        if (mensaje.isEmpty()) return;

        try {
            byte[] data = mensaje.getBytes(StandardCharsets.UTF_8);
            DatagramPacket packet = new DatagramPacket(data, data.length, grupo, PORT);
            socket.send(packet);

            log("ENVIADO: " + mensaje);
            txtMensaje.setText("");
            txtMensaje.requestFocus();
        } catch (Exception ex) {
            log("ERROR enviando: " + ex.getMessage());
        }
    }

    private void log(String s) {
        areaLog.append(s + "\n");
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    private void cerrar() {
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (Exception ignored) {}

        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServidorChatMulticast().setVisible(true));
    }
}

