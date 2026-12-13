/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author gabri
 */
public class HistorialPartida {

    private int idHistorial;
    private int idSala;
    private String pinSala;
    private String nombreSala;
    private String ganadorNombre;
    private int ganadorPuntos;
    private int totalJugadores;

    public HistorialPartida() {
    }

    public HistorialPartida(int idHistorial, int idSala, String pinSala, String nombreSala,
            String ganadorNombre, int ganadorPuntos, int totalJugadores) {
        this.idHistorial = idHistorial;
        this.idSala = idSala;
        this.pinSala = pinSala;
        this.nombreSala = nombreSala;
        this.ganadorNombre = ganadorNombre;
        this.ganadorPuntos = ganadorPuntos;
        this.totalJugadores = totalJugadores;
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

    public String getPinSala() {
        return pinSala;
    }

    public void setPinSala(String pinSala) {
        this.pinSala = pinSala;
    }

    public String getNombreSala() {
        return nombreSala;
    }

    public void setNombreSala(String nombreSala) {
        this.nombreSala = nombreSala;
    }

    public String getGanadorNombre() {
        return ganadorNombre;
    }

    public void setGanadorNombre(String ganadorNombre) {
        this.ganadorNombre = ganadorNombre;
    }

    public int getGanadorPuntos() {
        return ganadorPuntos;
    }

    public void setGanadorPuntos(int ganadorPuntos) {
        this.ganadorPuntos = ganadorPuntos;
    }

    public int getTotalJugadores() {
        return totalJugadores;
    }

    public void setTotalJugadores(int totalJugadores) {
        this.totalJugadores = totalJugadores;
    }
}
