package com.example.gestor_salud_adra.model;

import java.io.Serializable;

// Modelo que representa los datos básicos de un usuario paciente o cuidador
public class Usuario implements Serializable {
    private String id;
    private String nombre;
    private String email;
    private String rol;
    private String codigoVinculacion;

    // Constructor vacío con los valores base de la cuenta
    public Usuario() {
        this.nombre = "Antonio José Caballero";
        this.email = "antonio@gmail.com";
        this.rol = "PACIENTE";
        this.codigoVinculacion = "ADRA-7492";
    }

    // Constructor completo para inicializar un usuario personalizado
    public Usuario(String id, String nombre, String email, String rol, String codigoVinculacion) {
        this.id = id;
        this.nombre = nombre != null ? nombre : "Antonio José Caballero";
        this.email = email != null ? email : "antonio@gmail.com";
        this.rol = rol != null ? rol : "PACIENTE";
        this.codigoVinculacion = codigoVinculacion != null ? codigoVinculacion : "ADRA-7492";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getCodigoVinculacion() {
        return codigoVinculacion;
    }

    public void setCodigoVinculacion(String codigoVinculacion) {
        this.codigoVinculacion = codigoVinculacion;
    }
}
