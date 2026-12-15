/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import db.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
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
            ps.setInt(6, resp.isEsCorrecta() ? 1 : 0);
            ps.setInt(7, resp.getPuntosObtenidos());

            return ps.executeUpdate() > 0;
        }
    }

}
