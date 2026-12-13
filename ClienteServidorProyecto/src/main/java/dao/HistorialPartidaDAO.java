/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import db.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import model.HistorialPartida;
/**
 *
 * @author gabri
 */
public class HistorialPartidaDAO {

    public boolean insertar(HistorialPartida historial) throws SQLException {
        String sql = "INSERT INTO historial_partidas (id_sala, pin_sala, nombre_sala, ganador_nombre, ganador_puntos, total_jugadores) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, historial.getIdSala());
            ps.setString(2, historial.getPinSala());
            ps.setString(3, historial.getNombreSala());
            ps.setString(4, historial.getGanadorNombre());
            ps.setInt(5, historial.getGanadorPuntos());
            ps.setInt(6, historial.getTotalJugadores());

            return ps.executeUpdate() > 0;
        }
    }
}