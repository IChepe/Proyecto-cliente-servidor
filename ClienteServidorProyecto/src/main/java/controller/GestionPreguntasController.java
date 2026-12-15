/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.CategoriaDAO;
import dao.PreguntaDAO;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Categoria;
import model.Pregunta;
import view.DialogPregunta;
import view.VentanaGestionPreguntas;
import view.VentanaInicio;

/**
 * Banco de preguntas: CRUD de categorías y preguntas (mismo patrón que PuestoController).
 *
 * @author gabri
 */
public class GestionPreguntasController {

    private static final String TODAS = "Todas las categorías";

    private final VentanaGestionPreguntas view;
    private final VentanaInicio vistaInicio;
    private final PreguntaDAO preguntaDAO;
    private final CategoriaDAO categoriaDAO;

    //Lo que se muestra en la lista y en la tabla, en el mismo orden
    private List<Categoria> categorias = new ArrayList<>();
    private List<Pregunta> preguntasMostradas = new ArrayList<>();

    public GestionPreguntasController(VentanaGestionPreguntas view, VentanaInicio vistaInicio,
            PreguntaDAO preguntaDAO, CategoriaDAO categoriaDAO) {
        this.view = view;
        this.vistaInicio = vistaInicio;
        this.preguntaDAO = preguntaDAO;
        this.categoriaDAO = categoriaDAO;

        registrarEventos();
        cargarCategorias();
        cargarPreguntas();
    }

    private void registrarEventos() {

        view.getBtnVolver().addActionListener(e -> volver());
        view.getBtnAgregarCategoria().addActionListener(e -> agregarCategoria());
        view.getBtnEliminarCategoria().addActionListener(e -> eliminarCategoria());
        view.getBtnNuevaPregunta().addActionListener(e -> abrirDialogoPregunta(null));
        view.getBtnEditar().addActionListener(e -> editarPregunta());
        view.getBtnEliminar().addActionListener(e -> eliminarPregunta());

        //Al escoger una categoría se filtran las preguntas
        view.getLstCategorias().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarPreguntas();
            }
        });

        view.getTxtBuscar().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                cargarPreguntas();
            }
        });

        //Si cierran con la X también se vuelve al inicio
        view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                mostrarInicio();
            }
        });
    }

    private void volver() {
        view.dispose();
        mostrarInicio();
    }

    private void mostrarInicio() {
        if (vistaInicio != null) {
            vistaInicio.setLocationRelativeTo(null);
            vistaInicio.setVisible(true);
        }
    }

    // ---------------- Categorías ----------------

    private void cargarCategorias() {
        try {
            categorias = categoriaDAO.listarTodos();
            view.getModeloCategorias().clear();
            view.getModeloCategorias().addElement(TODAS);
            for (Categoria c : categorias) {
                view.getModeloCategorias().addElement(c.getNombre());
            }
            view.getLstCategorias().setSelectedIndex(0);
        } catch (SQLException ex) {
            view.mostrarMensaje("Error al cargar las categorías: " + ex.getLocalizedMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //Devuelve la categoría seleccionada en la lista, o null si es "Todas"
    private Categoria categoriaSeleccionada() {
        int indice = view.getLstCategorias().getSelectedIndex();
        if (indice <= 0) {
            return null;
        }
        return categorias.get(indice - 1);
    }

    private void agregarCategoria() {
        String nombre = view.getTxtCategoria().getText().trim();

        if (nombre.isEmpty()) {
            view.mostrarMensaje("Escribe el nombre de la categoría", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            categoriaDAO.insertar(new Categoria(nombre));
            view.mostrarMensaje("Categoría creada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            view.getTxtCategoria().setText("");
            cargarCategorias();
        } catch (SQLException ex) {
            view.mostrarMensaje("Error al guardar la categoría (¿ya existe?): " + ex.getLocalizedMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCategoria() {
        Categoria cat = categoriaSeleccionada();

        if (cat == null) {
            view.mostrarMensaje("Debe seleccionar una categoría para eliminar", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int opcion = view.pedirConfirmacion(
                "¿Está seguro de eliminar la categoría \"" + cat.getNombre() + "\"?\nTambién se borrarán sus preguntas.",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            categoriaDAO.eliminar(cat.getIdCategoria());
            view.mostrarMensaje("Categoría eliminada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarCategorias();
        } catch (SQLException ex) {
            //Falla si alguna sala usa esta categoría (fk_sala_categoria)
            view.mostrarMensaje("No se pudo eliminar la categoría (puede que una sala la esté usando): "
                    + ex.getLocalizedMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- Preguntas ----------------

    private void cargarPreguntas() {
        try {
            Categoria cat = categoriaSeleccionada();
            List<Pregunta> lista;
            if (cat == null) {
                lista = preguntaDAO.listarTodos();
            } else {
                lista = preguntaDAO.listarPorCategoria(cat.getIdCategoria());
            }

            String buscar = view.getTxtBuscar().getText().trim().toLowerCase();

            preguntasMostradas = new ArrayList<>();
            view.getModeloTabla().setRowCount(0);
            for (Pregunta p : lista) {
                if (!buscar.isEmpty() && !p.getEnunciado().toLowerCase().contains(buscar)) {
                    continue;
                }
                preguntasMostradas.add(p);
                Object[] fila = {
                    p.getIdPregunta(),
                    p.getEnunciado(),
                    p.getRespuestaCorrecta() + ": " + textoOpcion(p, p.getRespuestaCorrecta())
                };
                view.getModeloTabla().addRow(fila);
            }
        } catch (SQLException ex) {
            view.mostrarMensaje("Error al cargar las preguntas: " + ex.getLocalizedMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String textoOpcion(Pregunta p, String letra) {
        switch (letra) {
            case "A":
                return p.getOpcionA();
            case "B":
                return p.getOpcionB();
            case "C":
                return p.getOpcionC();
            case "D":
                return p.getOpcionD();
            default:
                return "";
        }
    }

    private void editarPregunta() {
        int fila = view.getTblPreguntas().getSelectedRow();
        if (fila < 0) {
            view.mostrarMensaje("Debe seleccionar una pregunta para editar", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        abrirDialogoPregunta(preguntasMostradas.get(fila));
    }

    private void eliminarPregunta() {
        int fila = view.getTblPreguntas().getSelectedRow();
        if (fila < 0) {
            view.mostrarMensaje("Debe seleccionar una pregunta para eliminar", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int opcion = view.pedirConfirmacion("¿Está seguro de eliminar esta pregunta?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            preguntaDAO.eliminar(preguntasMostradas.get(fila).getIdPregunta());
            view.mostrarMensaje("Pregunta eliminada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarPreguntas();
        } catch (SQLException ex) {
            view.mostrarMensaje("Error al eliminar la pregunta: " + ex.getLocalizedMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //Si pregunta es null se crea una nueva, si no se edita
    private void abrirDialogoPregunta(Pregunta pregunta) {
        if (categorias.isEmpty()) {
            view.mostrarMensaje("Primero crea una categoría", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DialogPregunta dialogo = new DialogPregunta(view, true);

        dialogo.getCmbCategoria().removeAllItems();
        for (Categoria c : categorias) {
            dialogo.getCmbCategoria().addItem(c.getNombre());
        }

        if (pregunta == null) {
            //Por defecto la categoría que está seleccionada en la lista
            Categoria cat = categoriaSeleccionada();
            if (cat != null) {
                dialogo.getCmbCategoria().setSelectedIndex(categorias.indexOf(cat));
            }
        } else {
            dialogo.setTitle("Editar pregunta");
            dialogo.getLblTitulo().setText("Editar pregunta");
            for (int i = 0; i < categorias.size(); i++) {
                if (categorias.get(i).getIdCategoria() == pregunta.getIdCategoria()) {
                    dialogo.getCmbCategoria().setSelectedIndex(i);
                }
            }
            dialogo.getTxaEnunciado().setText(pregunta.getEnunciado());
            dialogo.getTxtOpcionA().setText(pregunta.getOpcionA());
            dialogo.getTxtOpcionB().setText(pregunta.getOpcionB());
            dialogo.getTxtOpcionC().setText(pregunta.getOpcionC());
            dialogo.getTxtOpcionD().setText(pregunta.getOpcionD());
            dialogo.getRbA().setSelected("A".equals(pregunta.getRespuestaCorrecta()));
            dialogo.getRbB().setSelected("B".equals(pregunta.getRespuestaCorrecta()));
            dialogo.getRbC().setSelected("C".equals(pregunta.getRespuestaCorrecta()));
            dialogo.getRbD().setSelected("D".equals(pregunta.getRespuestaCorrecta()));
        }

        dialogo.getBtnGuardar().addActionListener(e -> guardarPregunta(dialogo, pregunta));
        dialogo.getBtnCancelar().addActionListener(e -> dialogo.dispose());
        dialogo.setLocationRelativeTo(view);
        dialogo.setVisible(true);
    }

    private void guardarPregunta(DialogPregunta dialogo, Pregunta original) {
        String enunciado = dialogo.getTxaEnunciado().getText().trim();
        String a = dialogo.getTxtOpcionA().getText().trim();
        String b = dialogo.getTxtOpcionB().getText().trim();
        String c = dialogo.getTxtOpcionC().getText().trim();
        String d = dialogo.getTxtOpcionD().getText().trim();

        if (enunciado.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            dialogo.mostrarMensaje("Todos los campos son obligatorios", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String correcta = null;
        if (dialogo.getRbA().isSelected()) {
            correcta = "A";
        } else if (dialogo.getRbB().isSelected()) {
            correcta = "B";
        } else if (dialogo.getRbC().isSelected()) {
            correcta = "C";
        } else if (dialogo.getRbD().isSelected()) {
            correcta = "D";
        }

        if (correcta == null) {
            dialogo.mostrarMensaje("Marque cuál es la respuesta correcta", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int indiceCat = dialogo.getCmbCategoria().getSelectedIndex();
        if (indiceCat < 0) {
            dialogo.mostrarMensaje("Seleccione una categoría", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Categoria cat = categorias.get(indiceCat);

        try {
            if (original == null) {
                Pregunta nueva = new Pregunta(0, cat.getIdCategoria(), cat.getNombre(), enunciado, a, b, c, d, correcta);
                preguntaDAO.insertar(nueva);
                dialogo.mostrarMensaje("Pregunta creada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                Pregunta editada = new Pregunta(original.getIdPregunta(), cat.getIdCategoria(), cat.getNombre(), enunciado, a, b, c, d, correcta);
                preguntaDAO.actualizar(editada);
                dialogo.mostrarMensaje("Pregunta actualizada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
            dialogo.dispose();
            cargarPreguntas();
        } catch (SQLException ex) {
            dialogo.mostrarMensaje("Error al guardar la pregunta: " + ex.getLocalizedMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
