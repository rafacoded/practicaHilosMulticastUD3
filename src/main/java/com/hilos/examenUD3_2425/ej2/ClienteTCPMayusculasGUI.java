package com.hilos.examenUD3_2425.ej2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.Socket;

public class ClienteTCPMayusculasGUI extends JFrame {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 44444;

    private JTextField txtEntrada;
    private JTextField txtSalida;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ClienteTCPMayusculasGUI() {
        super("Cliente TCP - Mayúsculas");

        txtEntrada = new JTextField(30);
        txtSalida = new JTextField(30);
        txtSalida.setEditable(false);

        JButton btnEnviar = new JButton("Enviar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnSalir = new JButton("Salir");

        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p1.add(new JLabel("Texto:"));
        p1.add(txtEntrada);

        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p2.add(new JLabel("Mayúsculas:"));
        p2.add(txtSalida);

        JPanel p3 = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p3.add(btnEnviar);
        p3.add(btnLimpiar);
        p3.add(btnSalir);

        setLayout(new BorderLayout(8, 8));
        add(p1, BorderLayout.NORTH);
        add(p2, BorderLayout.CENTER);
        add(p3, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        // Eventos
        btnEnviar.addActionListener(e -> enviar());
        txtEntrada.addActionListener(e -> enviar());
        btnLimpiar.addActionListener(e -> {
            txtEntrada.setText("");
            txtSalida.setText("");
            txtEntrada.requestFocus();
        });
        btnSalir.addActionListener(e -> salir());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        conectar();
    }

    private void conectar() {
        try {
            socket = new Socket(HOST, PUERTO);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo conectar: " + ex.getMessage(),
                    "ERROR", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void enviar() {
        String texto = txtEntrada.getText().trim();
        if (texto.isEmpty()) return;

        // Red en hilo para no congelar la GUI
        new Thread(() -> {
            try {
                out.println(texto);
                String respuesta = in.readLine(); // servidor responde una línea
                SwingUtilities.invokeLater(() -> txtSalida.setText(respuesta != null ? respuesta : ""));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this, "Error enviando/recibiendo: " + ex.getMessage(),
                                "ERROR", JOptionPane.ERROR_MESSAGE));
            }
        }, "hilo-envio").start();
    }

    private void salir() {
        try {
            if (out != null) out.println("*");
        } catch (Exception ignored) {}

        try { if (socket != null) socket.close(); } catch (Exception ignored) {}

        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteTCPMayusculasGUI().setVisible(true));
    }
}
