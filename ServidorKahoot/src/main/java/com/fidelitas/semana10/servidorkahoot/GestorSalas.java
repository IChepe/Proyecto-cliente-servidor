/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fidelitas.semana10.servidorkahoot;

import java.util.ArrayList;
import java.util.HashMap;

/**
 *
 * @author Grupo 4
 */
public class GestorSalas {

    private final HashMap<String, SalaServidor> salas = new HashMap<>();

    // ---------------- Sala de espera ----------------

    public synchronized void unir(String pin, HiloCliente jugador) {
        SalaServidor sala = salas.get(pin);
        if (sala == null) {
            sala = new SalaServidor(pin);
            salas.put(pin, sala);
        }
        sala.getJugadores().add(jugador);
        System.out.println("Sala " + pin + ": " + sala.getJugadores().size() + " jugador(es)");
        enviarATodos(sala, "ACTUALIZAR");
    }

    public synchronized void avisarCambio(String pin) {
        SalaServidor sala = salas.get(pin);
        if (sala != null) {
            enviarATodos(sala, "ACTUALIZAR");
        }
    }

    public synchronized void salir(String pin, HiloCliente jugador) {
        SalaServidor sala = salas.get(pin);
        if (sala == null) {
            return;
        }
        sala.getJugadores().remove(jugador);

        if (jugador.isEsAnfitrion() && !sala.isEnCurso()) {
            enviarATodos(sala, "SALA_CERRADA");
            salas.remove(pin);
            System.out.println("Sala " + pin + " cerrada por el anfitrión");
        } else if (sala.getJugadores().isEmpty()) {
            salas.remove(pin);
            System.out.println("Sala " + pin + " vacía, se elimina");
        } else if (!sala.isEnCurso()) {
            enviarATodos(sala, "ACTUALIZAR");
        }
    }

    // ---------------- Partida ----------------

    public synchronized void iniciar(String pin, int cantidadPreguntas, int segundos) {
        SalaServidor sala = salas.get(pin);
        if (sala == null || sala.isEnCurso()) {
            return;
        }
        sala.setEnCurso(true);
        enviarATodos(sala, "INICIAR");

        Thread partida = new Thread(new PartidaServidor(this, pin, cantidadPreguntas, segundos), "Partida-" + pin);
        partida.start();
    }

    public synchronized void nuevaRonda(String pin, int ronda) {
        SalaServidor sala = salas.get(pin);
        if (sala != null) {
            sala.setRondaActual(ronda);
            sala.setRespuestasRonda(0);
            enviarATodos(sala, "RONDA|" + ronda);
        }
    }

    public synchronized void registrarRespuesta(String pin, int ronda) {
        SalaServidor sala = salas.get(pin);
        if (sala != null && sala.getRondaActual() == ronda) {
            sala.setRespuestasRonda(sala.getRespuestasRonda() + 1);
            enviarATodos(sala, "RESPONDIERON|" + ronda + "|" + sala.getRespuestasRonda() + "|" + sala.getJugadores().size());
        }
    }

    public synchronized boolean todosRespondieron(String pin) {
        SalaServidor sala = salas.get(pin);
        return sala == null || sala.getRespuestasRonda() >= sala.getJugadores().size();
    }

    public synchronized boolean existeSala(String pin) {
        return salas.containsKey(pin);
    }

    public synchronized void terminar(String pin) {
        SalaServidor sala = salas.get(pin);
        if (sala != null) {
            enviarATodos(sala, "FIN");
            salas.remove(pin);
            System.out.println("Partida de la sala " + pin + " terminada");
        }
    }

    // ---------------- Envío de mensajes ----------------

    private void enviarATodos(SalaServidor sala, String mensaje) {
        for (HiloCliente jugador : new ArrayList<>(sala.getJugadores())) {
            jugador.enviar(mensaje);
        }
    }
}
