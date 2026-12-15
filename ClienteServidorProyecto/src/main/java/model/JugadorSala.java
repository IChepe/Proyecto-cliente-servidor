/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Grupo 4
 */
public class JugadorSala {

    private int idJugadorSala;
    private int idSala;
    private String nombreJugador;
    private boolean esAnfitrion;
    private boolean listo;
    private int puntaje;

    public JugadorSala() {
    }

    public JugadorSala(int idJugadorSala, int idSala, String nombreJugador,
            boolean esAnfitrion, boolean listo, int puntaje) {
        this.idJugadorSala = idJugadorSala;
        this.idSala = idSala;
        this.nombreJugador = nombreJugador;
        this.esAnfitrion = esAnfitrion;
        this.listo = listo;
        this.puntaje = puntaje;
    }

    public int getIdJugadorSala() {
        return idJugadorSala;
    }

    public void setIdJugadorSala(int idJugadorSala) {
        this.idJugadorSala = idJugadorSala;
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

    public boolean isEsAnfitrion() {
        return esAnfitrion;
    }

    public void setEsAnfitrion(boolean esAnfitrion) {
        this.esAnfitrion = esAnfitrion;
    }

    public boolean isListo() {
        return listo;
    }

    public void setListo(boolean listo) {
        this.listo = listo;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        if (puntaje < 0) {
            this.puntaje = 0;
        } else {
            this.puntaje = puntaje;
        }
    }

    public void sumarPuntos(int puntos) {
        if (puntos > 0) {
            this.puntaje += puntos;
        }
    }

    public void alternarListo() {
        if (!esAnfitrion) {
            this.listo = !this.listo;
        }
    }
}
