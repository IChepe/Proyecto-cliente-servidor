/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import javax.swing.SwingUtilities;

/**
 *
 * @author Grupo 4
 */
public class ConexionServidor {

    public static final String IP_SERVIDOR = "127.0.0.1";
    public static final int PUERTO = 5432;

    private Socket socket;
    private DataInputStream dataInput;
    private DataOutputStream dataOutput;
    private EscuchaServidor escucha;
    private boolean cerrada;

    // ---------------- Conexión ----------------

    public void conectar() throws IOException {
        socket = new Socket(IP_SERVIDOR, PUERTO);
        dataInput = new DataInputStream(socket.getInputStream());
        dataOutput = new DataOutputStream(socket.getOutputStream());

        Thread hiloEscucha = new Thread(new Runnable() {
            @Override
            public void run() {
                escuchar();
            }
        }, "EscuchaServidor");
        hiloEscucha.start();
    }

    // ---------------- Recepción de mensajes ----------------

    private void escuchar() {
        try {
            while (true) {
                String mensaje = dataInput.readUTF();
                avisar(mensaje);
            }
        } catch (IOException ex) {
            if (!cerrada) {
                avisar("DESCONECTADO");
            }
        }
    }

    private void avisar(String mensaje) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (escucha != null) {
                    escucha.mensajeRecibido(mensaje);
                }
            }
        });
    }

    public void setEscucha(EscuchaServidor escucha) {
        this.escucha = escucha;
    }

    // ---------------- Envío de mensajes ----------------

    public void enviar(String mensaje) {
        try {
            dataOutput.writeUTF(mensaje);
        } catch (IOException ex) {
            System.out.println("No se pudo enviar al servidor: " + ex.getLocalizedMessage());
        }
    }

    public void cerrar() {
        cerrada = true;
        try {
            socket.close();
        } catch (IOException ex) {
            System.out.println(ex.getLocalizedMessage());
        }
    }
}
