package com.codealpha.fittrack;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    TextView btnBack, txtEmpty;

    LinearLayout historyContainer;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_history);

        btnBack = findViewById(R.id.btnBack);
        txtEmpty = findViewById(R.id.txtEmpty);
        historyContainer = findViewById(R.id.historyContainer);

        databaseHelper = new DatabaseHelper(this);

        btnBack.setOnClickListener(v -> finish());

        loadHistory();
    }

    // Load saved activities
    private void loadHistory() {

        historyContainer.removeAllViews();

        Cursor cursor = databaseHelper.getAllActivities();

        if (cursor == null || cursor.getCount() == 0) {

            txtEmpty.setVisibility(View.VISIBLE);

            if (cursor != null) {
                cursor.close();
            }

            return;
        }

        txtEmpty.setVisibility(View.GONE);

        while (cursor.moveToNext()) {

            String type = cursor.getString(
                    cursor.getColumnIndexOrThrow("activity_type")
            );

            int duration = cursor.getInt(
                    cursor.getColumnIndexOrThrow("duration")
            );

            int calories = cursor.getInt(
                    cursor.getColumnIndexOrThrow("calories")
            );

            int steps = cursor.getInt(
                    cursor.getColumnIndexOrThrow("steps")
            );

            String date = cursor.getString(
                    cursor.getColumnIndexOrThrow("activity_date")
            );

            addHistoryCard(type, duration, calories, steps, date);
        }

        cursor.close();
    }

    // Convert database date into a friendly format
    private String formatDate(String date) {

        try {

            SimpleDateFormat inputFormat =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            SimpleDateFormat outputFormat =
                    new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());

            Date parsedDate = inputFormat.parse(date);

            if (parsedDate != null) {
                return outputFormat.format(parsedDate);
            }

        } catch (ParseException e) {

            e.printStackTrace();
        }

        return date;
    }

    // Create individual activity card
    private void addHistoryCard(
            String type,
            int duration,
            int calories,
            int steps,
            String date
    ) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 24, 24, 24);

        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.rgb(255, 250, 242));
        background.setCornerRadius(22);

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 20);

        card.setLayoutParams(cardParams);

        // Activity name
        TextView txtType = new TextView(this);

        txtType.setText(type);
        txtType.setTextColor(Color.rgb(73, 54, 41));
        txtType.setTextSize(21);
        txtType.setTypeface(null, Typeface.BOLD);

        card.addView(txtType);

        // Friendly activity date
        TextView txtDate = new TextView(this);

        txtDate.setText(formatDate(date));
        txtDate.setTextColor(Color.rgb(150, 131, 115));
        txtDate.setTextSize(14);

        LinearLayout.LayoutParams dateParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        dateParams.topMargin = 8;

        txtDate.setLayoutParams(dateParams);

        card.addView(txtDate);

        // Activity details
        TextView txtDetails = new TextView(this);

        txtDetails.setText(
                duration + " min   |   " +
                        calories + " kcal   |   " +
                        steps + " steps"
        );

        txtDetails.setTextColor(Color.rgb(118, 84, 61));
        txtDetails.setTextSize(15);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        detailsParams.topMargin = 16;

        txtDetails.setLayoutParams(detailsParams);

        card.addView(txtDetails);

        historyContainer.addView(card);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}