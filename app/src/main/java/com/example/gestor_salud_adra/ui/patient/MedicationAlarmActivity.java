package com.example.gestor_salud_adra.ui.patient;

import android.content.Context;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestor_salud_adra.R;
import com.example.gestor_salud_adra.data.AdraRepository;
import com.example.gestor_salud_adra.model.Medicamento;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Pantalla de alarma sonora y vibrante para confirmar o posponer una toma
public class MedicationAlarmActivity extends AppCompatActivity {

    private AdraRepository adraRepository;
    private String medicamentoId;
    private TextView medicineNameView, medicineTimeView, giantClockView;
    private Ringtone ringtone;
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medication_alarm);

        adraRepository = AdraRepository.getInstance(this);
        medicamentoId = getIntent().getStringExtra("MEDICAMENTO_ID");

        medicineNameView = findViewById(R.id.alarm_medicine_name);
        medicineTimeView = findViewById(R.id.alarm_medicine_time);
        giantClockView = findViewById(R.id.alarm_giant_clock);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        if (giantClockView != null) {
            giantClockView.setText(sdf.format(new Date()));
        }

        loadAlarmData();
        setupListeners();
        startAlarmSoundAndVibration();
    }

    // Inicia el sonido de alarma del sistema y la vibración intermitente
    private void startAlarmSoundAndVibration() {
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            ringtone = RingtoneManager.getRingtone(getApplicationContext(), alarmUri);
            if (ringtone != null) {
                ringtone.play();
            }

            vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                long[] pattern = {0, 1000, 1000};
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
                } else {
                    vibrator.vibrate(pattern, 0);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Detiene por completo el sonido y la vibración de la alarma
    private void stopAlarmSoundAndVibration() {
        try {
            if (ringtone != null && ringtone.isPlaying()) {
                ringtone.stop();
            }
            if (vibrator != null) {
                vibrator.cancel();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAlarmSoundAndVibration();
    }

    // Carga los datos de la toma que disparó la alarma sin inventar datos si no hay
    private void loadAlarmData() {
        if (medicamentoId != null) {
            List<Medicamento> list = adraRepository.getMedicamentos();
            for (Medicamento med : list) {
                if (med.getId().equals(medicamentoId)) {
                    medicineNameView.setText(med.getNombre() + " " + med.getDosis());
                    medicineTimeView.setText(med.getHoraToma() + " - Dosis programada");
                    return;
                }
            }
        }
        Medicamento next = adraRepository.getProximaDosis();
        if (next != null) {
            medicamentoId = next.getId();
            medicineNameView.setText(next.getNombre() + " " + next.getDosis());
            medicineTimeView.setText(next.getHoraToma() + " - Dosis programada");
        } else {
            medicineNameView.setText("Sin medicación pendiente");
            medicineTimeView.setText("No hay tomas activas en este momento");
        }
    }

    // Configura las acciones de confirmar, posponer, omitir o cancelar la alarma
    private void setupListeners() {
        findViewById(R.id.alarm_cancel_button).setOnClickListener(v -> {
            stopAlarmSoundAndVibration();
            finish();
        });

        findViewById(R.id.alarm_taken_button).setOnClickListener(v -> {
            stopAlarmSoundAndVibration();
            if (medicamentoId != null) {
                adraRepository.updateEstado(medicamentoId, Medicamento.ESTADO_TOMADA);
            } else {
                List<Medicamento> list = adraRepository.getMedicamentos();
                for (Medicamento med : list) {
                    if (Medicamento.ESTADO_PENDIENTE.equals(med.getEstado())) {
                        adraRepository.updateEstado(med.getId(), Medicamento.ESTADO_TOMADA);
                        break;
                    }
                }
            }
            Toast.makeText(this, R.string.treatment_marked_taken, Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.alarm_snooze_button).setOnClickListener(v -> {
            stopAlarmSoundAndVibration();
            if (medicamentoId != null) {
                adraRepository.postponeMedicamento(medicamentoId, 10);
            }
            Toast.makeText(this, R.string.treatment_marked_snoozed, Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.alarm_omitted_button).setOnClickListener(v -> {
            stopAlarmSoundAndVibration();
            if (medicamentoId != null) {
                adraRepository.updateEstado(medicamentoId, Medicamento.ESTADO_OMITIDA);
            }
            Toast.makeText(this, R.string.treatment_marked_omitted, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}