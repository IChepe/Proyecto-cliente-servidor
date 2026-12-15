/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import dao.HistorialPartidaDAO;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.RespuestaJugadorDAO;
import dao.SalaDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.HistorialPartida;
import model.JugadorSala;
import model.Pregunta;
import model.RespuestaJugador;
import model.Sala;
import red.ConexionServidor;
import red.EscuchaServidor;
import view.VentanaInicio;
import view.VentanaJuego;
import view.VentanaResultados;
/**
 *
 * @author Grupo 4
 */
public class PartidaController implements EscuchaServidor {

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
    private final ConexionServidor conexion;
    private final RespuestaJugadorDAO respuestaDAO = new RespuestaJugadorDAO();
    private final HistorialPartidaDAO historialDAO = new HistorialPartidaDAO();

    private List<Pregunta> preguntasPartida;
    private int indicePreguntaActual;
    private int tiempoRestante;
    private int tiempoTotalRonda;
    private String opcionSeleccionada;
    private boolean respuestaConfirmada;
    private boolean partidaTerminada;
    private int turnoTemporizador;

    public PartidaController(
            VentanaJuego vistaJuego,
            VentanaInicio vistaInicio,
            Sala sala,
            JugadorSala jugadorActual,
            List<JugadorSala> jugadoresSala,
            SalaDAO salaDAO,
            JugadorSalaDAO jugadorSalaDAO,
            PreguntaDAO preguntaDAO,
            ConexionServidor conexion) {
        this.vistaJuego = vistaJuego;
        this.vistaInicio = vistaInicio;
        this.sala = sala;
        this.jugadorActual = jugadorActual;
        this.jugadoresSala = jugadoresSala;
        this.salaDAO = salaDAO;
        this.jugadorSalaDAO = jugadorSalaDAO;
        this.preguntaDAO = preguntaDAO;
        this.conexion = conexion;
        this.indicePreguntaActual = 0;

        registrarEventos();
        cargarPreguntas();

        conexion.setEscucha(this);
    }

    // ---------------- Eventos y preguntas ----------------

    private void registrarEventos() {
        vistaJuego.getBtnOpcionA().addActionListener(e -> seleccionarOpcion("A"));
        vistaJuego.getBtnOpcionB().addActionListener(e -> seleccionarOpcion("B"));
        vistaJuego.getBtnOpcionC().addActionListener(e -> seleccionarOpcion("C"));
        vistaJuego.getBtnOpcionD().addActionListener(e -> seleccionarOpcion("D"));
        vistaJuego.getBtnConfirmar().addActionListener(e -> confirmarRespuesta(false));
    }

    private void cargarPreguntas() {
        try {
            List<Pregunta> disponibles;
            if (sala.getIdCategoria() != null) {
                disponibles = preguntaDAO.listarPorCategoria(sala.getIdCategoria());
            } else {
                disponibles = preguntaDAO.listarTodos();
            }
            preguntasPartida = elegirPreguntas(disponibles, sala.getCantidadPreguntas(), sala.getIdSala());

            vistaJuego.getBarraRondas().setMinimum(0);
            vistaJuego.getBarraRondas().setMaximum(preguntasPartida.size());
            vistaJuego.getLblPregunta().setText("¡Prepárate! La partida está por comenzar...");
            habilitarOpciones(false);
            vistaJuego.getBtnConfirmar().setEnabled(false);
            respuestaConfirmada = true;
        } catch (SQLException ex) {
            vistaJuego.mostrarMensaje(
                    "Error al cargar preguntas de la partida: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
            finalizarYVolverInicio();
        }
    }

    private List<Pregunta> elegirPreguntas(List<Pregunta> disponibles, int cantidad, int semilla) {
        Random aleatorio = new Random(semilla);
        List<Pregunta> elegidas = new ArrayList<>();
        while (elegidas.size() < cantidad && !disponibles.isEmpty()) {
            int indice = aleatorio.nextInt(disponibles.size());
            elegidas.add(disponibles.remove(indice));
        }
        return elegidas;
    }

    // ---------------- Mensajes del servidor ----------------

    @Override
    public void mensajeRecibido(String mensaje) {
        if (partidaTerminada) {
            return;
        }
        String[] partes = mensaje.split("\\|");

        if (partes[0].equals("RONDA")) {
            indicePreguntaActual = Integer.parseInt(partes[1]) - 1;
            mostrarPreguntaActual();
        } else if (partes[0].equals("RESPONDIERON")) {
            if (Integer.parseInt(partes[1]) == indicePreguntaActual + 1) {
                vistaJuego.getLblRecibidas().setText("Respuestas recibidas: " + partes[2] + " / " + partes[3]);
            }
        } else if (partes[0].equals("FIN")) {
            finalizarPartida();
        } else if (partes[0].equals("DESCONECTADO")) {
            vistaJuego.mostrarMensaje(
                    "Se perdió la conexión con el servidor del juego.",
                    "Sin servidor",
                    JOptionPane.ERROR_MESSAGE);
            finalizarYVolverInicio();
        }
    }

    // ---------------- Rondas y temporizador ----------------

    private void mostrarPreguntaActual() {
        if (preguntasPartida == null || indicePreguntaActual >= preguntasPartida.size()) {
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

        tiempoTotalRonda = sala.getTiempoPorPregunta() > 0 ? sala.getTiempoPorPregunta() : 20;
        tiempoRestante = tiempoTotalRonda;
        vistaJuego.getLblTiempo().setText(String.valueOf(tiempoRestante));

        iniciarTemporizador();
    }

    private void iniciarTemporizador() {
        turnoTemporizador++;
        int turno = turnoTemporizador;
        int segundos = tiempoTotalRonda;

        Thread hiloTiempo = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int s = 0; s < segundos; s++) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ex) {
                        return;
                    }
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            pasarUnSegundo(turno);
                        }
                    });
                }
            }
        }, "Temporizador");
        hiloTiempo.start();
    }

    private void pasarUnSegundo(int turno) {
        if (turno != turnoTemporizador || partidaTerminada) {
            return;
        }
        tiempoRestante--;
        vistaJuego.getLblTiempo().setText(String.valueOf(tiempoRestante));
        if (tiempoRestante <= 0) {
            detenerTemporizador();
            if (!respuestaConfirmada) {
                confirmarRespuesta(true);
            }
        }
    }

    private void detenerTemporizador() {
        turnoTemporizador++;
    }

    // ---------------- Selección de opciones ----------------

    private void seleccionarOpcion(String letra) {
        if (respuestaConfirmada) {
            return;
        }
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

    // ---------------- Respuestas ----------------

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
            puntosGanados = PUNTOS_BASE_CORRECTA;
            if (tiempoTotalRonda > 0 && tiempoRestante > 0) {
                puntosGanados = puntosGanados + BONUS_MAX_VELOCIDAD * tiempoRestante / tiempoTotalRonda;
            }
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

        guardarRespuesta(actual, esCorrecta, puntosGanados);

        conexion.enviar("RESPUESTA|" + sala.getPin() + "|" + (indicePreguntaActual + 1));

        String mensajeResultado = esCorrecta
                ? "¡Correcto! Ganaste +" + puntosGanados + " puntos."
                : "Respuesta incorrecta o tiempo agotado. Correcta: " + actual.getRespuestaCorrecta() + ".";
        vistaJuego.mostrarMensaje(mensajeResultado, "Resultado de ronda", JOptionPane.INFORMATION_MESSAGE);
    }

    private void guardarRespuesta(Pregunta actual, boolean esCorrecta, int puntosGanados) {
        if (opcionSeleccionada == null || jugadorActual == null) {
            return;
        }

        RespuestaJugador respuesta = new RespuestaJugador();
        respuesta.setIdSala(sala.getIdSala());
        respuesta.setIdJugadorSala(jugadorActual.getIdJugadorSala());
        respuesta.setIdPregunta(actual.getIdPregunta());
        respuesta.setNumeroRonda(indicePreguntaActual + 1);
        respuesta.setOpcionElegida(opcionSeleccionada);
        respuesta.setEsCorrecta(esCorrecta);
        respuesta.setPuntosObtenidos(puntosGanados);

        try {
            respuestaDAO.insertar(respuesta);
        } catch (SQLException ex) {
            vistaJuego.mostrarMensaje(
                    "No se pudo guardar la respuesta: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------------- Fin de la partida ----------------

    private void finalizarPartida() {
        partidaTerminada = true;
        detenerTemporizador();
        conexion.cerrar();
        try {
            salaDAO.actualizarEstado(sala.getIdSala(), Sala.ESTADO_FINALIZADA);
            guardarHistorial();
        } catch (SQLException ex) {
            vistaJuego.mostrarMensaje(
                    "Aviso al cerrar la partida: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.WARNING_MESSAGE);
        }

        vistaJuego.dispose();
        VentanaResultados vistaResultados = new VentanaResultados();
        new ResultadosController(vistaResultados, vistaInicio, sala, jugadorActual,
                salaDAO, jugadorSalaDAO, preguntaDAO);
        vistaResultados.setLocationRelativeTo(null);
        vistaResultados.setVisible(true);
    }

    private void guardarHistorial() throws SQLException {
        if (jugadorActual == null) {
            return;
        }

        List<JugadorSala> ranking = jugadorSalaDAO.listarPorSala(sala.getIdSala());
        int posicion = 1;
        for (JugadorSala j : ranking) {
            if (j.getIdJugadorSala() == jugadorActual.getIdJugadorSala()) {
                break;
            }
            posicion++;
        }

        HistorialPartida historial = new HistorialPartida();
        historial.setIdSala(sala.getIdSala());
        historial.setNombreJugador(jugadorActual.getNombreJugador());
        historial.setPosicion(posicion);
        historial.setPuntajeFinal(jugadorActual.getPuntaje());
        historialDAO.insertar(historial);
    }

    private void finalizarYVolverInicio() {
        partidaTerminada = true;
        detenerTemporizador();
        conexion.cerrar();
        vistaJuego.dispose();
        if (vistaInicio != null) {
            vistaInicio.setLocationRelativeTo(null);
            vistaInicio.setVisible(true);
        }
    }
}
