package com.example.birdwatching.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.birdwatching.R;
import com.example.birdwatching.database.DatabaseHelper;
import com.example.birdwatching.models.Trip;

import java.util.Calendar;

public class AddTripActivity extends AppCompatActivity {

    EditText etName, etLocation, etRecordings, etWeather;
    Button btnDate, btnTime, btnSave;
    Spinner spinnerHours;
    DatabaseHelper db;
    Long editingTripId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trip);

        etName = findViewById(R.id.etTripName);
        etLocation = findViewById(R.id.etTripLocation);
        etRecordings = findViewById(R.id.etRecordings);
        etWeather = findViewById(R.id.etWeather);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnSave = findViewById(R.id.btnSaveTrip);
        spinnerHours = findViewById(R.id.spinnerHours);

        db = new DatabaseHelper(this);

        // populate spinner 1 hour - 24 hour
        String[] hoursArr = new String[24];
        for (int i=1;i<=24;i++){
            hoursArr[i-1] = i + " hour" + (i>1 ? "s" : "");
        }
        spinnerHours.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, hoursArr));

        btnDate.setOnClickListener(v -> showDatePicker());
        btnTime.setOnClickListener(v -> showTimePicker());

        // handle editing
        if (getIntent() != null && getIntent().hasExtra("tripId")) {
            editingTripId = getIntent().getLongExtra("tripId", -1);
            loadTripForEdit(editingTripId);
        }

        btnSave.setOnClickListener(v -> saveTrip());
    }

    private void loadTripForEdit(long id){
        Trip t = db.getTrip(id);
        if (t != null){
            etName.setText(t.name);
            etLocation.setText(t.location);
            etRecordings.setText(t.recordings);
            etWeather.setText(t.weather);
            btnDate.setText(t.date != null ? t.date : "Select date");
            btnTime.setText(t.time != null ? t.time : "Select time");
            if (t.hours != null) {
                // set spinner selection by matching string
                ArrayAdapter adapter = (ArrayAdapter) spinnerHours.getAdapter();
                int pos = adapter.getPosition(t.hours);
                if (pos >= 0) spinnerHours.setSelection(pos);
            }
        }
    }

    private void showDatePicker(){
        final Calendar c = Calendar.getInstance();
        int y = c.get(Calendar.YEAR);
        int m = c.get(Calendar.MONTH);
        int d = c.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String dateStr = String.format("%04d-%02d-%02d", year, month+1, dayOfMonth);
            btnDate.setText(dateStr);
        }, y, m, d);
        dp.show();
    }

    private void showTimePicker(){
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int min = c.get(Calendar.MINUTE);
        TimePickerDialog tp = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String timeStr = String.format("%02d:%02d", hourOfDay, minute);
            btnTime.setText(timeStr);
        }, hour, min, true);
        tp.show();
    }

    private void saveTrip(){
        String name = etName.getText().toString().trim();
        if (TextUtils.isEmpty(name)){
            Toast.makeText(this, "Trip name required", Toast.LENGTH_SHORT).show();
            return;
        }
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.T_COL_NAME, name);
        cv.put(DatabaseHelper.T_COL_LOCATION, etLocation.getText().toString().trim());
        cv.put(DatabaseHelper.T_COL_RECORDINGS, etRecordings.getText().toString().trim());
        cv.put(DatabaseHelper.T_COL_WEATHER, etWeather.getText().toString().trim());
        cv.put(DatabaseHelper.T_COL_DATE, btnDate.getText().toString());
        cv.put(DatabaseHelper.T_COL_TIME, btnTime.getText().toString());
        cv.put(DatabaseHelper.T_COL_HOURS, (String) spinnerHours.getSelectedItem());

        if (editingTripId != null && editingTripId > 0) {
            int rows = db.updateTrip(editingTripId, cv);
            if (rows > 0) Toast.makeText(this, "Trip updated", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        } else {
            long id = db.insertTrip(cv);
            if (id > 0) Toast.makeText(this, "Trip saved", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}