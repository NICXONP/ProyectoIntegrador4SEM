/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * LugarProduccion.java - MODELO CON SETTERS COMPLETOS
 */
package com.mycompany.proyectointegradorfitosanitario.modelo;

import java.time.LocalDateTime;
import java.util.UUID;

public class LugarProduccion {
    private UUID id;
    private String nombre;
    private String descripcion;
    private UUID propietarioId;
    private String tipoProduccion;
    private String numeroRegistroICA;
    private LocalDateTime fechaRegistro;
    
    public LugarProduccion(UUID id, String nombre, String descripcion, UUID propietarioId, 
                           String tipoProduccion, LocalDateTime fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.propietarioId = propietarioId;
        this.tipoProduccion = tipoProduccion;
        this.fechaRegistro = fechaRegistro;
    }
    
    public LugarProduccion(String nombre, String descripcion, UUID propietarioId, String tipoProduccion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.propietarioId = propietarioId;
        this.tipoProduccion = tipoProduccion;
        this.fechaRegistro = LocalDateTime.now();
    }
    
    // ===== GETTERS =====
    public UUID getId() { 
        return id; 
    }
    
    public String getNombre() { 
        return nombre; 
    }
    
    public String getDescripcion() { 
        return descripcion; 
    }
    
    public UUID getPropietarioId() { 
        return propietarioId; 
    }
    
    public String getTipoProduccion() { 
        return tipoProduccion; 
    }
    
    public String getNumeroRegistroICA() {
        return numeroRegistroICA;
    }
    
    public LocalDateTime getFechaRegistro() { 
        return fechaRegistro; 
    }
    
    // ===== SETTERS (AGREGADOS) =====
    public void setId(UUID id) {
        this.id = id;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public void setPropietarioId(UUID propietarioId) {
        this.propietarioId = propietarioId;
    }
    
    public void setTipoProduccion(String tipoProduccion) {
        this.tipoProduccion = tipoProduccion;
    }
    
    public void setNumeroRegistroICA(String numeroRegistroICA) {
        this.numeroRegistroICA = numeroRegistroICA;
    }
    
    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
