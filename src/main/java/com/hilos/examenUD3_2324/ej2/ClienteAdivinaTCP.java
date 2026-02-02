package com.hilos.examenUD3_2324.ej2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.Socket;

public class ClienteAdivinaTCP extends JFrame {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 44444;

    private JTextField txtNumero;
    private JTextField txtRespuesta;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ClienteAdivinaTCP() {
        super("Cliente Adivina (TCP)");

        txtNumero = new JTextField(20);
        txtRespuesta = new JTextField(30);
        txtRespuesta.setEditable(false);

        JButton btnEnviar = new JButton("Enviar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnSalir = new JButton("Salir");

        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p1.add(new JLabel("Número (0..25):"));
        p1.add(txtNumero);

        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p2.add(new JLabel("Respuesta:"));
        p2.add(txtRespuesta);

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

        btnEnviar.addActionListener(e -> enviarNumero());
        txtNumero.addActionListener(e -> enviarNumero());

        btnLimpiar.addActionListener(e -> {
            txtNumero.setText("");
            txtRespuesta.setText("");
            txtNumero.requestFocus();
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
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo conectar: " + e.getMessage(),
                    "ERROR", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void enviarNumero() {
        String texto = txtNumero.getText().trim();
        if (texto.isEmpty()) return;

        new Thread(() -> {
            try {
                out.println(texto);
                String respuesta = in.readLine();

                SwingUtilities.invokeLater(() -> txtRespuesta.setText(respuesta != null ? respuesta : ""));

            } catch (IOException e) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this, "Error E/S: " + e.getMessage(),
                                "ERROR", JOptionPane.ERROR_MESSAGE));
            }
        }, "Cliente-Enviar").start();
    }

    private void salir() {
        try {
            if (out != null) out.println("*");
        } catch (Exception ignored) {}

        try { if (socket != null) socket.close(); } catch (IOException ignored) {}

        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteAdivinaTCP().setVisible(true));
    }
}
