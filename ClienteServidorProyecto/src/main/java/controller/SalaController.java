/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.SalaDAO;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.JugadorSala;
import model.Pregunta;
import model.Sala;
import red.ConexionServidor;
import red.EscuchaServidor;
import view.VentanaEsperaFrame;
import view.VentanaInicio;
import view.VentanaJuego;
/**
 *
 * @author Grupo 4
 */
public class SalaController implements ActionListener, EscuchaServidor {

    private static final int MIN_JUGADORES_PARA_INICIAR = 2;
    private static final int MAX_JUGADORES_PERMITIDOS = 8;

    private final VentanaEsperaFrame vistaEspera;
    private final VentanaInicio vistaInicio;
    private final SalaDAO salaDAO;
    private final JugadorSalaDAO jugadorSalaDAO;
    private final PreguntaDAO preguntaDAO;
    private final ConexionServidor conexion;

    private Sala salaActual;
    private JugadorSala jugadorActual;
    private boolean partidaIniciada;
    private boolean saliendoDeSala;

    public SalaController(
            VentanaEsperaFrame vistaEspera,
            VentanaInicio vistaInicio,
            Sala salaActual,
            JugadorSala jugadorActual,
            SalaDAO salaDAO,
            JugadorSalaDAO jugadorSalaDAO,
            PreguntaDAO preguntaDAO,
            ConexionServidor conexion) {
        this.vistaEspera = vistaEspera;
        this.vistaInicio = vistaInicio;
        this.salaActual = salaActual;
        this.jugadorActual = jugadorActual;
        this.salaDAO = salaDAO;
        this.jugadorSalaDAO = jugadorSalaDAO;
        this.preguntaDAO = preguntaDAO;
        this.conexion = conexion;
        this.partidaIniciada = false;
        this.saliendoDeSala = false;

        inicializarVista();
        registrarEventos();

        conexion.setEscucha(this);
        conexion.enviar("UNIRSE|" + salaActual.getPin() + "|" + (jugadorActual.isEsAnfitrion() ? "1" : "0"));
        refrescarEstadoSala();
    }

    // ---------------- Vista y eventos ----------------

    private void inicializarVista() {
        if (salaActual != null) {
            vistaEspera.getSetCodigo().setText(salaActual.getPin());
            vistaEspera.getLblNombreSala().setText(salaActual.getNombreSala());

            int maxJug = Math.min(salaActual.getMaxJugadores(), MAX_JUGADORES_PERMITIDOS);
            vistaEspera.getBarraProgreso().setMinimum(0);
            vistaEspera.getBarraProgreso().setMaximum(maxJug);

            String detalle = salaActual.getCantidadPreguntas() + " preguntas · "
                    + salaActual.getTiempoPorPregunta() + " s";
            vistaEspera.getLblDetalleSala().setText(detalle);
        }

        boolean esAnfitrion = jugadorActual != null && jugadorActual.isEsAnfitrion();
        vistaEspera.getBtnIniciarP().setVisible(esAnfitrion);
        vistaEspera.getBtnIniciarP().setEnabled(esAnfitrion);

        if (esAnfitrion) {
            vistaEspera.getLblAviso().setText("Eres el anfitrión: inicia cuando estén listos");
        } else {
            vistaEspera.getLblAviso().setText("Esperando a que el anfitrión inicie la partida");
        }

        actualizarTextoBotonListo();
    }

    private void registrarEventos() {
        vistaEspera.getBtnCopiarPin().addActionListener(this);
        vistaEspera.getBtnEstado().addActionListener(this);
        vistaEspera.getBtnIniciarP().addActionListener(this);
        vistaEspera.getBtnSalirSala().addActionListener(this);

        vistaEspera.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                solicitarSalidaSala();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();

        if (origen == vistaEspera.getBtnCopiarPin()) {
            copiarPinAlPortapapeles();
        } else if (origen == vistaEspera.getBtnEstado()) {
            alternarEstadoListo();
        } else if (origen == vistaEspera.getBtnIniciarP()) {
            iniciarPartidaComoAnfitrion();
        } else if (origen == vistaEspera.getBtnSalirSala()) {
            solicitarSalidaSala();
        }
    }

    // ---------------- Mensajes del servidor ----------------

    @Override
    public void mensajeRecibido(String mensaje) {
        if (partidaIniciada || saliendoDeSala) {
            return;
        }

        if (mensaje.equals("ACTUALIZAR")) {
            refrescarEstadoSala();
        } else if (mensaje.equals("INICIAR")) {
            try {
                transicionarAJuego(jugadorSalaDAO.listarPorSala(salaActual.getIdSala()));
            } catch (SQLException ex) {
                vistaEspera.mostrarMensaje("Error al iniciar la partida: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
            }
        } else if (mensaje.equals("SALA_CERRADA")) {
            salirPorAviso("El anfitrión cerró la sala.");
        } else if (mensaje.equals("DESCONECTADO")) {
            salirPorAviso("Se perdió la conexión con el servidor del juego.");
        }
    }

    // ---------------- Acciones del jugador ----------------

    private void copiarPinAlPortapapeles() {
        if (salaActual == null || salaActual.getPin() == null) {
            return;
        }
        StringSelection seleccion = new StringSelection(salaActual.getPin());
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(seleccion, null);
        vistaEspera.mostrarMensaje(
                "PIN " + salaActual.getPin() + " copiado al portapapeles.",
                "PIN copiado",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void alternarEstadoListo() {
        if (jugadorActual == null) {
            return;
        }

        boolean nuevoEstado = !jugadorActual.isListo();
        jugadorActual.setListo(nuevoEstado);

        try {
            jugadorSalaDAO.actualizarEstadoListo(jugadorActual.getIdJugadorSala(), nuevoEstado);
            actualizarTextoBotonListo();
            conexion.enviar("LISTO|" + salaActual.getPin());
        } catch (SQLException ex) {
            jugadorActual.setListo(!nuevoEstado);
            actualizarTextoBotonListo();
            vistaEspera.mostrarMensaje(
                    "No se pudo actualizar tu estado en la sala: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTextoBotonListo() {
        if (jugadorActual != null && jugadorActual.isListo()) {
            vistaEspera.getBtnEstado().setText("✔ Listo");
        } else {
            vistaEspera.getBtnEstado().setText("Estoy listo");
        }
    }

    // ---------------- Lista de jugadores ----------------

    public void refrescarEstadoSala() {
        if (salaActual == null || partidaIniciada || saliendoDeSala) {
            return;
        }

        try {
            Sala salaRefrescada = salaDAO.buscarPorId(salaActual.getIdSala());
            if (salaRefrescada == null) {
                salirPorAviso("La sala ya no existe.");
                return;
            }
            this.salaActual = salaRefrescada;

            List<JugadorSala> jugadores = jugadorSalaDAO.listarPorSala(salaActual.getIdSala());
            sincronizarJugadorActual(jugadores);
            renderizarJugadores(jugadores);
        } catch (SQLException ex) {
            vistaEspera.getLblAviso().setText("Error sincronizando sala con kahoot_db");
        }
    }

    private void sincronizarJugadorActual(List<JugadorSala> jugadores) {
        if (jugadorActual == null) {
            return;
        }
        for (JugadorSala j : jugadores) {
            if (j.getIdJugadorSala() == jugadorActual.getIdJugadorSala()) {
                this.jugadorActual = j;
                actualizarTextoBotonListo();
                return;
            }
        }
    }

    private void renderizarJugadores(List<JugadorSala> jugadores) {
        int maxJug = Math.min(salaActual.getMaxJugadores(), MAX_JUGADORES_PERMITIDOS);
        int cantidad = jugadores.size();

        vistaEspera.getLblConectados().setText(cantidad + " / " + maxJug);
        vistaEspera.getBarraProgreso().setMaximum(maxJug);
        vistaEspera.getBarraProgreso().setValue(Math.min(cantidad, maxJug));

        DefaultTableModel modelo = (DefaultTableModel) vistaEspera.getTblListaConectados().getModel();
        modelo.setRowCount(0);

        int listosCount = 0;
        for (JugadorSala j : jugadores) {
            String rol = j.isEsAnfitrion() ? "Anfitrión" : "Jugador";
            String estado = j.isListo() ? "✔ Listo" : "Esperando";
            if (j.isListo()) {
                listosCount++;
            }
            modelo.addRow(new Object[]{
                j.getNombreJugador(),
                rol,
                estado
            });
        }

        boolean esAnfitrion = jugadorActual != null && jugadorActual.isEsAnfitrion();
        vistaEspera.getBtnIniciarP().setVisible(esAnfitrion);

        if (esAnfitrion) {
            boolean hayMinimo = cantidad >= MIN_JUGADORES_PARA_INICIAR;
            boolean todosListos = listosCount == cantidad;
            vistaEspera.getBtnIniciarP().setEnabled(hayMinimo && todosListos);

            if (!hayMinimo) {
                vistaEspera.getLblAviso().setText(
                        "Se necesitan al menos " + MIN_JUGADORES_PARA_INICIAR + " jugadores para iniciar");
            } else if (!todosListos) {
                vistaEspera.getLblAviso().setText(
                        "Esperando que todos estén listos (" + listosCount + "/" + cantidad + ")");
            } else {
                vistaEspera.getLblAviso().setText("Todos listos. Puedes iniciar la partida");
            }
        } else {
            vistaEspera.getLblAviso().setText(
                    "Jugadores listos: " + listosCount + " de " + cantidad);
        }
    }

    // ---------------- Iniciar partida ----------------

    private void iniciarPartidaComoAnfitrion() {
        if (jugadorActual == null || !jugadorActual.isEsAnfitrion()) {
            vistaEspera.mostrarMensaje(
                    "Solo el anfitrión puede iniciar la partida.",
                    "Acción restringida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<JugadorSala> jugadores = jugadorSalaDAO.listarPorSala(salaActual.getIdSala());
            if (jugadores.size() < MIN_JUGADORES_PARA_INICIAR) {
                vistaEspera.mostrarMensaje(
                        "Se requieren al menos " + MIN_JUGADORES_PARA_INICIAR + " jugadores para iniciar.",
                        "Jugadores insuficientes",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            for (JugadorSala j : jugadores) {
                if (!j.isListo()) {
                    vistaEspera.mostrarMensaje(
                            "Aún hay jugadores que no han marcado \"Listo\".",
                            "Jugadores pendientes",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            List<Pregunta> bancoDisponible = obtenerPreguntasParaSala();
            if (bancoDisponible.size() < salaActual.getCantidadPreguntas()) {
                vistaEspera.mostrarMensaje(
                        "No hay suficientes preguntas en kahoot_db (" + bancoDisponible.size()
                        + " disponibles de " + salaActual.getCantidadPreguntas() + " solicitadas).",
                        "Preguntas insuficientes",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            salaDAO.actualizarEstado(salaActual.getIdSala(), Sala.ESTADO_JUGANDO);
            salaActual.setEstado(Sala.ESTADO_JUGANDO);

            conexion.enviar("INICIAR|" + salaActual.getPin() + "|" + salaActual.getCantidadPreguntas()
                    + "|" + salaActual.getTiempoPorPregunta());

        } catch (SQLException ex) {
            vistaEspera.mostrarMensaje(
                    "Error al iniciar la partida en kahoot_db: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<Pregunta> obtenerPreguntasParaSala() throws SQLException {
        Integer idCategoria = salaActual.getIdCategoria();
        if (idCategoria != null && idCategoria > 0) {
            return preguntaDAO.listarPorCategoria(idCategoria);
        }
        return preguntaDAO.listarTodos();
    }

    private void transicionarAJuego(List<JugadorSala> jugadores) {
        if (partidaIniciada) {
            return;
        }
        partidaIniciada = true;

        vistaEspera.dispose();
        VentanaJuego vistaJuego = new VentanaJuego();
        new PartidaController(
                vistaJuego,
                vistaInicio,
                salaActual,
                jugadorActual,
                new ArrayList<>(jugadores),
                salaDAO,
                jugadorSalaDAO,
                preguntaDAO,
                conexion);
        vistaJuego.setLocationRelativeTo(null);
        vistaJuego.setVisible(true);
    }

    // ---------------- Salir de la sala ----------------

    private void solicitarSalidaSala() {
        int respuesta = vistaEspera.pedirConfirmacion(
                "¿Deseas salir de la sala?",
                "Salir de la sala",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        saliendoDeSala = true;

        try {
            if (jugadorActual != null) {
                if (jugadorActual.isEsAnfitrion()) {
                    salaDAO.actualizarEstado(salaActual.getIdSala(), Sala.ESTADO_FINALIZADA);
                } else {
                    jugadorSalaDAO.eliminarJugador(jugadorActual.getIdJugadorSala());
                }
            }
        } catch (SQLException ex) {
            vistaEspera.mostrarMensaje(
                    "Aviso al salir de la sala: " + ex.getMessage(),
                    "Error SQL",
                    JOptionPane.WARNING_MESSAGE);
        }

        conexion.enviar("SALIR|" + salaActual.getPin());
        conexion.cerrar();
        volverAInicio();
    }

    private void salirPorAviso(String motivo) {
        saliendoDeSala = true;
        try {
            if (jugadorActual != null && !jugadorActual.isEsAnfitrion()) {
                jugadorSalaDAO.eliminarJugador(jugadorActual.getIdJugadorSala());
            }
        } catch (SQLException ex) {
            System.out.println("Aviso al salir de la sala: " + ex.getMessage());
        }
        conexion.cerrar();
        vistaEspera.mostrarMensaje(motivo, "Sala cerrada", JOptionPane.INFORMATION_MESSAGE);
        volverAInicio();
    }

    private void volverAInicio() {
        vistaEspera.dispose();
        if (vistaInicio != null) {
            vistaInicio.setLocationRelativeTo(null);
            vistaInicio.setVisible(true);
        }
    }

}
