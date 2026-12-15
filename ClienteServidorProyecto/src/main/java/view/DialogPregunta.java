/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

/**
 * Diálogo modal para crear o editar una pregunta (HU-04).
 * Solo interfaz: la lógica de cada botón la conecta el equipo de back.
 *
 * @author Los chambeadores
 */
public class DialogPregunta extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DialogPregunta.class.getName());

    /** Solo se puede marcar una respuesta correcta. */
    private final javax.swing.ButtonGroup grpCorrecta = new javax.swing.ButtonGroup();

    /**
     * Creates new form DialogPregunta
     */
    public DialogPregunta(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        grpCorrecta.add(rbA);
        grpCorrecta.add(rbB);
        grpCorrecta.add(rbC);
        grpCorrecta.add(rbD);
        estilizarCombo(cmbCategoria);
        efectoHover(btnCancelar, btnGuardar);
        setLocationRelativeTo(parent);
    }

    public void mostrarMensaje(String mensaje, String titulo, int tipo) {
        javax.swing.JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    public javax.swing.JLabel getLblTitulo() {
        return lblTitulo;
    }

    public javax.swing.JComboBox<String> getCmbCategoria() {
        return cmbCategoria;
    }

    public javax.swing.JTextArea getTxaEnunciado() {
        return txaEnunciado;
    }

    public javax.swing.JTextField getTxtOpcionA() {
        return txtOpcionA;
    }

    public javax.swing.JTextField getTxtOpcionB() {
        return txtOpcionB;
    }

    public javax.swing.JTextField getTxtOpcionC() {
        return txtOpcionC;
    }

    public javax.swing.JTextField getTxtOpcionD() {
        return txtOpcionD;
    }

    public javax.swing.JRadioButton getRbA() {
        return rbA;
    }

    public javax.swing.JRadioButton getRbB() {
        return rbB;
    }

    public javax.swing.JRadioButton getRbC() {
        return rbC;
    }

    public javax.swing.JRadioButton getRbD() {
        return rbD;
    }

    public javax.swing.JButton getBtnGuardar() {
        return btnGuardar;
    }

    /** Combo plano: fondo blanco, flecha gris y texto con margen, como en el diseño. */
    private void estilizarCombo(javax.swing.JComboBox<?> combo) {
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
        lblTitulo = new javax.swing.JLabel();
        lblCategoria = new javax.swing.JLabel();
        cmbCategoria = new javax.swing.JComboBox<>();
        lblEnunciado = new javax.swing.JLabel();
        scrEnunciado = new javax.swing.JScrollPane();
        txaEnunciado = new javax.swing.JTextArea();
        lblOpciones = new javax.swing.JLabel();
        rbA = new javax.swing.JRadioButton();
        lblLetraA = new javax.swing.JLabel();
        txtOpcionA = new javax.swing.JTextField();
        rbB = new javax.swing.JRadioButton();
        lblLetraB = new javax.swing.JLabel();
        txtOpcionB = new javax.swing.JTextField();
        rbC = new javax.swing.JRadioButton();
        lblLetraC = new javax.swing.JLabel();
        txtOpcionC = new javax.swing.JTextField();
        rbD = new javax.swing.JRadioButton();
        lblLetraD = new javax.swing.JLabel();
        txtOpcionD = new javax.swing.JTextField();
        btnCancelar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Nueva pregunta");
        setResizable(false);

        pnlFondo.setBackground(new java.awt.Color(255, 255, 255));
        pnlFondo.setPreferredSize(new java.awt.Dimension(600, 546));
        pnlFondo.setLayout(null);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(24, 24, 27));
        lblTitulo.setText("Nueva pregunta");
        pnlFondo.add(lblTitulo);
        lblTitulo.setBounds(24, 20, 400, 30);

        lblCategoria.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCategoria.setForeground(new java.awt.Color(63, 63, 70));
        lblCategoria.setText("Categoría");
        pnlFondo.add(lblCategoria);
        lblCategoria.setBounds(24, 66, 200, 18);

        cmbCategoria.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbCategoria.setForeground(new java.awt.Color(39, 39, 42));
        cmbCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "General" }));
        cmbCategoria.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1));
        cmbCategoria.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlFondo.add(cmbCategoria);
        cmbCategoria.setBounds(24, 88, 260, 38);

        lblEnunciado.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEnunciado.setForeground(new java.awt.Color(63, 63, 70));
        lblEnunciado.setText("Enunciado");
        pnlFondo.add(lblEnunciado);
        lblEnunciado.setBounds(24, 138, 200, 18);

        scrEnunciado.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1));

        txaEnunciado.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txaEnunciado.setForeground(new java.awt.Color(24, 24, 27));
        txaEnunciado.setLineWrap(true);
        txaEnunciado.setWrapStyleWord(true);
        txaEnunciado.setRows(3);
        txaEnunciado.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 11, 8, 11));
        scrEnunciado.setViewportView(txaEnunciado);

        pnlFondo.add(scrEnunciado);
        scrEnunciado.setBounds(24, 160, 552, 80);

        lblOpciones.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOpciones.setForeground(new java.awt.Color(63, 63, 70));
        lblOpciones.setText("Opciones — marque la respuesta correcta");
        pnlFondo.add(lblOpciones);
        lblOpciones.setBounds(24, 258, 400, 18);

        rbA.setBackground(new java.awt.Color(255, 255, 255));
        rbA.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        rbA.setFocusPainted(false);
        pnlFondo.add(rbA);
        rbA.setBounds(20, 292, 24, 22);

        lblLetraA.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblLetraA.setForeground(new java.awt.Color(255, 255, 255));
        lblLetraA.setText("A");
        lblLetraA.setBackground(new java.awt.Color(225, 29, 72));
        lblLetraA.setOpaque(true);
        lblLetraA.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblLetraA);
        lblLetraA.setBounds(52, 284, 38, 38);

        txtOpcionA.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtOpcionA.setForeground(new java.awt.Color(24, 24, 27));
        txtOpcionA.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1), javax.swing.BorderFactory.createEmptyBorder(0, 11, 0, 11)));
        pnlFondo.add(txtOpcionA);
        txtOpcionA.setBounds(98, 284, 478, 38);

        rbB.setBackground(new java.awt.Color(255, 255, 255));
        rbB.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        rbB.setFocusPainted(false);
        pnlFondo.add(rbB);
        rbB.setBounds(20, 340, 24, 22);

        lblLetraB.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblLetraB.setForeground(new java.awt.Color(255, 255, 255));
        lblLetraB.setText("B");
        lblLetraB.setBackground(new java.awt.Color(37, 99, 235));
        lblLetraB.setOpaque(true);
        lblLetraB.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblLetraB);
        lblLetraB.setBounds(52, 332, 38, 38);

        txtOpcionB.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtOpcionB.setForeground(new java.awt.Color(24, 24, 27));
        txtOpcionB.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1), javax.swing.BorderFactory.createEmptyBorder(0, 11, 0, 11)));
        pnlFondo.add(txtOpcionB);
        txtOpcionB.setBounds(98, 332, 478, 38);

        rbC.setBackground(new java.awt.Color(255, 255, 255));
        rbC.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        rbC.setFocusPainted(false);
        pnlFondo.add(rbC);
        rbC.setBounds(20, 388, 24, 22);

        lblLetraC.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblLetraC.setForeground(new java.awt.Color(255, 255, 255));
        lblLetraC.setText("C");
        lblLetraC.setBackground(new java.awt.Color(217, 119, 6));
        lblLetraC.setOpaque(true);
        lblLetraC.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblLetraC);
        lblLetraC.setBounds(52, 380, 38, 38);

        txtOpcionC.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtOpcionC.setForeground(new java.awt.Color(24, 24, 27));
        txtOpcionC.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1), javax.swing.BorderFactory.createEmptyBorder(0, 11, 0, 11)));
        pnlFondo.add(txtOpcionC);
        txtOpcionC.setBounds(98, 380, 478, 38);

        rbD.setBackground(new java.awt.Color(255, 255, 255));
        rbD.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        rbD.setFocusPainted(false);
        pnlFondo.add(rbD);
        rbD.setBounds(20, 436, 24, 22);

        lblLetraD.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblLetraD.setForeground(new java.awt.Color(255, 255, 255));
        lblLetraD.setText("D");
        lblLetraD.setBackground(new java.awt.Color(22, 163, 74));
        lblLetraD.setOpaque(true);
        lblLetraD.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblLetraD);
        lblLetraD.setBounds(52, 428, 38, 38);

        txtOpcionD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtOpcionD.setForeground(new java.awt.Color(24, 24, 27));
        txtOpcionD.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 1), javax.swing.BorderFactory.createEmptyBorder(0, 11, 0, 11)));
        pnlFondo.add(txtOpcionD);
        txtOpcionD.setBounds(98, 428, 478, 38);

        btnCancelar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCancelar.setForeground(new java.awt.Color(63, 63, 70));
        btnCancelar.setText("Cancelar");
        btnCancelar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(212, 212, 216), 2));
        btnCancelar.setContentAreaFilled(false);
        btnCancelar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancelar.setFocusPainted(false);
        btnCancelar.setOpaque(true);
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);
        pnlFondo.add(btnCancelar);
        btnCancelar.setBounds(334, 486, 110, 40);

        btnGuardar.setBackground(new java.awt.Color(124, 58, 237));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        btnGuardar.setContentAreaFilled(false);
        btnGuardar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGuardar.setFocusPainted(false);
        btnGuardar.setOpaque(true);
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);
        pnlFondo.add(btnGuardar);
        btnGuardar.setBounds(456, 486, 120, 40);

        getContentPane().add(pnlFondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        // TODO back: guardar la pregunta (cmbCategoria, txaEnunciado, txtOpcionA..D y rbA..D)
    }//GEN-LAST:event_btnGuardarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JComboBox<String> cmbCategoria;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblEnunciado;
    private javax.swing.JLabel lblLetraA;
    private javax.swing.JLabel lblLetraB;
    private javax.swing.JLabel lblLetraC;
    private javax.swing.JLabel lblLetraD;
    private javax.swing.JLabel lblOpciones;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlFondo;
    private javax.swing.JRadioButton rbA;
    private javax.swing.JRadioButton rbB;
    private javax.swing.JRadioButton rbC;
    private javax.swing.JRadioButton rbD;
    private javax.swing.JScrollPane scrEnunciado;
    private javax.swing.JTextArea txaEnunciado;
    private javax.swing.JTextField txtOpcionA;
    private javax.swing.JTextField txtOpcionB;
    private javax.swing.JTextField txtOpcionC;
    private javax.swing.JTextField txtOpcionD;
    // End of variables declaration//GEN-END:variables
}
