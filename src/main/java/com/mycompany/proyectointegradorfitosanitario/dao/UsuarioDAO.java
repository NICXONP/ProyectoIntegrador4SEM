/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * UsuarioDAO.java - VERSIÓN FINAL CORREGIDA
 * Cambio clave: insertar() ahora devuelve el Usuario creado (con ID)
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.Usuario;
import com.mycompany.proyectointegradorfitosanitario.util.UUIDHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object para la tabla usuarios
 * @author Equipo Proyecto Integrador
 * @version 1.0 - Oracle
 */
public class UsuarioDAO {
    
    // ===== OPERACIÓN CREATE (MEJORADA) =====
    // Cambio: Ahora retorna Usuario en lugar de boolean
    public Usuario insertar(Usuario usuario) {
        String sql = """
            INSERT INTO usuarios (id, username, password_hash, rol, email, activo)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario.getId().toString());
            stmt.setString(2, usuario.getUsername());
            stmt.setString(3, usuario.getPasswordHash());
            stmt.setString(4, usuario.getRol());
            stmt.setString(5, usuario.getEmail());
            
            // Convertir Boolean a NUMBER(1): true=1, false=0
            int activoInt = usuario.getActivo() ? 1 : 0;
            stmt.setInt(6, activoInt);
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Usuario insertado: " + usuario.getUsername() + " (ID: " + usuario.getId() + ")");
                // Retornar el usuario creado (ya tiene ID)
                return usuario;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar usuario: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LOGIN) =====
    public Usuario login(String username, String password) {
        String sql = """
            SELECT id, username, password_hash, rol, email, activo, fecha_creacion
            FROM usuarios
            WHERE username = ? AND password_hash = ? AND activo = 1
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Usuario usuario = mapearUsuario(rs);
                System.out.println("✅ Login exitoso para: " + username);
                return usuario;
            } else {
                System.err.println("⚠️  Login fallido: usuario o contraseña incorrectos");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error en login: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR USERNAME) =====
    public Usuario buscarPorUsername(String username) {
        String sql = """
            SELECT id, username, password_hash, rol, email, activo, fecha_creacion
            FROM usuarios
            WHERE username = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Usuario usuario = mapearUsuario(rs);
                
                // VALIDACIÓN: Verificar que el usuario tenga ID
                if (usuario == null) {
                    System.err.println("❌ Usuario es null después de mapear");
                    return null;
                }
                
                if (usuario.getId() == null) {
                    System.err.println("❌ Usuario sin ID: " + username);
                    return null;
                }
                
                System.out.println("✅ Usuario encontrado: " + username + " (ID: " + usuario.getId() + ")");
                return usuario;
            } else {
                System.out.println("⚠️  Usuario no encontrado: " + username);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar usuario: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR ID) =====
    public Usuario buscarPorId(UUID id) {
        String sql = """
            SELECT id, username, password_hash, rol, email, activo, fecha_creacion
            FROM usuarios
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapearUsuario(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar usuario: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODOS) =====
    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = """
            SELECT id, username, password_hash, rol, email, activo, fecha_creacion
            FROM usuarios
            ORDER BY username ASC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Usuario usuario = mapearUsuario(rs);
                if (usuario != null && usuario.getId() != null) {
                    usuarios.add(usuario);
                }
            }
            
            System.out.println("✅ Se encontraron " + usuarios.size() + " usuarios");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar usuarios: " + e.getMessage());
        }
        
        return usuarios;
    }
    
    // ===== OPERACIÓN UPDATE =====
    public boolean actualizar(Usuario usuario) {
        String sql = """
            UPDATE usuarios
            SET username = ?, password_hash = ?, rol = ?, email = ?, activo = ?
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getPasswordHash());
            stmt.setString(3, usuario.getRol());
            stmt.setString(4, usuario.getEmail());
            
            // Convertir Boolean a NUMBER(1)
            int activoInt = usuario.getActivo() ? 1 : 0;
            stmt.setInt(5, activoInt);
            
            stmt.setString(6, usuario.getId().toString());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Usuario actualizado: " + usuario.getUsername());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar usuario: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== OPERACIÓN DELETE =====
    public boolean eliminar(UUID id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Usuario eliminado correctamente");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar usuario: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== MÉTODO AUXILIAR: MAPEAR RESULTSET =====
    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        try {
            String idString = rs.getString("id");
            
            // VALIDACIÓN: Si idString es null, retornar null
            if (idString == null || idString.isEmpty()) {
                System.err.println("❌ ID de usuario es null o vacío");
                return null;
            }
            
            UUID id = UUIDHelper.fromOracleRaw(idString);
            
            // VALIDACIÓN: Si UUID falla, retornar null
            if (id == null) {
                System.err.println("❌ No se pudo convertir ID a UUID: " + idString);
                return null;
            }
            
            String username = rs.getString("username");
            String passwordHash = rs.getString("password_hash");
            String rol = rs.getString("rol");
            String email = rs.getString("email");
            
            // Convertir NUMBER(1) a Boolean: 1=true, 0=false
            int activoInt = rs.getInt("activo");
            Boolean activo = (activoInt == 1);
            
            Timestamp ts = rs.getTimestamp("fecha_creacion");
            LocalDateTime fechaCreacion = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
            
            Usuario usuario = new Usuario(id, username, passwordHash, rol, email, activo, fechaCreacion);
            
            System.out.println("✅ Usuario mapeado correctamente: " + username + " (ID: " + id + ")");
            return usuario;
            
        } catch (Exception e) {
            System.err.println("❌ Error al mapear usuario: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // ===== MÉTODO DE PRUEBA =====
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE UsuarioDAO");
        System.out.println("=================================\n");
        
        UsuarioDAO dao = new UsuarioDAO();
        
        // Test: Buscar admin
        System.out.println("1️⃣  BUSCANDO USUARIO ADMIN...");
        Usuario admin = dao.buscarPorUsername("admin");
        if (admin != null && admin.getId() != null) {
            System.out.println("   ✅ Encontrado: " + admin.getUsername());
            System.out.println("   ID: " + admin.getId());
            System.out.println("   Rol: " + admin.getRol());
            System.out.println("   Activo: " + admin.getActivo());
        } else {
            System.out.println("   ❌ Admin no encontrado o sin ID");
        }
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
}