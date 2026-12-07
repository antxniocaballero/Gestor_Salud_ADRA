package com.example.gestor_salud_adra;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS = "adra_patient";
    private static final String TREATMENTS = "treatments";
    private String email = "";
    private final Calendar displayedMonth = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showLogin();
    }

    private void showLogin() {
        setContentView(R.layout.activity_main);
        findViewById(R.id.login_button).setOnClickListener(v -> {
            TextInputLayout emailLayout = findViewById(R.id.email_input_layout);
            TextInputLayout passwordLayout = findViewById(R.id.password_input_layout);
            EditText emailField = findViewById(R.id.email_input);
            EditText passwordField = findViewById(R.id.password_input);
            String enteredEmail = emailField.getText() == null ? "" : emailField.getText().toString().trim();
            String password = passwordField.getText() == null ? "" : passwordField.getText().toString();
            emailLayout.setError(null);
            passwordLayout.setError(null);
            boolean valid = true;
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(enteredEmail).matches()) {
                emailLayout.setError(getString(R.string.email_error));
                valid = false;
            }
            if (password.length() < 6) {
                passwordLayout.setError(getString(R.string.password_error));
                valid = false;
            }
            if (valid) {
                email = enteredEmail;
                showHome();
            }
        });
        findViewById(R.id.create_account_button).setOnClickListener(v ->
                Toast.makeText(this, R.string.registration_not_configured, Toast.LENGTH_LONG).show());
    }

    private void showHome() {
        setContentView(R.layout.activity_patient_home);
        TextView greeting = findViewById(R.id.home_greeting);
        if (greeting != null && !email.isEmpty()) greeting.setText(getString(R.string.home_greeting_user, email));
        updateNextDose();
        findViewById(R.id.open_calendar_button).setOnClickListener(v -> showCalendar());
        findViewById(R.id.add_treatment_home_button).setOnClickListener(v -> showAddTreatmentDialog());
        findViewById(R.id.scan_medicine_button).setOnClickListener(v -> showManualScanFallback());
        findViewById(R.id.statistics_button).setOnClickListener(v -> showStatistics());
        findViewById(R.id.link_code_button).setOnClickListener(v -> showLinkCode());
        findViewById(R.id.logout_button).setOnClickListener(v -> showLogin());
    }

    private void showCalendar() {
        setContentView(R.layout.activity_treatment_calendar);
        updateCalendarHeader();
        renderTreatments();
        findViewById(R.id.back_home_button).setOnClickListener(v -> showHome());
        findViewById(R.id.add_treatment_calendar_button).setOnClickListener(v -> showAddTreatmentDialog());
        findViewById(R.id.previous_month_button).setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, -1);
            updateCalendarHeader();
        });
        findViewById(R.id.next_month_button).setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, 1);
            updateCalendarHeader();
        });
    }

    private void updateCalendarHeader() {
        java.text.SimpleDateFormat monthFormat = new java.text.SimpleDateFormat("MMMM yyyy", new Locale("es", "ES"));
        String month = monthFormat.format(displayedMonth.getTime());
        month = month.substring(0, 1).toUpperCase(new Locale("es", "ES")) + month.substring(1);
        ((TextView) findViewById(R.id.calendar_month)).setText(month);
        java.text.SimpleDateFormat dayFormat = new java.text.SimpleDateFormat("EEEE, d 'de' MMMM", new Locale("es", "ES"));
        ((TextView) findViewById(R.id.calendar_date)).setText(dayFormat.format(displayedMonth.getTime()));
    }

    private void showStatistics() {
        new AlertDialog.Builder(this).setTitle(R.string.statistics_action)
                .setMessage(getString(R.string.stats_summary, getTreatments().size()))
                .setPositiveButton(android.R.string.ok, null).show();
    }

    private void showLinkCode() {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String code = prefs.getString("link_code", null);
        if (code == null) {
            code = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
            prefs.edit().putString("link_code", code).apply();
        }
        new AlertDialog.Builder(this).setTitle(R.string.link_code_title)
                .setMessage(getString(R.string.link_code_message, code))
                .setPositiveButton(android.R.string.ok, null).show();
    }

    private void showManualScanFallback() {
        new AlertDialog.Builder(this).setTitle(R.string.barcode_title)
                .setMessage(R.string.barcode_message)
                .setNegativeButton(R.string.cancel_action, null)
                .setPositiveButton(R.string.add_treatment_action, (dialog, which) -> showAddTreatmentDialog())
                .show();
    }

    private List<String> getTreatments() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(TREATMENTS, null);
        if (set == null) {
            Set<String> initial = new HashSet<>();
            initial.add("08:00|Enalapril|5mg (1 comprimido)");
            initial.add("14:00|Paracetamol|1g (1 comprimido)");
            initial.add("22:00|Omeprazol|20mg (1 comprimido)");
            prefs.edit().putStringSet(TREATMENTS, initial).apply();
            set = initial;
        }
        List<String> items = new ArrayList<>(set);
        Collections.sort(items);
        return items;
    }

    private void saveTreatment(String name, String dose, String time) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(TREATMENTS, new HashSet<>());
        List<String> items = new ArrayList<>(set);
        items.add(time + "|" + name + "|" + dose);
        Collections.sort(items);
        prefs.edit().putStringSet(TREATMENTS, new HashSet<>(items)).apply();
        if (findViewById(R.id.treatment_list) != null) renderTreatments();
        else updateNextDose();
    }

    private void renderTreatments() {
        LinearLayout list = findViewById(R.id.treatment_list);
        TextView empty = findViewById(R.id.calendar_empty);
        list.removeAllViews();
        List<String> items = getTreatments();
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        for (String item : items) {
            String[] parts = item.split("\\|", 3);
            if (parts.length != 3) continue;
            com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(12);
            card.setLayoutParams(cardParams);
            card.setRadius(dp(16));
            card.setCardElevation(dp(2));
            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(16), dp(16), dp(16), dp(16));
            TextView title = new TextView(this);
            title.setText(parts[0] + " - " + parts[1] + " " + parts[2]);
            title.setTextColor(getColor(R.color.adra_navy));
            title.setTextSize(18);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView details = new TextView(this);
            details.setText(getString(R.string.treatment_details, parts[0], parts[2]));
            details.setTextColor(getColor(R.color.adra_text_secondary));
            details.setTextSize(16);
            content.addView(title);
            content.addView(details);
            card.addView(content);
            list.addView(card);
        }
    }

    private void updateNextDose() {
        TextView name = findViewById(R.id.next_dose_name);
        TextView time = findViewById(R.id.next_dose_time);
        if (name == null || time == null) return;
        List<String> items = getTreatments();
        if (items.isEmpty()) {
            name.setText(R.string.empty_dose);
            time.setText(R.string.empty_dose_hint);
        } else {
            String[] parts = items.get(0).split("\\|", 3);
            if (parts.length == 3) {
                name.setText(parts[1]);
                time.setText(getString(R.string.next_dose_at, parts[0], parts[2]));
            }
        }
    }

    private void showAddTreatmentDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(24);
        form.setPadding(padding, dp(8), padding, 0);
        TextInputLayout nameLayout = inputLayout(getString(R.string.medicine_name_hint));
        EditText name = new EditText(this);
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        nameLayout.addView(name);
        TextInputLayout doseLayout = inputLayout(getString(R.string.dose_hint));
        EditText dose = new EditText(this);
        dose.setInputType(InputType.TYPE_CLASS_TEXT);
        doseLayout.addView(dose);
        TextInputLayout timeLayout = inputLayout(getString(R.string.time_hint));
        EditText time = new EditText(this);
        time.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME);
        time.setHint("08:00");
        timeLayout.addView(time);
        form.addView(nameLayout);
        form.addView(doseLayout);
        form.addView(timeLayout);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.add_treatment_title)
                .setView(form)
                .setNegativeButton(R.string.cancel_action, null)
                .setPositiveButton(R.string.save_action, null)
                .create();
        dialog.setOnShowListener(unused -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String medicine = name.getText() == null ? "" : name.getText().toString().trim();
            String amount = dose.getText() == null ? "" : dose.getText().toString().trim();
            String hour = time.getText() == null ? "" : time.getText().toString().trim();
            nameLayout.setError(medicine.isEmpty() ? getString(R.string.required_error) : null);
            doseLayout.setError(amount.isEmpty() ? getString(R.string.required_error) : null);
            timeLayout.setError(hour.matches("([01]?[0-9]|2[0-3]):[0-5][0-9]") ? null : getString(R.string.time_error));
            if (!medicine.isEmpty() && !amount.isEmpty() && hour.matches("([01]?[0-9]|2[0-3]):[0-5][0-9]")) {
                saveTreatment(medicine, amount, hour);
                dialog.dismiss();
                Toast.makeText(this, R.string.treatment_saved, Toast.LENGTH_SHORT).show();
            }
        }));
        dialog.show();
    }

    private TextInputLayout inputLayout(String hint) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(hint);
        layout.setErrorEnabled(true);
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        layout.setLayoutParams(params);
        return layout;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}




