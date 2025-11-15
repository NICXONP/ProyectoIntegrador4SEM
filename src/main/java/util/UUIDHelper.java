/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * UUIDHelper.java - Utilidad para convertir UUIDs de Oracle
 * Oracle guarda UUIDs sin guiones, Java los necesita con guiones
 */
package com.mycompany.proyectointegradorfitosanitario.util;

import java.util.UUID;

/**
 * Clase Helper para manejar conversión de UUIDs entre Oracle y Java
 * @author Equipo Proyecto Integrador
 */
public class UUIDHelper {
    
    /**
     * Convierte un String de UUID sin guiones (Oracle RAW) a UUID Java
     * @param uuidString UUID sin guiones de Oracle (32 caracteres)
     * @return UUID Java con guiones (formato estándar)
     */
    public static UUID fromOracleRaw(String uuidString) {
        if (uuidString == null || uuidString.isEmpty()) {
            return null;
        }
        
        // Si ya tiene guiones, solo parsearlo
        if (uuidString.contains("-")) {
            return UUID.fromString(uuidString);
        }
        
        // Si no tiene guiones (formato Oracle RAW), agregarlos
        // Formato: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
        if (uuidString.length() == 32) {
            String formatted = String.format(
                "%s-%s-%s-%s-%s",
                uuidString.substring(0, 8),
                uuidString.substring(8, 12),
                uuidString.substring(12, 16),
                uuidString.substring(16, 20),
                uuidString.substring(20, 32)
            );
            return UUID.fromString(formatted);
        }
        
        // Si no coincide con ningún formato esperado, lanzar excepción
        throw new IllegalArgumentException("Formato de UUID inválido: " + uuidString);
    }
    
    /**
     * Convierte un UUID Java a String para Oracle
     * @param uuid UUID Java
     * @return String con guiones (formato VARCHAR2)
     */
    public static String toOracleString(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        return uuid.toString();
    }
    
    /**
     * Convierte un UUID Java a String sin guiones (formato RAW de Oracle)
     * @param uuid UUID Java
     * @return String sin guiones (32 caracteres)
     */
    public static String toOracleRaw(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        return uuid.toString().replace("-", "");
    }
}
