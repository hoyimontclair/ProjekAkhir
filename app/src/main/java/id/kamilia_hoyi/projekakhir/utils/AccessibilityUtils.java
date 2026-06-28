package id.kamilia_hoyi.projekakhir.utils;

import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityViewCommand;

public class AccessibilityUtils {

    public static void applyWatermark(TextView watermarkView, String text) {
        watermarkView.setText(text);
        watermarkView.setTextSize(12);
        watermarkView.setTextColor(0x99000000);
        watermarkView.setAlpha(0.5f);
        watermarkView.setClickable(false);
        watermarkView.setFocusable(false);
        watermarkView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public static void announceForAccessibility(View view, String message) {
        view.announceForAccessibility(message);
    }

    public static void setupLargeTouchTarget(View view) {
        view.setMinimumWidth(192);
        view.setMinimumHeight(192);
        ViewCompat.setAccessibilityHeading(view, true);
    }

    public static void setContentDescription(View view, String description) {
        view.setContentDescription(description);
    }
}