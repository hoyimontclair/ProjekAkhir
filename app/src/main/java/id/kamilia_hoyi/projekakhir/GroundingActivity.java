package id.kamilia_hoyi.projekakhir;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import id.kamilia_hoyi.projekakhir.utils.AccessibilityUtils;

public class GroundingActivity extends AppCompatActivity {

    private int currentStep = 0;
    private String[] steps = {
            "Lihat 5 benda di sekitarmu. Namakan satu per satu.",
            "Raba 4 tekstur berbeda. Rasakan permukaannya.",
            "Dengar 3 suara di sekitarmu. Fokus pada masing-masing.",
            "Cium 2 aroma di sekitarmu. Hirup perlahan.",
            "Rasakan 1 sensasi di mulutmu atau gerakkan jari kakimu."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grounding);

        // Setup watermark
        TextView watermark = findViewById(R.id.watermark_grounding);
        AccessibilityUtils.applyWatermark(watermark, getString(R.string.watermark));

        updateStep();

        findViewById(R.id.btn_next_step).setOnClickListener(v -> {
            if (currentStep < steps.length - 1) {
                currentStep++;
                updateStep();
            }
        });

        findViewById(R.id.btn_finish_grounding).setOnClickListener(v -> {
            findViewById(android.R.id.content).announceForAccessibility(
                    "Latihan grounding selesai. Kamu hebat.");
            finish();
        });
    }

    private void updateStep() {
        TextView stepText = findViewById(R.id.grounding_step);
        stepText.setText(steps[currentStep]);
        stepText.setContentDescription("Langkah " + (currentStep + 1) + " dari 5: " + steps[currentStep]);

        if (currentStep == steps.length - 1) {
            findViewById(R.id.btn_next_step).setVisibility(View.GONE);
        }
    }
}