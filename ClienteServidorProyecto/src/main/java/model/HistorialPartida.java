/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Una fila de historial_partidas: cómo terminó un jugador en una partida.
 *
 * @author gabri
 */
public class HistorialPartida {

    private int idHistorial;
    private int idSala;
    private String nombreJugador;
    private int posicion;
    private int puntajeFinal;

    public HistorialPartida() {
    }

    public HistorialPartida(int idHistorial, int idSala, String nombreJugador, int posicion, int puntajeFinal) {
        this.idHistorial = idHistorial;
        this.idSala = idSala;
        this.nombreJugador = nombreJugador;
        this.posicion = posicion;
        this.puntajeFinal = puntajeFinal;
    }

    public int getIdHistorial() {
        return idHistorial;
    }

    public void setIdHistorial(int idHistorial) {
        this.idHistorial = idHistorial;
    }

    public int getIdSala() {
        return idSala;
    }

    public void setIdSala(int idSala) {
        this.idSala = idSala;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public void setNombreJugador(String nombreJugador) {
        this.nombreJugador = nombreJugador;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public int getPuntajeFinal() {
        return puntajeFinal;
    }

    public void setPuntajeFinal(int puntajeFinal) {
        this.puntajeFinal = puntajeFinal;
    }
}
