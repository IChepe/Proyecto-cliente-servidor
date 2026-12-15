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
import model.RespuestaJugador;
/**
 *
 * @author Grupo 4
 */
public class RespuestaJugadorDAO {

    public boolean insertar(RespuestaJugador resp) throws SQLException {
        String sql = "INSERT INTO respuestas_jugadores (id_sala, id_jugador_sala, id_pregunta, numero_ronda, opcion_elegida, es_correcta, puntos_obtenidos) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, resp.getIdSala());
            ps.setInt(2, resp.getIdJugadorSala());
            ps.setInt(3, resp.getIdPregunta());
            ps.setInt(4, resp.getNumeroRonda());
            ps.setString(5, resp.getOpcionElegida());
            ps.setBoolean(6, resp.isEsCorrecta());
            ps.setInt(7, resp.getPuntosObtenidos());

            return ps.executeUpdate() > 0;
        }
    }

    public int contarRespuestasPorPregunta(int idSala, int idPregunta) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM respuestas_jugadores WHERE id_sala = ? AND id_pregunta = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idSala);
            ps.setInt(2, idPregunta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                } else {
                    return 0;
                }
            }
        }
    }
}
