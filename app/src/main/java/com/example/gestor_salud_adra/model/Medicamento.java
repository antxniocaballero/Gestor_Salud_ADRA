package com.example.gestor_salud_adra.model;

import java.io.Serializable;

// Modelo que representa un medicamento y su pauta horaria asignada
public class Medicamento implements Serializable {
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_TOMADA = "TOMADA";
    public static final String ESTADO_OMITIDA = "OMITIDA";

    private String id;
    private String codigoNacional;
    private String nombre;
    private String formaFarmaceutica;
    private String prospectoResumen;
    private String dosis;
    private String horaToma;
    private int frecuenciaHoras;
    private String diaSemana;
    private String estado;

    // Constructor vacío que inicializa la toma en estado pendiente
    public Medicamento() {
        this.diaSemana = "L";
        this.estado = ESTADO_PENDIENTE;
    }

    // Constructor completo con todos los datos clínicos y horarios del fármaco
    public Medicamento(String id, String codigoNacional, String nombre, String formaFarmaceutica,
                       String prospectoResumen, String dosis, String horaToma, int frecuenciaHoras, String diaSemana, String estado) {
        this.id = id;
        this.codigoNacional = codigoNacional;
        this.nombre = nombre;
        this.formaFarmaceutica = formaFarmaceutica;
        this.prospectoResumen = prospectoResumen;
        this.dosis = dosis;
        this.horaToma = horaToma;
        this.frecuenciaHoras = frecuenciaHoras;
        this.diaSemana = diaSemana != null ? diaSemana : "L";
        this.estado = estado != null ? estado : ESTADO_PENDIENTE;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigoNacional() {
        return codigoNacional;
    }

    public void setCodigoNacional(String codigoNacional) {
        this.codigoNacional = codigoNacional;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getFormaFarmaceutica() {
        return formaFarmaceutica;
    }

    public void setFormaFarmaceutica(String formaFarmaceutica) {
        this.formaFarmaceutica = formaFarmaceutica;
    }

    public String getProspectoResumen() {
        return prospectoResumen;
    }

    public void setProspectoResumen(String prospectoResumen) {
        this.prospectoResumen = prospectoResumen;
    }

    public String getDosis() {
        return dosis;
    }

    public void setDosis(String dosis) {
        this.dosis = dosis;
    }

    public String getHoraToma() {
        return horaToma;
    }

    public void setHoraToma(String horaToma) {
        this.horaToma = horaToma;
    }

    public int getFrecuenciaHoras() {
        return frecuenciaHoras;
    }

    public void setFrecuenciaHoras(int frecuenciaHoras) {
        this.frecuenciaHoras = frecuenciaHoras;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}