package com.example.gestor_salud_adra.ui.caregiver;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestor_salud_adra.R;
import com.example.gestor_salud_adra.data.AdraRepository;
import com.example.gestor_salud_adra.data.SessionManager;
import com.example.gestor_salud_adra.ui.auth.MainActivity;
import com.google.android.material.textfield.TextInputLayout;

public class CaregiverHomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private AdraRepository adraRepository;
    private TextInputLayout linkInputLayout;
    private EditText linkInputEdit;
    private TextView dailyStatusTextView, missedAlertTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_caregiver_home);

        sessionManager = new SessionManager(this);
        adraRepository = AdraRepository.getInstance(this);

        linkInputLayout = findViewById(R.id.link_patient_input_layout);
        linkInputEdit = findViewById(R.id.link_patient_input);
        dailyStatusTextView = findViewById(R.id.daily_status_text);
        missedAlertTextView = findViewById(R.id.missed_alert_text);

        setupUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void updateStatus() {
        int[] summary = adraRepository.getDailySummary();
        int percent = adraRepository.getAdherencePercentage();
        dailyStatusTextView.setText("Antonio José Caballero (ADRA-7492): " + summary[0] + " de " + summary[1] + " tomas hechas (" + percent + "%)");
        missedAlertTextView.setText("Paciente Antonio José Caballero - Sin incidencias graves");
    }

    private void setupUI() {
        updateStatus();

        findViewById(R.id.caregiver_back_button).setOnClickListener(v -> finish());

        findViewById(R.id.link_patient_button).setOnClickListener(v -> {
            String code = linkInputEdit.getText() == null ? "" : linkInputEdit.getText().toString().trim();
            linkInputLayout.setError(code.isEmpty() ? getString(R.string.required_error) : null);
            if (!code.isEmpty()) {
                Toast.makeText(this, R.string.patient_linked_success, Toast.LENGTH_LONG).show();
                linkInputEdit.setText("");
            }
        });

        findViewById(R.id.call_patient_button).setOnClickListener(v -> {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:600123456"));
            try {
                startActivity(dialIntent);
            } catch (Exception e) {
                Toast.makeText(this, "No se pudo abrir el marcador telefónico.", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.caregiver_logout_button).setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
