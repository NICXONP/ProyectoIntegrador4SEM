/*
 * DepartamentoDAO.java - ADAPTADO PARA ORACLE (VERSIÓN CORREGIDA)
 * Sin cambios mayores (solo usa int, no UUID)
 * Nota: La secuencia ya está configurada en los triggers de Oracle
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.Departamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la tabla departamentos
 * Implementa operaciones CRUD completas
 * @author Equipo Proyecto Integrador
 * @version 1.0 - Oracle
 */
public class DepartamentoDAO {
    
    // ===== OPERACIÓN CREATE =====
    /**
     * Inserta un nuevo departamento en la base de datos
     * El ID se genera automáticamente por el trigger de Oracle
     * @param departamento Objeto Departamento a insertar
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean insertar(Departamento departamento) {
        String sql = "INSERT INTO departamentos (codigo_dane, nombre) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, departamento.getCodigoDane());
            stmt.setString(2, departamento.getNombre());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Departamento insertado: " + departamento.getNombre());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar departamento:");
            System.err.println("   Código DANE: " + departamento.getCodigoDane());
            System.err.println("   Nombre: " + departamento.getNombre());
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("unique constraint")) {
                System.err.println("   💡 Ya existe un departamento con ese código DANE");
            }
        }
        
        return false;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR ID) =====
    /**
     * Busca un departamento por su ID
     * @param id ID del departamento
     * @return Departamento encontrado o null si no existe
     */
    public Departamento buscarPorId(int id) {
        String sql = "SELECT id, codigo_dane, nombre FROM departamentos WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Departamento(
                    rs.getInt("id"),
                    rs.getString("codigo_dane"),
                    rs.getString("nombre")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar departamento por ID: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR CÓDIGO DANE) =====
    /**
     * Busca un departamento por su código DANE
     * @param codigoDane Código DANE del departamento
     * @return Departamento encontrado o null si no existe
     */
    public Departamento buscarPorCodigoDane(String codigoDane) {
        String sql = "SELECT id, codigo_dane, nombre FROM departamentos WHERE codigo_dane = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoDane);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Departamento(
                    rs.getInt("id"),
                    rs.getString("codigo_dane"),
                    rs.getString("nombre")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar departamento por código DANE: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODOS) =====
    /**
     * Obtiene la lista de todos los departamentos
     * @return Lista de Departamento ordenada alfabéticamente
     */
    public List<Departamento> listarTodos() {
        List<Departamento> departamentos = new ArrayList<>();
        String sql = "SELECT id, codigo_dane, nombre FROM departamentos ORDER BY nombre ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                departamentos.add(new Departamento(
                    rs.getInt("id"),
                    rs.getString("codigo_dane"),
                    rs.getString("nombre")
                ));
            }
            
            System.out.println("✅ Se encontraron " + departamentos.size() + " departamentos");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar departamentos: " + e.getMessage());
        }
        
        return departamentos;
    }
    
    // ===== OPERACIÓN UPDATE =====
    /**
     * Actualiza los datos de un departamento existente
     * @param departamento Objeto Departamento con datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizar(Departamento departamento) {
        String sql = "UPDATE departamentos SET nombre = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, departamento.getNombre());
            stmt.setInt(2, departamento.getId());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Departamento actualizado: " + departamento.getNombre());
                return true;
            } else {
                System.err.println("⚠️  No se encontró departamento con ID: " + departamento.getId());
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar departamento:");
            System.err.println("   Nombre: " + departamento.getNombre());
            System.err.println("   Mensaje: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== OPERACIÓN DELETE =====
    /**
     * Elimina un departamento de la base de datos
     * @param id ID del departamento a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM departamentos WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Departamento eliminado correctamente");
                return true;
            } else {
                System.err.println("⚠️  No se encontró departamento con ID: " + id);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar departamento:");
            System.err.println("   ID: " + id);
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("integrity constraint")) {
                System.err.println("   💡 No se puede eliminar: existen municipios asociados a este departamento");
            }
        }
        
        return false;
    }
    
    // ===== MÉTODO DE PRUEBA =====
    /**
     * Main para probar las operaciones del DAO
     */
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE DepartamentoDAO");
        System.out.println("=================================\n");
        
        DepartamentoDAO dao = new DepartamentoDAO();
        
        // 1. Insertar un departamento de prueba
        System.out.println("1️⃣  INSERTANDO DEPARTAMENTO...");
        // CORRECCIÓN: Usar constructor en lugar de setters
        Departamento nuevoDepartamento = new Departamento(
            0,              // ID (se generará automáticamente por trigger)
            "25",           // codigo_dane
            "Cundinamarca"  // nombre
        );
        
        boolean insertado = dao.insertar(nuevoDepartamento);
        System.out.println("   Resultado: " + (insertado ? "✅ ÉXITO" : "❌ FALLO") + "\n");
        
        // 2. Listar todos los departamentos
        System.out.println("2️⃣  LISTANDO TODOS LOS DEPARTAMENTOS...");
        List<Departamento> departamentos = dao.listarTodos();
        departamentos.forEach(d -> System.out.println("   - " + d.getNombre() + " (Código DANE: " + d.getCodigoDane() + ", ID: " + d.getId() + ")"));
        System.out.println();
        
        // 3. Buscar por código DANE
        System.out.println("3️⃣  BUSCANDO DEPARTAMENTO POR CÓDIGO DANE...");
        Departamento encontrado = dao.buscarPorCodigoDane("25");
        if (encontrado != null) {
            System.out.println("   ✅ Encontrado: " + encontrado.getNombre());
            System.out.println("   ID: " + encontrado.getId());
        } else {
            System.out.println("   ⚠️  No se encontró departamento con código DANE 25");
        }
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
}