/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

import javax.swing.JOptionPane;

/**
 * Diálogo modal para configurar y crear una sala (HU-01).
 *
 * Igual que matriculaDialog del Caso de Estudio: valida los datos y los deja
 * listos para que VentanaInicio cree la sala con el GestorSalas.
 *
 * @author gabri
 */
public class CrearSalaframe extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CrearSalaframe.class.getName());

    private boolean aceptado = false;
    private String nombreSala;
    private String categoria;
    private int cantidadPreguntas;
    private int capacidad;
    private int tiempoPorPregunta;

    /**
     * Creates new form CrearSalaframe
     */
    public CrearSalaframe(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        cmbMaxJugadores.setSelectedItem("8 jugadores");
        cmbCantidadPreguntas.setSelectedItem("4 preguntas");
        cmbTiempo.setSelectedItem("20 segundos");
        estilizarCombos(cmbCategoria, cmbMaxJugadores, cmbCantidadPreguntas, cmbTiempo);
        efectoHover(btnCancelarS, btnCrear);
        getRootPane().setDefaultButton(btnCrear);
        setLocationRelativeTo(parent);
    }

    /** true si el usuario presionó "Crear sala" y los datos son válidos. */
    public boolean isAceptado() {
        return aceptado;
    }

    public String getNombreSala() {
        return nombreSala;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getCantidadPreguntas() {
        return cantidadPreguntas;
    }

    public int getCapacidad() {
        return capacidad;
    }
    public void mostrarMensaje(String mensaje, String titulo, int tipo) {
        javax.swing.JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    public int pedirConfirmacion(String mensaje, String titulo, int opcionTipo) {
        return javax.swing.JOptionPane.showConfirmDialog(this, mensaje, titulo, opcionTipo);
    }

    public javax.swing.JTextField getTxtNombreSala() {
        return txtNombreSala;
    }

    public javax.swing.JComboBox<String> getCmbCategoria() {
        return cmbCategoria;
    }

    public javax.swing.JComboBox<String> getCmbMaxJugadores() {
        return cmbMaxJugadores;
    }

    public javax.swing.JComboBox<String> getCmbCantidadPreguntas() {
        return cmbCantidadPreguntas;
    }

    public javax.swing.JComboBox<String> getCmbTiempo() {
        return cmbTiempo;
    }

    public javax.swing.JButton getBtnCrear() {
        return btnCrear;
    }

    public javax.swing.JButton getBtnCancelarS() {
        return btnCancelarS;
    }

    public int getTiempoPorPregunta() {
        return tiempoPorPregunta;
    }

    private void guardar() {
        String nombre = txtNombreSala.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El nombre de la sala es obligatorio.",
                    "Validación",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Los combos dicen "8 jugadores", "4 preguntas", "20 segundos": se toma el número
            capacidad = Integer.parseInt(cmbMaxJugadores.getSelectedItem().toString().split(" ")[0]);
            cantidadPreguntas = Integer.parseInt(cmbCantidadPreguntas.getSelectedItem().toString().split(" ")[0]);
            tiempoPorPregunta = Integer.parseInt(cmbTiempo.getSelectedItem().toString().split(" ")[0]);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Las opciones seleccionadas no son válidas.",
                    "Validación",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        nombreSala = nombre;
        categoria = cmbCategoria.getSelectedItem().toString();
        aceptado = true;
        dispose();
    }

    /** Combo plano: fondo blanco, flecha gris y texto con margen, como en el diseño. */
    private void estilizarCombos(javax.swing.JComboBox<?>... combos) {
        for (javax.swing.JComboBox<?> combo : combos) {
            combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
                @Override
                protected void installDefaults() {
                    super.installDefaults();
                    squareButton = false;
                }

                @Override
                public void paintCurrentValueBackground(java.awt.Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                    g.setColor(comboBox.getBackground());
                    g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
                }

                @Override
                protected javax.swing.JButton createArrowButton() {
                    javax.swing.JButton flecha = new javax.swing.plaf.basic.BasicArrowButton(
                            javax.swing.SwingConstants.SOUTH, java.awt.Color.WHITE, java.awt.Color.WHITE,
                            new java.awt.Color(63, 63, 70), java.awt.Color.WHITE);
                    flecha.setBorder(javax.swing.BorderFactory.createEmptyBorder());
                    flecha.setPreferredSize(new java.awt.Dimension(32, 32));
                    return flecha;
                }
            });
            combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                        int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, false);
                    setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 11, 6, 11));
                    if (index == -1) {
                        setBackground(java.awt.Color.WHITE);
                        setForeground(new java.awt.Color(39, 39, 42));
                    }
                    return this;
                }
            });
        }
    }

    /** Aclara (u oscurece si es blanco) el botón al pasar el mouse. */
    private void efectoHover(javax.swing.AbstractButton... botones) {
        for (javax.swing.AbstractButton boton : botones) {
            boton.addMouseListener(new java.awt.event.MouseAdapter() {
                private java.awt.Color base;

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    if (boton.isEnabled()) {
                        base = boton.getBackground();
                        boton.setBackground(base.equals(java.awt.Color.WHITE)
                                ? new java.awt.Color(244, 244, 245)
                                : new java.awt.Color(
                                        base.getRed() + (255 - base.getRed()) * 15 / 100,
                                        base.getGreen() + (255 - base.getGreen()) * 15 / 100,
                                        base.getBlue() + (255 - base.getBlue()) * 15 / 100));
                    }
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    if (base != null) {
                        boton.setBackground(base);
                        base = null;
                    }
                }
            });
        }
        
        
    }

    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFondo = new javax.swing.JPanel();
        lblEtiqueta = new javax.swing.JLabel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblNombreSala = new javax.swing.JLabel();
        txtNombreSala = new javax.swing.JTextField();
        lblCategoria = new javax.swing.JLabel();
        cmbCategoria = new javax.swing.JComboBox<>();
        lblMaxJugadores = new javax.swing.JLabel();
        cmbMaxJugadores = new javax.swing.JComboBox<>();
        lblCantidadPreguntas = new javax.swing.JLabel();
        cmbCantidadPreguntas = new javax.swing.JComboBox<>();
        lblTiempo = new javax.swing.JLabel();
        cmbTiempo = new javax.swing.JComboBox<>();
        lblInfo = new javax.swing.JLabel();
        btnCancelarS = new javax.swing.JButton();
        btnCrear = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Crear sala");
        setResizable(false);

        pnlFondo.setBackground(new java.awt.Color(255, 255, 255));
        pnlFondo.setPreferredSize(new java.awt.Dimension(480, 446));
        pnlFondo.setLayout(null);

        lblEtiqueta.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblEtiqueta.setForeground(new java.awt.Color(124, 58, 237));
        lblEtiqueta.setText("NUEVA SALA");
        pnlFondo.add(lblEtiqueta);
        lblEtiqueta.setBounds(24, 20, 300, 16);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(24, 24, 27));
        lblTitulo.setText("Crear sala");
        pnlFondo.add(lblTitulo);
        lblTitulo.setBounds(24, 38, 300, 30);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(113, 113, 122));
        lblSubtitulo.setText("Configura la partida e invita a tus amigos.");
        pnlFondo.add(lblSubtitulo);
        lblSubtitulo.setBounds(24, 70, 430, 20);

        lblNombreSala.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNombreSala.setForeground(new java.awt.Color(63, 63, 70));
        lblNombreSala.setText("Nombre de la sala");
        pnlFondo.add(lblNombreSala);
        lblNombreSala.setBounds(24, 108, 200, 18);

        txtNombreSala.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNombreSala.setForeground(new java.awt.Color(24, 24, 27));
        txtNombreSala.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1), javax.swing.BorderFactory.createEmptyBorder(0, 11, 0, 11)));
        txtNombreSala.setText("Partida con amigos");
        pnlFondo.add(txtNombreSala);
        txtNombreSala.setBounds(24, 130, 432, 38);

        lblCategoria.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCategoria.setForeground(new java.awt.Color(63, 63, 70));
        lblCategoria.setText("Categoría");
        pnlFondo.add(lblCategoria);
        lblCategoria.setBounds(24, 180, 200, 18);

        cmbCategoria.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbCategoria.setForeground(new java.awt.Color(39, 39, 42));
        cmbCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "General", "Tecnologia", "Deportes" }));
        cmbCategoria.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1));
        cmbCategoria.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlFondo.add(cmbCategoria);
        cmbCategoria.setBounds(24, 202, 206, 38);

        lblMaxJugadores.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMaxJugadores.setForeground(new java.awt.Color(63, 63, 70));
        lblMaxJugadores.setText("Máx. jugadores");
        pnlFondo.add(lblMaxJugadores);
        lblMaxJugadores.setBounds(250, 180, 200, 18);

        cmbMaxJugadores.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbMaxJugadores.setForeground(new java.awt.Color(39, 39, 42));
        cmbMaxJugadores.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2 jugadores", "3 jugadores", "4 jugadores", "5 jugadores", "6 jugadores", "7 jugadores", "8 jugadores" }));
        cmbMaxJugadores.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1));
        cmbMaxJugadores.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlFondo.add(cmbMaxJugadores);
        cmbMaxJugadores.setBounds(250, 202, 206, 38);

        lblCantidadPreguntas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCantidadPreguntas.setForeground(new java.awt.Color(63, 63, 70));
        lblCantidadPreguntas.setText("Cantidad de preguntas");
        pnlFondo.add(lblCantidadPreguntas);
        lblCantidadPreguntas.setBounds(24, 252, 200, 18);

        cmbCantidadPreguntas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbCantidadPreguntas.setForeground(new java.awt.Color(39, 39, 42));
        cmbCantidadPreguntas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1 pregunta", "2 preguntas", "3 preguntas", "4 preguntas" }));
        cmbCantidadPreguntas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1));
        cmbCantidadPreguntas.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlFondo.add(cmbCantidadPreguntas);
        cmbCantidadPreguntas.setBounds(24, 274, 206, 38);

        lblTiempo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTiempo.setForeground(new java.awt.Color(63, 63, 70));
        lblTiempo.setText("Tiempo por pregunta");
        pnlFondo.add(lblTiempo);
        lblTiempo.setBounds(250, 252, 200, 18);

        cmbTiempo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbTiempo.setForeground(new java.awt.Color(39, 39, 42));
        cmbTiempo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "10 segundos", "15 segundos", "20 segundos", "30 segundos" }));
        cmbTiempo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1));
        cmbTiempo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlFondo.add(cmbTiempo);
        cmbTiempo.setBounds(250, 274, 206, 38);

        lblInfo.setFont(new java.awt.Font("Segoe UI Symbol", 0, 12)); // NOI18N
        lblInfo.setForeground(new java.awt.Color(109, 40, 217));
        lblInfo.setText("ⓘ  Al crear la sala recibirás un PIN para compartir con los jugadores.");
        lblInfo.setBackground(new java.awt.Color(243, 232, 255));
        lblInfo.setOpaque(true);
        lblInfo.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 214, 254), 1), javax.swing.BorderFactory.createEmptyBorder(0, 11, 0, 8)));
        pnlFondo.add(lblInfo);
        lblInfo.setBounds(24, 328, 432, 40);

        btnCancelarS.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCancelarS.setForeground(new java.awt.Color(63, 63, 70));
        btnCancelarS.setText("Cancelar");
        btnCancelarS.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 2));
        btnCancelarS.setContentAreaFilled(false);
        btnCancelarS.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancelarS.setFocusPainted(false);
        btnCancelarS.setOpaque(true);
        btnCancelarS.addActionListener(this::btnCancelarSActionPerformed);
        pnlFondo.add(btnCancelarS);
        btnCancelarS.setBounds(176, 386, 120, 40);

        btnCrear.setBackground(new java.awt.Color(124, 58, 237));
        btnCrear.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCrear.setForeground(new java.awt.Color(255, 255, 255));
        btnCrear.setText("Crear sala  →");
        btnCrear.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        btnCrear.setContentAreaFilled(false);
        btnCrear.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCrear.setFocusPainted(false);
        btnCrear.setOpaque(true);
        btnCrear.addActionListener(this::btnCrearActionPerformed);
        pnlFondo.add(btnCrear);
        btnCrear.setBounds(308, 386, 148, 40);

        getContentPane().add(pnlFondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelarSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarSActionPerformed
        aceptado = false;
        dispose();
    }//GEN-LAST:event_btnCancelarSActionPerformed

    private void btnCrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearActionPerformed
        guardar();
    }//GEN-LAST:event_btnCrearActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelarS;
    private javax.swing.JButton btnCrear;
    private javax.swing.JComboBox<String> cmbCantidadPreguntas;
    private javax.swing.JComboBox<String> cmbCategoria;
    private javax.swing.JComboBox<String> cmbMaxJugadores;
    private javax.swing.JComboBox<String> cmbTiempo;
    private javax.swing.JLabel lblCantidadPreguntas;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblEtiqueta;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblMaxJugadores;
    private javax.swing.JLabel lblNombreSala;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTiempo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlFondo;
    private javax.swing.JTextField txtNombreSala;
    // End of variables declaration//GEN-END:variables
}
