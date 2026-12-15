/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import dao.CategoriaDAO;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.SalaDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import model.Categoria;
import model.JugadorSala;
import model.Sala;
import red.ConexionServidor;
import view.CrearSalaframe;
import view.VentanaEsperaFrame;
import view.VentanaGestionPreguntas;
import view.VentanaInicio;
/**
 *
 * @author Grupo 4
 */
public class CrearSalaController {

    private static final int MIN_JUGADORES = 2;
    private static final int MAX_JUGADORES = 8;

    private final CrearSalaframe vistaCrearSala;
    private final VentanaInicio vistaInicio;
    private final String nombreAnfitrion;
    private final SalaDAO salaDAO;
    private final JugadorSalaDAO jugadorSalaDAO;
    private final CategoriaDAO categoriaDAO;
    private final PreguntaDAO preguntaDAO;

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

        registrarEventos();
        cargarCategorias();
    }

    private void registrarEventos() {
        vistaCrearSala.getBtnCrear().addActionListener(e -> crearSalaYEntrar());
        vistaCrearSala.getBtnCancelarS().addActionListener(e -> cancelarCreacion());
    }

    private void cargarCategorias() {
        vistaCrearSala.getCmbCategoria().removeAllItems();

        try {
            List<Categoria> categorias = categoriaDAO.listarTodos();
            for (Categoria cat : categorias) {
                vistaCrearSala.getCmbCategoria().addItem(cat.getNombre());
            }
            if (vistaCrearSala.getCmbCategoria().getItemCount() > 0) {
                vistaCrearSala.getCmbCategoria().setSelectedIndex(0);
            }
        } catch (SQLException ex) {
            vistaCrearSala.mostrarMensaje(
                    "No se pudieron cargar las categorías: " + ex.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE);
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
            String nombreCategoria = catObj != null ? catObj.toString() : null;
            Integer idCategoria = obtenerIdCategoria(nombreCategoria);
            if (idCategoria == null) {
                int respuesta = vistaCrearSala.pedirConfirmacion(
                        "No hay una categoría seleccionada.\n¿Quieres ir al Banco de preguntas para crear una?",
                        "Sin categoría",
                        JOptionPane.YES_NO_OPTION);
                if (respuesta == JOptionPane.YES_OPTION) {
                    irABancoDePreguntas();
                }
                return;
            }

            int disponibles = preguntaDAO.listarPorCategoria(idCategoria).size();
            if (disponibles < cantidadPreguntas) {
                int respuesta = vistaCrearSala.pedirConfirmacion(
                        "La categoría \"" + nombreCategoria + "\" tiene " + disponibles
                        + " pregunta(s) y la sala necesita " + cantidadPreguntas + ".\n"
                        + "¿Quieres ir al Banco de preguntas para agregarlas?",
                        "Faltan preguntas",
                        JOptionPane.YES_NO_OPTION);
                if (respuesta == JOptionPane.YES_OPTION) {
                    irABancoDePreguntas();
                }
                return;
            }

            ConexionServidor conexion = new ConexionServidor();
            try {
                conexion.conectar();
            } catch (IOException ex) {
                vistaCrearSala.mostrarMensaje(
                        "No se pudo conectar al servidor del juego (" + ConexionServidor.IP_SERVIDOR + "). "
                        + "Verifica que ServidorKahoot esté corriendo.",
                        "Sin servidor",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Sala sala = new Sala();
            sala.setNombreSala(nombreSala);
            sala.setIdCategoria(idCategoria);
            sala.setMaxJugadores(maxJugadores);
            sala.setCantidadPreguntas(cantidadPreguntas);
            sala.setTiempoPorPregunta(tiempoPorPregunta);
            sala.setEstado(Sala.ESTADO_ESPERA);

            Sala salaGuardada = salaDAO.insertarYRetornar(sala);
            if (salaGuardada == null || salaGuardada.getIdSala() <= 0) {
                conexion.cerrar();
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

            JugadorSala anfitrionGuardado;
            try {
                anfitrionGuardado = jugadorSalaDAO.insertarYRetornar(anfitrion);
            } catch (SQLException ex) {
                conexion.cerrar();
                throw ex;
            }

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
                    preguntaDAO,
                    conexion);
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

    private void irABancoDePreguntas() {
        vistaCrearSala.dispose();
        VentanaGestionPreguntas gestionPreguntas = new VentanaGestionPreguntas();
        new GestionPreguntasController(gestionPreguntas, vistaInicio, preguntaDAO, categoriaDAO);
        gestionPreguntas.setLocationRelativeTo(null);
        gestionPreguntas.setVisible(true);
        if (vistaInicio != null) {
            vistaInicio.setVisible(false);
        }
    }

    private Integer obtenerIdCategoria(String nombreCategoria) throws SQLException {
        if (nombreCategoria == null || nombreCategoria.trim().isEmpty()) {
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
}
