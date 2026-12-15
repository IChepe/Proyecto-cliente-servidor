/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import db.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.HistorialPartida;
/**
 *
 * @author Grupo 4
 */
public class HistorialPartidaDAO {

    public void insertar(HistorialPartida historial) throws SQLException {
        String sql = "INSERT INTO historial_partidas (id_sala, nombre_jugador, posicion, puntaje_final) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, historial.getIdSala());
            ps.setString(2, historial.getNombreJugador());
            ps.setInt(3, historial.getPosicion());
            ps.setInt(4, historial.getPuntajeFinal());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    historial.setIdHistorial(rs.getInt(1));
                }
            }
        }
    }

    public List<HistorialPartida> listarPorSala(int idSala) throws SQLException {
        String sql = "SELECT id_historial, id_sala, nombre_jugador, posicion, puntaje_final "
                + "FROM historial_partidas WHERE id_sala = ? ORDER BY posicion";
        List<HistorialPartida> lista = new ArrayList<>();

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearHistorial(rs));
                }
            }
        }
        return lista;
    }

    public HistorialPartida mapearHistorial(ResultSet rs) throws SQLException {
        HistorialPartida h = new HistorialPartida();
        h.setIdHistorial(rs.getInt("id_historial"));
        h.setIdSala(rs.getInt("id_sala"));
        h.setNombreJugador(rs.getString("nombre_jugador"));
        h.setPosicion(rs.getInt("posicion"));
        h.setPuntajeFinal(rs.getInt("puntaje_final"));
        return h;
    }
}
