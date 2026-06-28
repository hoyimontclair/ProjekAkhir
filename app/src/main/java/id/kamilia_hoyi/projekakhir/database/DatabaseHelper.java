package id.kamilia_hoyi.projekakhir.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "mental_health.db";
    private static final int DATABASE_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE mood_logs (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "date TEXT, time TEXT, mood_level INTEGER, note TEXT)");
        db.execSQL("CREATE TABLE routine_tracker (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "date TEXT, task1 INTEGER DEFAULT 0, task2 INTEGER DEFAULT 0, task3 INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE hope_box (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT, file_path TEXT, content TEXT, date TEXT, time TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE mood_logs ADD COLUMN time TEXT DEFAULT ''");
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE IF NOT EXISTS hope_box (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "type TEXT, file_path TEXT, content TEXT, date TEXT, time TEXT)");
        }
    }

    // ==================== MOOD METHODS ====================

    public void saveMood(int moodLevel, String note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        Date now = new Date();

        values.put("date", dateFormat.format(now));
        values.put("time", timeFormat.format(now));
        values.put("mood_level", moodLevel);
        values.put("note", note);

        db.insert("mood_logs", null, values);
        db.close();
    }

    // ==================== ROUTINE METHODS ====================

    public void saveRoutine(int task1, int task2, int task3) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Cursor cursor = db.rawQuery("SELECT id FROM routine_tracker WHERE date = ?",
                new String[]{currentDate});

        if (cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            values.put("task1", task1);
            values.put("task2", task2);
            values.put("task3", task3);
            db.update("routine_tracker", values, "id = ?", new String[]{String.valueOf(id)});
        } else {
            values.put("date", currentDate);
            values.put("task1", task1);
            values.put("task2", task2);
            values.put("task3", task3);
            db.insert("routine_tracker", null, values);
        }

        cursor.close();
        db.close();
    }

    // ==================== HOPE BOX METHODS ====================

    public void saveHopeBoxItem(String type, String filePath, String content) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        Date now = new Date();

        values.put("type", type); // "photo", "voice", "text"
        values.put("file_path", filePath);
        values.put("content", content);
        values.put("date", dateFormat.format(now));
        values.put("time", timeFormat.format(now));

        db.insert("hope_box", null, values);
        db.close();
    }

    public List<Map<String, String>> getHopeBoxItems() {
        List<Map<String, String>> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM hope_box ORDER BY date DESC, time DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Map<String, String> item = new HashMap<>();
                item.put("id", cursor.getString(0));
                item.put("type", cursor.getString(1));
                item.put("file_path", cursor.getString(2));
                item.put("content", cursor.getString(3));
                item.put("date", cursor.getString(4));
                item.put("time", cursor.getString(5));
                items.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    public void deleteHopeBoxItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("hope_box", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // ==================== REPORT METHODS ====================

    public String getDetailedReport() {
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder report = new StringBuilder();

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));

        report.append("LAPORAN KESEHATAN MENTAL MINGGUAN\n");
        report.append("--\n\n");
        report.append("CATATAN SUASANA HATI\n");
        report.append("--\n");

        Cursor moodCursor = db.rawQuery(
                "SELECT date, time, mood_level, note FROM mood_logs ORDER BY date DESC, time DESC LIMIT 7", null);

        int moodCount = 0;
        if (moodCursor.moveToFirst()) {
            do {
                moodCount++;
                String date = moodCursor.getString(0);
                String time = moodCursor.getString(1);
                int mood = moodCursor.getInt(2);
                String note = moodCursor.getString(3);

                try {
                    Date dateObj = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date);
                    String formattedDate = sdf.format(dateObj);
                    report.append("[").append(moodCount).append("] ").append(formattedDate);
                } catch (Exception e) {
                    report.append("[").append(moodCount).append("] ").append(date);
                }

                if (time != null && !time.isEmpty()) {
                    report.append(" pukul ").append(time);
                }
                report.append("\n");

                report.append("    Suasana Hati: ").append(getMoodText(mood));
                report.append(" (").append(getMoodIndicator(mood)).append(")\n");

                if (note != null && !note.isEmpty() && !note.trim().isEmpty()) {
                    report.append("    Catatan: \"").append(note).append("\"\n");
                }

                report.append("\n");
            } while (moodCursor.moveToNext());
        } else {
            report.append("Belum ada catatan suasana hati minggu ini.\n\n");
        }
        moodCursor.close();

        if (moodCount > 0) {
            report.append("--\n");
            report.append("RINGKASAN MOOD:\n");
            report.append(getMoodSummary(db)).append("\n");
        }

        db.close();

        report.append("\n--\n");
        report.append("Laporan ini dibuat untuk membantu diskusi dengan tenaga kesehatan profesional.\n");
        report.append("Simpan dan bagikan kepada terapis atau dokter Anda.\n");

        return report.toString();
    }

    private String getMoodSummary(SQLiteDatabase db) {
        StringBuilder summary = new StringBuilder();

        Cursor cursor = db.rawQuery(
                "SELECT mood_level, COUNT(*) as count FROM mood_logs " +
                        "WHERE date >= date('now', '-7 days') " +
                        "GROUP BY mood_level ORDER BY mood_level DESC", null);

        if (cursor.moveToFirst()) {
            do {
                int mood = cursor.getInt(0);
                int count = cursor.getInt(1);
                summary.append("  • ").append(getMoodText(mood)).append(": ").append(count).append(" kali\n");
            } while (cursor.moveToNext());
        }
        cursor.close();

        Cursor avgCursor = db.rawQuery(
                "SELECT AVG(mood_level) FROM mood_logs WHERE date >= date('now', '-7 days')", null);
        if (avgCursor.moveToFirst()) {
            double avg = avgCursor.getDouble(0);
            if (!avgCursor.isNull(0)) {
                summary.append("  • Rata-rata mood: ").append(String.format("%.1f", avg)).append("/5.0\n");
            }
        }
        avgCursor.close();

        return summary.toString();
    }

    private String getMoodIndicator(int level) {
        switch(level) {
            case 5: return "★★★★★";
            case 4: return "★★★★☆";
            case 3: return "★★★☆☆";
            case 2: return "★★☆☆☆";
            case 1: return "★☆☆☆☆";
            default: return "☆☆☆☆☆";
        }
    }

    public String getMoodText(int level) {
        switch(level) {
            case 5: return "Sangat Baik";
            case 4: return "Baik";
            case 3: return "Biasa";
            case 2: return "Buruk";
            case 1: return "Sangat Buruk";
            default: return "Tidak Tercatat";
        }
    }

    public String getSimpleSummary() {
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder summary = new StringBuilder();
        summary.append("Ringkasan Mingguan\n\n");

        summary.append("Suasana Hati:\n");
        Cursor cursor = db.rawQuery(
                "SELECT date, time, mood_level FROM mood_logs ORDER BY date DESC, time DESC LIMIT 7", null);
        if (cursor.moveToFirst()) {
            do {
                String date = cursor.getString(0);
                String time = cursor.getString(1);
                int mood = cursor.getInt(2);
                summary.append(date);
                if (time != null && !time.isEmpty()) {
                    summary.append(" ").append(time);
                }
                summary.append(": ").append(getMoodText(mood)).append("\n");
            } while (cursor.moveToNext());
        } else {
            summary.append("Belum ada data\n");
        }
        cursor.close();
        db.close();

        return summary.toString();
    }
}