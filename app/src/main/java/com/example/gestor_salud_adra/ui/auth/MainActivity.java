package com.example.gestor_salud_adra.ui.auth;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.gestor_salud_adra.R;
import com.example.gestor_salud_adra.data.SessionManager;
import com.example.gestor_salud_adra.ui.caregiver.CaregiverHomeActivity;
import com.example.gestor_salud_adra.ui.patient.PatientHomeActivity;
import com.google.android.material.textfield.TextInputLayout;

// Pantalla de inicio de sesión con validación de campos y selección de rol
public class MainActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private EditText emailField, passwordField;
    private ProgressBar progressBar;
    private TextView segPatient, segCaregiver;
    private SessionManager sessionManager;
    private String selectedRole = "PACIENTE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // Si ya existe una sesión activa, redirige directamente a su panel
        if (sessionManager.isLoggedIn()) {
            navigateBasedOnRole(sessionManager.getRole());
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        emailLayout = findViewById(R.id.email_input_layout);
        passwordLayout = findViewById(R.id.password_input_layout);
        emailField = findViewById(R.id.email_input);
        passwordField = findViewById(R.id.password_input);
        progressBar = findViewById(R.id.login_progress);
        segPatient = findViewById(R.id.seg_patient);
        segCaregiver = findViewById(R.id.seg_caregiver);

        setupSegmentedControl();

        findViewById(R.id.login_button).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.create_account_button).setOnClickListener(v ->
                Toast.makeText(this, R.string.registration_not_configured, Toast.LENGTH_LONG).show()
        );
    }

    // Configura el selector estilo iOS para alternar entre Paciente y Cuidador
    private void setupSegmentedControl() {
        segPatient.setOnClickListener(v -> {
            selectedRole = "PACIENTE";
            segPatient.setBackgroundResource(R.drawable.ios_segment_selected);
            segPatient.setTextColor(ContextCompat.getColor(this, R.color.ios_blue_primary));
            segPatient.setTypeface(null, Typeface.BOLD);

            segCaregiver.setBackgroundColor(Color.TRANSPARENT);
            segCaregiver.setTextColor(ContextCompat.getColor(this, R.color.ios_gray_text));
            segCaregiver.setTypeface(null, Typeface.NORMAL);
        });

        segCaregiver.setOnClickListener(v -> {
            selectedRole = "CUIDADOR";
            segCaregiver.setBackgroundResource(R.drawable.ios_segment_selected);
            segCaregiver.setTextColor(ContextCompat.getColor(this, R.color.ios_blue_primary));
            segCaregiver.setTypeface(null, Typeface.BOLD);

            segPatient.setBackgroundColor(Color.TRANSPARENT);
            segPatient.setTextColor(ContextCompat.getColor(this, R.color.ios_gray_text));
            segPatient.setTypeface(null, Typeface.NORMAL);
        });
    }

    // Valida formato de correo y longitud de contraseña antes de iniciar sesión
    private void attemptLogin() {
        String email = emailField.getText() == null ? "" : emailField.getText().toString().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText().toString();

        emailLayout.setError(null);
        passwordLayout.setError(null);

        boolean valid = true;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.email_error));
            valid = false;
        }
        if (password.length() < 4) {
            passwordLayout.setError(getString(R.string.password_error));
            valid = false;
        }

        if (valid) {
            progressBar.setVisibility(View.VISIBLE);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                progressBar.setVisibility(View.GONE);
                sessionManager.createLoginSession(email, selectedRole, "Antonio José Caballero", "ADRA-7492");
                navigateBasedOnRole(selectedRole);
                finish();
            }, 600);
        }
    }

    // Abre la pantalla principal correspondiente al rol elegido
    private void navigateBasedOnRole(String role) {
        Intent intent;
        if ("CUIDADOR".equals(role)) {
            intent = new Intent(this, CaregiverHomeActivity.class);
        } else {
            intent = new Intent(this, PatientHomeActivity.class);
        }
        startActivity(intent);
    }
}