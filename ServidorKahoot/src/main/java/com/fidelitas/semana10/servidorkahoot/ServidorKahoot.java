/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.fidelitas.semana10.servidorkahoot;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author Grupo 4
 */
public class ServidorKahoot {

    public static final int PUERTO = 5432;

    public static void main(String[] args) {

        GestorSalas gestor = new GestorSalas();
        ServerSocket ss = null;

        try {
            ss = new ServerSocket(PUERTO);
            System.out.println("Servidor Kahoot escuchando en el puerto " + PUERTO);
        } catch (IOException ex) {
            System.out.println("No se pudo abrir el puerto " + PUERTO + ": " + ex.getLocalizedMessage());
            return;
        }

        int numeroCliente = 1;
        while (true) {
            try {
                Socket s = ss.accept();
                System.out.println("Cliente conectado desde " + s.getInetAddress().getHostAddress());

                Thread hilo = new Thread(new HiloCliente(s, gestor), "Cliente-" + numeroCliente);
                numeroCliente++;
                hilo.start();
            } catch (IOException e) {
                System.out.println(e.getLocalizedMessage());
            }
        }
    }
}
