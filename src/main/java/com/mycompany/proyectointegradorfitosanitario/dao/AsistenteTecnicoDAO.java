/*
 * AsistenteTecnicoDAO.java - ADAPTADO PARA ORACLE (UUID FIX)
 * Cambios:
 * - UUID: Usa UUIDHelper.fromOracleRaw() para manejar UUIDs sin guiones
 * - Nombres columnas con guión bajo: tarjeta_profesional, fecha_registro
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.AsistenteTecnico;
import com.mycompany.proyectointegradorfitosanitario.util.UUIDHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object para la tabla asistentes_tecnicos
 * Implementa operaciones CRUD completas
 * @author Equipo Proyecto Integrador
 * @version 1.0 - Oracle
 */
public class AsistenteTecnicoDAO {
    
    // ===== OPERACIÓN CREATE =====
    /**
     * Inserta un nuevo asistente técnico en la base de datos
     * @param asistente Objeto AsistenteTecnico a insertar
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean insertar(AsistenteTecnico asistente) {
        String sql = """
            INSERT INTO asistentes_tecnicos 
            (id, identificacion, nombre, telefono, correo, tarjeta_profesional, tipo, usuario_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, asistente.getId().toString());
            stmt.setString(2, asistente.getIdentificacion());
            stmt.setString(3, asistente.getNombre());
            stmt.setString(4, asistente.getTelefono());
            stmt.setString(5, asistente.getCorreo());
            stmt.setString(6, asistente.getTarjetaProfesional());
            stmt.setString(7, asistente.getTipo());
            stmt.setString(8, asistente.getId().toString()); // usuario_id = id
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Asistente técnico insertado: " + asistente.getNombre());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar asistente técnico:");
            System.err.println("   Identificación: " + asistente.getIdentificacion());
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("unique constraint")) {
                System.err.println("   💡 Ya existe un asistente con esa identificación");
            }
        }
        
        return false;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR IDENTIFICACIÓN) =====
    /**
     * Busca un asistente técnico por su número de identificación
     * @param identificacion Número de identificación
     * @return AsistenteTecnico encontrado o null si no existe
     */
    public AsistenteTecnico buscarPorIdentificacion(String identificacion) {
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, 
                   tarjeta_profesional, tipo, fecha_registro
            FROM asistentes_tecnicos
            WHERE identificacion = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, identificacion);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapear(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar asistente por identificación: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR USUARIO ID) =====
    /**
     * Busca un asistente técnico por su ID de usuario asociado
     * @param usuarioId UUID del usuario
     * @return AsistenteTecnico encontrado o null si no existe
     */
    public AsistenteTecnico buscarPorUsuarioId(UUID usuarioId) {
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, 
                   tarjeta_profesional, tipo, fecha_registro
            FROM asistentes_tecnicos
            WHERE usuario_id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuarioId.toString());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapear(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar asistente por usuario ID: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODOS) =====
    /**
     * Obtiene la lista de todos los asistentes técnicos
     * @return Lista de AsistenteTecnico
     */
    public List<AsistenteTecnico> listarTodos() {
        List<AsistenteTecnico> asistentes = new ArrayList<>();
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, 
                   tarjeta_profesional, tipo, fecha_registro
            FROM asistentes_tecnicos
            ORDER BY nombre ASC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                asistentes.add(mapear(rs));
            }
            
            System.out.println("✅ Se encontraron " + asistentes.size() + " asistentes técnicos");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar asistentes: " + e.getMessage());
        }
        
        return asistentes;
    }
    
    // ===== OPERACIÓN READ (LISTAR POR TIPO) =====
    /**
     * Obtiene la lista de asistentes filtrados por tipo
     * @param tipo Tipo de asistente (OFICIAL o PARTICULAR)
     * @return Lista de AsistenteTecnico
     */
    public List<AsistenteTecnico> listarPorTipo(String tipo) {
        List<AsistenteTecnico> asistentes = new ArrayList<>();
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, 
                   tarjeta_profesional, tipo, fecha_registro
            FROM asistentes_tecnicos
            WHERE tipo = ?
            ORDER BY nombre ASC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tipo);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                asistentes.add(mapear(rs));
            }
            
            System.out.println("✅ Se encontraron " + asistentes.size() + " asistentes tipo " + tipo);
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar asistentes por tipo: " + e.getMessage());
        }
        
        return asistentes;
    }
    
    // ===== OPERACIÓN UPDATE =====
    /**
     * Actualiza los datos de un asistente técnico existente
     * @param asistente Objeto AsistenteTecnico con datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizar(AsistenteTecnico asistente) {
        String sql = """
            UPDATE asistentes_tecnicos
            SET nombre = ?, telefono = ?, correo = ?, 
                tarjeta_profesional = ?, tipo = ?
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, asistente.getNombre());
            stmt.setString(2, asistente.getTelefono());
            stmt.setString(3, asistente.getCorreo());
            stmt.setString(4, asistente.getTarjetaProfesional());
            stmt.setString(5, asistente.getTipo());
            stmt.setString(6, asistente.getId().toString());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Asistente técnico actualizado: " + asistente.getNombre());
                return true;
            } else {
                System.err.println("⚠️  No se encontró asistente con ID: " + asistente.getId());
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar asistente:");
            System.err.println("   Identificación: " + asistente.getIdentificacion());
            System.err.println("   Mensaje: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== OPERACIÓN DELETE =====
    /**
     * Elimina un asistente técnico de la base de datos
     * @param id UUID del asistente a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminar(UUID id) {
        String sql = "DELETE FROM asistentes_tecnicos WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Asistente técnico eliminado correctamente");
                return true;
            } else {
                System.err.println("⚠️  No se encontró asistente con ID: " + id);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar asistente:");
            System.err.println("   ID: " + id);
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("integrity constraint")) {
                System.err.println("   💡 No se puede eliminar: existen inspecciones asignadas a este asistente");
            }
        }
        
        return false;
    }
    
    // ===== MÉTODO AUXILIAR: MAPEAR RESULTSET A OBJETO =====
    /**
     * Convierte un ResultSet en un objeto AsistenteTecnico
     * @param rs ResultSet con los datos
     * @return AsistenteTecnico mapeado
     * @throws SQLException si hay error al leer el ResultSet
     */
    private AsistenteTecnico mapear(ResultSet rs) throws SQLException {
        String idString = rs.getString("id");
        UUID id = UUIDHelper.fromOracleRaw(idString);  // ⬅️ ÚNICO CAMBIO: Usa UUIDHelper
        
        String identificacion = rs.getString("identificacion");
        String nombre = rs.getString("nombre");
        String telefono = rs.getString("telefono");
        String correo = rs.getString("correo");
        String tarjetaProfesional = rs.getString("tarjeta_profesional");
        String tipo = rs.getString("tipo");
        
        Timestamp ts = rs.getTimestamp("fecha_registro");
        LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        
        return new AsistenteTecnico(
            id, 
            identificacion, 
            nombre, 
            telefono, 
            correo, 
            tarjetaProfesional, 
            tipo, 
            fechaRegistro
        );
    }
    
    // ===== MÉTODO DE PRUEBA =====
    /**
     * Main para probar las operaciones del DAO
     */
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE AsistenteTecnicoDAO");
        System.out.println("=================================\n");
        
        AsistenteTecnicoDAO dao = new AsistenteTecnicoDAO();
        
        // 1. Insertar un asistente de prueba
        System.out.println("1️⃣  INSERTANDO ASISTENTE TÉCNICO...");
        AsistenteTecnico nuevoAsistente = new AsistenteTecnico(
            "9876543210",
            "María González López",
            "3109876543",
            "maria.gonzalez@ica.gov.co",
            "TP-2024-001",
            "OFICIAL"
        );
        
        boolean insertado = dao.insertar(nuevoAsistente);
        System.out.println("   Resultado: " + (insertado ? "✅ ÉXITO" : "❌ FALLO") + "\n");
        
        // 2. Listar todos los asistentes
        System.out.println("2️⃣  LISTANDO TODOS LOS ASISTENTES...");
        List<AsistenteTecnico> asistentes = dao.listarTodos();
        asistentes.forEach(a -> System.out.println("   - " + a.getNombre() + " (" + a.getTipo() + ")"));
        System.out.println();
        
        // 3. Buscar por identificación
        System.out.println("3️⃣  BUSCANDO POR IDENTIFICACIÓN...");
        AsistenteTecnico encontrado = dao.buscarPorIdentificacion("9876543210");
        if (encontrado != null) {
            System.out.println("   ✅ Encontrado: " + encontrado.getNombre());
            System.out.println("   Tarjeta Profesional: " + encontrado.getTarjetaProfesional());
            System.out.println("   Tipo: " + encontrado.getTipo());
        }
        System.out.println();
        
        // 4. Listar por tipo
        System.out.println("4️⃣  LISTANDO ASISTENTES OFICIALES...");
        List<AsistenteTecnico> oficiales = dao.listarPorTipo("OFICIAL");
        System.out.println("   Total oficiales: " + oficiales.size());
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
}