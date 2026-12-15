/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fidelitas.semana10.servidorkahoot;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 *
 * @author Grupo 4
 */
public class HiloCliente implements Runnable {

    private final Socket socket;
    private final GestorSalas gestor;
    private DataInputStream dataInput;
    private DataOutputStream dataOutput;

    private String pin;
    private boolean esAnfitrion;

    public HiloCliente(Socket socket, GestorSalas gestor) {
        this.socket = socket;
        this.gestor = gestor;
    }

    // ---------------- Lectura de mensajes ----------------

    @Override
    public void run() {
        try {
            dataInput = new DataInputStream(socket.getInputStream());
            dataOutput = new DataOutputStream(socket.getOutputStream());

            while (true) {
                String mensaje = dataInput.readUTF();
                System.out.println("[" + Thread.currentThread().getName() + "] " + mensaje);
                procesar(mensaje);
            }
        } catch (IOException ex) {
            System.out.println("[" + Thread.currentThread().getName() + "] desconectado");
        } finally {
            if (pin != null) {
                gestor.salir(pin, this);
            }
            try {
                socket.close();
            } catch (IOException ex) {
                System.out.println(ex.getLocalizedMessage());
            }
        }
    }

    private void procesar(String mensaje) {
        String[] partes = mensaje.split("\\|");

        switch (partes[0]) {
            case "UNIRSE":
                pin = partes[1];
                esAnfitrion = partes[2].equals("1");
                gestor.unir(pin, this);
                break;
            case "LISTO":
                gestor.avisarCambio(partes[1]);
                break;
            case "INICIAR":
                gestor.iniciar(partes[1], Integer.parseInt(partes[2]), Integer.parseInt(partes[3]));
                break;
            case "RESPUESTA":
                gestor.registrarRespuesta(partes[1], Integer.parseInt(partes[2]));
                break;
            case "SALIR":
                gestor.salir(partes[1], this);
                pin = null;
                break;
            default:
                System.out.println("Mensaje desconocido: " + mensaje);
        }
    }

    // ---------------- Envío de mensajes ----------------

    public synchronized void enviar(String mensaje) {
        try {
            dataOutput.writeUTF(mensaje);
        } catch (IOException ex) {
            System.out.println("No se pudo enviar a " + Thread.currentThread().getName() + ": " + ex.getLocalizedMessage());
        }
    }

    public boolean isEsAnfitrion() {
        return esAnfitrion;
    }
}
