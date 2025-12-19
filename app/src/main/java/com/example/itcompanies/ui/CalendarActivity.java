package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.widget.CalendarView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.itcompanies.R;

import java.util.Calendar;

public class CalendarActivity extends AppCompatActivity {
    CalendarView calendarView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        calendarView = findViewById(R.id.calendarView);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            // Créer la date sélectionnée
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, dayOfMonth);
            calendar.set(Calendar.HOUR_OF_DAY, 14); // Définir l'heure à 14:00
            calendar.set(Calendar.MINUTE, 0);

            // Intent pour ajouter un événement
            Intent intent = new Intent(Intent.ACTION_INSERT);
            intent.setData(CalendarContract.Events.CONTENT_URI);
            intent.putExtra(CalendarContract.Events.TITLE, "Rendez-vous avec Entreprise IT");
            intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, calendar.getTimeInMillis());
            intent.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, calendar.getTimeInMillis() + 60 * 60 * 1000); // 1 heure
            intent.putExtra(CalendarContract.Events.DESCRIPTION, "Événement ajouté depuis l'application DailyBoost");
            intent.putExtra(CalendarContract.Events.EVENT_LOCATION, "Lieu à définir");

            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(CalendarActivity.this, "Impossible d'ajouter l'événement: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}