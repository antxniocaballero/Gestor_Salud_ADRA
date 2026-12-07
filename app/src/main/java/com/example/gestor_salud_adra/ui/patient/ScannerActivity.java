package com.example.gestor_salud_adra.ui.patient;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestor_salud_adra.R;
import com.example.gestor_salud_adra.data.CimaApiClient;
import com.example.gestor_salud_adra.model.Medicamento;
import com.google.android.material.textfield.TextInputLayout;

// Pantalla de escáner y búsqueda oficial por Código Nacional en la API de CIMA
public class ScannerActivity extends AppCompatActivity {

    private TextInputLayout manualCnLayout;
    private EditText manualCnEdit;
    private CimaApiClient cimaApiClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        cimaApiClient = new CimaApiClient();
        manualCnLayout = findViewById(R.id.manual_cn_input_layout);
        manualCnEdit = findViewById(R.id.manual_cn_input);

        findViewById(R.id.scanner_back_button).setOnClickListener(v -> finish());

        // Consulta un Código Nacional real en CIMA o abre el alta manual si se pulsa escanear
        findViewById(R.id.simulate_scan_button).setOnClickListener(v -> {
            String cn = manualCnEdit.getText() == null ? "" : manualCnEdit.getText().toString().trim();
            if (cn.isEmpty()) {
                Toast.makeText(this, "Introduce un Código Nacional de la caja para consultar CIMA", Toast.LENGTH_SHORT).show();
            } else {
                consultarCimaYContinuar(cn);
            }
        });

        // Busca el Código Nacional introducido en la API oficial de CIMA
        findViewById(R.id.search_cima_button).setOnClickListener(v -> {
            String cn = manualCnEdit.getText() == null ? "" : manualCnEdit.getText().toString().trim();
            manualCnLayout.setError(cn.isEmpty() ? getString(R.string.required_error) : null);
            if (!cn.isEmpty()) {
                consultarCimaYContinuar(cn);
            }
        });
    }

    // Llama en segundo plano a CIMA y pasa los datos reales obtenidos al formulario
    private void consultarCimaYContinuar(String cn) {
        Toast.makeText(this, "Consultando base de datos CIMA", Toast.LENGTH_SHORT).show();
        cimaApiClient.fetchMedicamentoByCn(cn, new CimaApiClient.CimaCallback() {
            @Override
            public void onSuccess(Medicamento medicamento) {
                openAddMedication(
                        medicamento.getCodigoNacional(),
                        medicamento.getNombre(),
                        medicamento.getFormaFarmaceutica(),
                        medicamento.getProspectoResumen()
                );
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ScannerActivity.this, error, Toast.LENGTH_LONG).show();
                openAddMedication(cn, "", "Comprimidos", "");
            }
        });
    }

    // Abre la pantalla de registrar toma precargando solo los datos oficiales de CIMA
    private void openAddMedication(String codigoNacional, String nombre, String forma, String prospecto) {
        Intent intent = new Intent(this, AddMedicationActivity.class);
        intent.putExtra("EXTRA_CN", codigoNacional);
        intent.putExtra("EXTRA_NAME", nombre);
        intent.putExtra("EXTRA_FORM", forma);
        intent.putExtra("EXTRA_SUMMARY", prospecto);
        startActivity(intent);
        finish();
    }
}
