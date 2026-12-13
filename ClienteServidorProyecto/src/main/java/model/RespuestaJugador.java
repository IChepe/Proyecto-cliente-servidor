/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author gabri
 */
public class RespuestaJugador {

    private int idRespuesta;
    private int idSala;
    private int idJugadorSala;
    private int idPregunta;
    private String opcionElegida;
    private boolean esCorrecta;
    private int puntosObtenidos;

    public RespuestaJugador() {
    }

    public RespuestaJugador(int idRespuesta, int idSala, int idJugadorSala, int idPregunta,
            String opcionElegida, boolean esCorrecta, int puntosObtenidos) {
        this.idRespuesta = idRespuesta;
        this.idSala = idSala;
        this.idJugadorSala = idJugadorSala;
        this.idPregunta = idPregunta;
        this.opcionElegida = opcionElegida;
        this.esCorrecta = esCorrecta;
        this.puntosObtenidos = puntosObtenidos;
    }

    public int getIdRespuesta() {
        return idRespuesta;
    }

    public void setIdRespuesta(int idRespuesta) {
        this.idRespuesta = idRespuesta;
    }

    public int getIdSala() {
        return idSala;
    }

    public void setIdSala(int idSala) {
        this.idSala = idSala;
    }

    public int getIdJugadorSala() {
        return idJugadorSala;
    }

    public void setIdJugadorSala(int idJugadorSala) {
        this.idJugadorSala = idJugadorSala;
    }

    public int getIdPregunta() {
        return idPregunta;
    }

    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    public String getOpcionElegida() {
        return opcionElegida;
    }

    public void setOpcionElegida(String opcionElegida) {
        this.opcionElegida = opcionElegida;
    }

    public boolean isEsCorrecta() {
        return esCorrecta;
    }

    public void setEsCorrecta(boolean esCorrecta) {
        this.esCorrecta = esCorrecta;
    }

    public int getPuntosObtenidos() {
        return puntosObtenidos;
    }

    public void setPuntosObtenidos(int puntosObtenidos) {
        this.puntosObtenidos = puntosObtenidos;
    }
}
