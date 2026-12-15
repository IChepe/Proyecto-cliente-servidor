/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import dao.CategoriaDAO;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.SalaDAO;
import db.ConexionBD;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import view.CrearSalaframe;
import view.UnirseSalaframe;
import view.VentanaGestionPreguntas;
import view.VentanaInicio;
/**
 *
 * @author Grupo 4
 */
public class VentanaInicioController implements ActionListener {

    private final VentanaInicio vistaInicio;
    private final SalaDAO salaDAO;
    private final JugadorSalaDAO jugadorSalaDAO;
    private final CategoriaDAO categoriaDAO;
    private final PreguntaDAO preguntaDAO;

    public VentanaInicioController(
            VentanaInicio vistaInicio,
            SalaDAO salaDAO,
            JugadorSalaDAO jugadorSalaDAO,
            CategoriaDAO categoriaDAO,
            PreguntaDAO preguntaDAO) {
        this.vistaInicio = vistaInicio;
        this.salaDAO = salaDAO;
        this.jugadorSalaDAO = jugadorSalaDAO;
        this.categoriaDAO = categoriaDAO;
        this.preguntaDAO = preguntaDAO;

        registrarEventos();
        verificarConexionBaseDatos();
    }

    private void registrarEventos() {
        vistaInicio.getBtnCrearSala().addActionListener(this);
        vistaInicio.getBtnUnirse().addActionListener(this);
        vistaInicio.getBtnPreguntas().addActionListener(this);
    }

    public void verificarConexionBaseDatos() {
        try (Connection cn = ConexionBD.obtenerConexion()) {
            if (cn != null && !cn.isClosed()) {
                vistaInicio.getLblEstadoServidor().setText("Conectado a kahoot_db");
            } else {
                vistaInicio.getLblEstadoServidor().setText("Sin conexión a kahoot_db");
            }
        } catch (SQLException ex) {
            vistaInicio.getLblEstadoServidor().setText("Error de conexión a kahoot_db");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();

        if (origen == vistaInicio.getBtnCrearSala()) {
            abrirCrearSala();
        } else if (origen == vistaInicio.getBtnUnirse()) {
            abrirUnirseASala();
        } else if (origen == vistaInicio.getBtnPreguntas()) {
            abrirGestionPreguntas();
        }
    }

    private String obtenerNombreJugadorValidado() {
        String nombre = vistaInicio.getTxtNombreUsuario().getText().trim();
        if (nombre.isEmpty()) {
            vistaInicio.mostrarMensaje(
                    "Ingresa tu nombre de jugador antes de continuar.",
                    "Nombre requerido",
                    JOptionPane.WARNING_MESSAGE);
            vistaInicio.getTxtNombreUsuario().requestFocus();
            return null;
        } else {
            return nombre;
        }
    }

    private void abrirCrearSala() {
        String nombreJugador = obtenerNombreJugadorValidado();
        if (nombreJugador == null) {
            return;
        }

        CrearSalaframe crearSala = new CrearSalaframe(vistaInicio, true);
        crearSala.getTxtNombreSala().setText("Sala de " + nombreJugador);
        new CrearSalaController(
                crearSala,
                vistaInicio,
                nombreJugador,
                salaDAO,
                jugadorSalaDAO,
                categoriaDAO,
                preguntaDAO);
        crearSala.setLocationRelativeTo(vistaInicio);
        crearSala.setVisible(true);
    }

    private void abrirUnirseASala() {
        String nombreJugador = vistaInicio.getTxtNombreUsuario().getText().trim();
        UnirseSalaframe unirseSala = new UnirseSalaframe(vistaInicio, true);
        if (!nombreJugador.isEmpty()) {
            unirseSala.getTxtNombreU().setText(nombreJugador);
        }
        new UnirseSalaController(
                unirseSala,
                vistaInicio,
                salaDAO,
                jugadorSalaDAO,
                preguntaDAO);
        unirseSala.setLocationRelativeTo(vistaInicio);
        unirseSala.setVisible(true);
    }

    private void abrirGestionPreguntas() {
        VentanaGestionPreguntas gestionPreguntas = new VentanaGestionPreguntas();
        new GestionPreguntasController(
                gestionPreguntas,
                vistaInicio,
                preguntaDAO,
                categoriaDAO);
        gestionPreguntas.setLocationRelativeTo(vistaInicio);
        gestionPreguntas.setVisible(true);
        vistaInicio.setVisible(false);
    }
    

    private void registrarListenerSeguro(javax.swing.AbstractButton boton) {
        if (boton != null) {
            boton.addActionListener(this);
        } else {
            System.err.println("Aviso: un botón de VentanaInicio retornó null en VentanaInicioController.");
        }
    }

   
    
    
}