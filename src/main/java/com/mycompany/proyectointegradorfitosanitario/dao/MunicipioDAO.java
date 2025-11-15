/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * MunicipioDAO.java - ADAPTADO PARA ORACLE
 * Sin cambios mayores (solo usa int, no UUID)
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.Municipio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la tabla municipios
 * @author Equipo Proyecto Integrador
 * @version 1.0 - Oracle
 */
public class MunicipioDAO {
    
    // ===== OPERACIÓN READ (LISTAR POR DEPARTAMENTO) =====
    public List<Municipio> listarPorDepartamento(int departamentoId) {
        List<Municipio> municipios = new ArrayList<>();
        String sql = "SELECT id, codigo_dane, nombre, departamento_id FROM municipios WHERE departamento_id = ? ORDER BY nombre ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, departamentoId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                municipios.add(new Municipio(
                    rs.getInt("id"),
                    rs.getString("codigo_dane"),
                    rs.getString("nombre"),
                    rs.getInt("departamento_id")
                ));
            }
            
            System.out.println("✅ Se encontraron " + municipios.size() + " municipios");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar municipios: " + e.getMessage());
        }
        
        return municipios;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR ID) =====
    public Municipio buscarPorId(int id) {
        String sql = "SELECT id, codigo_dane, nombre, departamento_id FROM municipios WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Municipio(
                    rs.getInt("id"),
                    rs.getString("codigo_dane"),
                    rs.getString("nombre"),
                    rs.getInt("departamento_id")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODOS) =====
    public List<Municipio> listarTodos() {
        List<Municipio> municipios = new ArrayList<>();
        String sql = "SELECT id, codigo_dane, nombre, departamento_id FROM municipios ORDER BY nombre ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                municipios.add(new Municipio(
                    rs.getInt("id"),
                    rs.getString("codigo_dane"),
                    rs.getString("nombre"),
                    rs.getInt("departamento_id")
                ));
            }
            
            System.out.println("✅ Se encontraron " + municipios.size() + " municipios");
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
        
        return municipios;
    }
    
    // ===== MÉTODO DE PRUEBA =====
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE MunicipioDAO");
        System.out.println("=================================\n");
        
        MunicipioDAO dao = new MunicipioDAO();
        
        // Listar todos los municipios
        System.out.println("1️⃣  LISTANDO TODOS LOS MUNICIPIOS...");
        List<Municipio> municipios = dao.listarTodos();
        municipios.forEach(m -> System.out.println("   - " + m.getNombre() + " (Depto: " + m.getDepartamentoId() + ")"));
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
}