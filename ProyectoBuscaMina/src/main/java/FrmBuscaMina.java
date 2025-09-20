
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author flore
 */
public class FrmBuscaMina extends javax.swing.JFrame {

    /**
     * Creates new form FrmBuscaMina
     */
    private BuscaMina juego;
    private BuscaMinasTableModel tableModel;
    private BuscaMinasCellRenderer cellRenderer;
    private Timer cronometro;
    
    public FrmBuscaMina() {
        initComponents();
        inicializarDificultadPorDefecto(); // En lugar de inicializarJuego()
        configurarTabla();
        configurarEventos();
        iniciarCronometro();
    }
    
    private void inicializarDificultadPorDefecto() {
    // Inicializar con dificultad fácil
    juego = BuscaMina.crearFacil();
    tableModel = new BuscaMinasTableModel(juego);
    cellRenderer = new BuscaMinasCellRenderer(juego);
    
    // Actualizar interfaz
    actualizarInformacionDificultad("Fácil");
    ajustarTamanoVentana();
}
    
    private void ajustarTamanoVentana() {
    // Calcular tamaño basado en dimensiones del tablero
    int anchoTabla = juego.getColumnas() * 30 + 20; // 30px por celda + margen
    int altoTabla = juego.getFilas() * 30 + 100;     // 30px por celda + controles
    
    // Limites mínimos y máximos
    int anchoVentana = Math.max(400, Math.min(1200, anchoTabla));
    int altoVentana = Math.max(300, Math.min(800, altoTabla));
    
    setSize(anchoVentana, altoVentana);
    setLocationRelativeTo(null); // Centrar ventana
}
    
    private void actualizarInformacionDificultad(String dificultad) {
    // Si tienes estos labels en tu formulario
    if (lblDificultad != null) {
        lblDificultad.setText("Dificultad: " + dificultad);
    }
    
    if (lblDimensiones != null) {
        lblDimensiones.setText(String.format("Tablero: %dx%d", 
            juego.getFilas(), juego.getColumnas()));
    }
    
    // Actualizar título de la ventana
    setTitle(String.format("Buscaminas - %s (%dx%d, %d minas)", 
        dificultad, juego.getFilas(), juego.getColumnas(), juego.getTotalMinas()));
}
    ////////////////////////////////////////////////
    private void configurarTabla() {
    // Configurar el modelo
    jTable1.setModel(tableModel);
    
    // Reconfigurar renderer para todas las columnas
    for (int i = 0; i < jTable1.getColumnCount(); i++) {
        jTable1.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        jTable1.getColumnModel().getColumn(i).setPreferredWidth(30);
        jTable1.getColumnModel().getColumn(i).setMaxWidth(30);
        jTable1.getColumnModel().getColumn(i).setMinWidth(30);
    }
    
    // Configurar propiedades de la tabla
    jTable1.setRowHeight(30);
    jTable1.setShowGrid(true);
    jTable1.setGridColor(Color.BLACK);
    jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    jTable1.setTableHeader(null); // Ocultar header
    
    // Actualizar el scroll pane
    jScrollPane1.setViewportView(jTable1);
    jScrollPane1.revalidate();
}
    
    private void configurarEventos() {
        // Click izquierdo para revelar
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = jTable1.getSelectedRow();
                int columna = jTable1.getSelectedColumn();
                
                if (fila >= 0 && columna >= 0) {
                    if (SwingUtilities.isRightMouseButton(evt)) {
                        // Click derecho para marcar/desmarcar
                        juego.marcarCelda(fila, columna);
                    } else if (SwingUtilities.isLeftMouseButton(evt)) {
                        // Click izquierdo para revelar
                        boolean exito = juego.revelarCelda(fila, columna);
                        
                        if (!exito && juego.isJuegoTerminado()) {
                            juego.revelarTodasLasMinas();
                            JOptionPane.showMessageDialog(null, "¡Perdiste! 💣");
                        } else if (juego.isJuegoGanado()) {
                            JOptionPane.showMessageDialog(null, "¡Ganaste! 🎉");
                        }
                    }
                    
                    // Actualizar interfaz
                    actualizarInterfaz();
                }
            }
        });
    }
    
    private void actualizarInterfaz() {
        tableModel.actualizarTabla();
        // Actualizar labels de minas restantes y tiempo
        lblMinasRestantes.setText("Minas: " + juego.getMinasRestantes());
        lblTiempo.setText("Tiempo: " + juego.getTiempoTranscurrido() + "s");
    }
    
    private void iniciarCronometro() {
        cronometro = new Timer(1000, e -> {
            if (!juego.isJuegoTerminado()) {
                lblTiempo.setText("Tiempo: " + juego.getTiempoTranscurrido() + "s");
            }
        });
        cronometro.start();
    }
    
    private void reiniciarInterfaz() {
    tableModel.actualizarTabla();
    actualizarInterfaz();
    
    // Limpiar selección de la tabla
    jTable1.clearSelection();
}
    
    private void mostrarDialogoPersonalizado() {
    JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
    
    JTextField txtFilas = new JTextField("10");
    JTextField txtColumnas = new JTextField("10");
    JTextField txtMinas = new JTextField("15");
    
    panel.add(new JLabel("Filas:"));
    panel.add(txtFilas);
    panel.add(new JLabel("Columnas:"));
    panel.add(txtColumnas);
    panel.add(new JLabel("Minas:"));
    panel.add(txtMinas);
    
    int resultado = JOptionPane.showConfirmDialog(
        this, 
        panel, 
        "Configuración Personalizada", 
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );
    
    if (resultado == JOptionPane.OK_OPTION) {
        try {
            int filas = Integer.parseInt(txtFilas.getText());
            int columnas = Integer.parseInt(txtColumnas.getText());
            int minas = Integer.parseInt(txtMinas.getText());
            
            // Validaciones
            if (filas < 5 || filas > 30) {
                throw new IllegalArgumentException("Las filas deben estar entre 5 y 30");
            }
            if (columnas < 5 || columnas > 50) {
                throw new IllegalArgumentException("Las columnas deben estar entre 5 y 50");
            }
            if (minas < 1 || minas >= (filas * columnas)) {
                throw new IllegalArgumentException("Las minas deben ser menor que el total de celdas");
            }
            
            BuscaMina juegoPersonalizado = new BuscaMina(filas, columnas, minas);
            cambiarDificultad("Personalizado", juegoPersonalizado);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Por favor ingrese números válidos", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, 
                e.getMessage(), 
                "Error de Configuración", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
    
    private void cambiarDificultad(String nombreDificultad, BuscaMina nuevoJuego) {
    // Detener cronómetro actual
    if (cronometro != null) {
        cronometro.stop();
    }
    
    // Cambiar el juego
    this.juego = nuevoJuego;
    
    // Actualizar el modelo de la tabla
    tableModel.setJuego(juego);
    cellRenderer.setJuego(juego);
    
    // Reconfigurar la tabla con las nuevas dimensiones
    configurarTabla();
    
    // Actualizar labels informativos
    actualizarInformacionDificultad(nombreDificultad);
    
    // Reiniciar interfaz
    reiniciarInterfaz();
    
    // Reiniciar cronómetro
    iniciarCronometro();
    
    // Redimensionar ventana para ajustarse al nuevo tablero
    ajustarTamanoVentana();
}
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        lblMinasRestantes = new javax.swing.JLabel();
        btnNuevoJuegoActionPerformed = new javax.swing.JButton();
        lblTiempo = new javax.swing.JLabel();
        lblDificultad = new javax.swing.JLabel();
        lblDimensiones = new javax.swing.JLabel();
        btnFacilActionPerformed = new javax.swing.JButton();
        btnMedioActionPerformed = new javax.swing.JButton();
        btnDificilActionPerformed = new javax.swing.JButton();
        btnPersonalizadoActionPerformed = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu3 = new javax.swing.JMenu();
        jMenu4 = new javax.swing.JMenu();
        jMenu5 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();
        jMenu6 = new javax.swing.JMenu();
        jMenu7 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(javax.swing.UIManager.getDefaults().getColor("Actions.Green"));
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        setMinimumSize(new java.awt.Dimension(700, 500));
        setPreferredSize(new java.awt.Dimension(748, 535));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        lblMinasRestantes.setText("Minas Restantes:");

        btnNuevoJuegoActionPerformed.setText("Nuevo Juego");
        btnNuevoJuegoActionPerformed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoJuegoActionPerformedActionPerformed(evt);
            }
        });

        lblTiempo.setText("Tiempo:");

        lblDificultad.setText("Dificultad:");

        lblDimensiones.setText("Dimensiones:");

        btnFacilActionPerformed.setText("Nivel Facil");
        btnFacilActionPerformed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFacilActionPerformedActionPerformed(evt);
            }
        });

        btnMedioActionPerformed.setText("Nivel Medio");
        btnMedioActionPerformed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMedioActionPerformedActionPerformed(evt);
            }
        });

        btnDificilActionPerformed.setText("Nivel Dificil");
        btnDificilActionPerformed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDificilActionPerformedActionPerformed(evt);
            }
        });

        btnPersonalizadoActionPerformed.setText("Personalizado");
        btnPersonalizadoActionPerformed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPersonalizadoActionPerformedActionPerformed(evt);
            }
        });

        jLabel1.setBackground(new java.awt.Color(60, 54, 108));
        jLabel1.setForeground(new java.awt.Color(153, 132, 255));
        jLabel1.setText("Nombre: Joseph Flores Garcia  Registro:223007021");

        jMenu1.setText("Opciones De Dificultad");

        jMenu3.setText("Facil");
        jMenu3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu3ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenu3);

        jMenu4.setText("Medio");
        jMenu4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu4ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenu4);

        jMenu5.setText("Dificil");
        jMenu5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu5ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenu5);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Ajustar Juego");

        jMenu6.setText("Personalizado");
        jMenu6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu6ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenu6);

        jMenu7.setText("Nuevo Juego");
        jMenu7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu7ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenu7);

        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMinasRestantes, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevoJuegoActionPerformed)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(lblDimensiones, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblDificultad, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTiempo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(btnFacilActionPerformed)
                    .addComponent(btnMedioActionPerformed)
                    .addComponent(btnDificilActionPerformed)
                    .addComponent(btnPersonalizadoActionPerformed))
                .addContainerGap(605, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(45, 45, 45)
                        .addComponent(btnNuevoJuegoActionPerformed)
                        .addGap(18, 18, 18)
                        .addComponent(lblMinasRestantes)
                        .addGap(18, 18, 18)
                        .addComponent(lblTiempo)
                        .addGap(28, 28, 28)
                        .addComponent(lblDificultad)
                        .addGap(18, 18, 18)
                        .addComponent(lblDimensiones)
                        .addGap(18, 18, 18)
                        .addComponent(btnFacilActionPerformed)
                        .addGap(18, 18, 18)
                        .addComponent(btnMedioActionPerformed)
                        .addGap(18, 18, 18)
                        .addComponent(btnDificilActionPerformed)
                        .addGap(18, 18, 18)
                        .addComponent(btnPersonalizadoActionPerformed))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(48, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenu3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu3ActionPerformed
        // TODO add your handling code here:
        cambiarDificultad("Fácil", BuscaMina.crearFacil());
    }//GEN-LAST:event_jMenu3ActionPerformed

    private void jMenu4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu4ActionPerformed
        // TODO add your handling code here:
        cambiarDificultad("Medio", BuscaMina.crearMedio());
    }//GEN-LAST:event_jMenu4ActionPerformed

    private void jMenu5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu5ActionPerformed
        // TODO add your handling code here:
        cambiarDificultad("Difícil", BuscaMina.crearDificil());
    }//GEN-LAST:event_jMenu5ActionPerformed

    private void jMenu6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu6ActionPerformed
        // TODO add your handling code here:
        mostrarDialogoPersonalizado();
    }//GEN-LAST:event_jMenu6ActionPerformed

    private void jMenu7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu7ActionPerformed
        // TODO add your handling code here:
        juego.nuevoJuego();
        reiniciarInterfaz();
    }//GEN-LAST:event_jMenu7ActionPerformed

    private void btnFacilActionPerformedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFacilActionPerformedActionPerformed
        // TODO add your handling code here:
        cambiarDificultad("Fácil", BuscaMina.crearFacil());
    }//GEN-LAST:event_btnFacilActionPerformedActionPerformed

    private void btnMedioActionPerformedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMedioActionPerformedActionPerformed
        // TODO add your handling code here:
        cambiarDificultad("Medio", BuscaMina.crearMedio());
    }//GEN-LAST:event_btnMedioActionPerformedActionPerformed

    private void btnDificilActionPerformedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDificilActionPerformedActionPerformed
        // TODO add your handling code here:
        cambiarDificultad("Difícil", BuscaMina.crearDificil());
    }//GEN-LAST:event_btnDificilActionPerformedActionPerformed

    private void btnPersonalizadoActionPerformedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPersonalizadoActionPerformedActionPerformed
        // TODO add your handling code here:
        mostrarDialogoPersonalizado();
    }//GEN-LAST:event_btnPersonalizadoActionPerformedActionPerformed

    private void btnNuevoJuegoActionPerformedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoJuegoActionPerformedActionPerformed
        // TODO add your handling code here:
        juego.nuevoJuego();
        reiniciarInterfaz();
    }//GEN-LAST:event_btnNuevoJuegoActionPerformedActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FrmBuscaMina.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FrmBuscaMina.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FrmBuscaMina.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FrmBuscaMina.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmBuscaMina().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDificilActionPerformed;
    private javax.swing.JButton btnFacilActionPerformed;
    private javax.swing.JButton btnMedioActionPerformed;
    private javax.swing.JButton btnNuevoJuegoActionPerformed;
    private javax.swing.JButton btnPersonalizadoActionPerformed;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenu jMenu6;
    private javax.swing.JMenu jMenu7;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblDificultad;
    private javax.swing.JLabel lblDimensiones;
    private javax.swing.JLabel lblMinasRestantes;
    private javax.swing.JLabel lblTiempo;
    // End of variables declaration//GEN-END:variables
}
