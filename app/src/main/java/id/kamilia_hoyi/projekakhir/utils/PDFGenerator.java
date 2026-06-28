package id.kamilia_hoyi.projekakhir.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PDFGenerator {

    private Context context;
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN = 50;

    public PDFGenerator(Context context) {
        this.context = context;
    }

    public File generateReport(String title, String content) {
        PdfDocument document = new PdfDocument();

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // Setup paints
        Paint titlePaint = new Paint();
        titlePaint.setTextSize(22);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setColor(0xFF2C3E50);
        titlePaint.setAntiAlias(true);

        Paint watermarkPaint = new Paint();
        watermarkPaint.setTextSize(14);
        watermarkPaint.setColor(0x1A000000);
        watermarkPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        watermarkPaint.setAntiAlias(true);

        Paint sectionPaint = new Paint();
        sectionPaint.setTextSize(16);
        sectionPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        sectionPaint.setColor(0xFF5B9BD5);
        sectionPaint.setAntiAlias(true);

        Paint contentPaint = new Paint();
        contentPaint.setTextSize(11);
        contentPaint.setColor(0xFF2C3E50);
        contentPaint.setAntiAlias(true);

        Paint notePaint = new Paint();
        notePaint.setTextSize(10);
        notePaint.setColor(0xFF7F8C8D);
        notePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
        notePaint.setAntiAlias(true);

        Paint linePaint = new Paint();
        linePaint.setColor(0xFF89CFF0);
        linePaint.setStrokeWidth(2);
        linePaint.setStyle(Paint.Style.STROKE);

        Paint footerPaint = new Paint();
        footerPaint.setTextSize(9);
        footerPaint.setColor(0xFF999999);
        footerPaint.setAntiAlias(true);

        int y = MARGIN;

        // Title
        canvas.drawText(title, MARGIN, y, titlePaint);
        y += 30;

        // Line
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint);
        y += 15;

        // Date & Time
        String currentDateTime = new SimpleDateFormat("dd MMMM yyyy, HH:mm 'WIB'", new Locale("id", "ID")).format(new Date());
        Paint datePaint = new Paint();
        datePaint.setTextSize(11);
        datePaint.setColor(0xFF5D6D7E);
        datePaint.setAntiAlias(true);
        canvas.drawText("Dibuat: " + currentDateTime, MARGIN, y, datePaint);
        y += 25;

        // Watermark diagonal
        canvas.save();
        canvas.rotate(-30, PAGE_WIDTH / 2f, PAGE_HEIGHT / 2f);
        for (int i = 0; i < 5; i++) {
            canvas.drawText("Kamilia Hoyi",
                    PAGE_WIDTH / 2f - 120 + (i * 80),
                    PAGE_HEIGHT / 2f + (i * 60),
                    watermarkPaint);
        }
        canvas.restore();

        // Parse content - hanya mood section
        String[] lines = content.split("\n");

        for (String line : lines) {
            if (y > PAGE_HEIGHT - 60) {
                document.finishPage(page);
                pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT,
                        document.getPages().size() + 1).create();
                page = document.startPage(pageInfo);
                canvas = page.getCanvas();
                y = MARGIN;

                Paint headerPaint = new Paint();
                headerPaint.setTextSize(10);
                headerPaint.setColor(0xFFBDC3C7);
                headerPaint.setAntiAlias(true);
                canvas.drawText("Laporan Kesehatan Mental - Lanjutan", MARGIN, y, headerPaint);
                y += 20;
            }

            if (line.startsWith("LAPORAN")) {
                continue;
            } else if (line.startsWith("CATATAN SUASANA HATI")) {
                canvas.drawText(line, MARGIN, y, sectionPaint);
                y += 22;
            } else if (line.startsWith("RINGKASAN")) {
                canvas.drawText(line, MARGIN, y, sectionPaint);
                y += 20;
            } else if (line.startsWith("--")) {
                canvas.drawLine(MARGIN, y + 5, PAGE_WIDTH - MARGIN, y + 5, linePaint);
                y += 18;
            } else if (line.startsWith("    Catatan:")) {
                String noteText = line.replace("    Catatan: \"", "").replace("\"", "");
                canvas.drawText("    Catatan: \"" + noteText + "\"", MARGIN + 20, y, notePaint);
                y += 18;
            } else if (line.contains("★") || line.contains("☆")) {
                canvas.drawText(line, MARGIN + 20, y, contentPaint);
                y += 18;
            } else if (line.trim().isEmpty()) {
                y += 8;
            } else {
                canvas.drawText(line, MARGIN, y, contentPaint);
                y += 18;
            }
        }

        // Footer
        y = PAGE_HEIGHT - 50;
        Paint footerLinePaint = new Paint();
        footerLinePaint.setColor(0xFFDDDDDD);
        footerLinePaint.setStrokeWidth(1);
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, footerLinePaint);
        y += 15;

        canvas.drawText("Laporan dibuat oleh aplikasi Pendamping Mental", MARGIN, y, footerPaint);
        canvas.drawText("Kamilia Hoyi © " + new SimpleDateFormat("yyyy", Locale.getDefault()).format(new Date()),
                PAGE_WIDTH - MARGIN - 120, y, footerPaint);
        y += 12;
        canvas.drawText("Halaman " + document.getPages().size(), PAGE_WIDTH - MARGIN - 50, y, footerPaint);

        document.finishPage(page);

        File pdfFile = savePdfFile(document);
        document.close();

        return pdfFile;
    }

    private File savePdfFile(PdfDocument document) {
        String fileName = "Laporan_Mental_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) +
                ".pdf";

        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs();
        }

        File file = new File(downloadsDir, fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            document.writeTo(fos);
            fos.close();
            return file;
        } catch (IOException e) {
            e.printStackTrace();
            try {
                File privateFile = new File(context.getExternalFilesDir(null), fileName);
                FileOutputStream fos = new FileOutputStream(privateFile);
                document.writeTo(fos);
                fos.close();
                return privateFile;
            } catch (IOException ex) {
                ex.printStackTrace();
                return null;
            }
        }
    }
}