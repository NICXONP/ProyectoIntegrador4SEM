/*
 * PropietarioDAO.java - ADAPTADO PARA ORACLE (UUID FIX)
 * Cambios: UUID usa UUIDHelper para manejar formato Oracle sin guiones
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.Propietario;
import com.mycompany.proyectointegradorfitosanitario.util.UUIDHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object para la tabla propietarios
 * Implementa operaciones CRUD completas
 * @author Equipo Proyecto Integrador
 * @version 1.0 - Oracle
 */
public class PropietarioDAO {
    
    // ===== OPERACIÓN CREATE =====
    public boolean insertar(Propietario propietario) {
        String sql = """
            INSERT INTO propietarios (id, identificacion, nombre, telefono, correo, usuario_id)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, propietario.getId().toString());
            stmt.setString(2, propietario.getIdentificacion());
            stmt.setString(3, propietario.getNombre());
            stmt.setString(4, propietario.getTelefono());
            stmt.setString(5, propietario.getCorreo());
            stmt.setString(6, propietario.getId().toString()); // usuario_id = id

            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("✅ Propietario insertado: " + propietario.getNombre());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar: " + e.getMessage());
        }
        return false;
    }

    // ===== OPERACIÓN READ (BUSCAR POR ID) =====
    public Propietario buscarPorId(UUID id) {
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, fecha_registro
            FROM propietarios
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapearPropietario(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar propietario por ID: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR IDENTIFICACIÓN) =====
    public Propietario buscarPorIdentificacion(String identificacion) {
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, fecha_registro
            FROM propietarios
            WHERE identificacion = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, identificacion);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapearPropietario(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar propietario por identificación: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODOS) =====
    public List<Propietario> listarTodos() {
        List<Propietario> propietarios = new ArrayList<>();
        String sql = """
            SELECT id, identificacion, nombre, telefono, correo, fecha_registro
            FROM propietarios
            ORDER BY nombre ASC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                propietarios.add(mapearPropietario(rs));
            }
            
            System.out.println("✅ Se encontraron " + propietarios.size() + " propietarios");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar propietarios: " + e.getMessage());
        }
        
        return propietarios;
    }
    
    // ===== OPERACIÓN UPDATE =====
    public boolean actualizar(Propietario propietario) {
        String sql = """
            UPDATE propietarios
            SET nombre = ?, telefono = ?, correo = ?
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, propietario.getNombre());
            stmt.setString(2, propietario.getTelefono());
            stmt.setString(3, propietario.getCorreo());
            stmt.setString(4, propietario.getId().toString());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Propietario actualizado: " + propietario.getNombre());
                return true;
            } else {
                System.err.println("⚠️  No se encontró propietario con ID: " + propietario.getId());
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar propietario:");
            System.err.println("   Identificación: " + propietario.getIdentificacion());
            System.err.println("   Mensaje: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== OPERACIÓN DELETE =====
    public boolean eliminar(UUID id) {
        String sql = "DELETE FROM propietarios WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Propietario eliminado correctamente");
                return true;
            } else {
                System.err.println("⚠️  No se encontró propietario con ID: " + id);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar propietario:");
            System.err.println("   ID: " + id);
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("integrity constraint")) {
                System.err.println("   💡 No se puede eliminar: existen predios asociados a este propietario");
            }
        }
        
        return false;
    }
    
    // ===== MÉTODO AUXILIAR: MAPEAR RESULTSET A OBJETO =====
    private Propietario mapearPropietario(ResultSet rs) throws SQLException {
        String idString = rs.getString("id");
        UUID id = UUIDHelper.fromOracleRaw(idString);  // ⬅️ CAMBIO: Usa UUIDHelper
        
        String identificacion = rs.getString("identificacion");
        String nombre = rs.getString("nombre");
        String telefono = rs.getString("telefono");
        String correo = rs.getString("correo");
        
        Timestamp ts = rs.getTimestamp("fecha_registro");
        LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        
        return new Propietario(id, identificacion, nombre, telefono, correo, fechaRegistro);
    }
    
    // ===== MÉTODO DE PRUEBA =====
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE PropietarioDAO");
        System.out.println("=================================\n");
        
        PropietarioDAO dao = new PropietarioDAO();
        
        // 1. Insertar un propietario de prueba
        System.out.println("1️⃣  INSERTANDO PROPIETARIO...");
        Propietario nuevoPropietario = new Propietario(
            "1234567890",
            "Carlos Rodríguez García",
            "3001234567",
            "carlos.rodriguez@email.com"
        );
        
        boolean insertado = dao.insertar(nuevoPropietario);
        System.out.println("   Resultado: " + (insertado ? "✅ ÉXITO" : "❌ FALLO") + "\n");
        
        // 2. Listar todos los propietarios
        System.out.println("2️⃣  LISTANDO TODOS LOS PROPIETARIOS...");
        List<Propietario> propietarios = dao.listarTodos();
        propietarios.forEach(p -> System.out.println("   - " + p.getNombre() + " (" + p.getIdentificacion() + ")"));
        System.out.println();
        
        // 3. Buscar por identificación
        System.out.println("3️⃣  BUSCANDO POR IDENTIFICACIÓN...");
        Propietario encontrado = dao.buscarPorIdentificacion("1234567890");
        if (encontrado != null) {
            System.out.println("   ✅ Encontrado: " + encontrado.getNombre());
            System.out.println("   ID: " + encontrado.getId());
            System.out.println("   Teléfono: " + encontrado.getTelefono());
        }
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
    
    
    /**
    * Busca un propietario por su usuario_id
    * @param usuarioId UUID del usuario asociado
    * @return Propietario encontrado o null
    */
   public Propietario buscarPorUsuarioId(UUID usuarioId) {
       String sql = """
           SELECT id, identificacion, nombre, telefono, correo, fecha_registro, usuario_id
           FROM propietarios
           WHERE usuario_id = ?
           """;

       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

           stmt.setString(1, usuarioId.toString());
           ResultSet rs = stmt.executeQuery();

           if (rs.next()) {
               UUID propietarioId = UUIDHelper.fromOracleRaw(rs.getString("id"));
               String identificacion = rs.getString("identificacion");
               String nombre = rs.getString("nombre");
               String telefono = rs.getString("telefono");
               String correo = rs.getString("correo");

               Timestamp ts = rs.getTimestamp("fecha_registro");
               LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();

               System.out.println("✅ Propietario encontrado: " + nombre);

                Propietario propietario = new Propietario(
                    propietarioId,
                    identificacion,
                    nombre,
                    telefono,
                    correo,
                    fechaRegistro
                );
                // Si tu clase Propietario tiene setter para usuarioId, úsalo:
                // propietario.setUsuarioId(usuarioId);

                return propietario;

           }

       } catch (SQLException e) {
           System.err.println("❌ Error al buscar propietario por usuarioId: " + e.getMessage());
           e.printStackTrace();
       }

       return null;
   }
}