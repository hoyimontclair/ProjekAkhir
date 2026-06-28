package id.kamilia_hoyi.projekakhir;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import id.kamilia_hoyi.projekakhir.database.DatabaseHelper;
import id.kamilia_hoyi.projekakhir.utils.AccessibilityUtils;

public class MoodLoggerActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int selectedMood = -1;
    private Button[] moodButtons;
    private Button btnSave;
    private TextView selectedMoodText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_logger);

        dbHelper = new DatabaseHelper(this);

        // Setup watermark
        TextView watermark = findViewById(R.id.watermark_mood);
        AccessibilityUtils.applyWatermark(watermark, getString(R.string.watermark));

        selectedMoodText = findViewById(R.id.selected_mood_text);
        btnSave = findViewById(R.id.btn_save_mood);

        // Mood buttons
        int[] moodButtonIds = {R.id.mood_1, R.id.mood_2, R.id.mood_3, R.id.mood_4, R.id.mood_5};
        int[] moodValues = {1, 2, 3, 4, 5};
        String[] moodLabels = {"Sangat Buruk", "Buruk", "Biasa", "Baik", "Sangat Baik"};

        moodButtons = new Button[5];

        for (int i = 0; i < moodButtonIds.length; i++) {
            final int moodValue = moodValues[i];
            final String moodLabel = moodLabels[i];
            moodButtons[i] = findViewById(moodButtonIds[i]);

            moodButtons[i].setOnClickListener(v -> {
                selectedMood = moodValue;

                // Reset semua tombol ke warna normal
                resetButtonColors();

                // Highlight tombol yang dipilih
                v.setBackgroundColor(Color.parseColor("#FF5B9BD5"));
                ((Button)v).setTextColor(Color.WHITE);

                // Tampilkan teks terpilih
                selectedMoodText.setText("Terpilih: " + moodLabel);
                selectedMoodText.setVisibility(View.VISIBLE);

                // Aktifkan tombol selesai
                btnSave.setEnabled(true);
                btnSave.setAlpha(1.0f);

                v.announceForAccessibility(moodLabel + " terpilih, klik selesai untuk menyimpan");
            });
        }

        // Tombol selesai
        btnSave.setOnClickListener(v -> {
            if (selectedMood != -1) {
                saveMood(selectedMood);
            }
        });
    }

    private void resetButtonColors() {
        int[] colors = {0xFFA3B1C6, 0xFFB0C4DE, 0xFFD5E8F0, 0xFFB4D9F7, 0xFF89CFF0};
        for (int i = 0; i < moodButtons.length; i++) {
            moodButtons[i].setBackgroundColor(colors[i]);
            moodButtons[i].setTextColor(Color.parseColor("#FF2C3E50"));
        }
    }

    private void saveMood(int moodLevel) {
        EditText noteEdit = findViewById(R.id.mood_note);
        String note = noteEdit.getText().toString().trim();

        dbHelper.saveMood(moodLevel, note);

        String moodText = "";
        switch(moodLevel) {
            case 5: moodText = "Sangat Baik"; break;
            case 4: moodText = "Baik"; break;
            case 3: moodText = "Biasa"; break;
            case 2: moodText = "Buruk"; break;
            case 1: moodText = "Sangat Buruk"; break;
        }

        String message = "Suasana hati " + moodText + " berhasil dicatat";
        if (!note.isEmpty()) {
            message += " dengan catatan";
        }

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        findViewById(android.R.id.content).announceForAccessibility(message);

        finish();
    }
}