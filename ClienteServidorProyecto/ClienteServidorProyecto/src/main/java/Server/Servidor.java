/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Server;
import java.io.IOException;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import model.Jugador;
import model.Pregunta;
import model.Sala;
import service.GestorSalas;
import service.GestorPreguntas;

/**
 *
 * @author striv
 */
    public class Servidor {

    private final GestorSalas gestorSalas = new GestorSalas();
    private final GestorPreguntas gestorPreguntas = new GestorPreguntas();
    private final HashMap<String, Integer> tiempos = new HashMap<>();

    public static void main(String[] args) {

        Servidor servidor = new Servidor();
        servidor.iniciar();
    }

    public void iniciar() {

        try (ServerSocket ss = new ServerSocket(5432)) {

            System.out.println("Servidor iniciado en el puerto 5432");

            while (true) {

                try (Socket socket = ss.accept();
                        DataInputStream entrada = new DataInputStream(socket.getInputStream());
                        DataOutputStream salida = new DataOutputStream(socket.getOutputStream())) {

                    procesarSolicitud(entrada, salida);

                } catch (IOException e) {

                    System.out.println("Error: " + e.getLocalizedMessage());
                }
            }

        } catch (IOException e) {

            System.out.println("No se pudo iniciar el servidor: " + e.getLocalizedMessage());
        }
    }

    private void procesarSolicitud(DataInputStream entrada,
            DataOutputStream salida) throws IOException {

        String operacion = entrada.readUTF();
        List<String[]> filas = new ArrayList<>();

        try {

            if (operacion.equals("CONECTAR")) {

                filas.add(new String[]{"Conectado al servidor"});

            } else if (operacion.equals("CREAR_SALA")) {

                String jugador = entrada.readUTF().trim();
                String nombre = entrada.readUTF().trim();
                String categoria = entrada.readUTF().trim();

                int cantidad = Integer.parseInt(entrada.readUTF());
                int capacidad = Integer.parseInt(entrada.readUTF());
                int tiempo = Integer.parseInt(entrada.readUTF());

                if (jugador.isEmpty() || nombre.isEmpty()
                        || categoria.isEmpty() || cantidad < 1
                        || capacidad < 2 || tiempo < 1) {

                    throw new IllegalArgumentException("Datos de sala invalidos.");
                }

                if (cantidad > gestorPreguntas.contarPreguntas(categoria)) {

                    throw new IllegalArgumentException("No hay suficientes preguntas en esta categoria.");
                }

                Sala sala = gestorSalas.crearSala(nombre,
                        categoria, cantidad, capacidad);

                if (sala == null) {

                    throw new IllegalArgumentException("No se pudo crear la sala.");
                }

                if (!sala.agregarJugador(new Jugador(jugador))) {

                    gestorSalas.eliminarSala(sala.getCodigo());

                    throw new IllegalArgumentException("No se pudo agregar al anfitrion.");
                }

                tiempos.put(sala.getCodigo(), tiempo);

                filas.add(new String[]{sala.getCodigo()});

            } else if (operacion.equals("UNIRSE_SALA")) {

                String codigo = entrada.readUTF().trim();
                String nombre = entrada.readUTF().trim();

                Sala sala = buscarSala(codigo);

                if (!sala.agregarJugador(new Jugador(nombre))) {

                    throw new IllegalArgumentException("Nombre invalido o repetido, sala llena o partida iniciada.");
                }

                filas.add(new String[]{"Jugador agregado correctamente"});

            } else {

                String codigo = entrada.readUTF().trim();
                String nombre = entrada.readUTF().trim();

                Sala sala = buscarSala(codigo);
                Jugador jugador = sala.buscarJugador(nombre);

                if (jugador == null) {

                    throw new IllegalArgumentException("Jugador no encontrado.");
                }

                if (operacion.equals("LISTO")) {

                    if (!sala.marcarListo(nombre)) {

                        throw new IllegalArgumentException("No se pudo marcar al jugador como listo.");
                    }

                    filas.add(new String[]{"Jugador listo"});

                } else if (operacion.equals("INICIAR")) {

                    if (!sala.getJugadores().get(0).getNombre()
                            .equalsIgnoreCase(nombre)) {

                        throw new IllegalArgumentException("Solo el anfitrion puede iniciar.");
                    }

                    ArrayList<Pregunta> preguntas
                            = gestorPreguntas.obtenerPreguntas(
                                    sala.getCategoria(),
                                    sala.getCantidadPreguntas());

                    if (!sala.iniciarJuego(preguntas)) {

                        throw new IllegalArgumentException("Se necesitan al menos dos jugadores y todos listos.");
                    }

                    filas.add(new String[]{"Partida iniciada"});

                } else if (operacion.equals("ESTADO")
                        || operacion.equals("VISTA")) {

                    String estado = "ESPERANDO";

                    if (sala.isIniciada()) {

                        estado = "JUGANDO";

                    } else if (sala.isFinalizada()) {

                        estado = "FINALIZADA";
                    }

                    filas.add(new String[]{
                        sala.getCodigo(),
                        sala.getNombre(),
                        sala.getCategoria(),
                        String.valueOf(sala.getCantidadPreguntas()),
                        String.valueOf(sala.getCapacidad()),
                        String.valueOf(sala.getRonda()),
                        estado,
                        sala.getJugadores().get(0).getNombre(),
                        String.valueOf(tiempos.get(codigo))
                    });

                    if (operacion.equals("VISTA")) {

                        Pregunta pregunta = sala.getPreguntaActual();

                        if (pregunta == null) {

                            filas.add(new String[]{});

                        } else {

                            filas.add(new String[]{
                                String.valueOf(sala.getRonda()),
                                pregunta.getEnunciado(),
                                pregunta.getOpcionA(),
                                pregunta.getOpcionB(),
                                pregunta.getOpcionC(),
                                pregunta.getOpcionD()
                            });
                        }

                        for (Jugador j : sala.getJugadores()) {

                            filas.add(new String[]{
                                j.getNombre(),
                                String.valueOf(j.getPuntos()),
                                String.valueOf(j.isListo()),
                                String.valueOf(j.isRespondio())
                            });
                        }
                    }

                } else if (operacion.equals("JUGADORES")) {

                    for (Jugador j : sala.getJugadores()) {

                        filas.add(new String[]{
                            j.getNombre(),
                            String.valueOf(j.getPuntos()),
                            String.valueOf(j.isListo()),
                            String.valueOf(j.isRespondio())
                        });
                    }

                } else if (operacion.equals("PREGUNTA")) {

                    Pregunta pregunta = sala.getPreguntaActual();

                    if (pregunta == null) {

                        throw new IllegalArgumentException("No hay una pregunta activa.");
                    }

                    filas.add(new String[]{
                        String.valueOf(sala.getRonda()),
                        pregunta.getEnunciado(),
                        pregunta.getOpcionA(),
                        pregunta.getOpcionB(),
                        pregunta.getOpcionC(),
                        pregunta.getOpcionD()
                    });

                } else if (operacion.equals("RESPONDER")) {

                    int ronda = Integer.parseInt(entrada.readUTF());
                    String respuesta = entrada.readUTF().trim();

                    if (!sala.isIniciada()
                            || ronda != sala.getRonda()) {

                        throw new IllegalArgumentException("La pregunta ya no esta activa.");
                    }

                    if (jugador.isRespondio()) {

                        throw new IllegalArgumentException("Ya respondio esta ronda.");
                    }

                    if (!respuesta.equalsIgnoreCase("A")
                            && !respuesta.equalsIgnoreCase("B")
                            && !respuesta.equalsIgnoreCase("C")
                            && !respuesta.equalsIgnoreCase("D")) {

                        throw new IllegalArgumentException("Respuesta invalida.");
                    }

                    String resultado = sala.responder(nombre, respuesta);

                    if (sala.todosRespondieron()) {

                        sala.siguienteRonda();
                    }

                    filas.add(new String[]{resultado});

                } else if (operacion.equals("GANADOR")) {

                    if (!sala.isFinalizada()) {

                        throw new IllegalArgumentException("Partida no finalizada.");
                    }

                    filas.add(new String[]{sala.obtenerGanador()});

                } else if (operacion.equals("SALIR")) {

                    if (sala.isIniciada() || sala.isFinalizada()
                            || !sala.quitarJugador(nombre)) {

                        throw new IllegalArgumentException("Solo se puede salir de una sala en espera.");
                    }

                    if (sala.getJugadores().isEmpty()) {

                        gestorSalas.eliminarSala(codigo);
                        tiempos.remove(codigo);
                    }

                    filas.add(new String[]{"Jugador eliminado de la sala"});

                } else {

                    throw new IllegalArgumentException("Operacion no valida.");
                }
            }

        } catch (NumberFormatException e) {

            salida.writeUTF("ERROR");
            salida.writeUTF("Ingrese valores numericos validos.");
            return;

        } catch (IllegalArgumentException e) {

            salida.writeUTF("ERROR");
            salida.writeUTF(e.getMessage());
            return;
        }

        salida.writeUTF("OK");
        salida.writeUTF(String.valueOf(filas.size()));

        for (String[] fila : filas) {

            salida.writeUTF(String.valueOf(fila.length));

            for (String dato : fila) {

                salida.writeUTF(dato);
            }
        }
    }

    private Sala buscarSala(String codigo) {

        Sala sala = gestorSalas.buscarSala(codigo);

        if (sala == null) {

            throw new IllegalArgumentException("No se encontro la sala.");
        }

        return sala;
    }
}

