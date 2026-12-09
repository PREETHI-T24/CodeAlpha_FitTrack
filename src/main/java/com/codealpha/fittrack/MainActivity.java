package com.codealpha.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView txtSteps, txtCalories, txtDuration;

    ProgressBar progressSteps, progressWeekly;

    Button btnAddActivity, btnHistory, btnWeeklyProgress;

    DatabaseHelper databaseHelper;

    private static final int DAILY_STEP_GOAL = 10000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Connect dashboard components
        txtSteps = findViewById(R.id.txtSteps);
        txtCalories = findViewById(R.id.txtCalories);
        txtDuration = findViewById(R.id.txtDuration);

        progressSteps = findViewById(R.id.progressSteps);
        progressWeekly = findViewById(R.id.progressWeekly);

        btnAddActivity = findViewById(R.id.btnAddActivity);
        btnHistory = findViewById(R.id.btnHistory);
        btnWeeklyProgress = findViewById(R.id.btnWeeklyProgress);

        // Initialize SQLite database
        databaseHelper = new DatabaseHelper(this);

        // Load today's fitness information
        loadDashboardData();

        // Open Add Activity screen
        btnAddActivity.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AddActivity.class
            );

            startActivity(intent);
        });

        // Open Activity History screen
        btnHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });

        // Open Weekly Progress screen
        btnWeeklyProgress.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    ProgressActivity.class
            );

            startActivity(intent);
        });
    }

    // Load daily fitness data
    private void loadDashboardData() {

        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        int totalSteps = databaseHelper.getTotalSteps(today);

        int totalCalories = databaseHelper.getTotalCalories(today);

        int totalDuration = databaseHelper.getTotalDuration(today);

        // Display daily values
        txtSteps.setText(String.format(
                Locale.getDefault(), "%,d", totalSteps
        ));

        txtCalories.setText(String.valueOf(totalCalories));

        txtDuration.setText(String.valueOf(totalDuration));

        // Update daily step progress
        progressSteps.setProgress(
                Math.min(totalSteps, DAILY_STEP_GOAL)
        );

        progressWeekly.setProgress(
                Math.min(totalSteps, DAILY_STEP_GOAL)
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh dashboard whenever the user returns
        if (databaseHelper != null) {
            loadDashboardData();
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
