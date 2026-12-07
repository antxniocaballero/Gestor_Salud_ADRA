package com.example.gestor_salud_adra.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.gestor_salud_adra.model.Usuario;

// Clase encargada de guardar y gestionar la sesión del usuario en el dispositivo
public class SessionManager {
    private static final String PREF_NAME = "adra_session_pref";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_NAME = "name";
    private static final String KEY_LINK_CODE = "link_code";

    private final SharedPreferences prefs;

    // Inicializa el almacenamiento local de preferencias para la sesión
    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Guarda los datos del usuario al iniciar sesión correctamente
    public void createLoginSession(String email, String role, String name, String linkCode) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_EMAIL, email != null ? email : "antonio@gmail.com");
        editor.putString(KEY_ROLE, role != null ? role : "PACIENTE");
        editor.putString(KEY_NAME, name != null && !name.isEmpty() ? name : "Antonio José Caballero");
        editor.putString(KEY_LINK_CODE, linkCode != null && !linkCode.isEmpty() ? linkCode : "ADRA-7492");
        editor.apply();
    }

    // Comprueba si el usuario ya tiene una sesión activa guardada
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Recupera el objeto Usuario con los datos almacenados de la sesión actual
    public Usuario getUser() {
        if (!isLoggedIn()) return null;
        return new Usuario(
                "user_antonio",
                prefs.getString(KEY_NAME, "Antonio José Caballero"),
                prefs.getString(KEY_EMAIL, "antonio@gmail.com"),
                prefs.getString(KEY_ROLE, "PACIENTE"),
                prefs.getString(KEY_LINK_CODE, "ADRA-7492")
        );
    }

    // Devuelve el rol activo del usuario (PACIENTE o CUIDADOR)
    public String getRole() {
        return prefs.getString(KEY_ROLE, "PACIENTE");
    }

    // Devuelve el código único de vinculación del paciente
    public String getLinkCode() {
        return prefs.getString(KEY_LINK_CODE, "ADRA-7492");
    }

    // Borra todos los datos de sesión al cerrar la cuenta
    public void logout() {
        prefs.edit().clear().apply();
    }
}