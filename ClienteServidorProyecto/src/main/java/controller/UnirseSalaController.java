/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.SalaDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import model.JugadorSala;
import model.Sala;
import red.ConexionServidor;
import view.UnirseSalaframe;
import view.VentanaEsperaFrame;
import view.VentanaInicio;
/**
 *
 * @author Grupo 4
 */
public class UnirseSalaController {

    private static final int MAXIMO_JUGADORES_PERMITIDO = 8;

    private final UnirseSalaframe vistaUnirse;
    private final VentanaInicio vistaInicio;
    private final SalaDAO salaDAO;
    private final JugadorSalaDAO jugadorSalaDAO;
    private final PreguntaDAO preguntaDAO;

    public UnirseSalaController(
            UnirseSalaframe vistaUnirse,
            VentanaInicio vistaInicio,
            SalaDAO salaDAO,
            JugadorSalaDAO jugadorSalaDAO,
            PreguntaDAO preguntaDAO) {
        this.vistaUnirse = vistaUnirse;
        this.vistaInicio = vistaInicio;
        this.salaDAO = salaDAO;
        this.jugadorSalaDAO = jugadorSalaDAO;
        this.preguntaDAO = preguntaDAO;

        registrarEventos();
    }

    private void registrarEventos() {
        vistaUnirse.getBtnUnirse().addActionListener(e -> unirseASala());
        vistaUnirse.getBtnCancelarU().addActionListener(e -> cancelarUnion());
    }

    private void unirseASala() {
        String pin = vistaUnirse.getTxtPinS().getText().trim();
        String nombreJugador = vistaUnirse.getTxtNombreU().getText().trim();

        if (pin.isEmpty() || nombreJugador.isEmpty()) {
            vistaUnirse.mostrarMensaje(
                    "Ingresa el PIN de la sala y tu nombre de jugador.",
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!esPinValido(pin)) {
            vistaUnirse.mostrarMensaje(
                    "El PIN debe tener exactamente 6 dígitos numéricos.",
                    "PIN inválido",
                    JOptionPane.WARNING_MESSAGE);
            vistaUnirse.getTxtPinS().requestFocus();
            return;
        }

        try {
            Sala sala = salaDAO.buscarPorPin(pin);
            if (sala == null) {
                vistaUnirse.mostrarMensaje(
                        "No se encontró ninguna sala con el PIN " + pin + ".",
                        "Sala no encontrada",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!Sala.ESTADO_ESPERA.equalsIgnoreCase(sala.getEstado())) {
                vistaUnirse.mostrarMensaje(
                        "La sala ya está en juego o finalizó.",
                        "Sala no disponible",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            List<JugadorSala> jugadoresActuales = jugadorSalaDAO.listarPorSala(sala.getIdSala());
            int limiteEfectivo = sala.getMaxJugadores();
            if (limiteEfectivo > MAXIMO_JUGADORES_PERMITIDO) {
                limiteEfectivo = MAXIMO_JUGADORES_PERMITIDO;
            }

            if (jugadoresActuales.size() >= limiteEfectivo) {
                vistaUnirse.mostrarMensaje(
                        "La sala ya alcanzó el límite de " + limiteEfectivo + " jugadores.",
                        "Sala llena",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            for (JugadorSala j : jugadoresActuales) {
                if (j.getNombreJugador().equalsIgnoreCase(nombreJugador)) {
                    vistaUnirse.mostrarMensaje(
                            "Ya hay un jugador con el nombre \"" + nombreJugador + "\" en esta sala.",
                            "Nombre en uso",
                            JOptionPane.WARNING_MESSAGE);
                    vistaUnirse.getTxtNombreU().requestFocus();
                    return;
                }
            }

            ConexionServidor conexion = new ConexionServidor();
            try {
                conexion.conectar();
            } catch (IOException ex) {
                vistaUnirse.mostrarMensaje(
                        "No se pudo conectar al servidor del juego (" + ConexionServidor.IP_SERVIDOR + "). "
                        + "Verifica que ServidorKahoot esté corriendo.",
                        "Sin servidor",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            JugadorSala nuevoJugador = new JugadorSala();
            nuevoJugador.setIdSala(sala.getIdSala());
            nuevoJugador.setNombreJugador(nombreJugador);
            nuevoJugador.setEsAnfitrion(false);
            nuevoJugador.setListo(false);
            nuevoJugador.setPuntaje(0);

            JugadorSala jugadorGuardado;
            try {
                jugadorGuardado = jugadorSalaDAO.insertarYRetornar(nuevoJugador);
            } catch (SQLException ex) {
                conexion.cerrar();
                throw ex;
            }

            vistaUnirse.dispose();
            if (vistaInicio != null) {
                vistaInicio.setVisible(false);
            }

            VentanaEsperaFrame vistaEspera = new VentanaEsperaFrame();
            new SalaController(
                    vistaEspera,
                    vistaInicio,
                    sala,
                    jugadorGuardado,
                    salaDAO,
                    jugadorSalaDAO,
                    preguntaDAO,
                    conexion);
            vistaEspera.setLocationRelativeTo(null);
            vistaEspera.setVisible(true);

        } catch (SQLException ex) {
            vistaUnirse.mostrarMensaje(
                    "Error al unirse a la sala en kahoot_db: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean esPinValido(String pin) {
        if (pin.length() != 6) {
            return false;
        }
        try {
            Integer.parseInt(pin);
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private void cancelarUnion() {
        vistaUnirse.dispose();
    }
}
