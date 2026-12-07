package com.example.gestor_salud_adra.data;

// Clase de configuración que centraliza las direcciones URL de los servicios externos
public class ApiConfig {
    // Dirección base del servidor backend local (10.0.2.2 apunta al localhost del PC desde el emulador)
    public static final String BASE_URL_API = "http://10.0.2.2:5000/api/";

    // Endpoint oficial de la API REST de CIMA (AEMPS) para consultar medicamentos por código nacional
    public static final String BASE_URL_CIMA = "https://cima.aemps.es/cima/rest/medicamento?cn=";
}