/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.SalaDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import model.JugadorSala;
import model.Pregunta;
import model.Sala;
import view.VentanaInicio;
import view.VentanaJuego;
import view.VentanaResultados;
/**
 *
 * @author gabri
 */
public class PartidaController implements ActionListener {

    private static final int PUNTOS_BASE_CORRECTA = 1000;
    private static final int BONUS_MAX_VELOCIDAD = 500;

    private final VentanaJuego vistaJuego;
    private final VentanaInicio vistaInicio;
    private final Sala sala;
    private final JugadorSala jugadorActual;
    private final List<JugadorSala> jugadoresSala;
    private final SalaDAO salaDAO;
    private final JugadorSalaDAO jugadorSalaDAO;
    private final PreguntaDAO preguntaDAO;

    private List<Pregunta> preguntasPartida;
    private int indicePreguntaActual;
    private int tiempoRestante;
    private int tiempoTotalRonda;
    private String opcionSeleccionada;
    private boolean respuestaConfirmada;
    private Timer temporizador;

    public PartidaController(
            VentanaJuego vistaJuego,
            VentanaInicio vistaInicio,
            Sala sala,
            JugadorSala jugadorActual,
            List<JugadorSala> jugadoresSala,
            SalaDAO salaDAO,
            JugadorSalaDAO jugadorSalaDAO,
            PreguntaDAO preguntaDAO) {
        this.vistaJuego = vistaJuego;
        this.vistaInicio = vistaInicio;
        this.sala = sala;
        this.jugadorActual = jugadorActual;
        this.jugadoresSala = jugadoresSala;
        this.salaDAO = salaDAO;
        this.jugadorSalaDAO = jugadorSalaDAO;
        this.preguntaDAO = preguntaDAO;
        this.indicePreguntaActual = 0;

        registrarEventos();
        cargarPreguntasYArrancar();
    }

    private void registrarEventos() {
        vistaJuego.getBtnOpcionA().addActionListener(this);
        vistaJuego.getBtnOpcionB().addActionListener(this);
        vistaJuego.getBtnOpcionC().addActionListener(this);
        vistaJuego.getBtnOpcionD().addActionListener(this);
        vistaJuego.getBtnConfirmar().addActionListener(this);
    }

    private void cargarPreguntasYArrancar() {
        try {
            List<Pregunta> disponibles;
            if (sala != null && sala.getIdCategoria() != null && sala.getIdCategoria() > 0) {
                disponibles = preguntaDAO.listarPorCategoria(sala.getIdCategoria());
            } else {
                disponibles = preguntaDAO.listarTodos();
            }

            if (disponibles.isEmpty()) {
                vistaJuego.mostrarMensaje(
                        "No hay preguntas disponibles para iniciar la partida.",
                        "Sin preguntas",
                        JOptionPane.WARNING_MESSAGE);
                finalizarYVolverInicio();
                return;
            }

            Collections.shuffle(disponibles);
            int limite = sala != null
                    ? Math.min(sala.getCantidadPreguntas(), disponibles.size())
                    : disponibles.size();
            this.preguntasPartida = disponibles.subList(0, limite);

            vistaJuego.getBarraRondas().setMinimum(0);
            vistaJuego.getBarraRondas().setMaximum(preguntasPartida.size());

            mostrarPreguntaActual();
        } catch (SQLException ex) {
            vistaJuego.mostrarMensaje(
                    "Error al cargar preguntas de la partida: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
            finalizarYVolverInicio();
        }
    }

    private void mostrarPreguntaActual() {
        if (indicePreguntaActual >= preguntasPartida.size()) {
            finalizarPartida();
            return;
        }

        Pregunta actual = preguntasPartida.get(indicePreguntaActual);
        opcionSeleccionada = null;
        respuestaConfirmada = false;

        int numeroRonda = indicePreguntaActual + 1;
        int totalRondas = preguntasPartida.size();

        vistaJuego.getLblRonda().setText("Ronda " + numeroRonda + " de " + totalRondas);
        vistaJuego.getBarraRondas().setValue(numeroRonda);
        vistaJuego.getLblNumPregunta().setText("PREGUNTA " + numeroRonda);
        vistaJuego.getLblCategoria().setText(
                actual.getNombreCategoria() != null ? actual.getNombreCategoria() : "General");
        vistaJuego.getLblPregunta().setText("<html>" + actual.getEnunciado() + "</html>");

        vistaJuego.getBtnOpcionA().setText("A: " + actual.getOpcionA());
        vistaJuego.getBtnOpcionB().setText("B: " + actual.getOpcionB());
        vistaJuego.getBtnOpcionC().setText("C: " + actual.getOpcionC());
        vistaJuego.getBtnOpcionD().setText("D: " + actual.getOpcionD());

        limpiarSeleccionBotones();
        habilitarOpciones(true);
        vistaJuego.getBtnConfirmar().setEnabled(true);

        int totalJugadores = jugadoresSala != null ? jugadoresSala.size() : 1;
        vistaJuego.getLblRecibidas().setText("Respuestas recibidas: 0 / " + totalJugadores);

        tiempoTotalRonda = sala != null && sala.getTiempoPorPregunta() > 0
                ? sala.getTiempoPorPregunta()
                : 20;
        tiempoRestante = tiempoTotalRonda;
        vistaJuego.getLblTiempo().setText(String.valueOf(tiempoRestante));

        iniciarTemporizador();
    }

    private void iniciarTemporizador() {
        detenerTemporizador();
        temporizador = new Timer(1000, e -> {
            tiempoRestante--;
            vistaJuego.getLblTiempo().setText(String.valueOf(Math.max(0, tiempoRestante)));
            if (tiempoRestante <= 0) {
                detenerTemporizador();
                if (!respuestaConfirmada) {
                    confirmarRespuesta(true);
                } else {
                    avanzarSiguientePregunta();
                }
            }
        });
        temporizador.start();
    }

    private void detenerTemporizador() {
        if (temporizador != null) {
            temporizador.stop();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();

        if (respuestaConfirmada) {
            return;
        }

        if (origen == vistaJuego.getBtnOpcionA()) {
            seleccionarOpcion("A");
        } else if (origen == vistaJuego.getBtnOpcionB()) {
            seleccionarOpcion("B");
        } else if (origen == vistaJuego.getBtnOpcionC()) {
            seleccionarOpcion("C");
        } else if (origen == vistaJuego.getBtnOpcionD()) {
            seleccionarOpcion("D");
        } else if (origen == vistaJuego.getBtnConfirmar()) {
            confirmarRespuesta(false);
        }
    }

    private void seleccionarOpcion(String letra) {
        this.opcionSeleccionada = letra;
        vistaJuego.getBtnOpcionA().setSelected("A".equals(letra));
        vistaJuego.getBtnOpcionB().setSelected("B".equals(letra));
        vistaJuego.getBtnOpcionC().setSelected("C".equals(letra));
        vistaJuego.getBtnOpcionD().setSelected("D".equals(letra));
    }

    private void limpiarSeleccionBotones() {
        vistaJuego.getBtnOpcionA().setSelected(false);
        vistaJuego.getBtnOpcionB().setSelected(false);
        vistaJuego.getBtnOpcionC().setSelected(false);
        vistaJuego.getBtnOpcionD().setSelected(false);
    }

    private void habilitarOpciones(boolean habilitar) {
        vistaJuego.getBtnOpcionA().setEnabled(habilitar);
        vistaJuego.getBtnOpcionB().setEnabled(habilitar);
        vistaJuego.getBtnOpcionC().setEnabled(habilitar);
        vistaJuego.getBtnOpcionD().setEnabled(habilitar);
    }

    private void confirmarRespuesta(boolean porTiempoAgotado) {
        if (respuestaConfirmada) {
            return;
        }

        if (!porTiempoAgotado && (opcionSeleccionada == null || opcionSeleccionada.isEmpty())) {
            vistaJuego.mostrarMensaje(
                    "Selecciona una opción (A, B, C o D) antes de confirmar.",
                    "Sin respuesta",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        respuestaConfirmada = true;
        detenerTemporizador();
        habilitarOpciones(false);
        vistaJuego.getBtnConfirmar().setEnabled(false);

        Pregunta actual = preguntasPartida.get(indicePreguntaActual);
        boolean esCorrecta = opcionSeleccionada != null
                && opcionSeleccionada.equalsIgnoreCase(actual.getRespuestaCorrecta());

        int puntosGanados = 0;
        if (esCorrecta && jugadorActual != null) {
            double proporcionTiempo = tiempoTotalRonda > 0
                    ? Math.max(0.0, (double) tiempoRestante / tiempoTotalRonda)
                    : 0.0;
            puntosGanados = PUNTOS_BASE_CORRECTA + (int) Math.round(BONUS_MAX_VELOCIDAD * proporcionTiempo);
            jugadorActual.setPuntaje(jugadorActual.getPuntaje() + puntosGanados);

            try {
                jugadorSalaDAO.actualizarPuntaje(
                        jugadorActual.getIdJugadorSala(),
                        jugadorActual.getPuntaje());
            } catch (SQLException ex) {
                vistaJuego.mostrarMensaje(
                        "No se pudo guardar el puntaje en kahoot_db: " + ex.getMessage(),
                        "Error SQL",
                        JOptionPane.WARNING_MESSAGE);
            }
        }

        int totalJugadores = jugadoresSala != null ? jugadoresSala.size() : 1;
        vistaJuego.getLblRecibidas().setText("Respuestas recibidas: " + totalJugadores + " / " + totalJugadores);

        String mensajeResultado = esCorrecta
                ? "¡Correcto! Ganaste +" + puntosGanados + " puntos."
                : "Respuesta incorrecta o tiempo agotado. Correcta: " + actual.getRespuestaCorrecta() + ".";
        vistaJuego.mostrarMensaje(mensajeResultado, "Resultado de ronda", JOptionPane.INFORMATION_MESSAGE);

        avanzarSiguientePregunta();
    }

    private void avanzarSiguientePregunta() {
        indicePreguntaActual++;
        mostrarPreguntaActual();
    }

    private void finalizarPartida() {
        detenerTemporizador();
        try {
            if (sala != null) {
                salaDAO.actualizarEstado(sala.getIdSala(), Sala.ESTADO_FINALIZADA);
            }
        } catch (SQLException ex) {
            vistaJuego.mostrarMensaje(
                    "Aviso al cerrar la sala: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.WARNING_MESSAGE);
        }

        vistaJuego.dispose();
        VentanaResultados vistaResultados = new VentanaResultados();
        vistaResultados.setLocationRelativeTo(null);
        vistaResultados.setVisible(true);
    }

    private void finalizarYVolverInicio() {
        detenerTemporizador();
        vistaJuego.dispose();
        if (vistaInicio != null) {
            vistaInicio.setLocationRelativeTo(null);
            vistaInicio.setVisible(true);
        } 
    }
}
