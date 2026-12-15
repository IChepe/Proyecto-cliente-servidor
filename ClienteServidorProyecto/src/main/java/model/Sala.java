/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.util.ArrayList;
/**
 *
 * @author Grupo 4
 */
public class Sala {

    public static final String ESTADO_ESPERA = "ESPERANDO";
    public static final String ESTADO_JUGANDO = "EN_CURSO";
    public static final String ESTADO_FINALIZADA = "FINALIZADA";

    private int idSala;
    private String pin;
    private String nombreSala;
    private Integer idCategoria;
    private int maxJugadores;
    private int cantidadPreguntas;
    private int tiempoPorPregunta;
    private String estado;

    public Sala() {
        this.estado = ESTADO_ESPERA;
    }

    public Sala(int idSala, String pin, String nombreSala, Integer idCategoria,
            int maxJugadores, int cantidadPreguntas, int tiempoPorPregunta, String estado) {
        this.idSala = idSala;
        this.pin = pin;
        this.nombreSala = nombreSala;
        this.idCategoria = idCategoria;
        this.maxJugadores = maxJugadores;
        this.cantidadPreguntas = cantidadPreguntas;
        this.tiempoPorPregunta = tiempoPorPregunta;
        this.estado = estado;
    }

    public int getIdSala() {
        return idSala;
    }

    public void setIdSala(int idSala) {
        this.idSala = idSala;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getNombreSala() {
        return nombreSala;
    }

    public void setNombreSala(String nombreSala) {
        this.nombreSala = nombreSala;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public int getMaxJugadores() {
        return maxJugadores;
    }

    public void setMaxJugadores(int maxJugadores) {
        if (maxJugadores < 2) {
            this.maxJugadores = 2;
        } else if (maxJugadores > 8) {
            this.maxJugadores = 8;
        } else {
            this.maxJugadores = maxJugadores;
        }
    }

    public int getCantidadPreguntas() {
        return cantidadPreguntas;
    }

    public void setCantidadPreguntas(int cantidadPreguntas) {
        if (cantidadPreguntas < 1) {
            this.cantidadPreguntas = 1;
        } else {
            this.cantidadPreguntas = cantidadPreguntas;
        }
    }

    public int getTiempoPorPregunta() {
        return tiempoPorPregunta;
    }

    public void setTiempoPorPregunta(int tiempoPorPregunta) {
        if (tiempoPorPregunta < 5) {
            this.tiempoPorPregunta = 5;
        } else {
            this.tiempoPorPregunta = tiempoPorPregunta;
        }
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

   
}