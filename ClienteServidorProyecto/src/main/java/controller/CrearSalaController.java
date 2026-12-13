/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import dao.CategoriaDAO;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.SalaDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;
import javax.swing.JOptionPane;
import model.Categoria;
import model.JugadorSala;
import model.Sala;
import view.CrearSalaframe;
import view.VentanaEsperaFrame;
import view.VentanaInicio;
/**
 *
 * @author gabri
 */
public class CrearSalaController implements ActionListener {

    private static final int MIN_JUGADORES = 2;
    private static final int MAX_JUGADORES = 8;

    private final CrearSalaframe vistaCrearSala;
    private final VentanaInicio vistaInicio;
    private final String nombreAnfitrion;
    private final SalaDAO salaDAO;
    private final JugadorSalaDAO jugadorSalaDAO;
    private final CategoriaDAO categoriaDAO;
    private final PreguntaDAO preguntaDAO;
    private final Random aleatorio;

    public CrearSalaController(
            CrearSalaframe vistaCrearSala,
            VentanaInicio vistaInicio,
            String nombreAnfitrion,
            SalaDAO salaDAO,
            JugadorSalaDAO jugadorSalaDAO,
            CategoriaDAO categoriaDAO,
            PreguntaDAO preguntaDAO) {
        this.vistaCrearSala = vistaCrearSala;
        this.vistaInicio = vistaInicio;
        this.nombreAnfitrion = nombreAnfitrion;
        this.salaDAO = salaDAO;
        this.jugadorSalaDAO = jugadorSalaDAO;
        this.categoriaDAO = categoriaDAO;
        this.preguntaDAO = preguntaDAO;
        this.aleatorio = new Random();

        registrarEventos();
        cargarCategorias();
    }

    private void registrarEventos() {
        vistaCrearSala.getBtnCrear().addActionListener(this);
        vistaCrearSala.getBtnCancelarS().addActionListener(this);
    }

    private void cargarCategorias() {
        vistaCrearSala.getCmbCategoria().removeAllItems();
        vistaCrearSala.getCmbCategoria().addItem("Todas las categorías");

        try {
            List<Categoria> categorias = categoriaDAO.listarTodos();
            for (Categoria cat : categorias) {
                vistaCrearSala.getCmbCategoria().addItem(cat.getNombre());
            }
            vistaCrearSala.getCmbCategoria().setSelectedIndex(0);
        } catch (SQLException ex) {
            vistaCrearSala.mostrarMensaje(
                    "No se pudieron cargar las categorías: " + ex.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();

        if (origen == vistaCrearSala.getBtnCrear()) {
            crearSalaYEntrar();
        } else if (origen == vistaCrearSala.getBtnCancelarS()) {
            cancelarCreacion();
        }
    }

    private void crearSalaYEntrar() {
        String nombreSala = vistaCrearSala.getTxtNombreSala().getText().trim();
        Object catObj = vistaCrearSala.getCmbCategoria().getSelectedItem();
        Object maxObj = vistaCrearSala.getCmbMaxJugadores().getSelectedItem();
        Object cantObj = vistaCrearSala.getCmbCantidadPreguntas().getSelectedItem();
        Object tiempoObj = vistaCrearSala.getCmbTiempo().getSelectedItem();

        if (nombreSala.isEmpty()) {
            vistaCrearSala.mostrarMensaje(
                    "El nombre de la sala es obligatorio.",
                    "Validación",
                    JOptionPane.ERROR_MESSAGE);
            vistaCrearSala.getTxtNombreSala().requestFocus();
            return;
        }

        if (maxObj == null || cantObj == null || tiempoObj == null) {
            vistaCrearSala.mostrarMensaje(
                    "Las opciones seleccionadas no son válidas.",
                    "Validación",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int maxJugadores;
        int cantidadPreguntas;
        int tiempoPorPregunta;

        try {
            maxJugadores = Integer.parseInt(maxObj.toString().trim().split("\\s+")[0]);
            cantidadPreguntas = Integer.parseInt(cantObj.toString().trim().split("\\s+")[0]);
            tiempoPorPregunta = Integer.parseInt(tiempoObj.toString().trim().split("\\s+")[0]);
        } catch (NumberFormatException ex) {
            vistaCrearSala.mostrarMensaje(
                    "Las opciones seleccionadas no son válidas.",
                    "Validación",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (maxJugadores < MIN_JUGADORES || maxJugadores > MAX_JUGADORES) {
            vistaCrearSala.mostrarMensaje(
                    "La cantidad de jugadores debe estar entre " + MIN_JUGADORES + " y " + MAX_JUGADORES + ".",
                    "Capacidad inválida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (cantidadPreguntas < 1) {
            vistaCrearSala.mostrarMensaje(
                    "Selecciona al menos 1 pregunta.",
                    "Cantidad inválida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String nombreCategoria = catObj != null ? catObj.toString() : "Todas las categorías";
            Integer idCategoria = obtenerIdCategoria(nombreCategoria);
            String pinUnico = generarPinUnico();

            Sala sala = new Sala();
            sala.setPin(pinUnico);
            sala.setNombreSala(nombreSala);
            sala.setIdCategoria(idCategoria);
            sala.setMaxJugadores(maxJugadores);
            sala.setCantidadPreguntas(cantidadPreguntas);
            sala.setTiempoPorPregunta(tiempoPorPregunta);
            sala.setEstado("ESPERA");

            Sala salaGuardada = salaDAO.insertarYRetornar(sala);
            if (salaGuardada == null || salaGuardada.getIdSala() <= 0) {
                vistaCrearSala.mostrarMensaje(
                        "No se pudo registrar la sala en kahoot_db.",
                        "Error al guardar",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            JugadorSala anfitrion = new JugadorSala();
            anfitrion.setIdSala(salaGuardada.getIdSala());
            anfitrion.setNombreJugador(nombreAnfitrion);
            anfitrion.setEsAnfitrion(true);
            anfitrion.setListo(true);
            anfitrion.setPuntaje(0);

            JugadorSala anfitrionGuardado = jugadorSalaDAO.insertarYRetornar(anfitrion);

            vistaCrearSala.dispose();
            if (vistaInicio != null) {
                vistaInicio.setVisible(false);
            }

            VentanaEsperaFrame espera = new VentanaEsperaFrame();
            new SalaController(
                    espera,
                    vistaInicio,
                    salaGuardada,
                    anfitrionGuardado,
                    salaDAO,
                    jugadorSalaDAO,
                    preguntaDAO);
            espera.setLocationRelativeTo(null);
            espera.setVisible(true);

        } catch (SQLException ex) {
            vistaCrearSala.mostrarMensaje(
                    "Error al crear la sala en la base de datos: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarCreacion() {
        vistaCrearSala.dispose();
    }

    private Integer obtenerIdCategoria(String nombreCategoria) throws SQLException {
        if (nombreCategoria == null
                || nombreCategoria.trim().isEmpty()
                || "Todas las categorías".equalsIgnoreCase(nombreCategoria.trim())) {
            return null;
        }

        List<Categoria> categorias = categoriaDAO.listarTodos();
        for (Categoria cat : categorias) {
            if (cat.getNombre().equalsIgnoreCase(nombreCategoria.trim())) {
                return cat.getIdCategoria();
            }
        }
        return null;
    }

    private String generarPinUnico() throws SQLException {
        String pin;
        do {
            int valor = aleatorio.nextInt(9000) + 1000;
            pin = String.valueOf(valor);
        } while (salaDAO.buscarPorPin(pin) != null);
        return pin;
    }
}
