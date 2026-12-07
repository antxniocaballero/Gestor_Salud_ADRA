package com.example.gestor_salud_adra.ui.patient;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestor_salud_adra.R;
import com.example.gestor_salud_adra.data.AdraRepository;
import com.example.gestor_salud_adra.model.Medicamento;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

public class AddMedicationActivity extends AppCompatActivity {

    private AdraRepository adraRepository;
    private TextInputLayout nameLayout, doseLayout, weeksLayout;
    private EditText nameEdit, doseEdit, weeksEdit;
    private TextView timePickerButton;
    private TextView[] dayChips = new TextView[7];
    private boolean[] chipSelected = {true, true, true, true, true, true, true}; // L M X J V S D

    private String codigoNacional = "654321";
    private String formaFarmaceutica = "Comprimidos";
    private String prospectoResumen = "Prospecto CIMA verificado.";
    private String selectedTime = "09:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medication);

        adraRepository = AdraRepository.getInstance(this);

        if (getIntent().hasExtra("CODIGO_NACIONAL")) {
            codigoNacional = getIntent().getStringExtra("CODIGO_NACIONAL");
        }
        if (getIntent().hasExtra("NOMBRE")) {
            String name = getIntent().getStringExtra("NOMBRE");
            EditText nameInput = findViewById(R.id.input_name);
            nameInput.setText(name);
        }
        if (getIntent().hasExtra("FORMA")) {
            formaFarmaceutica = getIntent().getStringExtra("FORMA");
        }
        if (getIntent().hasExtra("PROSPECTO")) {
            prospectoResumen = getIntent().getStringExtra("PROSPECTO");
        }

        nameLayout = findViewById(R.id.input_name_layout);
        doseLayout = findViewById(R.id.input_dose_layout);
        weeksLayout = findViewById(R.id.input_weeks_layout);
        nameEdit = findViewById(R.id.input_name);
        doseEdit = findViewById(R.id.input_dose);
        weeksEdit = findViewById(R.id.input_weeks);
        timePickerButton = findViewById(R.id.time_picker_button);

        dayChips[0] = findViewById(R.id.chip_l);
        dayChips[1] = findViewById(R.id.chip_m);
        dayChips[2] = findViewById(R.id.chip_x);
        dayChips[3] = findViewById(R.id.chip_j);
        dayChips[4] = findViewById(R.id.chip_v);
        dayChips[5] = findViewById(R.id.chip_s);
        dayChips[6] = findViewById(R.id.chip_d);

        setupChips();
        setupListeners();
    }

    private void setupChips() {
        for (int i = 0; i < 7; i++) {
            final int index = i;
            dayChips[i].setOnClickListener(v -> {
                chipSelected[index] = !chipSelected[index];
                if (chipSelected[index]) {
                    dayChips[index].setBackgroundResource(R.drawable.ios_segment_selected);
                    dayChips[index].setTextColor(getResources().getColor(R.color.ios_blue_primary));
                } else {
                    dayChips[index].setBackgroundResource(android.R.color.transparent);
                    dayChips[index].setTextColor(getResources().getColor(R.color.ios_gray_text));
                }
            });
        }
    }

    private void setupListeners() {
        findViewById(R.id.add_med_back_button).setOnClickListener(v -> finish());

        timePickerButton.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);
            TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minuteOfHour) -> {
                selectedTime = String.format("%02d:%02d", hourOfDay, minuteOfHour);
                timePickerButton.setText(selectedTime);
            }, hour, minute, true);
            dialog.show();
        });

        findViewById(R.id.save_med_button).setOnClickListener(v -> {
            String name = nameEdit.getText() == null ? "" : nameEdit.getText().toString().trim();
            String dose = doseEdit.getText() == null ? "" : doseEdit.getText().toString().trim();

            nameLayout.setError(name.isEmpty() ? getString(R.string.required_error) : null);
            doseLayout.setError(dose.isEmpty() ? getString(R.string.required_error) : null);

            if (!name.isEmpty() && !dose.isEmpty()) {
                StringBuilder daysStr = new StringBuilder();
                String[] dayNames = {"L", "M", "X", "J", "V", "S", "D"};
                for (int i = 0; i < 7; i++) {
                    if (chipSelected[i]) {
                        if (daysStr.length() > 0) daysStr.append(",");
                        daysStr.append(dayNames[i]);
                    }
                }
                if (daysStr.length() == 0) daysStr.append("Todos");

                Medicamento med = new Medicamento(
                        String.valueOf(System.currentTimeMillis()),
                        codigoNacional,
                        name,
                        formaFarmaceutica,
                        prospectoResumen,
                        dose,
                        selectedTime,
                        24,
                        daysStr.toString(),
                        Medicamento.ESTADO_PENDIENTE
                );

                adraRepository.addMedicamento(med);
                scheduleAlarm(med);

                Toast.makeText(this, R.string.treatment_saved, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void scheduleAlarm(Medicamento med) {
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(this, MedicationAlarmActivity.class);
            intent.putExtra("MEDICAMENTO_NOMBRE", med.getNombre());
            intent.putExtra("MEDICAMENTO_HORA", med.getHoraToma());
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this,
                    (int) System.currentTimeMillis(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            String[] parts = med.getHoraToma().split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);

            if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            if (alarmManager != null) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
