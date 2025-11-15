/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * FrmVerMisInformes.java - VER INSPECCIONES Y REPORTES
 * Muestra: Inspecciones solicitadas, en proceso y completadas
 */
package com.mycompany.proyectointegradorfitosanitario.vista;

import com.mycompany.proyectointegradorfitosanitario.dao.InspeccionFitosanitariaDAO;
import com.mycompany.proyectointegradorfitosanitario.modelo.InspeccionFitosanitaria;
import com.mycompany.proyectointegradorfitosanitario.modelo.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FrmVerInformesPropietario extends JFrame {
    
    private JTable tablaPendientes;
    private JTable tablaCompletadas;
    private DefaultTableModel modeloPendientes;
    private DefaultTableModel modeloCompletadas;
    private InspeccionFitosanitariaDAO dao;
    private Usuario usuarioLogueado;
    
    public FrmVerInformesPropietario(Usuario usuario) {
        this.usuarioLogueado = usuario;
        this.dao = new InspeccionFitosanitariaDAO();
        inicializarComponentes();
        cargarDatos();
    }
    
    private void inicializarComponentes() {
        setTitle("Mis Informes - Propietario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(240, 240, 240));
        
        // ===== TÍTULO =====
        JLabel lblTitulo = new JLabel("MIS INFORMES DE INSPECCIÓN");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(0, 128, 96));
        lblTitulo.setHorizontalAlignment(JLabel.CENTER);
        panel.add(lblTitulo, BorderLayout.NORTH);
        
        // ===== PANEL CON PESTAÑAS =====
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);
        
        // PESTAÑA 1: Inspecciones Pendientes
        JPanel panelPendientes = crearPanelInspecciones("INSPECCIONES PENDIENTES Y EN PROCESO", true);
        tabbedPane.addTab("⏳ Pendientes", panelPendientes);
        
        // PESTAÑA 2: Inspecciones Completadas
        JPanel panelCompletadas = crearPanelInspecciones("INSPECCIONES COMPLETADAS", false);
        tabbedPane.addTab("✅ Completadas", panelCompletadas);
        
        panel.add(tabbedPane, BorderLayout.CENTER);
        
        // ===== BOTÓN VOLVER =====
        JButton btnVolver = new JButton("⬅️ Volver");
        btnVolver.setFont(new Font("Arial", Font.BOLD, 12));
        btnVolver.setBackground(new Color(128, 128, 128));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setPreferredSize(new Dimension(120, 35));
        btnVolver.addActionListener(e -> this.dispose());
        
        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBoton.setBackground(new Color(240, 240, 240));
        panelBoton.add(btnVolver);
        panel.add(panelBoton, BorderLayout.SOUTH);
        
        setContentPane(panel);
    }
    
    private JPanel crearPanelInspecciones(String titulo, boolean esPendiente) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Título
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitulo.setForeground(new Color(0, 128, 96));
        panel.add(lblTitulo, BorderLayout.NORTH);
        
        // Tabla
        String[] columnas = esPendiente ? 
            new String[]{"ID", "Lugar de Producción", "Estado", "Fecha Solicitud", "Asistente"} :
            new String[]{"ID", "Lugar de Producción", "Fecha Inspección", "Observaciones"};
        
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        JTable tabla = new JTable(modelo);
        tabla.setFont(new Font("Arial", Font.PLAIN, 11));
        tabla.setRowHeight(25);
        tabla.getTableHeader().setBackground(new Color(0, 128, 96));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scroll = new JScrollPane(tabla);
        panel.add(scroll, BorderLayout.CENTER);
        
        // Guardar referencias
        if (esPendiente) {
            this.tablaPendientes = tabla;
            this.modeloPendientes = modelo;
        } else {
            this.tablaCompletadas = tabla;
            this.modeloCompletadas = modelo;
        }
        
        return panel;
    }
    
    private void cargarDatos() {
        try {
            // ===== INSPECCIONES PENDIENTES Y EN PROCESO =====
            System.out.println("📋 Cargando inspecciones pendientes y en proceso...");
            List<InspeccionFitosanitaria> pendientes = dao.listarPorPropietario(usuarioLogueado.getId());
            
            modeloPendientes.setRowCount(0);
            for (InspeccionFitosanitaria insp : pendientes) {
                if (!insp.getEstado().equals("COMPLETADA")) {
                    String asistente = insp.getNombreAsistente() != null ? 
                        insp.getNombreAsistente() : "Sin asignar";
                    
                    modeloPendientes.addRow(new Object[]{
                        insp.getId().toString().substring(0, 8) + "...",
                        insp.getNombreLugar() != null ? insp.getNombreLugar() : "N/A",
                        insp.getEstado(),
                        insp.getFechaSolicitud(),
                        asistente
                    });
                }
            }
            System.out.println("✅ Se encontraron " + modeloPendientes.getRowCount() + " inspecciones pendientes");
            
            // ===== INSPECCIONES COMPLETADAS =====
            System.out.println("📋 Cargando inspecciones completadas...");
            List<InspeccionFitosanitaria> completadas = dao.listarPorPropietario(usuarioLogueado.getId());
            
            modeloCompletadas.setRowCount(0);
            for (InspeccionFitosanitaria insp : completadas) {
                if (insp.getEstado().equals("COMPLETADA")) {
                    modeloCompletadas.addRow(new Object[]{
                        insp.getId().toString().substring(0, 8) + "...",
                        insp.getNombreLugar() != null ? insp.getNombreLugar() : "N/A",
                        insp.getFechaInspeccion() != null ? insp.getFechaInspeccion() : "N/A",
                        insp.getObservaciones() != null ? insp.getObservaciones() : "Sin observaciones"
                    });
                }
            }
            System.out.println("✅ Se encontraron " + modeloCompletadas.getRowCount() + " inspecciones completadas");
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar informes: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "❌ Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
