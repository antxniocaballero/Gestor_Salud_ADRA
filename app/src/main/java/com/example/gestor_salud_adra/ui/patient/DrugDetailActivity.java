package com.example.gestor_salud_adra.ui.patient;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestor_salud_adra.R;
import com.example.gestor_salud_adra.data.AdraRepository;
import com.example.gestor_salud_adra.data.CimaApiClient;
import com.example.gestor_salud_adra.model.Medicamento;
import com.google.android.material.textfield.TextInputLayout;

// Pantalla de detalle que muestra la ficha oficial recuperada desde CIMA
public class DrugDetailActivity extends AppCompatActivity {

    private AdraRepository adraRepository;
    private CimaApiClient cimaApiClient;
    private String codigoNacional = "";
    private TextView nameView, cnView, formView, summaryView;
    private TextInputLayout freqLayout;
    private EditText freqEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drug_detail);

        adraRepository = AdraRepository.getInstance(this);
        cimaApiClient = new CimaApiClient();

        if (getIntent().hasExtra("CODIGO_NACIONAL")) {
            codigoNacional = getIntent().getStringExtra("CODIGO_NACIONAL");
        }

        nameView = findViewById(R.id.detail_name);
        cnView = findViewById(R.id.detail_cn);
        formView = findViewById(R.id.detail_form);
        summaryView = findViewById(R.id.detail_summary);
        freqLayout = findViewById(R.id.freq_input_layout);
        freqEdit = findViewById(R.id.freq_input);

        loadCimaDetails();
        setupListeners();
    }

    // Consulta en tiempo real los datos del Código Nacional en la API de CIMA
    private void loadCimaDetails() {
        cnView.setText("Código Nacional: " + codigoNacional);
        if (codigoNacional == null || codigoNacional.isEmpty()) {
            nameView.setText("Sin código nacional");
            formView.setText("Forma Farmacéutica: No disponible");
            summaryView.setText("Introduce un código válido para consultar CIMA");
            return;
        }

        cimaApiClient.fetchMedicamentoByCn(codigoNacional, new CimaApiClient.CimaCallback() {
            @Override
            public void onSuccess(Medicamento med) {
                nameView.setText(med.getNombre());
                formView.setText("Forma Farmacéutica: " + med.getFormaFarmaceutica());
                summaryView.setText(med.getProspectoResumen());
            }

            @Override
            public void onError(String error) {
                nameView.setText("Medicamento no encontrado");
                formView.setText("Forma Farmacéutica: Sin datos");
                summaryView.setText(error);
            }
        });
    }

    // Configura los botones de volver y confirmar el alta en la pauta del paciente
    private void setupListeners() {
        findViewById(R.id.drug_detail_back_button).setOnClickListener(v -> finish());

        findViewById(R.id.confirm_add_drug_button).setOnClickListener(v -> {
            String freqStr = freqEdit.getText() == null ? "24" : freqEdit.getText().toString().trim();
            freqLayout.setError(freqStr.isEmpty() ? getString(R.string.required_error) : null);

            if (!freqStr.isEmpty()) {
                int freq = 24;
                try {
                    freq = Integer.parseInt(freqStr);
                } catch (NumberFormatException ignored) {
                }

                String medName = nameView.getText().toString();
                Medicamento med = new Medicamento(
                        String.valueOf(System.currentTimeMillis()),
                        codigoNacional,
                        medName,
                        formView.getText().toString(),
                        summaryView.getText().toString(),
                        "1 unidad",
                        "09:00",
                        freq,
                        "L",
                        Medicamento.ESTADO_PENDIENTE
                );
                adraRepository.addMedicamento(med);
                Toast.makeText(this, R.string.treatment_saved, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}