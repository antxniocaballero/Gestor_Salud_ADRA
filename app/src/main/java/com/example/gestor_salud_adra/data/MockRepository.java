package com.example.gestor_salud_adra.data;

import android.content.Context;
import com.example.gestor_salud_adra.model.Medicamento;
import java.util.List;

// Clase puente que redirige las llamadas de compatibilidad hacia el repositorio principal
public class MockRepository {
    private final AdraRepository repository;

    // Inicializa la referencia a la instancia única de AdraRepository
    public MockRepository(Context context) {
        this.repository = AdraRepository.getInstance(context);
    }

    // Obtiene la lista actual de medicamentos guardados
    public List<Medicamento> getMedicamentos() {
        return repository.getMedicamentos();
    }

    // Guarda la lista completa de medicamentos en almacenamiento local
    public void saveMedicamentos(List<Medicamento> list) {
        repository.saveMedicamentos(list);
    }

    // Añade un nuevo medicamento al listado del paciente
    public void addMedicamento(Medicamento med) {
        repository.addMedicamento(med);
    }

    // Actualiza el estado de una toma específica
    public void updateEstado(String id, String estado) {
        repository.updateEstado(id, estado);
    }

    // Devuelve el siguiente medicamento pendiente de tomar
    public Medicamento getProximaDosis() {
        return repository.getProximaDosis();
    }

    // Devuelve el resumen de tomas completadas frente al total del día
    public int[] getDailySummary() {
        return repository.getDailySummary();
    }
}
