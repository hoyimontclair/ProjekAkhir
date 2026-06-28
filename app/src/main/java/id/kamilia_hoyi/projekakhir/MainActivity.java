package id.kamilia_hoyi.projekakhir;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import id.kamilia_hoyi.projekakhir.utils.AccessibilityUtils;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup watermark
        TextView watermark = findViewById(R.id.watermark_main);
        AccessibilityUtils.applyWatermark(watermark, getString(R.string.watermark));

        // Emergency button
        findViewById(R.id.btn_emergency).setOnClickListener(v -> {
            AccessibilityUtils.announceForAccessibility(v, "Membuka panduan grounding");
            startActivity(new Intent(this, GroundingActivity.class));
        });

        // Menu buttons
        findViewById(R.id.btn_mood_logger).setOnClickListener(v -> {
            AccessibilityUtils.announceForAccessibility(v, "Membuka pencatat suasana hati");
            startActivity(new Intent(this, MoodLoggerActivity.class));
        });

        findViewById(R.id.btn_routine).setOnClickListener(v -> {
            AccessibilityUtils.announceForAccessibility(v, "Membuka rutinitas harian");
            startActivity(new Intent(this, RoutineTrackerActivity.class));
        });

        findViewById(R.id.btn_hope_box).setOnClickListener(v -> {
            AccessibilityUtils.announceForAccessibility(v, "Membuka kotak harapan");
            startActivity(new Intent(this, HopeBoxActivity.class));
        });

        findViewById(R.id.btn_export).setOnClickListener(v -> {
            AccessibilityUtils.announceForAccessibility(v, "Membuka ringkasan untuk dibagikan");
            startActivity(new Intent(this, ExportActivity.class));
        });
    }
}