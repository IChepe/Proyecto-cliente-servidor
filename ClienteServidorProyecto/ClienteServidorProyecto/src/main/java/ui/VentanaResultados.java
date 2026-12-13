/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ui;

import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 * Ganador, podio y tabla final de la partida (HU-09). Solo interfaz: la lógica
 * de cada botón la conecta el equipo de back.
 *
 * @author Los chambeadores
 */
public class VentanaResultados extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaResultados.class.getName());

    /**
     * Creates new form VentanaResultados
     */
    private final VentanaInicio ventanaInicio;

   public VentanaResultados(VentanaInicio ventanaInicio,
        String ganador, List<String[]> jugadores) {

    this.ventanaInicio = ventanaInicio;

    initComponents();

    DefaultTableModel tabla = new DefaultTableModel(
            new Object[][]{},
            new String[]{"#", "Jugador", "Puntos"}) {

        @Override
        public boolean isCellEditable(int row, int column) {

            return false;
        }
    };

    tblRanking.setModel(tabla);
    tblRanking.setTableHeader(null);

    scrRanking.setColumnHeaderView(null);

    tblRanking.setRowHeight(46);

    tblRanking.setIntercellSpacing(
            new java.awt.Dimension(0, 1));

    tblRanking.setRowSelectionAllowed(false);

    scrRanking.getViewport().setBackground(
            tblRanking.getBackground());

    columna(0, 50, new java.awt.Color(196, 181, 253),
            java.awt.Font.BOLD, 15,
            javax.swing.SwingConstants.LEFT);

    columna(1, 380, java.awt.Color.WHITE,
            java.awt.Font.PLAIN, 15,
            javax.swing.SwingConstants.LEFT);

    columna(2, 170, new java.awt.Color(103, 232, 249),
            java.awt.Font.BOLD, 14,
            javax.swing.SwingConstants.RIGHT);

    efectoHover(btnVolverInicio, btnJugarOtraVez);

    setLocationRelativeTo(null);

    if (ganador.equals("Empate")) {

        lblGanador.setText("Empate");
        lblCampeon.setText("EMPATE");

    } else {

        lblGanador.setText("Ganador: " + ganador);
    }

    lblNombre1.setText("-");
    lblNombre2.setText("-");
    lblNombre3.setText("-");

    lblPuntos1.setText("-");
    lblPuntos2.setText("-");
    lblPuntos3.setText("-");

    int posicion = 1;
    int puntosAnteriores = -1;

    for (int i = 0; i < jugadores.size(); i++) {

        String[] jugador = jugadores.get(i);

        int puntos = Integer.parseInt(jugador[1]);

        if (puntos != puntosAnteriores) {

            posicion = i + 1;
        }

        tabla.addRow(new Object[]{
            posicion,
            jugador[0],
            jugador[1] + " pts"
        });

        if (i == 0) {

            lblPuesto1.setText(String.valueOf(posicion));
            lblNombre1.setText(jugador[0]);
            lblPuntos1.setText(jugador[1] + " pts");

        } else if (i == 1) {

            lblPuesto2.setText(String.valueOf(posicion));
            lblNombre2.setText(jugador[0]);
            lblPuntos2.setText(jugador[1] + " pts");

        } else if (i == 2) {

            lblPuesto3.setText(String.valueOf(posicion));
            lblNombre3.setText(jugador[0]);
            lblPuntos3.setText(jugador[1] + " pts");
        }

        puntosAnteriores = puntos;
    }

    addWindowListener(new java.awt.event.WindowAdapter() {

        @Override
        public void windowClosing(java.awt.event.WindowEvent e) {

            ventanaInicio.setVisible(true);
        }
    });
}

    /**
     * Ancho, color, fuente y alineación de una columna del ranking.
     */
    private void columna(int indice, int ancho, java.awt.Color color, int estilo, int tamano, int alineacion) {
        javax.swing.table.TableColumn col = tblRanking.getColumnModel().getColumn(indice);
        col.setPreferredWidth(ancho);
        java.awt.Font fuente = new java.awt.Font("Segoe UI", estilo, tamano);
        javax.swing.table.DefaultTableCellRenderer celda = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                    boolean sel, boolean foco, int fila, int c) {
                super.getTableCellRendererComponent(t, v, false, false, fila, c);
                setFont(fuente);
                setForeground(color);
                setBackground(t.getBackground());
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
                return this;
            }
        };
        celda.setHorizontalAlignment(alineacion);
        col.setCellRenderer(celda);
    }

    /**
     * Aclara un poco el botón al pasar el mouse.
     */
    private void efectoHover(javax.swing.AbstractButton... botones) {
        for (javax.swing.AbstractButton boton : botones) {
            boton.addMouseListener(new java.awt.event.MouseAdapter() {
                private java.awt.Color base;

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    if (boton.isEnabled()) {
                        base = boton.getBackground();
                        boton.setBackground(new java.awt.Color(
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
        lblGanador = new javax.swing.JLabel();
        lblCampeon = new javax.swing.JLabel();
        lblNombre1 = new javax.swing.JLabel();
        pnlPuesto1 = new javax.swing.JPanel();
        lblPuesto1 = new javax.swing.JLabel();
        lblPuntos1 = new javax.swing.JLabel();
        lblNombre2 = new javax.swing.JLabel();
        pnlPuesto2 = new javax.swing.JPanel();
        lblPuesto2 = new javax.swing.JLabel();
        lblPuntos2 = new javax.swing.JLabel();
        lblNombre3 = new javax.swing.JLabel();
        pnlPuesto3 = new javax.swing.JPanel();
        lblPuesto3 = new javax.swing.JLabel();
        lblPuntos3 = new javax.swing.JLabel();
        scrRanking = new javax.swing.JScrollPane();
        tblRanking = new javax.swing.JTable();
        btnVolverInicio = new javax.swing.JButton();
        btnJugarOtraVez = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Resultados finales");
        setResizable(false);

        pnlFondo.setBackground(new java.awt.Color(26, 11, 46));
        pnlFondo.setPreferredSize(new java.awt.Dimension(1024, 650));
        pnlFondo.setLayout(null);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("¡Partida finalizada!");
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblTitulo);
        lblTitulo.setBounds(0, 18, 1024, 44);

        lblGanador.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblGanador.setForeground(new java.awt.Color(253, 230, 138));
        lblGanador.setText("Ganador: Juanpa con 1500 pts");
        lblGanador.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblGanador);
        lblGanador.setBounds(0, 66, 1024, 22);

        lblCampeon.setFont(new java.awt.Font("Segoe UI Symbol", 1, 12)); // NOI18N
        lblCampeon.setForeground(new java.awt.Color(251, 191, 36));
        lblCampeon.setText("★ CAMPEÓN ★");
        lblCampeon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblCampeon);
        lblCampeon.setBounds(412, 102, 200, 18);

        lblNombre1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNombre1.setForeground(new java.awt.Color(255, 255, 255));
        lblNombre1.setText("Juanpa");
        lblNombre1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblNombre1);
        lblNombre1.setBounds(432, 128, 160, 26);

        pnlPuesto1.setBackground(new java.awt.Color(124, 58, 237));
        pnlPuesto1.setLayout(null);

        lblPuesto1.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblPuesto1.setForeground(new java.awt.Color(255, 255, 255));
        lblPuesto1.setText("1");
        lblPuesto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlPuesto1.add(lblPuesto1);
        lblPuesto1.setBounds(0, 12, 140, 62);

        lblPuntos1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPuntos1.setForeground(new java.awt.Color(255, 255, 255));
        lblPuntos1.setText("1500 pts");
        lblPuntos1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlPuesto1.add(lblPuntos1);
        lblPuntos1.setBounds(0, 174, 140, 20);

        pnlFondo.add(pnlPuesto1);
        pnlPuesto1.setBounds(442, 160, 140, 210);

        lblNombre2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNombre2.setForeground(new java.awt.Color(255, 255, 255));
        lblNombre2.setText("Gabo");
        lblNombre2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblNombre2);
        lblNombre2.setBounds(282, 188, 160, 26);

        pnlPuesto2.setBackground(new java.awt.Color(219, 39, 119));
        pnlPuesto2.setLayout(null);

        lblPuesto2.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblPuesto2.setForeground(new java.awt.Color(255, 255, 255));
        lblPuesto2.setText("2");
        lblPuesto2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlPuesto2.add(lblPuesto2);
        lblPuesto2.setBounds(0, 12, 140, 62);

        lblPuntos2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPuntos2.setForeground(new java.awt.Color(255, 255, 255));
        lblPuntos2.setText("1000 pts");
        lblPuntos2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlPuesto2.add(lblPuntos2);
        lblPuntos2.setBounds(0, 114, 140, 20);

        pnlFondo.add(pnlPuesto2);
        pnlPuesto2.setBounds(292, 220, 140, 150);

        lblNombre3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNombre3.setForeground(new java.awt.Color(255, 255, 255));
        lblNombre3.setText("Chepe");
        lblNombre3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlFondo.add(lblNombre3);
        lblNombre3.setBounds(582, 228, 160, 26);

        pnlPuesto3.setBackground(new java.awt.Color(37, 99, 235));
        pnlPuesto3.setLayout(null);

        lblPuesto3.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        lblPuesto3.setForeground(new java.awt.Color(255, 255, 255));
        lblPuesto3.setText("3");
        lblPuesto3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlPuesto3.add(lblPuesto3);
        lblPuesto3.setBounds(0, 12, 140, 62);

        lblPuntos3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPuntos3.setForeground(new java.awt.Color(255, 255, 255));
        lblPuntos3.setText("900 pts");
        lblPuntos3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlPuesto3.add(lblPuntos3);
        lblPuntos3.setBounds(0, 74, 140, 20);

        pnlFondo.add(pnlPuesto3);
        pnlPuesto3.setBounds(592, 260, 140, 110);

        scrRanking.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(63, 36, 102), 1));
        tblRanking.setBackground(new java.awt.Color(42, 21, 70));
        tblRanking.setForeground(new java.awt.Color(255, 255, 255));
        tblRanking.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblRanking.setGridColor(new java.awt.Color(63, 36, 102));
        tblRanking.setSelectionBackground(new java.awt.Color(76, 36, 140));
        tblRanking.setShowVerticalLines(false);
        tblRanking.setFillsViewportHeight(true);
        scrRanking.setViewportView(tblRanking);
        pnlFondo.add(scrRanking);
        scrRanking.setBounds(212, 390, 600, 148);

        btnVolverInicio.setBackground(new java.awt.Color(26, 11, 46));
        btnVolverInicio.setForeground(new java.awt.Color(233, 213, 255));
        btnVolverInicio.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(167, 139, 250), 2));
        btnVolverInicio.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVolverInicio.setText("Volver al inicio");
        btnVolverInicio.setContentAreaFilled(false);
        btnVolverInicio.setFocusPainted(false);
        btnVolverInicio.setOpaque(true);
        btnVolverInicio.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVolverInicio.addActionListener(this::btnVolverInicioActionPerformed);
        pnlFondo.add(btnVolverInicio);
        btnVolverInicio.setBounds(312, 566, 190, 44);

        btnJugarOtraVez.setBackground(new java.awt.Color(124, 58, 237));
        btnJugarOtraVez.setForeground(new java.awt.Color(255, 255, 255));
        btnJugarOtraVez.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        btnJugarOtraVez.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnJugarOtraVez.setText("Jugar otra vez");
        btnJugarOtraVez.setContentAreaFilled(false);
        btnJugarOtraVez.setFocusPainted(false);
        btnJugarOtraVez.setOpaque(true);
        btnJugarOtraVez.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnJugarOtraVez.addActionListener(this::btnJugarOtraVezActionPerformed);
        pnlFondo.add(btnJugarOtraVez);
        btnJugarOtraVez.setBounds(522, 566, 190, 44);

        getContentPane().add(pnlFondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVolverInicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverInicioActionPerformed
        ventanaInicio.setVisible(true);

    dispose();
    }//GEN-LAST:event_btnVolverInicioActionPerformed

    private void btnJugarOtraVezActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnJugarOtraVezActionPerformed
        ventanaInicio.setVisible(true);

    dispose();
    }//GEN-LAST:event_btnJugarOtraVezActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnJugarOtraVez;
    private javax.swing.JButton btnVolverInicio;
    private javax.swing.JLabel lblCampeon;
    private javax.swing.JLabel lblGanador;
    private javax.swing.JLabel lblNombre1;
    private javax.swing.JLabel lblNombre2;
    private javax.swing.JLabel lblNombre3;
    private javax.swing.JLabel lblPuesto1;
    private javax.swing.JLabel lblPuesto2;
    private javax.swing.JLabel lblPuesto3;
    private javax.swing.JLabel lblPuntos1;
    private javax.swing.JLabel lblPuntos2;
    private javax.swing.JLabel lblPuntos3;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlFondo;
    private javax.swing.JPanel pnlPuesto1;
    private javax.swing.JPanel pnlPuesto2;
    private javax.swing.JPanel pnlPuesto3;
    private javax.swing.JScrollPane scrRanking;
    private javax.swing.JTable tblRanking;
    // End of variables declaration//GEN-END:variables
}
