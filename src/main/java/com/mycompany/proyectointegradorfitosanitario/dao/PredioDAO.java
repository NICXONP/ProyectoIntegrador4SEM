/*
 * PredioDAO.java - ADAPTADO PARA ORACLE
 * Cambios:
 * - UUID: setString(uuid.toString()) / UUID.fromString(rs.getString())
 * - Nombres columnas: numero_registro, area_hectareas, propietario_id, vereda_id, fecha_registro
 * - Mantiene lógica de generación automática de número registro ICA
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.Predio;
import com.mycompany.proyectointegradorfitosanitario.util.UUIDHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object para la tabla predios
 * Implementa operaciones CRUD completas y generación automática de número ICA
 * @author Equipo Proyecto Integrador
 * @version 1.0 - Oracle
 */
public class PredioDAO {
    
    // ===== OPERACIÓN CREATE =====
    /**
     * Inserta un nuevo predio en la base de datos
     * Genera automáticamente el número de registro ICA
     * @param predio Objeto Predio a insertar
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean insertar(Predio predio) {
        // Generar número de registro ICA automáticamente
        String numeroRegistro = generarNumeroRegistroICA();
        
        String sql = """
            INSERT INTO predios (nombre, numero_registro, area_hectareas, propietario_id, vereda_id)
            VALUES (?, ?, ?, ?, ?)
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, predio.getNombre());
            stmt.setString(2, numeroRegistro);
            stmt.setDouble(3, predio.getAreaHectareas());
            stmt.setString(4, predio.getPropietarioId().toString());
            stmt.setInt(5, predio.getVeredaId());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Predio insertado exitosamente");
                System.out.println("   Nombre: " + predio.getNombre());
                System.out.println("   Número de Registro ICA: " + numeroRegistro);
                System.out.println("   Área: " + predio.getAreaHectareas() + " hectáreas");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar predio:");
            System.err.println("   Nombre: " + predio.getNombre());
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("unique constraint")) {
                System.err.println("   💡 Ya existe un predio con ese número de registro");
            }
        }
        
        return false;
    }
    
    // ===== OPERACIÓN READ (LISTAR POR PROPIETARIO) =====
    /**
     * Obtiene la lista de predios asociados a un propietario específico
     * @param propietarioId UUID del propietario
     * @return Lista de Predio
     */
    public List<Predio> listarPorPropietario(UUID propietarioId) {
        List<Predio> predios = new ArrayList<>();
        String sql = """
            SELECT id, nombre, numero_registro, area_hectareas, 
                   propietario_id, vereda_id, fecha_registro
            FROM predios
            WHERE propietario_id = ?
            ORDER BY nombre ASC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, propietarioId.toString());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String idString = rs.getString("id");
                UUID id = UUIDHelper.fromOracleRaw(rs.getString("id"));

                
                String nombre = rs.getString("nombre");
                String numeroRegistro = rs.getString("numero_registro");
                double areaHectareas = rs.getDouble("area_hectareas");
                
                String propietarioIdString = rs.getString("propietario_id");
                UUID propId = UUID.fromString(propietarioIdString);
                
                int veredaId = rs.getInt("vereda_id");
                
                Timestamp ts = rs.getTimestamp("fecha_registro");
                LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                
                Predio predio = new Predio(
                    id,
                    nombre,
                    numeroRegistro,
                    areaHectareas,
                    propId,
                    veredaId,
                    fechaRegistro
                );
                
                predios.add(predio);
            }
            
            System.out.println("✅ Se encontraron " + predios.size() + " predios para el propietario");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar predios por propietario: " + e.getMessage());
        }
        
        return predios;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR ID) =====
    /**
     * Busca un predio por su ID
     * @param id UUID del predio
     * @return Predio encontrado o null si no existe
     */
    public Predio buscarPorId(UUID id) {
        String sql = """
            SELECT id, nombre, numero_registro, area_hectareas, 
                   propietario_id, vereda_id, fecha_registro
            FROM predios
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String idString = rs.getString("id");
                UUID predioId = UUID.fromString(idString);
                
                String nombre = rs.getString("nombre");
                String numeroRegistro = rs.getString("numero_registro");
                double areaHectareas = rs.getDouble("area_hectareas");
                
                String propietarioIdString = rs.getString("propietario_id");
                UUID propietarioId = UUID.fromString(propietarioIdString);
                
                int veredaId = rs.getInt("vereda_id");
                
                Timestamp ts = rs.getTimestamp("fecha_registro");
                LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                
                return new Predio(
                    predioId,
                    nombre,
                    numeroRegistro,
                    areaHectareas,
                    propietarioId,
                    veredaId,
                    fechaRegistro
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar predio por ID: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (BUSCAR POR NÚMERO DE REGISTRO) =====
    /**
     * Busca un predio por su número de registro ICA
     * @param numeroRegistro Número de registro ICA
     * @return Predio encontrado o null si no existe
     */
    public Predio buscarPorNumeroRegistro(String numeroRegistro) {
        String sql = """
            SELECT id, nombre, numero_registro, area_hectareas, 
                   propietario_id, vereda_id, fecha_registro
            FROM predios
            WHERE numero_registro = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, numeroRegistro);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String idString = rs.getString("id");
                UUID id = UUID.fromString(idString);
                
                String nombre = rs.getString("nombre");
                String numRegistro = rs.getString("numero_registro");
                double areaHectareas = rs.getDouble("area_hectareas");
                
                String propietarioIdString = rs.getString("propietario_id");
                UUID propietarioId = UUID.fromString(propietarioIdString);
                
                int veredaId = rs.getInt("vereda_id");
                
                Timestamp ts = rs.getTimestamp("fecha_registro");
                LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                
                return new Predio(
                    id,
                    nombre,
                    numRegistro,
                    areaHectareas,
                    propietarioId,
                    veredaId,
                    fechaRegistro
                );
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar predio por número de registro: " + e.getMessage());
        }
        
        return null;
    }
    
    // ===== OPERACIÓN READ (LISTAR TODOS) =====
    /**
     * Obtiene la lista de todos los predios
     * @return Lista de Predio
     */
    public List<Predio> listarTodos() {
        List<Predio> predios = new ArrayList<>();
        String sql = """
            SELECT id, nombre, numero_registro, area_hectareas, 
                   propietario_id, vereda_id, fecha_registro
            FROM predios
            ORDER BY fecha_registro DESC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String idString = rs.getString("id");
                UUID id = UUID.fromString(idString);
                
                String nombre = rs.getString("nombre");
                String numeroRegistro = rs.getString("numero_registro");
                double areaHectareas = rs.getDouble("area_hectareas");
                
                String propietarioIdString = rs.getString("propietario_id");
                UUID propietarioId = UUID.fromString(propietarioIdString);
                
                int veredaId = rs.getInt("vereda_id");
                
                Timestamp ts = rs.getTimestamp("fecha_registro");
                LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                
                Predio predio = new Predio(
                    id,
                    nombre,
                    numeroRegistro,
                    areaHectareas,
                    propietarioId,
                    veredaId,
                    fechaRegistro
                );
                
                predios.add(predio);
            }
            
            System.out.println("✅ Se encontraron " + predios.size() + " predios en total");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar todos los predios: " + e.getMessage());
        }
        
        return predios;
    }
    
    // ===== OPERACIÓN UPDATE =====
    /**
     * Actualiza los datos de un predio existente
     * @param predio Objeto Predio con datos actualizados
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public boolean actualizar(Predio predio) {
        String sql = """
            UPDATE predios
            SET nombre = ?, area_hectareas = ?, vereda_id = ?
            WHERE id = ?
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, predio.getNombre());
            stmt.setDouble(2, predio.getAreaHectareas());
            stmt.setInt(3, predio.getVeredaId());
            stmt.setString(4, predio.getId().toString());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Predio actualizado: " + predio.getNombre());
                return true;
            } else {
                System.err.println("⚠️  No se encontró predio con ID: " + predio.getId());
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar predio:");
            System.err.println("   Nombre: " + predio.getNombre());
            System.err.println("   Mensaje: " + e.getMessage());
        }
        
        return false;
    }
    
    // ===== OPERACIÓN DELETE =====
    /**
     * Elimina un predio de la base de datos
     * @param id UUID del predio a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminar(UUID id) {
        String sql = "DELETE FROM predios WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id.toString());
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Predio eliminado correctamente");
                return true;
            } else {
                System.err.println("⚠️  No se encontró predio con ID: " + id);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar predio:");
            System.err.println("   ID: " + id);
            System.err.println("   Mensaje: " + e.getMessage());
            
            if (e.getMessage().contains("integrity constraint")) {
                System.err.println("   💡 No se puede eliminar: existen lugares de producción asociados a este predio");
            }
        }
        
        return false;
    }
    
    // ===== MÉTODO AUXILIAR: GENERAR NÚMERO DE REGISTRO ICA =====
    /**
     * Genera automáticamente un número de registro ICA único
     * Formato: ICA-YYYY-NNNN
     * Donde YYYY es el año actual y NNNN es un consecutivo de 4 dígitos
     * @return Número de registro ICA generado
     */
    private String generarNumeroRegistroICA() {
        String sql = "SELECT COUNT(*) FROM predios";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int cantidad = rs.getInt(1) + 1;
                int anioActual = java.time.Year.now().getValue();
                String numeroRegistro = String.format("ICA-%d-%04d", anioActual, cantidad);
                
                System.out.println("📋 Número de registro generado: " + numeroRegistro);
                return numeroRegistro;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al generar número de registro: " + e.getMessage());
        }
        
        // Valor por defecto en caso de error
        int anioActual = java.time.Year.now().getValue();
        return String.format("ICA-%d-0001", anioActual);
    }
    
    // ===== MÉTODO DE PRUEBA =====
    /**
     * Main para probar las operaciones del DAO
     */
    public static void main(String[] args) {
        System.out.println("🧪 PRUEBA DE PredioDAO");
        System.out.println("=================================\n");
        
        PredioDAO dao = new PredioDAO();
        
        // 1. Generar número de registro
        System.out.println("1️⃣  GENERANDO NÚMERO DE REGISTRO ICA...");
        String numeroRegistro = dao.generarNumeroRegistroICA();
        System.out.println("   Número generado: " + numeroRegistro + "\n");
        
        // 2. Listar todos los predios
        System.out.println("2️⃣  LISTANDO TODOS LOS PREDIOS...");
        List<Predio> predios = dao.listarTodos();
        predios.forEach(p -> System.out.println("   - " + p.getNombre() + " (" + p.getNumeroRegistro() + ") - " + p.getAreaHectareas() + " ha"));
        System.out.println();
        
        // 3. Buscar por número de registro (si existe)
        if (!predios.isEmpty()) {
            System.out.println("3️⃣  BUSCANDO PREDIO POR NÚMERO DE REGISTRO...");
            String numBuscar = predios.get(0).getNumeroRegistro();
            Predio encontrado = dao.buscarPorNumeroRegistro(numBuscar);
            if (encontrado != null) {
                System.out.println("   ✅ Encontrado: " + encontrado.getNombre());
                System.out.println("   Área: " + encontrado.getAreaHectareas() + " hectáreas");
            }
        }
        System.out.println();
        
        System.out.println("=================================");
        System.out.println("🎉 Prueba completada");
    }
    
    
    
}