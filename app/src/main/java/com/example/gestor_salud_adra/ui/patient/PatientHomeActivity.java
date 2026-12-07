package com.example.gestor_salud_adra.ui.patient;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gestor_salud_adra.R;
import com.example.gestor_salud_adra.data.AdraRepository;
import com.example.gestor_salud_adra.data.SessionManager;
import com.example.gestor_salud_adra.model.Medicamento;
import com.example.gestor_salud_adra.ui.auth.MainActivity;
import com.example.gestor_salud_adra.ui.caregiver.CaregiverHomeActivity;
import com.google.android.material.button.MaterialButton;

// Panel principal del paciente que arranca limpio y muestra el progreso diario
public class PatientHomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private AdraRepository adraRepository;
    private TextView greetingTextView, nextDoseNameTextView, nextDoseTimeTextView, adherencePercentText, linkCodeBadge;
    private ProgressBar adherenceProgressBar;
    private MaterialButton registerTomaButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_home);

        sessionManager = new SessionManager(this);
        adraRepository = AdraRepository.getInstance(this);

        greetingTextView = findViewById(R.id.home_greeting);
        nextDoseNameTextView = findViewById(R.id.next_dose_name);
        nextDoseTimeTextView = findViewById(R.id.next_dose_time);
        adherencePercentText = findViewById(R.id.adherence_percent_text);
        linkCodeBadge = findViewById(R.id.link_code_badge);
        adherenceProgressBar = findViewById(R.id.adherence_progress_bar);
        registerTomaButton = findViewById(R.id.register_toma_button);

        setupUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresca la adherencia y la próxima toma cada vez que vuelve a esta pantalla
        updateDashboard();
    }

    // Configura saludo, copia de código y navegación de todos los botones
    private void setupUI() {
        if (sessionManager.getUser() != null) {
            greetingTextView.setText("Hola, " + sessionManager.getUser().getNombre());
        }

        String linkCode = sessionManager.getLinkCode();
        linkCodeBadge.setText(linkCode);
        linkCodeBadge.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("ADRA Link Code", linkCode);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, R.string.code_copied, Toast.LENGTH_SHORT).show();
        });

        registerTomaButton.setOnClickListener(v ->
                startActivity(new Intent(this, AddMedicationActivity.class))
        );

        findViewById(R.id.open_calendar_button).setOnClickListener(v ->
                startActivity(new Intent(this, TreatmentCalendarActivity.class))
        );

        findViewById(R.id.scan_medicine_button).setOnClickListener(v ->
                startActivity(new Intent(this, ScannerActivity.class))
        );

        findViewById(R.id.switch_caregiver_button).setOnClickListener(v ->
                startActivity(new Intent(this, CaregiverHomeActivity.class))
        );

        findViewById(R.id.statistics_button).setOnClickListener(v -> showStatistics());

        findViewById(R.id.logout_button).setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        updateDashboard();
    }

    // Actualiza la tarjeta de próxima toma y la barra de porcentaje (0% si está vacío)
    private void updateDashboard() {
        Medicamento next = adraRepository.getProximaDosis();
        if (next == null) {
            nextDoseNameTextView.setText("No tienes tratamientos registrados");
            nextDoseTimeTextView.setText("Pulsa en Registrar toma para añadir tu medicación");
        } else {
            nextDoseNameTextView.setText(next.getNombre() + " - " + next.getDosis());
            nextDoseTimeTextView.setText("Hoy · " + next.getHoraToma() + " · " + next.getEstado());
        }

        int[] summary = adraRepository.getDailySummary();
        int taken = summary[0];
        int total = summary[1];
        int percent = adraRepository.getAdherencePercentage();

        adherencePercentText.setText(percent + "% (" + taken + "/" + total + ")");
        adherenceProgressBar.setProgress(percent);
    }

    // Muestra un cuadro de diálogo con el resumen de cumplimiento diario
    private void showStatistics() {
        int percent = adraRepository.getAdherencePercentage();
        int[] summary = adraRepository.getDailySummary();
        new AlertDialog.Builder(this)
                .setTitle(R.string.statistics_action)
                .setMessage(getString(R.string.stats_summary, percent, summary[0], summary[1]))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}