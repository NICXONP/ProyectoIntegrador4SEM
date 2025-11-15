/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * EspecieDAO.java - ADAPTADO PARA ORACLE
 * Usa SEQUENCE para autoincremento
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.Especie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la tabla especies_vegetales
 * @author Equipo Proyecto Integrador
 * @version 1.0 - Oracle
 */
public class EspecieDAO {
    
    // ===== OPERACIÓN CREATE =====
    public boolean insertar(Especie especie) {
        String sql = "INSERT INTO especies_vegetales (codigo, nombre_cientifico, nombre_comun, densidad_siembra) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, especie.getCodigo());
            stmt.setString(2, especie.getNombreCientifico());
            stmt.setString(3, especie.getNombreComun());
            stmt.setInt(4, especie.getDensidadSiembra());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Especie insertada: " + especie.getNombreComun());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar especie: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODOS) =====
    public List<Especie> listarTodos() {
        List<Especie> especies = new ArrayList<>();
        String sql = "SELECT id, codigo, nombre_cientifico, nombre_comun, densidad_siembra FROM especies_vegetales ORDER BY nombre_comun ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                especies.add(new Especie(
                    rs.getInt("id"),
                    rs.getString("codigo"),
                    rs.getString("nombre_cientifico"),
                    rs.getString("nombre_comun"),
                    rs.getInt("densidad_siembra")
                ));
            }
            
            System.out.println("✅ Se encontraron " + especies.size() + " especies");
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
        
        return especies;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR ID) =====
    public Especie buscarPorId(int id) {
        String sql = "SELECT id, codigo, nombre_cientifico, nombre_comun, densidad_siembra FROM especies_vegetales WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Especie(
                    rs.getInt("id"),
                    rs.getString("codigo"),
                    rs.getString("nombre_cientifico"),
                    rs.getString("nombre_comun"),
                    rs.getInt("densidad_siembra")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN UPDATE =====
    public boolean actualizar(Especie especie) {
        String sql = "UPDATE especies_vegetales SET nombre_comun = ?, densidad_siembra = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, especie.getNombreComun());
            stmt.setInt(2, especie.getDensidadSiembra());
            stmt.setInt(3, especie.getId());
            
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
            return false;
        }
    }
    
    // ===== OPERACIÓN DELETE =====
    public boolean eliminar(int id) {
        String sql = "DELETE FROM especies_vegetales WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
            return false;
        }
    }
    
    // ===== MÉTODO DE PRUEBA =====
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE EspecieDAO");
        System.out.println("=================================\n");
        
        EspecieDAO dao = new EspecieDAO();
        
        // Insertar especie de prueba con constructor
        System.out.println("1️⃣  INSERTANDO ESPECIE...");
        Especie nuevaEspecie = new Especie(
            0,                          // ID (se generará automáticamente)
            "CAFE-001",                 // codigo
            "Coffea arabica",           // nombre_cientifico
            "Café Arábica",             // nombre_comun
            5000                        // densidad_siembra
        );
        
        boolean insertado = dao.insertar(nuevaEspecie);
        System.out.println("   Resultado: " + (insertado ? "✅ ÉXITO" : "❌ FALLO") + "\n");
        
        // Listar todas
        System.out.println("2️⃣  LISTANDO TODAS LAS ESPECIES...");
        List<Especie> especies = dao.listarTodos();
        especies.forEach(e -> System.out.println("   - " + e.getNombreComun() + " (" + e.getNombreCientifico() + ")"));
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
}