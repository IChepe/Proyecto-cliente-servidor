/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.fidelitas.semana10.clienteservidorproyecto;
import controller.VentanaInicioController;
import dao.CategoriaDAO;
import dao.JugadorSalaDAO;
import dao.PreguntaDAO;
import dao.SalaDAO;
import javax.swing.SwingUtilities;
import view.VentanaInicio;
/**
 *
 * @author Grupo 4
 */
public class ClienteServidorProyecto {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaInicio vistaInicio = new VentanaInicio();

            CategoriaDAO categoriaDAO = new CategoriaDAO();
            PreguntaDAO preguntaDAO = new PreguntaDAO();
            SalaDAO salaDAO = new SalaDAO();
            JugadorSalaDAO jugadorSalaDAO = new JugadorSalaDAO();

            VentanaInicioController inicioController = new VentanaInicioController(
                    vistaInicio,
                    salaDAO,
                    jugadorSalaDAO,
                    categoriaDAO,
                    preguntaDAO);
            inicioController.verificarConexionBaseDatos();

            vistaInicio.setLocationRelativeTo(null);
            vistaInicio.setVisible(true);
        });
    }
    
}
