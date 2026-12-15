/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.CategoriaDAO;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.SalaDAO;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.JugadorSala;
import model.Sala;
import view.CrearSalaframe;
import view.VentanaInicio;
import view.VentanaResultados;

/**
 *
 * @author Grupo 4
 */
public class ResultadosController {

    private static final int INTERVALO_ACTUALIZACION_MS = 2000;
    private static final int VECES_ACTUALIZAR = 5;

    private final VentanaResultados view;
    private final VentanaInicio vistaInicio;
    private final Sala sala;
    private final JugadorSala jugadorActual;
    private final SalaDAO salaDAO;
    private final JugadorSalaDAO jugadorSalaDAO;
    private final PreguntaDAO preguntaDAO;
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private boolean actualizando = true;

    public ResultadosController(VentanaResultados view, VentanaInicio vistaInicio, Sala sala,
            JugadorSala jugadorActual, SalaDAO salaDAO, JugadorSalaDAO jugadorSalaDAO, PreguntaDAO preguntaDAO) {
        this.view = view;
        this.vistaInicio = vistaInicio;
        this.sala = sala;
        this.jugadorActual = jugadorActual;
        this.salaDAO = salaDAO;
        this.jugadorSalaDAO = jugadorSalaDAO;
        this.preguntaDAO = preguntaDAO;

        registrarEventos();
        cargarRanking();

        iniciarActualizacion();
    }

    private void iniciarActualizacion() {
        Thread hiloActualizar = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < VECES_ACTUALIZAR; i++) {
                    try {
                        Thread.sleep(INTERVALO_ACTUALIZACION_MS);
                    } catch (InterruptedException ex) {
                        return;
                    }
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            if (actualizando) {
                                cargarRanking();
                            }
                        }
                    });
                }
            }
        }, "ActualizarResultados");
        hiloActualizar.start();
    }

    // ---------------- Eventos ----------------

    private void registrarEventos() {
        view.getBtnVolverInicio().addActionListener(e -> volverInicio());
        view.getBtnJugarOtraVez().addActionListener(e -> jugarOtraVez());

        view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                actualizando = false;
                mostrarInicio();
            }
        });
    }

    // ---------------- Ranking ----------------

    private void cargarRanking() {
        try {
            List<JugadorSala> ranking = jugadorSalaDAO.listarPorSala(sala.getIdSala());

            if (ranking.isEmpty()) {
                view.getLblGanador().setText("No hay jugadores en esta partida");
                return;
            }

            JugadorSala ganador = ranking.get(0);
            view.getLblGanador().setText("Ganador: " + ganador.getNombreJugador() + " con " + ganador.getPuntaje() + " pts");

            view.getLblNombre1().setText(ganador.getNombreJugador());
            view.getLblPuntos1().setText(ganador.getPuntaje() + " pts");
            mostrarPuesto(ranking, 1, view.getLblNombre2(), view.getLblPuntos2(), view.getPnlPuesto2());
            mostrarPuesto(ranking, 2, view.getLblNombre3(), view.getLblPuntos3(), view.getPnlPuesto3());

            view.getModeloTabla().setRowCount(0);
            int posicion = 1;
            for (JugadorSala j : ranking) {
                String nombre = j.getNombreJugador();
                if (jugadorActual != null && j.getIdJugadorSala() == jugadorActual.getIdJugadorSala()) {
                    nombre = nombre + " (tú)";
                }
                Object[] fila = {
                    posicion,
                    nombre,
                    j.getPuntaje() + " pts"
                };
                view.getModeloTabla().addRow(fila);
                posicion++;
            }
        } catch (SQLException ex) {
            actualizando = false;
            view.mostrarMensaje("Error al cargar los resultados: " + ex.getLocalizedMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarPuesto(List<JugadorSala> ranking, int indice, javax.swing.JLabel lblNombre,
            javax.swing.JLabel lblPuntos, javax.swing.JPanel pnlPuesto) {
        boolean hay = ranking.size() > indice;
        lblNombre.setVisible(hay);
        pnlPuesto.setVisible(hay);
        if (hay) {
            lblNombre.setText(ranking.get(indice).getNombreJugador());
            lblPuntos.setText(ranking.get(indice).getPuntaje() + " pts");
        }
    }

    // ---------------- Navegación ----------------

    private void volverInicio() {
        actualizando = false;
        view.dispose();
        mostrarInicio();
    }

    private void mostrarInicio() {
        if (vistaInicio != null) {
            vistaInicio.setLocationRelativeTo(null);
            vistaInicio.setVisible(true);
        }
    }

    private void jugarOtraVez() {
        volverInicio();

        String nombre = jugadorActual != null ? jugadorActual.getNombreJugador() : "";
        CrearSalaframe crearSala = new CrearSalaframe(vistaInicio, true);
        crearSala.getTxtNombreSala().setText("Sala de " + nombre);
        new CrearSalaController(crearSala, vistaInicio, nombre, salaDAO, jugadorSalaDAO, categoriaDAO, preguntaDAO);
        crearSala.setLocationRelativeTo(vistaInicio);
        crearSala.setVisible(true);
    }
}
