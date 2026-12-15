/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fidelitas.semana10.servidorkahoot;

/**
 *
 * @author Grupo 4
 */
public class PartidaServidor implements Runnable {

    private static final int ESPERA_INICIO_MS = 2000;
    private static final int PAUSA_ENTRE_RONDAS_MS = 3000;

    private final GestorSalas gestor;
    private final String pin;
    private final int cantidadPreguntas;
    private final int segundos;

    public PartidaServidor(GestorSalas gestor, String pin, int cantidadPreguntas, int segundos) {
        this.gestor = gestor;
        this.pin = pin;
        this.cantidadPreguntas = cantidadPreguntas;
        this.segundos = segundos;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(ESPERA_INICIO_MS);

            for (int ronda = 1; ronda <= cantidadPreguntas; ronda++) {
                if (!gestor.existeSala(pin)) {
                    return;
                }
                gestor.nuevaRonda(pin, ronda);

                for (int s = 0; s < segundos && !gestor.todosRespondieron(pin); s++) {
                    Thread.sleep(1000);
                }
                Thread.sleep(PAUSA_ENTRE_RONDAS_MS);
            }

            gestor.terminar(pin);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
