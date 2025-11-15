/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectointegradorfitosanitario.dao;

import com.mycompany.proyectointegradorfitosanitario.config.DatabaseConnection;
import com.mycompany.proyectointegradorfitosanitario.modelo.InspeccionFitosanitaria;
import com.mycompany.proyectointegradorfitosanitario.util.UUIDHelper;


import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class InspeccionFitosanitariaDAO {

    // ============================================================
    // INSERTAR INSPECCIÓN - CORREGIDO
    // ============================================================
    public boolean solicitarInspeccion(InspeccionFitosanitaria inspeccion) {
        // ✅ Generar ID para la inspección
        UUID id = UUID.randomUUID();
        
        String sql = """
            INSERT INTO inspecciones_fitosanitarias
            (id, lugar_produccion_id, propietario_id, fecha_solicitud, estado, observaciones)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id.toString());  // ← AGREGADO: ID generado
            stmt.setString(2, inspeccion.getLugarProduccionId().toString());
            stmt.setString(3, inspeccion.getPropietarioId().toString());
            stmt.setTimestamp(4, Timestamp.valueOf(inspeccion.getFechaSolicitud()));
            stmt.setString(5, inspeccion.getEstado() != null ? inspeccion.getEstado() : "PENDIENTE");
            stmt.setString(6, inspeccion.getObservaciones());

            int filas = stmt.executeUpdate();
            
            if (filas > 0) {
                System.out.println("✅ Inspección solicitada correctamente con ID: " + id);
                inspeccion.setId(id);  // ← ASIGNAR ID AL OBJETO
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al solicitar inspección: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }


    // ============================================================
    // LISTAR POR PROPIETARIO
    // ============================================================
    public List<InspeccionFitosanitaria> listarPorPropietario(UUID propietarioId) {
        List<InspeccionFitosanitaria> inspecciones = new ArrayList<>();

        String sql = """
            SELECT i.id, i.lugar_produccion_id, i.asistente_tecnico_id, i.propietario_id,
                   i.fecha_solicitud, i.fecha_inspeccion, i.estado, i.observaciones, i.fecha_registro,
                   l.nombre AS lugar_nombre,
                   a.nombre AS asistente_nombre
            FROM inspecciones_fitosanitarias i
            LEFT JOIN lugares_produccion l ON i.lugar_produccion_id = l.id
            LEFT JOIN asistentes_tecnicos a ON i.asistente_tecnico_id = a.id
            WHERE i.propietario_id = ?
            ORDER BY i.fecha_solicitud DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, propietarioId.toString());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    InspeccionFitosanitaria insp = mapearInspeccion(rs);
                    insp.setNombreLugar(rs.getString("lugar_nombre"));
                    insp.setNombreAsistente(rs.getString("asistente_nombre"));
                    inspecciones.add(insp);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al listar inspecciones: " + e.getMessage());
        }

        return inspecciones;
    }


    // ============================================================
    // LISTAR INSPECCIONES COMPLETADAS
    // ============================================================
    public List<InspeccionFitosanitaria> listarCompletadas() {

        List<InspeccionFitosanitaria> inspecciones = new ArrayList<>();

        String sql = """
            SELECT i.id, i.lugar_produccion_id, i.asistente_tecnico_id, i.propietario_id,
                   i.fecha_solicitud, i.fecha_inspeccion, i.estado, i.observaciones, i.fecha_registro,
                   l.nombre AS lugar_nombre,
                   p.nombre AS propietario_nombre,
                   a.nombre AS asistente_nombre
            FROM inspecciones_fitosanitarias i
            LEFT JOIN lugares_produccion l ON i.lugar_produccion_id = l.id
            LEFT JOIN propietarios p ON i.propietario_id = p.id
            LEFT JOIN asistentes_tecnicos a ON i.asistente_tecnico_id = a.id
            WHERE i.estado = 'COMPLETADA'
            ORDER BY i.fecha_inspeccion DESC NULLS LAST
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                InspeccionFitosanitaria insp = mapearInspeccion(rs);
                insp.setNombreLugar(rs.getString("lugar_nombre"));
                insp.setNombrePropietario(rs.getString("propietario_nombre"));
                insp.setNombreAsistente(rs.getString("asistente_nombre"));

                inspecciones.add(insp);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al listar inspecciones completadas: " + e.getMessage());
        }

        return inspecciones;
    }


    
    // ============================================================
    // LISTAR INSPECCIONES POR ASISTENTE (EN_PROCESO)
    // ============================================================
    public List<InspeccionFitosanitaria> listarPorAsistente(UUID asistenteId) {

        List<InspeccionFitosanitaria> inspecciones = new ArrayList<>();

        String sql = """
            SELECT i.id, i.lugar_produccion_id, i.asistente_tecnico_id, i.propietario_id,
                   i.fecha_solicitud, i.fecha_inspeccion, i.estado, i.observaciones, i.fecha_registro,
                   l.nombre AS lugar_nombre,
                   p.nombre AS propietario_nombre
            FROM inspecciones_fitosanitarias i
            LEFT JOIN lugares_produccion l ON i.lugar_produccion_id = l.id
            LEFT JOIN propietarios p ON i.propietario_id = p.id
            WHERE i.asistente_tecnico_id = ?
              AND i.estado = 'EN_PROCESO'
            ORDER BY i.fecha_inspeccion DESC NULLS LAST, i.fecha_solicitud DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, asistenteId.toString()); // UUID como String para Oracle

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    InspeccionFitosanitaria insp = mapearInspeccion(rs);
                    insp.setNombreLugar(rs.getString("lugar_nombre"));
                    insp.setNombrePropietario(rs.getString("propietario_nombre"));
                    inspecciones.add(insp);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al listar inspecciones por asistente: " + e.getMessage());
        }

        return inspecciones;
    }


    // ============================================================
    // LISTAR INSPECCIONES PENDIENTES
    // ============================================================
    public List<InspeccionFitosanitaria> listarPendientes() {

        List<InspeccionFitosanitaria> inspecciones = new ArrayList<>();

        String sql = """
            SELECT i.id, i.lugar_produccion_id, i.asistente_tecnico_id, i.propietario_id,
                   i.fecha_solicitud, i.fecha_inspeccion, i.estado, i.observaciones, i.fecha_registro,
                   l.nombre AS lugar_nombre,
                   p.nombre AS propietario_nombre
            FROM inspecciones_fitosanitarias i
            LEFT JOIN lugares_produccion l ON i.lugar_produccion_id = l.id
            LEFT JOIN propietarios p ON i.propietario_id = p.id
            WHERE i.estado = 'PENDIENTE'
            ORDER BY i.fecha_solicitud ASC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InspeccionFitosanitaria insp = mapearInspeccion(rs);
                insp.setNombreLugar(rs.getString("lugar_nombre"));
                insp.setNombrePropietario(rs.getString("propietario_nombre"));
                inspecciones.add(insp);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al listar pendientes: " + e.getMessage());
        }

        return inspecciones;
    }

    

    // ============================================================
    // ASIGNAR ASISTENTE
    // ============================================================
    public boolean asignarAsistente(UUID inspeccionId, UUID asistenteId) {
        String sql = """
            UPDATE inspecciones_fitosanitarias
            SET asistente_tecnico_id = ?, estado = 'EN_PROCESO'
            WHERE id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, asistenteId.toString());
            stmt.setString(2, inspeccionId.toString());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al asignar asistente: " + e.getMessage());
        }

        return false;
    }


    // ============================================================
    // COMPLETAR INSPECCIÓN
    // ============================================================
    public boolean completarInspeccion(UUID inspeccionId, String observaciones) {
        String sql = """
            UPDATE inspecciones_fitosanitarias
            SET estado = 'COMPLETADA',
                fecha_inspeccion = ?,
                observaciones = ?
            WHERE id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setString(2, observaciones);
            stmt.setString(3, inspeccionId.toString());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al completar inspección: " + e.getMessage());
        }

        return false;
    }


    // ============================================================
    // CANCELAR INSPECCIÓN
    // ============================================================
    public boolean cancelarInspeccion(UUID inspeccionId) {
        String sql = "UPDATE inspecciones_fitosanitarias SET estado = 'CANCELADA' WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, inspeccionId.toString());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al cancelar inspección: " + e.getMessage());
        }

        return false;
    }


    // ============================================================
    // BUSCAR POR ID
    // ============================================================
    public InspeccionFitosanitaria buscarPorId(UUID id) {
        String sql = """
            SELECT id, lugar_produccion_id, asistente_tecnico_id, propietario_id,
                   fecha_solicitud, fecha_inspeccion, estado, observaciones, fecha_registro
            FROM inspecciones_fitosanitarias
            WHERE id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id.toString());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearInspeccion(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar inspección: " + e.getMessage());
        }

        return null;
    }


    //============================================================
    // MAPEO GENERAL DE INSPECCIONES - CORREGIDO
    // ============================================================
    private InspeccionFitosanitaria mapearInspeccion(ResultSet rs) throws SQLException {

        // ✅ CAMBIO 1: Usar UUIDHelper para leer UUIDs sin guiones
        UUID id = UUIDHelper.fromOracleRaw(rs.getString("id"));
        UUID lugarId = UUIDHelper.fromOracleRaw(rs.getString("lugar_produccion_id"));

        // ✅ CAMBIO 2: Manejo especial para UUID nullable (asistente_tecnico_id)
        String asistenteIdStr = rs.getString("asistente_tecnico_id");
        UUID asistenteId = (asistenteIdStr != null && !asistenteIdStr.trim().isEmpty()) ?
                UUIDHelper.fromOracleRaw(asistenteIdStr) : null;

        // ✅ CAMBIO 3: Usar UUIDHelper para propietarioId
        UUID propietarioId = UUIDHelper.fromOracleRaw(rs.getString("propietario_id"));

        LocalDateTime fechaSolicitud = rs.getTimestamp("fecha_solicitud").toLocalDateTime();

        Timestamp fechaInsp = rs.getTimestamp("fecha_inspeccion");
        LocalDateTime fechaInspeccion = (fechaInsp != null) ? fechaInsp.toLocalDateTime() : null;

        LocalDateTime fechaRegistro = rs.getTimestamp("fecha_registro").toLocalDateTime();

        return new InspeccionFitosanitaria(
                id, lugarId, asistenteId, propietarioId,
                fechaSolicitud, fechaInspeccion,
                rs.getString("estado"),
                rs.getString("observaciones"),
                fechaRegistro
        );
    }
}
