/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fidelitas.semana10.servidorkahoot;

import java.util.ArrayList;

/**
 *
 * @author Grupo 4
 */
public class SalaServidor {

    private final String pin;
    private final ArrayList<HiloCliente> jugadores = new ArrayList<>();
    private boolean enCurso;
    private int rondaActual;
    private int respuestasRonda;

    public SalaServidor(String pin) {
        this.pin = pin;
    }

    public String getPin() {
        return pin;
    }

    public ArrayList<HiloCliente> getJugadores() {
        return jugadores;
    }

    public boolean isEnCurso() {
        return enCurso;
    }

    public void setEnCurso(boolean enCurso) {
        this.enCurso = enCurso;
    }

    public int getRondaActual() {
        return rondaActual;
    }

    public void setRondaActual(int rondaActual) {
        this.rondaActual = rondaActual;
    }

    public int getRespuestasRonda() {
        return respuestasRonda;
    }

    public void setRespuestasRonda(int respuestasRonda) {
        this.respuestasRonda = respuestasRonda;
    }
}
