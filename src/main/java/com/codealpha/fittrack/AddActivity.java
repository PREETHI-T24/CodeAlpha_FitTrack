package com.codealpha.fittrack;

import android.app.DatePickerDialog;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddActivity extends AppCompatActivity {

    Spinner spinnerActivity;

    EditText edtDuration, edtCalories, edtSteps;

    TextView txtActivityDate, btnBack;

    Button btnSaveActivity;

    DatabaseHelper databaseHelper;

    String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        // Connect UI components
        spinnerActivity = findViewById(R.id.spinnerActivity);

        edtDuration = findViewById(R.id.edtDuration);
        edtCalories = findViewById(R.id.edtCalories);
        edtSteps = findViewById(R.id.edtSteps);

        txtActivityDate = findViewById(R.id.txtActivityDate);
        btnBack = findViewById(R.id.btnBack);

        btnSaveActivity = findViewById(R.id.btnSaveActivity);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Setup exercise options
        setupActivitySpinner();

        // Set today's date
        setCurrentDate();

        // Open date picker
        txtActivityDate.setOnClickListener(v -> openDatePicker());

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Save activity
        btnSaveActivity.setOnClickListener(v -> saveActivity());
    }

    // Exercise selection
    private void setupActivitySpinner() {

        String[] activities = {
                "Walking",
                "Running",
                "Cycling",
                "Yoga",
                "Gym Workout",
                "Swimming",
                "Dancing",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                activities
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerActivity.setAdapter(adapter);
    }

    // Set today's date
    private void setCurrentDate() {

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        selectedDate = dateFormat.format(new Date());

        SimpleDateFormat displayFormat =
                new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());

        txtActivityDate.setText(displayFormat.format(new Date()));
    }

    // Date picker
    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    Calendar selectedCalendar = Calendar.getInstance();

                    selectedCalendar.set(year, month, dayOfMonth);

                    SimpleDateFormat databaseFormat =
                            new SimpleDateFormat(
                                    "yyyy-MM-dd",
                                    Locale.getDefault()
                            );

                    SimpleDateFormat displayFormat =
                            new SimpleDateFormat(
                                    "dd MMMM yyyy",
                                    Locale.getDefault()
                            );

                    selectedDate = databaseFormat.format(
                            selectedCalendar.getTime()
                    );

                    txtActivityDate.setText(
                            displayFormat.format(selectedCalendar.getTime())
                    );
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMaxDate(
                System.currentTimeMillis()
        );

        datePickerDialog.show();
    }

    // Save fitness activity
    private void saveActivity() {

        String type = spinnerActivity.getSelectedItem().toString();

        String durationText = edtDuration.getText().toString().trim();
        String caloriesText = edtCalories.getText().toString().trim();
        String stepsText = edtSteps.getText().toString().trim();

        // Validate duration
        if (durationText.isEmpty()) {
            edtDuration.setError("Please enter workout duration");
            edtDuration.requestFocus();
            return;
        }

        int duration;
        int calories;
        int steps;

        try {

            duration = Integer.parseInt(durationText);

            calories = caloriesText.isEmpty()
                    ? 0 : Integer.parseInt(caloriesText);

            steps = stepsText.isEmpty()
                    ? 0 : Integer.parseInt(stepsText);

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Please enter valid numbers",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate values
        if (duration <= 0 || calories < 0 || steps < 0) {

            Toast.makeText(
                    this,
                    "Enter a valid duration, calories and steps",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Save to SQLite
        boolean inserted = databaseHelper.addActivity(
                type,
                duration,
                calories,
                steps,
                selectedDate
        );

        if (inserted) {

            Toast.makeText(
                    this,
                    "Your activity has been saved!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save activity. Please try again.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}