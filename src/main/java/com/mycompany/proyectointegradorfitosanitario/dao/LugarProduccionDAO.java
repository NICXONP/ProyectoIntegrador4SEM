/*
 * LugarProduccionDAO.java - VERSIÓN CORREGIDA
 * Cambios:
 * - Agregado numero_registro_ica en INSERT (NOT NULL)
 * - Generación automática de número de registro ICA
 * - UUIDHelper para leer UUIDs de Oracle
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.LugarProduccion;
import com.mycompany.proyectointegradorfitosanitario.util.UUIDHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LugarProduccionDAO {
    
    
    
    // ===== OPERACIÓN CREATE =====
    public boolean insertar(LugarProduccion lugar) {
        // ✅ 1. GENERAR UUID ANTES DE INSERTAR
        UUID id = UUID.randomUUID();

        // ✅ 2. GENERAR NÚMERO DE REGISTRO ICA
        String numeroRegistroICA = generarNumeroRegistroICA();

        String sql = """
            INSERT INTO lugares_produccion (id, nombre, numero_registro_ica, propietario_id, descripcion)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // ✅ 3. INCLUIR EL ID EN EL INSERT
            stmt.setString(1, id.toString());  // ← AGREGADO
            stmt.setString(2, lugar.getNombre());
            stmt.setString(3, numeroRegistroICA);
            stmt.setString(4, lugar.getPropietarioId().toString());
            stmt.setString(5, lugar.getDescripcion());

            int filasAfectadas = stmt.executeUpdate();

            if (filasAfectadas > 0) {
                // ✅ 4. ASIGNAR EL ID AL OBJETO
                lugar.setId(id);  // ← IMPORTANTE

                System.out.println("✅ Lugar de producción insertado: " + lugar.getNombre());
                System.out.println("   ID: " + id);
                System.out.println("   Número de Registro ICA: " + numeroRegistroICA);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar lugar de producción:");
            System.err.println("   Nombre: " + lugar.getNombre());
            System.err.println("   Mensaje: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR ID) =====
    public LugarProduccion buscarPorId(UUID id) {
        String sql = """
            SELECT id, nombre, numero_registro_ica, descripcion, propietario_id, fecha_registro
            FROM lugares_produccion
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapearLugarProduccion(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar lugar de producción por ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LISTAR POR PROPIETARIO) =====
    public List<LugarProduccion> listarPorPropietario(UUID propietarioId) {
        List<LugarProduccion> lugares = new ArrayList<>();
        String sql = """
            SELECT id, nombre, numero_registro_ica, descripcion, propietario_id, fecha_registro
            FROM lugares_produccion
            WHERE propietario_id = ?
            ORDER BY nombre ASC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, propietarioId.toString());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                lugares.add(mapearLugarProduccion(rs));
            }
            
            System.out.println("✅ Se encontraron " + lugares.size() + " lugares de producción");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar lugares por propietario: " + e.getMessage());
            e.printStackTrace();
        }
        
        return lugares;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODOS) =====
    public List<LugarProduccion> listarTodos() {
        List<LugarProduccion> lugares = new ArrayList<>();
        String sql = """
            SELECT id, nombre, numero_registro_ica, descripcion, propietario_id, fecha_registro
            FROM lugares_produccion
            ORDER BY fecha_registro DESC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                lugares.add(mapearLugarProduccion(rs));
            }
            
            System.out.println("✅ Se encontraron " + lugares.size() + " lugares de producción en total");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar todos los lugares: " + e.getMessage());
            e.printStackTrace();
        }
        
        return lugares;
    }
    
    // ===== OPERACIÓN UPDATE =====
    public boolean actualizar(LugarProduccion lugar) {
        String sql = """
            UPDATE lugares_produccion
            SET nombre = ?, descripcion = ?
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, lugar.getNombre());
            stmt.setString(2, lugar.getDescripcion());
            stmt.setString(3, lugar.getId().toString());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Lugar de producción actualizado: " + lugar.getNombre());
                return true;
            } else {
                System.err.println("⚠️  No se encontró lugar de producción con ID: " + lugar.getId());
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar lugar de producción:");
            System.err.println("   Nombre: " + lugar.getNombre());
            System.err.println("   Mensaje: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== OPERACIÓN DELETE =====
    public boolean eliminar(UUID id) {
        String sql = "DELETE FROM lugares_produccion WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Lugar de producción eliminado correctamente");
                return true;
            } else {
                System.err.println("⚠️  No se encontró lugar de producción con ID: " + id);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar lugar de producción:");
            System.err.println("   ID: " + id);
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("integrity constraint")) {
                System.err.println("   💡 No se puede eliminar: existen inspecciones asociadas a este lugar");
            }
        }
        
        return false;
    }
    
    // ===== MÉTODO AUXILIAR: GENERAR NÚMERO DE REGISTRO ICA =====
    private String generarNumeroRegistroICA() {
        String sql = "SELECT COUNT(*) FROM lugares_produccion";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int cantidad = rs.getInt(1) + 1;
                int anioActual = java.time.Year.now().getValue();
                String numeroRegistro = String.format("LP-ICA-%d-%04d", anioActual, cantidad);
                
                System.out.println("📋 Número de registro generado: " + numeroRegistro);
                return numeroRegistro;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al generar número de registro: " + e.getMessage());
        }
        
        // Valor por defecto en caso de error
        int anioActual = java.time.Year.now().getValue();
        return String.format("LP-ICA-%d-0001", anioActual);
    }
    
    // ===== MÉTODO AUXILIAR: MAPEAR RESULTSET A OBJETO =====
    private LugarProduccion mapearLugarProduccion(ResultSet rs) throws SQLException {
        // ✅ USAR UUIDHelper para leer UUIDs
        UUID id = UUIDHelper.fromOracleRaw(rs.getString("id"));
        String nombre = rs.getString("nombre");
        String numeroRegistroICA = rs.getString("numero_registro_ica");
        String descripcion = rs.getString("descripcion");
        UUID propietarioId = UUIDHelper.fromOracleRaw(rs.getString("propietario_id"));
        
        Timestamp ts = rs.getTimestamp("fecha_registro");
        LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        
        return new LugarProduccion(
            id,
            nombre,
            descripcion,
            propietarioId,
            numeroRegistroICA,  // ← Agregado
            fechaRegistro
        );
    }
    
    // ===== MÉTODO DE PRUEBA =====
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE LugarProduccionDAO");
        System.out.println("=================================\n");
        
        LugarProduccionDAO dao = new LugarProduccionDAO();
        
        System.out.println("1️⃣  LISTANDO TODOS LOS LUGARES DE PRODUCCIÓN...");
        List<LugarProduccion> lugares = dao.listarTodos();
        lugares.forEach(l -> System.out.println("   - " + l.getNombre() + " (" + l.getDescripcion() + ")"));
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
}