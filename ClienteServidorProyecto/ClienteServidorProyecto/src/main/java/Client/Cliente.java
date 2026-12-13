/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Client;
import java.io.IOException;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author striv
 */
public class Cliente {
     private String ip;
    private String codigo;
    private String nombre;

    public Cliente() {

        this.ip = "127.0.0.1";
    }

    public Cliente(String ip) {

        this.ip = ip;
    }

    private List<String[]> solicitar(String operacion,
            String[] datos) throws IOException {

        List<String[]> lista = new ArrayList<>();

        try (Socket socket = new Socket(ip, 5432);
                DataOutputStream salida = new DataOutputStream(socket.getOutputStream());
                DataInputStream entrada = new DataInputStream(socket.getInputStream())) {

            salida.writeUTF(operacion);

            for (String dato : datos) {

                salida.writeUTF(dato);
            }

            String respuesta = entrada.readUTF();

            if (respuesta.equals("ERROR")) {

                throw new IllegalArgumentException(entrada.readUTF());
            }

            int cantidad = Integer.parseInt(entrada.readUTF());

            for (int i = 0; i < cantidad; i++) {

                int columnas = Integer.parseInt(entrada.readUTF());
                String[] fila = new String[columnas];

                for (int j = 0; j < columnas; j++) {

                    fila[j] = entrada.readUTF();
                }

                lista.add(fila);
            }
        }

        return lista;
    }

    public String conectar() throws IOException {

        return solicitar("CONECTAR",
                new String[]{}).get(0)[0];
    }

    public String crearSala(String jugador, String sala,
            String categoria, int cantidad,
            int capacidad, int tiempo) throws IOException {

        codigo = solicitar("CREAR_SALA", new String[]{
            jugador,
            sala,
            categoria,
            String.valueOf(cantidad),
            String.valueOf(capacidad),
            String.valueOf(tiempo)
        }).get(0)[0];

        nombre = jugador.trim();

        return codigo;
    }

    public String unirseSala(String pin,
            String jugador) throws IOException {

        String mensaje = solicitar("UNIRSE_SALA",
                new String[]{pin, jugador}).get(0)[0];

        codigo = pin.trim();
        nombre = jugador.trim();

        return mensaje;
    }

    private String[] datosJugador() {

        if (codigo == null || nombre == null) {

            throw new IllegalArgumentException("Primero debe entrar a una sala.");
        }

        return new String[]{codigo, nombre};
    }

    public String marcarListo() throws IOException {

        return solicitar("LISTO",
                datosJugador()).get(0)[0];
    }

    public String iniciarJuego() throws IOException {

        return solicitar("INICIAR",
                datosJugador()).get(0)[0];
    }

    public String[] consultarEstado() throws IOException {

        return solicitar("ESTADO",
                datosJugador()).get(0);
    }

    public List<String[]> listarJugadores() throws IOException {

        return solicitar("JUGADORES", datosJugador());
    }

    public String[] obtenerPregunta() throws IOException {

        return solicitar("PREGUNTA",
                datosJugador()).get(0);
    }

    public String responder(int ronda,
            String respuesta) throws IOException {

        datosJugador();

        return solicitar("RESPONDER", new String[]{
            codigo,
            nombre,
            String.valueOf(ronda),
            respuesta
        }).get(0)[0];
    }

    public String obtenerGanador() throws IOException {

        return solicitar("GANADOR",
                datosJugador()).get(0)[0];
    }

    public String salirSala() throws IOException {

        String mensaje = solicitar("SALIR",
                datosJugador()).get(0)[0];

        codigo = null;
        nombre = null;

        return mensaje;
    }

    public List<String[]> consultarVista() throws IOException {

        return solicitar("VISTA", datosJugador());
    }

    public List<String[]> jugadoresDeVista(List<String[]> vista) {

        List<String[]> jugadores = new ArrayList<>();

        for (int i = 2; i < vista.size(); i++) {

            jugadores.add(vista.get(i));
        }

        return jugadores;
    }

    public List<String[]> ordenarPuntos(List<String[]> jugadores) {

        List<String[]> pendientes = new ArrayList<>(jugadores);
        List<String[]> ordenados = new ArrayList<>();

        while (!pendientes.isEmpty()) {

            int mayor = 0;

            for (int i = 1; i < pendientes.size(); i++) {

                if (Integer.parseInt(pendientes.get(i)[1])
                        > Integer.parseInt(pendientes.get(mayor)[1])) {

                    mayor = i;
                }
            }

            ordenados.add(pendientes.get(mayor));
            pendientes.remove(mayor);
        }

        return ordenados;
    }

    public String getCodigo() {

        return codigo;
    }

    public String getNombre() {

        return nombre;
    }
}

