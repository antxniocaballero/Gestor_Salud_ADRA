package com.example.gestor_salud_adra.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.gestor_salud_adra.model.Medicamento;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Clase encargada de guardar y recuperar los medicamentos en almacenamiento local
public class AdraRepository {
    private static final String PREF_NAME = "adra_repository_pref";
    private static final String KEY_MEDICAMENTOS = "medicamentos_json";

    private static AdraRepository instance;
    private final SharedPreferences prefs;

    // Devuelve una única instancia compartida del repositorio en toda la app
    public static synchronized AdraRepository getInstance(Context context) {
        if (instance == null) {
            instance = new AdraRepository(context.getApplicationContext());
        }
        return instance;
    }

    // Inicializa las preferencias y asegura una lista vacía si es la primera vez
    public AdraRepository(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_MEDICAMENTOS)) {
            initDefaultData();
        }
    }

    // Arranca la base de datos local sin medicamentos por defecto
    private void initDefaultData() {
        saveMedicamentos(new ArrayList<>());
    }

    // Lee el JSON guardado y devuelve la lista de medicamentos ordenada por hora
    public List<Medicamento> getMedicamentos() {
        String jsonStr = prefs.getString(KEY_MEDICAMENTOS, "[]");
        List<Medicamento> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Medicamento med = new Medicamento(
                        obj.optString("id"),
                        obj.optString("codigoNacional"),
                        obj.optString("nombre"),
                        obj.optString("formaFarmaceutica"),
                        obj.optString("prospectoResumen"),
                        obj.optString("dosis"),
                        obj.optString("horaToma"),
                        obj.optInt("frecuenciaHoras", 24),
                        obj.optString("diaSemana", "L"),
                        obj.optString("estado", Medicamento.ESTADO_PENDIENTE)
                );
                list.add(med);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        // Ordena las tomas de más temprana a más tardía
        Collections.sort(list, (a, b) -> a.getHoraToma().compareTo(b.getHoraToma()));
        return list;
    }

    // Convierte la lista de medicamentos a JSON y la guarda en SharedPreferences
    public void saveMedicamentos(List<Medicamento> list) {
        JSONArray array = new JSONArray();
        try {
            for (Medicamento med : list) {
                JSONObject obj = new JSONObject();
                obj.put("id", med.getId());
                obj.put("codigoNacional", med.getCodigoNacional());
                obj.put("nombre", med.getNombre());
                obj.put("formaFarmaceutica", med.getFormaFarmaceutica());
                obj.put("prospectoResumen", med.getProspectoResumen());
                obj.put("dosis", med.getDosis());
                obj.put("horaToma", med.getHoraToma());
                obj.put("frecuenciaHoras", med.getFrecuenciaHoras());
                obj.put("diaSemana", med.getDiaSemana());
                obj.put("estado", med.getEstado());
                array.put(obj);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        prefs.edit().putString(KEY_MEDICAMENTOS, array.toString()).apply();
    }

    // Añade un nuevo medicamento generando un ID único si no lo tiene
    public void addMedicamento(Medicamento med) {
        List<Medicamento> list = getMedicamentos();
        if (med.getId() == null || med.getId().isEmpty()) {
            med.setId(String.valueOf(System.currentTimeMillis()));
        }
        list.add(med);
        saveMedicamentos(list);
    }

    // Cambia el estado de una toma concreta (TOMADA, PENDIENTE u OMITIDA)
    public void updateEstado(String id, String nuevoEstado) {
        List<Medicamento> list = getMedicamentos();
        for (Medicamento med : list) {
            if (med.getId().equals(id)) {
                med.setEstado(nuevoEstado);
                break;
            }
        }
        saveMedicamentos(list);
    }
    // Modifica los datos de un medicamento existente buscando por su ID
    public void updateMedicamento(Medicamento actualizado) {
        List<Medicamento> list = getMedicamentos();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(actualizado.getId())) {
                list.set(i, actualizado);
                break;
            }
        }
        saveMedicamentos(list);
    }

    // Elimina una toma concreta del listado usando su ID
    public void deleteMedicamento(String id) {
        List<Medicamento> list = getMedicamentos();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(id)) {
                list.remove(i);
                break;
            }
        }
        saveMedicamentos(list);
    }

    // Busca y devuelve el siguiente medicamento pendiente de tomar
    public Medicamento getProximaDosis() {
        List<Medicamento> list = getMedicamentos();
        for (Medicamento med : list) {
            if (Medicamento.ESTADO_PENDIENTE.equals(med.getEstado())) {
                return med;
            }
        }
        return list.isEmpty() ? null : list.get(0);
    }

    // Calcula cuántas tomas se han completado frente al total del día
    public int[] getDailySummary() {
        List<Medicamento> list = getMedicamentos();
        int total = list.size();
        int tomadas = 0;
        for (Medicamento med : list) {
            if (Medicamento.ESTADO_TOMADA.equals(med.getEstado())) {
                tomadas++;
            }
        }
        return new int[]{tomadas, total};
    }

    // Calcula el porcentaje entero de cumplimiento diario
    public int getAdherencePercentage() {
        int[] summary = getDailySummary();
        int tomadas = summary[0];
        int total = summary[1];
        if (total == 0) return 0;
        return (int) Math.round(((double) tomadas / total) * 100);
    }

    // Mantiene la toma en estado pendiente cuando el usuario decide posponerla
    public void postponeMedicamento(String id, int minutes) {
        List<Medicamento> list = getMedicamentos();
        for (Medicamento med : list) {
            if (med.getId().equals(id)) {
                med.setEstado(Medicamento.ESTADO_PENDIENTE);
                break;
            }
        }
        saveMedicamentos(list);
    }
}