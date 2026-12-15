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
import model.Pregunta;
/**
 *
 * @author gabri
 */
public class PreguntaDAO {
    public List<Pregunta> listarTodos() throws SQLException {
        List<Pregunta> lista = new ArrayList<>();
        String sql = "SELECT p.id_pregunta, p.id_categoria, c.nombre AS nombre_categoria, "
                + "p.enunciado, p.opcion_a, p.opcion_b, p.opcion_c, p.opcion_d, p.respuesta_correcta "
                + "FROM preguntas p "
                + "LEFT JOIN categorias c ON p.id_categoria = c.id_categoria "
                + "ORDER BY p.id_pregunta DESC";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearPregunta(rs));
            }
        }
        return lista;
    }
    public List<Pregunta> listarPorCategoria(int idCategoria) throws SQLException {
        List<Pregunta> lista = new ArrayList<>();
        String sql = "SELECT p.id_pregunta, p.id_categoria, c.nombre AS nombre_categoria, "
                + "p.enunciado, p.opcion_a, p.opcion_b, p.opcion_c, p.opcion_d, p.respuesta_correcta "
                + "FROM preguntas p "
                + "LEFT JOIN categorias c ON p.id_categoria = c.id_categoria "
                + "WHERE p.id_categoria = ? "
                + "ORDER BY p.id_pregunta DESC";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPregunta(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Preguntas al azar para una partida. La "semilla" (el id de la sala) hace que
     * RAND(semilla) dé siempre el mismo orden, así todos los jugadores de la sala
     * reciben las mismas preguntas en el mismo orden.
     */
    public List<Pregunta> obtenerPreguntasParaPartida(Integer idCategoria, int limite, int semilla) throws SQLException {
        List<Pregunta> lista = new ArrayList<>();
        String sql;

        if (idCategoria == null) {
            sql = "SELECT p.id_pregunta, p.id_categoria, c.nombre AS nombre_categoria, "
                    + "p.enunciado, p.opcion_a, p.opcion_b, p.opcion_c, p.opcion_d, p.respuesta_correcta "
                    + "FROM preguntas p "
                    + "LEFT JOIN categorias c ON p.id_categoria = c.id_categoria "
                    + "ORDER BY RAND(?), p.id_pregunta LIMIT ?";
        } else {
            sql = "SELECT p.id_pregunta, p.id_categoria, c.nombre AS nombre_categoria, "
                    + "p.enunciado, p.opcion_a, p.opcion_b, p.opcion_c, p.opcion_d, p.respuesta_correcta "
                    + "FROM preguntas p "
                    + "LEFT JOIN categorias c ON p.id_categoria = c.id_categoria "
                    + "WHERE p.id_categoria = ? "
                    + "ORDER BY RAND(?), p.id_pregunta LIMIT ?";
        }

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            if (idCategoria == null) {
                ps.setInt(1, semilla);
                ps.setInt(2, limite);
            } else {
                ps.setInt(1, idCategoria);
                ps.setInt(2, semilla);
                ps.setInt(3, limite);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPregunta(rs));
                }
            }
        }
        return lista;
    }

    public boolean insertar(Pregunta pregunta) throws SQLException {
        String sql = "INSERT INTO preguntas (id_categoria, enunciado, opcion_a, opcion_b, opcion_c, opcion_d, respuesta_correcta) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pregunta.getIdCategoria());
            ps.setString(2, pregunta.getEnunciado());
            ps.setString(3, pregunta.getOpcionA());
            ps.setString(4, pregunta.getOpcionB());
            ps.setString(5, pregunta.getOpcionC());
            ps.setString(6, pregunta.getOpcionD());
            ps.setString(7, pregunta.getRespuestaCorrecta());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        pregunta.setIdPregunta(keys.getInt(1));
                    }
                }
                return true;
            } else {
                return false;
            }
        }
    }

    public boolean actualizar(Pregunta pregunta) throws SQLException {
        String sql = "UPDATE preguntas SET id_categoria = ?, enunciado = ?, opcion_a = ?, opcion_b = ?, "
                + "opcion_c = ?, opcion_d = ?, respuesta_correcta = ? WHERE id_pregunta = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, pregunta.getIdCategoria());
            ps.setString(2, pregunta.getEnunciado());
            ps.setString(3, pregunta.getOpcionA());
            ps.setString(4, pregunta.getOpcionB());
            ps.setString(5, pregunta.getOpcionC());
            ps.setString(6, pregunta.getOpcionD());
            ps.setString(7, pregunta.getRespuestaCorrecta());
            ps.setInt(8, pregunta.getIdPregunta());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idPregunta) throws SQLException {
        String sql = "DELETE FROM preguntas WHERE id_pregunta = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPregunta);
            return ps.executeUpdate() > 0;
        }
    }

    private Pregunta mapearPregunta(ResultSet rs) throws SQLException {
        Pregunta p = new Pregunta();
        p.setIdPregunta(rs.getInt("id_pregunta"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setNombreCategoria(rs.getString("nombre_categoria"));
        p.setEnunciado(rs.getString("enunciado"));
        p.setOpcionA(rs.getString("opcion_a"));
        p.setOpcionB(rs.getString("opcion_b"));
        p.setOpcionC(rs.getString("opcion_c"));
        p.setOpcionD(rs.getString("opcion_d"));
        p.setRespuestaCorrecta(rs.getString("respuesta_correcta"));
        return p;
    }
    public void actualizarEstadoListo(int idJugadorSala, boolean listo) throws SQLException {
        String sql = "UPDATE jugadores_sala SET listo = ? WHERE id_jugador_sala = ?";
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setBoolean(1, listo);
            ps.setInt(2, idJugadorSala);
            ps.executeUpdate();
        }
    }
    
}
