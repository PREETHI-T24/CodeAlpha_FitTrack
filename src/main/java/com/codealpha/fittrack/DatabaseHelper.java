package com.codealpha.fittrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FitTrack.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_ACTIVITIES = "activities";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_ACTIVITIES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "activity_type TEXT, " +
                "duration INTEGER, " +
                "calories INTEGER, " +
                "steps INTEGER, " +
                "activity_date TEXT)";

        db.execSQL(createTable);
    }

    // Add fitness activity
    public boolean addActivity(String type, int duration,
                               int calories, int steps, String date) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("activity_type", type);
        values.put("duration", duration);
        values.put("calories", calories);
        values.put("steps", steps);
        values.put("activity_date", date);

        long result = db.insert(TABLE_ACTIVITIES, null, values);

        return result != -1;
    }

    // Get all activities
    public Cursor getAllActivities() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_ACTIVITIES +
                        " ORDER BY id DESC",
                null
        );
    }

    // Get total calories for a particular day
    public int getTotalCalories(String date) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(calories) FROM " + TABLE_ACTIVITIES +
                        " WHERE activity_date = ?",
                new String[]{date}
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    // Get total workout duration for a particular day
    public int getTotalDuration(String date) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(duration) FROM " + TABLE_ACTIVITIES +
                        " WHERE activity_date = ?",
                new String[]{date}
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    // Get total steps for a particular day
    public int getTotalSteps(String date) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(steps) FROM " + TABLE_ACTIVITIES +
                        " WHERE activity_date = ?",
                new String[]{date}
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    // Get total steps for the selected week
    public int getWeeklySteps(String startDate, String endDate) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(steps) FROM " + TABLE_ACTIVITIES +
                        " WHERE activity_date BETWEEN ? AND ?",
                new String[]{startDate, endDate}
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    // Get total calories for the selected week
    public int getWeeklyCalories(String startDate, String endDate) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(calories) FROM " + TABLE_ACTIVITIES +
                        " WHERE activity_date BETWEEN ? AND ?",
                new String[]{startDate, endDate}
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    // Get total workout duration for the selected week
    public int getWeeklyDuration(String startDate, String endDate) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(duration) FROM " + TABLE_ACTIVITIES +
                        " WHERE activity_date BETWEEN ? AND ?",
                new String[]{startDate, endDate}
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    // Get steps for an individual day
    public int getDailySteps(String date) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT SUM(steps) FROM " + TABLE_ACTIVITIES +
                        " WHERE activity_date = ?",
                new String[]{date}
        );

        int total = 0;

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();

        return total;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACTIVITIES);

        onCreate(db);
    }
}