package com.example.gestor_salud_adra.ui.patient;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestor_salud_adra.R;
import com.example.gestor_salud_adra.data.AdraRepository;
import com.example.gestor_salud_adra.model.Medicamento;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TreatmentCalendarActivity extends AppCompatActivity {

    private AdraRepository adraRepository;
    private LinearLayout treatmentListContainer;
    private TextView calendarEmptyView, calendarMonthView, calendarDateView;
    private TextView dayL, dayM, dayX, dayJ, dayV, dayS, dayD;
    private final Calendar displayedMonth = Calendar.getInstance();
    private String selectedDayOfWeek = "L";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_treatment_calendar);

        adraRepository = AdraRepository.getInstance(this);

        treatmentListContainer = findViewById(R.id.treatment_list);
        calendarEmptyView = findViewById(R.id.calendar_empty);
        calendarMonthView = findViewById(R.id.calendar_month);
        calendarDateView = findViewById(R.id.calendar_date);

        dayL = findViewById(R.id.day_l);
        dayM = findViewById(R.id.day_m);
        dayX = findViewById(R.id.day_x);
        dayJ = findViewById(R.id.day_j);
        dayV = findViewById(R.id.day_v);
        dayS = findViewById(R.id.day_s);
        dayD = findViewById(R.id.day_d);

        setupUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderTreatments();
    }

    private void setupUI() {
        findViewById(R.id.back_home_button).setOnClickListener(v -> finish());
        findViewById(R.id.add_treatment_calendar_button).setOnClickListener(v ->
                startActivity(new Intent(this, AddMedicationActivity.class))
        );

        findViewById(R.id.previous_month_button).setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, -1);
            updateCalendarHeader();
        });

        findViewById(R.id.next_month_button).setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, 1);
            updateCalendarHeader();
        });

        setupDayClickListeners();

        updateCalendarHeader();
        renderTreatments();
    }

    private void setupDayClickListeners() {
        TextView[] days = {dayL, dayM, dayX, dayJ, dayV, dayS, dayD};
        String[] dayCodes = {"L", "M", "X", "J", "V", "S", "D"};

        for (int i = 0; i < days.length; i++) {
            final String code = dayCodes[i];
            final TextView tv = days[i];
            tv.setOnClickListener(v -> {
                selectedDayOfWeek = code;
                for (TextView d : days) {
                    d.setBackgroundColor(Color.TRANSPARENT);
                    d.setTextColor(getColor(R.color.ios_gray_text));
                    d.setTypeface(null, Typeface.NORMAL);
                }
                tv.setBackgroundResource(R.drawable.ios_segment_selected);
                tv.setTextColor(getColor(R.color.ios_blue_primary));
                tv.setTypeface(null, Typeface.BOLD);
                renderTreatments();
            });
        }
    }

    private void updateCalendarHeader() {
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy", new Locale("es", "ES"));
        String month = monthFormat.format(displayedMonth.getTime());
        month = month.substring(0, 1).toUpperCase(new Locale("es", "ES")) + month.substring(1);
        calendarMonthView.setText(month);

        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE, d 'de' MMMM", new Locale("es", "ES"));
        calendarDateView.setText(dayFormat.format(displayedMonth.getTime()));
    }

    private void renderTreatments() {
        treatmentListContainer.removeAllViews();
        List<Medicamento> allItems = adraRepository.getMedicamentos();
        List<Medicamento> items = new ArrayList<>();
        for (Medicamento med : allItems) {
            if (selectedDayOfWeek.equals(med.getDiaSemana()) || med.getDiaSemana() == null || med.getDiaSemana().isEmpty() || med.getDiaSemana().contains(selectedDayOfWeek)) {
                items.add(med);
            }
        }
        if (items.isEmpty() && selectedDayOfWeek.equals("L")) {
            items = allItems;
        }

        calendarEmptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        for (Medicamento med : items) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(12);
            card.setLayoutParams(cardParams);
            card.setRadius(dp(24));
            card.setCardElevation(dp(1));
            card.setCardBackgroundColor(getColor(R.color.ios_card_white));
            card.setStrokeColor(getColor(R.color.ios_card_border));
            card.setStrokeWidth(dp(1));

            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(20), dp(20), dp(20), dp(20));

            TextView title = new TextView(this);
            title.setText(med.getHoraToma() + " - " + med.getNombre() + " (" + med.getDosis() + ")");
            title.setTextColor(getColor(R.color.ios_navy_text));
            title.setTextSize(18);
            title.setTypeface(null, Typeface.BOLD);

            TextView details = new TextView(this);
            String statusText = med.getEstado();
            if (Medicamento.ESTADO_TOMADA.equals(med.getEstado())) {
                statusText = "✓ TOMADA";
            } else if (Medicamento.ESTADO_PENDIENTE.equals(med.getEstado())) {
                statusText = "⏳ PENDIENTE";
            } else if (Medicamento.ESTADO_OMITIDA.equals(med.getEstado())) {
                statusText = "✕ OMITIDA";
            }
            details.setText("Estado: " + statusText + " • " + med.getFormaFarmaceutica());
            details.setTextColor(getColor(R.color.ios_gray_text));
            details.setTextSize(16);

            content.addView(title);
            content.addView(details);
            card.addView(content);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, MedicationAlarmActivity.class);
                intent.putExtra("MEDICAMENTO_ID", med.getId());
                startActivity(intent);
            });

            treatmentListContainer.addView(card);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
