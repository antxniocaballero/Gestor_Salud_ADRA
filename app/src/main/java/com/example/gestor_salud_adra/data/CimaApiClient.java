package com.example.gestor_salud_adra.data;

import android.os.Handler;
import android.os.Looper;

import com.example.gestor_salud_adra.model.Medicamento;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Cliente HTTP encargado de consultar medicamentos en la API oficial de CIMA
public class CimaApiClient {
    private static final String CIMA_BASE_URL = "https://cima.aemps.es/cima/rest/medicamento?cn=";
    // Hilo secundario para realizar peticiones de red sin bloquear la interfaz
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    // Manejador para devolver los resultados al hilo principal de la pantalla
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Interfaz para notificar si la consulta terminó bien o hubo un error
    public interface CimaCallback {
        void onSuccess(Medicamento medicamento);
        void onError(String error);
    }

    // Consulta en segundo plano los datos reales de un medicamento usando su Código Nacional
    public void fetchMedicamentoByCn(String cn, CimaCallback callback) {
        executorService.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(CIMA_BASE_URL + cn);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    // Lee la respuesta JSON devuelta por el servidor oficial de CIMA
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder result = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result.append(line);
                    }
                    reader.close();

                    String rawJson = result.toString().trim();
                    // Si CIMA devuelve vacío significa que ese Código Nacional no existe
                    if (rawJson.isEmpty() || "{}".equals(rawJson)) {
                        mainHandler.post(() -> callback.onError("No se encontró ningún medicamento con ese Código Nacional en CIMA"));
                        return;
                    }

                    // Extrae los datos reales del JSON oficial de la AEMPS
                    JSONObject jsonObject = new JSONObject(rawJson);
                    String nombre = jsonObject.optString("nombre", "");
                    if (nombre.isEmpty()) {
                        mainHandler.post(() -> callback.onError("Código Nacional no válido en CIMA"));
                        return;
                    }

                    JSONObject formaObj = jsonObject.optJSONObject("formaFarmaceutica");
                    String forma = (formaObj != null) ? formaObj.optString("nombre", "Sin especificar") : "Sin especificar";
                    String lab = jsonObject.optString("labtitular", "Laboratorio no especificado");

                    Medicamento med = new Medicamento(
                            String.valueOf(System.currentTimeMillis()),
                            cn,
                            nombre,
                            forma,
                            "Laboratorio: " + lab,
                            "",
                            "",
                            24,
                            "L",
                            Medicamento.ESTADO_PENDIENTE
                    );

                    // Devuelve el medicamento real encontrado a la interfaz
                    mainHandler.post(() -> callback.onSuccess(med));
                } else {
                    // Si el servidor responde con error, avisa para usar el alta manual
                    mainHandler.post(() -> callback.onError("No se pudo obtener respuesta de CIMA (Código " + responseCode + ")"));
                }
            } catch (Exception e) {
                // Si no hay conexión a internet, avisa para introducir el medicamento manualmente
                mainHandler.post(() -> callback.onError("Sin conexión con CIMA, introduce el medicamento manualmente"));
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}