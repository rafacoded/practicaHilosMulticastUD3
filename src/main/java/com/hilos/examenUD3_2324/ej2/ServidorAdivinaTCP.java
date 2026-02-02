package com.hilos.examenUD3_2324.ej2;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.*;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class ServidorAdivinaTCP extends JFrame {

    private static final int PUERTO = 44444;

    private JTextArea visor;
    private JButton btnGenerar;
    private JLabel lblNumero;

    private volatile Integer numeroSecreto = null; // null si no se ha generado aún
    private final Random rnd = new Random();

    private ServerSocket serverSocket;
    private volatile boolean running = true;

    private final AtomicInteger contadorClientes = new AtomicInteger(1);

    public ServidorAdivinaTCP() {
        super("Servidor Adivina (TCP + Hilos)");

        visor = new JTextArea(16, 50);
        visor.setEditable(false);
        visor.setLineWrap(true);
        visor.setWrapStyleWord(true);

        btnGenerar = new JButton("Generar");
        lblNumero = new JLabel("Número secreto: (no generado)");

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(btnGenerar);
        arriba.add(lblNumero);

        setLayout(new BorderLayout(8, 8));
        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(visor), BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        btnGenerar.addActionListener(e -> generarNumero());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarServidor();
            }
        });

        iniciarServidorEnHilo();
        log("Servidor iniciando en puerto " + PUERTO + "...");
    }

    private void generarNumero() {
        numeroSecreto = rnd.nextInt(26); // 0..25
        lblNumero.setText("Número secreto: generado ✅");
        log(">> Número secreto generado (0..25).");
    }

    private void iniciarServidorEnHilo() {
        Thread t = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PUERTO);

                while (running) {
                    Socket cliente = serverSocket.accept();
                    int id = contadorClientes.getAndIncrement();
                    new Thread(new HiloCliente(cliente, id)).start();
                }

            } catch (IOException e) {
                if (running) log("Error servidor: " + e.getMessage());
            }
        }, "Servidor-Accept");

        t.setDaemon(true);
        t.start();
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            visor.append(msg + "\n");
            visor.setCaretPosition(visor.getDocument().getLength());
        });
    }

    private void cerrarServidor() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close();
        } catch (IOException ignored) {}

        dispose();
        System.exit(0);
    }

    private class HiloCliente implements Runnable {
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

            log("=>Conecta Cliente #" + id + " IP /" + ip + ", Puerto remoto: " + puertoRemoto);

            try (
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
                    PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)
            ) {
                String linea;
                while ((linea = in.readLine()) != null) {

                    linea = linea.trim();

                    if (linea.equals("*")) {
                        out.println("OK: salida");
                        break;
                    }

                    // Si no han generado número aún
                    if (numeroSecreto == null) {
                        out.println("Aún no hay número generado. Pulsa 'Generar' en el servidor.");
                        continue;
                    }

                    // Controlar que sea un entero
                    Integer n = parseEnteroSeguro(linea);
                    if (n == null) {
                        out.println("Entrada no válida. Debes enviar un número entero (0..25).");
                        continue;
                    }

                    if (n < 0 || n > 25) {
                        out.println("Fuera de rango. Debe ser entre 0 y 25.");
                        continue;
                    }

                    if (n.equals(numeroSecreto)) {
                        out.println("✅ ACERTASTE. El número era " + numeroSecreto);
                    } else {
                        out.println("❌ NO. Has enviado " + n + ". Prueba otra vez.");
                    }
                }

            } catch (IOException e) {
                // Se fue “a lo bruto” o hubo error de E/S
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                log("=>Desconecta Cliente #" + id + " IP /" + ip + ", Puerto remoto: " + puertoRemoto);
            }
        }

        private Integer parseEnteroSeguro(String s) {
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServidorAdivinaTCP().setVisible(true));
    }
}
