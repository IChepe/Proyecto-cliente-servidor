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
import java.sql.Types;
import model.Sala;
/**
 *
 * @author gabri
 */
public class SalaDAO {

    public int insertarSala(Sala sala) throws SQLException {
        String sql = "INSERT INTO salas (codigo_pin, nombre_sala, id_categoria, max_jugadores, cantidad_preguntas, tiempo_pregunta, estado, id_creador) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, sala.getPin());
            ps.setString(2, sala.getNombreSala());
            ps.setInt(3, sala.getIdCategoria());
            ps.setInt(4, sala.getMaxJugadores());
            ps.setInt(5, sala.getCantidadPreguntas());
            ps.setInt(6, sala.getTiempoPorPregunta());

            String estadoSeguro = normalizarEstadoSala(sala.getEstado());
            ps.setString(7, estadoSeguro);

            ps.setInt(8, 1);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se insertó ninguna fila en la tabla salas.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return -1;
        }
    }
    public Sala buscarPorPin(String pin) throws SQLException {
        String sql = "SELECT id_sala, pin, nombre_sala, id_categoria, max_jugadores, cantidad_preguntas, tiempo_por_pregunta, estado "
                + "FROM salas WHERE pin = ? ORDER BY id_sala DESC LIMIT 1";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, pin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearSala(rs);
                } else {
                    return null;
                }
            }
        }
    }

    public Sala buscarPorId(int idSala) throws SQLException {
        String sql = "SELECT id_sala, pin, nombre_sala, id_categoria, max_jugadores, cantidad_preguntas, tiempo_por_pregunta, estado "
                + "FROM salas WHERE id_sala = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearSala(rs);
                } else {
                    return null;
                }
            }
        }
    }

    public boolean actualizarEstado(int idSala, String nuevoEstado) throws SQLException {
        String sql = "UPDATE salas SET estado = ? WHERE id_sala = ?";

        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idSala);
            return ps.executeUpdate() > 0;
        }
    }

    private Sala mapearSala(ResultSet rs) throws SQLException {
        Sala s = new Sala();
        s.setIdSala(rs.getInt("id_sala"));
        s.setPin(rs.getString("pin"));
        s.setNombreSala(rs.getString("nombre_sala"));
        int idCat = rs.getInt("id_categoria");
        if (rs.wasNull()) {
            s.setIdCategoria(null);
        } else {
            s.setIdCategoria(idCat);
        }
        s.setMaxJugadores(rs.getInt("max_jugadores"));
        s.setCantidadPreguntas(rs.getInt("cantidad_preguntas"));
        s.setTiempoPorPregunta(rs.getInt("tiempo_por_pregunta"));
        s.setEstado(rs.getString("estado"));
        return s;
    }
    private String normalizarEstadoSala(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            return "ESPERANDO";
        }
        String limpio = estado.trim().toUpperCase().replace(' ', '_');
        if (limpio.equals("ESPERA") || limpio.equals("ABIERTA") || limpio.equals("PENDIENTE")) {
            return "ESPERANDO";
        }
        if (limpio.equals("EN_CURSO") || limpio.equals("JUGANDO") || limpio.equals("EN_JUEGO")) {
            return "EN_CURSO";
        }
        if (limpio.equals("TERMINADA") || limpio.equals("CERRADA")) {
            return "FINALIZADA";
        }
        return limpio;
    }
    
    private String generarPinSeisDigitos(Connection cn) throws SQLException {
        java.security.SecureRandom random = new java.security.SecureRandom();
        String sqlExiste = "SELECT 1 FROM salas WHERE pin = ? LIMIT 1";

        for (int intento = 0; intento < 100; intento++) {
            // Genera un número entero de 6 cifras (100000 a 999999)
            int numero = 100_000 + random.nextInt(900_000);
            String pinSeisNumeros = String.valueOf(numero);

            try (PreparedStatement ps = cn.prepareStatement(sqlExiste)) {
                ps.setString(1, pinSeisNumeros);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return pinSeisNumeros;
                    }
                }
            }
        }
        throw new SQLException("No se pudo generar un PIN único de 6 números para la sala.");
    }

    public Sala insertarYRetornar(Sala sala) throws SQLException {
        String sql = "INSERT INTO salas (nombre_sala, pin, id_categoria, max_jugadores, cantidad_preguntas, tiempo_por_pregunta, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.obtenerConexion()) {
            String pinGenerado = generarPinSeisDigitos(cn);

            try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, sala.getNombreSala());
                ps.setString(2, pinGenerado);
                ps.setInt(3, sala.getIdCategoria());
                ps.setInt(4, sala.getMaxJugadores());
                ps.setInt(5, sala.getCantidadPreguntas());
                ps.setInt(6, sala.getTiempoPorPregunta());

                String estadoSeguro = normalizarEstadoSala(sala.getEstado());
                ps.setString(7, estadoSeguro);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    return null;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        sala.setIdSala(rs.getInt(1));
                        sala.setPin(pinGenerado);
                        sala.setEstado(estadoSeguro);
                        return sala;
                    }
                }
                return null;
            }
        }
    }
}

