package id.kamilia_hoyi.projekakhir;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import id.kamilia_hoyi.projekakhir.database.DatabaseHelper;
import id.kamilia_hoyi.projekakhir.utils.AccessibilityUtils;

public class RoutineTrackerActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int completedTasks = 0;
    private CheckBox routine1, routine2, routine3;
    private TextView progressText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_routine_tracker);

        dbHelper = new DatabaseHelper(this);

        // Setup watermark
        TextView watermark = findViewById(R.id.watermark_routine);
        AccessibilityUtils.applyWatermark(watermark, getString(R.string.watermark));

        routine1 = findViewById(R.id.routine_1);
        routine2 = findViewById(R.id.routine_2);
        routine3 = findViewById(R.id.routine_3);
        progressText = findViewById(R.id.progress_text);

        // Checkbox listener (hanya update progress, tidak langsung simpan)
        routine1.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        routine2.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        routine3.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());

        // Tombol selesai
        findViewById(R.id.btn_save_routine).setOnClickListener(v -> {
            saveRoutine();
        });
    }

    private void updateProgress() {
        completedTasks = 0;
        if (routine1.isChecked()) completedTasks++;
        if (routine2.isChecked()) completedTasks++;
        if (routine3.isChecked()) completedTasks++;

        progressText.setText(completedTasks + " dari 3 selesai");
        progressText.setContentDescription(completedTasks + " dari 3 rutinitas tercapai");
    }

    private void saveRoutine() {
        dbHelper.saveRoutine(
                routine1.isChecked() ? 1 : 0,
                routine2.isChecked() ? 1 : 0,
                routine3.isChecked() ? 1 : 0
        );

        String message = "Rutinitas tersimpan! " + completedTasks + " dari 3 selesai";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        findViewById(android.R.id.content).announceForAccessibility(message);
        finish();
    }
}