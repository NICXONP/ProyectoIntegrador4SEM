/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * VeredaDAO.java - ADAPTADO PARA ORACLE (VERSIÓN COMPLETA)
 * CAMBIO CRÍTICO: RETURNING no existe en Oracle
 * Incluye TODOS los métodos de la versión original
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.Vereda;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la tabla veredas
 * Implementa operaciones CRUD completas
 * @author Equipo Proyecto Integrador
 * @version 1.0 - Oracle
 */
public class VeredaDAO {
    
    // ===== OPERACIÓN CREATE =====
    /**
     * Inserta una nueva vereda en la base de datos
     * NOTA: En Oracle, obtiene el ID de la secuencia antes del INSERT
     * @param vereda Objeto Vereda a insertar
     * @return ID generado de la vereda o null si falla
     */
    public Integer insertar(Vereda vereda) {
        Integer nuevoId = null;
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            
            // PASO 1: Obtener el siguiente ID de la secuencia
            String sqlSeq = "SELECT veredas_seq.NEXTVAL FROM DUAL";
            try (Statement stmtSeq = conn.createStatement();
                 ResultSet rs = stmtSeq.executeQuery(sqlSeq)) {
                
                if (rs.next()) {
                    nuevoId = rs.getInt(1);
                    System.out.println("📋 ID generado para vereda: " + nuevoId);
                }
            }
            
            if (nuevoId == null) {
                System.err.println("❌ No se pudo obtener ID de secuencia");
                return null;
            }
            
            // PASO 2: Insertar con el ID obtenido
            String sql = "INSERT INTO veredas (id, nombre, municipio_id) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, nuevoId);
                stmt.setString(2, vereda.getNombre());
                stmt.setInt(3, vereda.getMunicipioId());
                
                int filasAfectadas = stmt.executeUpdate();
                
                if (filasAfectadas > 0) {
                    System.out.println("✅ Vereda creada: " + vereda.getNombre() + " (ID: " + nuevoId + ")");
                    return nuevoId;
                } else {
                    System.err.println("❌ No se insertó la vereda");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al crear vereda:");
            System.err.println("   Nombre: " + vereda.getNombre());
            System.err.println("   Mensaje: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR ID) =====
    /**
     * Busca una vereda por su ID
     * @param id ID de la vereda
     * @return Vereda encontrada o null si no existe
     */
    public Vereda buscarPorId(int id) {
        String sql = "SELECT id, nombre, municipio_id FROM veredas WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Vereda(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("municipio_id")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar vereda por ID: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR NOMBRE Y MUNICIPIO) =====
    /**
     * Busca una vereda por su nombre y municipio (MÉTODO REQUERIDO POR frmCrearPredio)
     * @param nombre Nombre de la vereda
     * @param municipioId ID del municipio
     * @return Vereda encontrada o null si no existe
     */
    public Vereda buscarPorNombre(String nombre, Integer municipioId) {
        String sql = "SELECT id, nombre, municipio_id FROM veredas WHERE nombre = ? AND municipio_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombre);
            stmt.setInt(2, municipioId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Vereda(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("municipio_id")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar vereda por nombre: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LISTAR POR MUNICIPIO) =====
    /**
     * Obtiene la lista de veredas asociadas a un municipio
     * @param municipioId ID del municipio
     * @return Lista de Vereda
     */
    public List<Vereda> listarPorMunicipio(int municipioId) {
        List<Vereda> veredas = new ArrayList<>();
        String sql = "SELECT id, nombre, municipio_id FROM veredas WHERE municipio_id = ? ORDER BY nombre ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, municipioId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                veredas.add(new Vereda(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("municipio_id")
                ));
            }
            
            System.out.println("✅ Se encontraron " + veredas.size() + " veredas para el municipio");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar veredas por municipio: " + e.getMessage());
        }
        
        return veredas;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODAS) =====
    /**
     * Obtiene la lista de todas las veredas
     * @return Lista de Vereda
     */
    public List<Vereda> listarTodas() {
        List<Vereda> veredas = new ArrayList<>();
        String sql = "SELECT id, nombre, municipio_id FROM veredas ORDER BY nombre ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                veredas.add(new Vereda(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("municipio_id")
                ));
            }
            
            System.out.println("✅ Se encontraron " + veredas.size() + " veredas en total");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar todas las veredas: " + e.getMessage());
        }
        
        return veredas;
    }
    
    // ===== OPERACIÓN UPDATE =====
    /**
     * Actualiza los datos de una vereda existente
     * @param vereda Objeto Vereda con datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizar(Vereda vereda) {
        String sql = "UPDATE veredas SET nombre = ?, municipio_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, vereda.getNombre());
            stmt.setInt(2, vereda.getMunicipioId());
            stmt.setInt(3, vereda.getId());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Vereda actualizada: " + vereda.getNombre());
                return true;
            } else {
                System.err.println("⚠️  No se encontró vereda con ID: " + vereda.getId());
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar vereda:");
            System.err.println("   Nombre: " + vereda.getNombre());
            System.err.println("   Mensaje: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== OPERACIÓN DELETE =====
    /**
     * Elimina una vereda de la base de datos
     * @param id ID de la vereda a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM veredas WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Vereda eliminada correctamente");
                return true;
            } else {
                System.err.println("⚠️  No se encontró vereda con ID: " + id);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar vereda:");
            System.err.println("   ID: " + id);
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("integrity constraint")) {
                System.err.println("   💡 No se puede eliminar: existen predios asociados a esta vereda");
            }
        }
        
        return false;
    }
    
    // ===== MÉTODO DE PRUEBA =====
    /**
     * Main para probar las operaciones del DAO
     */
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE VeredaDAO");
        System.out.println("=================================\n");
        
        VeredaDAO dao = new VeredaDAO();
        
        // 1. Insertar una vereda de prueba
        System.out.println("1️⃣  INSERTANDO VEREDA...");
        Vereda nuevaVereda = new Vereda(0, "El Paraíso", 1);
        
        Integer idGenerado = dao.insertar(nuevaVereda);
        System.out.println("   ID generado: " + idGenerado + "\n");
        
        // 2. Listar todas las veredas
        System.out.println("2️⃣  LISTANDO TODAS LAS VEREDAS...");
        List<Vereda> veredas = dao.listarTodas();
        veredas.forEach(v -> System.out.println("   - " + v.getNombre() + " (ID: " + v.getId() + ", Municipio: " + v.getMunicipioId() + ")"));
        System.out.println();
        
        // 3. Buscar por nombre y municipio (método requerido por frmCrearPredio)
        System.out.println("3️⃣  BUSCANDO VEREDA POR NOMBRE Y MUNICIPIO...");
        Vereda encontrada = dao.buscarPorNombre("El Paraíso", 1);
        if (encontrada != null) {
            System.out.println("   ✅ Encontrada: " + encontrada.getNombre());
            System.out.println("   ID: " + encontrada.getId());
            System.out.println("   Municipio ID: " + encontrada.getMunicipioId());
        }
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
}