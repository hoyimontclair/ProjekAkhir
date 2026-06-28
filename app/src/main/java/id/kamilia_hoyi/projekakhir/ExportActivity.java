package id.kamilia_hoyi.projekakhir;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import id.kamilia_hoyi.projekakhir.database.DatabaseHelper;
import id.kamilia_hoyi.projekakhir.utils.PDFGenerator;
import id.kamilia_hoyi.projekakhir.utils.AccessibilityUtils;
import java.io.File;

public class ExportActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private PDFGenerator pdfGenerator;
    private File pdfFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export);

        dbHelper = new DatabaseHelper(this);
        pdfGenerator = new PDFGenerator(this);

        // Setup watermark
        TextView watermark = findViewById(R.id.watermark_export);
        AccessibilityUtils.applyWatermark(watermark, getString(R.string.watermark));

        // Generate PDF
        generateAndDisplayPDF();

        // Share button
        findViewById(R.id.btn_share).setOnClickListener(v -> {
            sharePDF();
        });
    }

    private void generateAndDisplayPDF() {
        try {
            String content = dbHelper.getDetailedReport();
            pdfFile = pdfGenerator.generateReport("Laporan Kesehatan Mental", content);

            if (pdfFile != null && pdfFile.exists()) {
                TextView summaryText = findViewById(R.id.summary_text);
                String preview = "Laporan PDF berhasil dibuat!\n\n";
                preview += "Ringkasan:\n" + dbHelper.getSimpleSummary();
                preview += "\n\nKlik tombol Bagikan untuk mengirim ke terapis.";

                summaryText.setText(preview);
                summaryText.setContentDescription("Laporan siap dibagikan. " + preview);

                findViewById(android.R.id.content).announceForAccessibility(
                        "Laporan berhasil dibuat dan siap dibagikan");
            } else {
                TextView summaryText = findViewById(R.id.summary_text);
                summaryText.setText("Gagal membuat laporan. Silakan coba lagi.");
                summaryText.setContentDescription("Gagal membuat laporan");
            }
        } catch (Exception e) {
            e.printStackTrace();
            TextView summaryText = findViewById(R.id.summary_text);
            summaryText.setText("Terjadi kesalahan. Silakan coba lagi.");
            Toast.makeText(this, "Gagal generate laporan", Toast.LENGTH_SHORT).show();
        }
    }

    private void sharePDF() {
        if (pdfFile != null && pdfFile.exists()) {
            try {
                Uri pdfUri = FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".provider",
                        pdfFile
                );

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("application/pdf");
                shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Laporan Kesehatan Mental");
                shareIntent.putExtra(Intent.EXTRA_TEXT,
                        "Berikut laporan kesehatan mental mingguan saya.\n\n" +
                                "Dibuat dengan aplikasi Pendamping Mental - Kamilia Hoyi");
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan"));
                findViewById(android.R.id.content).announceForAccessibility(
                        "Laporan siap dibagikan");
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Gagal membagikan laporan", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Laporan belum siap", Toast.LENGTH_SHORT).show();
        }
    }
}