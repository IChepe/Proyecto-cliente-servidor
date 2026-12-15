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
import model.JugadorSala;
/**
 *
 * @author Grupo 4
 */
public class JugadorSalaDAO {

    public JugadorSala insertarYRetornar(JugadorSala jugador) throws SQLException {
        String sql = "INSERT INTO jugadores_sala (id_sala, nombre_jugador, es_anfitrion, esta_listo, puntaje) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, jugador.getIdSala());
            ps.setString(2, jugador.getNombreJugador());
            ps.setInt(3, jugador.isEsAnfitrion() ? 1 : 0);
            ps.setInt(4, jugador.isListo() ? 1 : 0);
            ps.setInt(5, jugador.getPuntaje());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                return null;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    jugador.setIdJugadorSala(rs.getInt(1));
                    return jugador;
                }
            }
            return null;
        }
    }

    public List<JugadorSala> listarPorSala(int idSala) throws SQLException {
        List<JugadorSala> lista = new ArrayList<>();
        String sql = "SELECT id_jugador_sala, id_sala, nombre_jugador, es_anfitrion, esta_listo, puntaje "
                + "FROM jugadores_sala WHERE id_sala = ? ORDER BY puntaje DESC, id_jugador_sala ASC";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JugadorSala j = new JugadorSala();
                    j.setIdJugadorSala(rs.getInt("id_jugador_sala"));
                    j.setIdSala(rs.getInt("id_sala"));
                    j.setNombreJugador(rs.getString("nombre_jugador"));
                    j.setEsAnfitrion(rs.getInt("es_anfitrion") == 1);
                    j.setListo(rs.getInt("esta_listo") == 1);
                    j.setPuntaje(rs.getInt("puntaje"));
                    lista.add(j);
                }
            }
        }
        return lista;
    }

    public boolean eliminarJugador(int idJugadorSala) throws SQLException {
        String sql = "DELETE FROM jugadores_sala WHERE id_jugador_sala = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idJugadorSala);
            return ps.executeUpdate() > 0;
        }
    }
    public void actualizarEstadoListo(int idJugadorSala, boolean listo) throws SQLException {
        String sql = "UPDATE jugadores_sala SET esta_listo = ? WHERE id_jugador_sala = ?";
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, listo ? 1 : 0);
            ps.setInt(2, idJugadorSala);
            ps.executeUpdate();
        }
    }
    
    public void actualizarPuntaje(int idJugadorSala, int puntaje) throws SQLException {
        String sql = "UPDATE jugadores_sala SET puntaje = ? WHERE id_jugador_sala = ?";
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, puntaje);
            ps.setInt(2, idJugadorSala);
            ps.executeUpdate();
        }
    }
    
}
