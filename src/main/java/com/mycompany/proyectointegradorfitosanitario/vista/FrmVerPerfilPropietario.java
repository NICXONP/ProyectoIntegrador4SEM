/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * FrmVerPerfilPropietario.java - VER PERFIL (SOLO LECTURA)
 * Muestra datos del propietario sin permitir edición
 */
package com.mycompany.proyectointegradorfitosanitario.vista;

import com.mycompany.proyectointegradorfitosanitario.dao.PropietarioDAO;
import com.mycompany.proyectointegradorfitosanitario.modelo.Propietario;
import javax.swing.*;
import java.awt.*;
import java.util.UUID;

public class FrmVerPerfilPropietario extends JFrame {
    private UUID usuarioId;
    private PropietarioDAO dao;
    
    // Labels de solo lectura
    private JLabel lblIdentificacion;
    private JLabel lblNombre;
    private JLabel lblTelefono;
    private JLabel lblCorreo;
    private JLabel lblFechaRegistro;
    
    public FrmVerPerfilPropietario(UUID usuarioId) {
        this.usuarioId = usuarioId;
        this.dao = new PropietarioDAO();
        inicializarComponentes();
        cargarDatos();
    }
    
    private void inicializarComponentes() {
        setTitle("Mi Perfil - Propietario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 430);
        setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 240, 240));
        
        // Título
        JLabel lblTitulo = new JLabel("MI PERFIL - PROPIETARIO");
        lblTitulo.setBounds(20, 15, 460, 30);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(0, 128, 96));
        panel.add(lblTitulo);
        
        // ===== IDENTIFICACIÓN =====
        JLabel lblLblIdentificacion = new JLabel("Identificación:");
        lblLblIdentificacion.setBounds(20, 60, 150, 20);
        lblLblIdentificacion.setFont(new Font("Arial", Font.BOLD, 11));
        panel.add(lblLblIdentificacion);
        
        lblIdentificacion = new JLabel("");
        lblIdentificacion.setBounds(20, 80, 460, 25);
        lblIdentificacion.setFont(new Font("Arial", Font.PLAIN, 12));
        lblIdentificacion.setOpaque(true);
        lblIdentificacion.setBackground(Color.WHITE);
        lblIdentificacion.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(lblIdentificacion);
        
        // ===== NOMBRE =====
        JLabel lblLblNombre = new JLabel("Nombre:");
        lblLblNombre.setBounds(20, 115, 150, 20);
        lblLblNombre.setFont(new Font("Arial", Font.BOLD, 11));
        panel.add(lblLblNombre);
        
        lblNombre = new JLabel("");
        lblNombre.setBounds(20, 135, 460, 25);
        lblNombre.setFont(new Font("Arial", Font.PLAIN, 12));
        lblNombre.setOpaque(true);
        lblNombre.setBackground(Color.WHITE);
        lblNombre.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(lblNombre);
        
        // ===== TELÉFONO =====
        JLabel lblLblTelefono = new JLabel("Teléfono:");
        lblLblTelefono.setBounds(20, 170, 150, 20);
        lblLblTelefono.setFont(new Font("Arial", Font.BOLD, 11));
        panel.add(lblLblTelefono);
        
        lblTelefono = new JLabel("");
        lblTelefono.setBounds(20, 190, 460, 25);
        lblTelefono.setFont(new Font("Arial", Font.PLAIN, 12));
        lblTelefono.setOpaque(true);
        lblTelefono.setBackground(Color.WHITE);
        lblTelefono.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(lblTelefono);
        
        // ===== CORREO =====
        JLabel lblLblCorreo = new JLabel("Correo Electrónico:");
        lblLblCorreo.setBounds(20, 225, 150, 20);
        lblLblCorreo.setFont(new Font("Arial", Font.BOLD, 11));
        panel.add(lblLblCorreo);
        
        lblCorreo = new JLabel("");
        lblCorreo.setBounds(20, 245, 460, 25);
        lblCorreo.setFont(new Font("Arial", Font.PLAIN, 12));
        lblCorreo.setOpaque(true);
        lblCorreo.setBackground(Color.WHITE);
        lblCorreo.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(lblCorreo);
        
        // ===== FECHA REGISTRO =====
        JLabel lblLblFechaRegistro = new JLabel("Fecha de Registro:");
        lblLblFechaRegistro.setBounds(20, 280, 150, 20);
        lblLblFechaRegistro.setFont(new Font("Arial", Font.BOLD, 11));
        panel.add(lblLblFechaRegistro);
        
        lblFechaRegistro = new JLabel("");
        lblFechaRegistro.setBounds(20, 300, 460, 25);
        lblFechaRegistro.setFont(new Font("Arial", Font.PLAIN, 12));
        lblFechaRegistro.setOpaque(true);
        lblFechaRegistro.setBackground(Color.WHITE);
        lblFechaRegistro.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(lblFechaRegistro);
        
        // ===== BOTÓN VOLVER =====
        JButton btnVolver = new JButton("⬅️ Volver");
        btnVolver.setBounds(360, 345, 120, 35);
        btnVolver.setBackground(new Color(128, 128, 128));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFont(new Font("Arial", Font.BOLD, 12));
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.addActionListener(e -> this.dispose());
        panel.add(btnVolver);
        
        setContentPane(panel);
    }
    
    private void cargarDatos() {
        try {
            // Buscar propietario por usuarioId
            Propietario propietario = dao.buscarPorUsuarioId(usuarioId);
            
            if (propietario != null) {
                lblIdentificacion.setText(propietario.getIdentificacion());
                lblNombre.setText(propietario.getNombre());
                lblTelefono.setText(propietario.getTelefono() != null ? propietario.getTelefono() : "No registrado");
                lblCorreo.setText(propietario.getCorreo() != null ? propietario.getCorreo() : "No registrado");
                lblFechaRegistro.setText(propietario.getFechaRegistro() != null ? 
                    propietario.getFechaRegistro().toString() : "No disponible");
                
                System.out.println("✅ Perfil de propietario cargado: " + propietario.getNombre());
            } else {
                JOptionPane.showMessageDialog(this, 
                    "❌ No se encontraron datos del propietario", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                this.dispose();
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar perfil: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "❌ Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}