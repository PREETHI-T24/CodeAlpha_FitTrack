package com.codealpha.fittrack;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ProgressActivity extends AppCompatActivity {

    TextView btnBack;
    TextView txtWeeklySteps;
    TextView txtWeeklyCalories;
    TextView txtWeeklyDuration;

    LinearLayout weeklyChartContainer;

    DatabaseHelper databaseHelper;

    private static final int DAILY_STEP_GOAL = 10000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_progress);

        btnBack = findViewById(R.id.btnBack);
        txtWeeklySteps = findViewById(R.id.txtWeeklySteps);
        txtWeeklyCalories = findViewById(R.id.txtWeeklyCalories);
        txtWeeklyDuration = findViewById(R.id.txtWeeklyDuration);

        weeklyChartContainer =
                findViewById(R.id.weeklyChartContainer);

        databaseHelper = new DatabaseHelper(this);

        btnBack.setOnClickListener(v -> finish());

        loadWeeklyProgress();
    }

    private void loadWeeklyProgress() {

        Calendar calendar = Calendar.getInstance();

        // Find Monday of the current week
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        // Start of the day
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        SimpleDateFormat databaseFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        String startDate = databaseFormat.format(calendar.getTime());

        // Find Sunday of the current week
        Calendar endCalendar = (Calendar) calendar.clone();
        endCalendar.add(Calendar.DAY_OF_MONTH, 6);

        String endDate = databaseFormat.format(endCalendar.getTime());

        // Get weekly totals from SQLite
        int totalSteps =
                databaseHelper.getWeeklySteps(startDate, endDate);

        int totalCalories =
                databaseHelper.getWeeklyCalories(startDate, endDate);

        int totalDuration =
                databaseHelper.getWeeklyDuration(startDate, endDate);

        // Display weekly totals
        txtWeeklySteps.setText(
                String.format(Locale.getDefault(), "%,d", totalSteps)
        );

        txtWeeklyCalories.setText(
                String.valueOf(totalCalories)
        );

        txtWeeklyDuration.setText(
                String.valueOf(totalDuration)
        );

        // Display daily progress
        loadDailyProgress(calendar);
    }

    private void loadDailyProgress(Calendar calendar) {

        weeklyChartContainer.removeAllViews();

        String[] dayNames = {
                "Monday",
                "Tuesday",
                "Wednesday",
                "Thursday",
                "Friday",
                "Saturday",
                "Sunday"
        };

        SimpleDateFormat databaseFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        SimpleDateFormat displayFormat =
                new SimpleDateFormat("dd MMM", Locale.getDefault());

        Calendar today = Calendar.getInstance();

        for (int i = 0; i < 7; i++) {

            Date currentDate = calendar.getTime();

            String databaseDate =
                    databaseFormat.format(currentDate);

            String displayDate =
                    displayFormat.format(currentDate);

            int dailySteps =
                    databaseHelper.getDailySteps(databaseDate);

            addDailyProgressRow(
                    dayNames[i],
                    displayDate,
                    dailySteps
            );

            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void addDailyProgressRow(
            String day,
            String date,
            int steps
    ) {

        LinearLayout dayLayout = new LinearLayout(this);

        dayLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams dayParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        dayParams.bottomMargin = 22;

        dayLayout.setLayoutParams(dayParams);

        // Day name and step count
        LinearLayout headingLayout = new LinearLayout(this);

        headingLayout.setOrientation(LinearLayout.HORIZONTAL);
        headingLayout.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtDay = new TextView(this);

        txtDay.setText(day + "  (" + date + ")");
        txtDay.setTextColor(Color.rgb(73, 54, 41));
        txtDay.setTextSize(14);
        txtDay.setTypeface(null, Typeface.BOLD);

        headingLayout.addView(
                txtDay,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView txtSteps = new TextView(this);

        txtSteps.setText(
                String.format(Locale.getDefault(), "%,d steps", steps)
        );

        txtSteps.setTextColor(Color.rgb(118, 84, 61));
        txtSteps.setTextSize(12);

        headingLayout.addView(txtSteps);

        dayLayout.addView(headingLayout);

        // Daily progress bar
        ProgressBar progressBar = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        progressBar.setMax(DAILY_STEP_GOAL);

        progressBar.setProgress(
                Math.min(steps, DAILY_STEP_GOAL)
        );

        progressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(196, 154, 118)
                )
        );

        progressBar.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(232, 220, 205)
                )
        );

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        16
                );

        progressParams.topMargin = 10;

        progressBar.setLayoutParams(progressParams);

        dayLayout.addView(progressBar);

        // Add row to weekly chart
        weeklyChartContainer.addView(dayLayout);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadWeeklyProgress();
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