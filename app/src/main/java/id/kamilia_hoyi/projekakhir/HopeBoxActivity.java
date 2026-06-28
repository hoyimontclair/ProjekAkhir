package id.kamilia_hoyi.projekakhir;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import id.kamilia_hoyi.projekakhir.database.DatabaseHelper;
import id.kamilia_hoyi.projekakhir.utils.AccessibilityUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HopeBoxActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private HopeBoxAdapter adapter;
    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private String audioFilePath;
    private String currentPhotoPath;
    private boolean isRecording = false;

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_PERMISSION_CAMERA = 101;
    private static final int REQUEST_PERMISSION_STORAGE = 102;
    private static final int REQUEST_PERMISSION_AUDIO = 103;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hope_box);

        dbHelper = new DatabaseHelper(this);

        // Setup watermark
        TextView watermark = findViewById(R.id.watermark_hope);
        AccessibilityUtils.applyWatermark(watermark, getString(R.string.watermark));

        // Setup RecyclerView
        recyclerView = findViewById(R.id.hope_box_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadItems();

        // Add photo button
        findViewById(R.id.btn_add_photo).setOnClickListener(v -> {
            showPhotoOptions();
        });

        // Add voice button
        findViewById(R.id.btn_add_voice).setOnClickListener(v -> {
            checkAndRequestAudioPermission();
        });

        // Add text button
        findViewById(R.id.btn_add_text).setOnClickListener(v -> {
            showAddTextDialog();
        });
    }

    // ==================== PHOTO OPTIONS ====================

    private void showPhotoOptions() {
        String[] options = {"Ambil Foto dari Kamera", "Pilih dari Galeri"};

        new AlertDialog.Builder(this)
                .setTitle("Tambah Foto Kenangan")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        checkAndRequestCameraPermission();
                    } else {
                        checkAndRequestStoragePermission();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // ==================== PERMISSION CHECKS ====================

    private void checkAndRequestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            // Izin sudah diberikan
            openCamera();
        } else {
            // Minta izin
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {
                // Tampilkan penjelasan kenapa butuh izin
                new AlertDialog.Builder(this)
                        .setTitle("Izin Kamera Diperlukan")
                        .setMessage("Aplikasi membutuhkan izin kamera untuk mengambil foto kenangan.")
                        .setPositiveButton("Berikan Izin", (dialog, which) -> {
                            ActivityCompat.requestPermissions(this,
                                    new String[]{Manifest.permission.CAMERA},
                                    REQUEST_PERMISSION_CAMERA);
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            } else {
                // Langsung minta izin
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA},
                        REQUEST_PERMISSION_CAMERA);
            }
        }
    }

    private void checkAndRequestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ menggunakan READ_MEDIA_IMAGES
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        REQUEST_PERMISSION_STORAGE);
            }
        } else {
            // Android 12 ke bawah
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                        Manifest.permission.READ_EXTERNAL_STORAGE)) {
                    new AlertDialog.Builder(this)
                            .setTitle("Izin Penyimpanan Diperlukan")
                            .setMessage("Aplikasi membutuhkan izin untuk mengakses galeri foto.")
                            .setPositiveButton("Berikan Izin", (dialog, which) -> {
                                ActivityCompat.requestPermissions(this,
                                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                                        REQUEST_PERMISSION_STORAGE);
                            })
                            .setNegativeButton("Batal", null)
                            .show();
                } else {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                            REQUEST_PERMISSION_STORAGE);
                }
            }
        }
    }

    private void checkAndRequestAudioPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            // Izin sudah diberikan
            if (isRecording) {
                stopRecording();
            } else {
                startRecording();
            }
        } else {
            // Minta izin
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)) {
                new AlertDialog.Builder(this)
                        .setTitle("Izin Mikrofon Diperlukan")
                        .setMessage("Aplikasi membutuhkan izin mikrofon untuk merekam pesan suara.")
                        .setPositiveButton("Berikan Izin", (dialog, which) -> {
                            ActivityCompat.requestPermissions(this,
                                    new String[]{Manifest.permission.RECORD_AUDIO},
                                    REQUEST_PERMISSION_AUDIO);
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.RECORD_AUDIO},
                        REQUEST_PERMISSION_AUDIO);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            switch (requestCode) {
                case REQUEST_PERMISSION_CAMERA:
                    // Izin kamera diberikan
                    openCamera();
                    break;

                case REQUEST_PERMISSION_STORAGE:
                    // Izin storage diberikan
                    openGallery();
                    break;

                case REQUEST_PERMISSION_AUDIO:
                    // Izin audio diberikan, mulai rekam
                    startRecording();
                    break;
            }
        } else {
            // Izin ditolak
            String message = "";
            switch (requestCode) {
                case REQUEST_PERMISSION_CAMERA:
                    message = "Izin kamera ditolak. Tidak dapat mengambil foto.";
                    break;
                case REQUEST_PERMISSION_STORAGE:
                    message = "Izin penyimpanan ditolak. Tidak dapat membuka galeri.";
                    break;
                case REQUEST_PERMISSION_AUDIO:
                    message = "Izin mikrofon ditolak. Tidak dapat merekam suara.";
                    break;
            }

            if (!message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();

                // Tawarkan untuk buka pengaturan
                new AlertDialog.Builder(this)
                        .setTitle("Izin Diperlukan")
                        .setMessage(message + "\n\nBuka pengaturan untuk memberikan izin?")
                        .setPositiveButton("Buka Pengaturan", (dialog, which) -> {
                            openAppSettings();
                        })
                        .setNegativeButton("Nanti", null)
                        .show();
            }
        }
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    // ==================== CAMERA & GALLERY ====================

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                ex.printStackTrace();
                Toast.makeText(this, "Gagal membuat file foto", Toast.LENGTH_SHORT).show();
                return;
            }

            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        getPackageName() + ".provider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        } else {
            Toast.makeText(this, "Tidak ada aplikasi kamera", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent pickPhotoIntent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickPhotoIntent.setType("image/*");
        startActivityForResult(pickPhotoIntent, REQUEST_IMAGE_PICK);
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "IMG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                // Foto dari kamera
                if (currentPhotoPath != null && new File(currentPhotoPath).exists()) {
                    dbHelper.saveHopeBoxItem("photo", currentPhotoPath, "");
                    loadItems();
                    Toast.makeText(this, "Foto kenangan tersimpan!", Toast.LENGTH_SHORT).show();
                    findViewById(android.R.id.content).announceForAccessibility("Foto berhasil ditambahkan");
                    currentPhotoPath = null;
                }
            } else if (requestCode == REQUEST_IMAGE_PICK && data != null && data.getData() != null) {
                // Foto dari galeri
                Uri selectedImageUri = data.getData();
                try {
                    File destFile = createImageFile();
                    copyFileFromUri(selectedImageUri, destFile);

                    dbHelper.saveHopeBoxItem("photo", destFile.getAbsolutePath(), "");
                    loadItems();
                    Toast.makeText(this, "Foto dari galeri tersimpan!", Toast.LENGTH_SHORT).show();
                    findViewById(android.R.id.content).announceForAccessibility("Foto dari galeri berhasil ditambahkan");
                    currentPhotoPath = null;
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Gagal menyimpan foto", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void copyFileFromUri(Uri sourceUri, File destFile) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(sourceUri);
        FileOutputStream outputStream = new FileOutputStream(destFile);

        byte[] buffer = new byte[4096];
        int length;
        while ((length = inputStream.read(buffer)) > 0) {
            outputStream.write(buffer, 0, length);
        }

        outputStream.close();
        inputStream.close();
    }

    // ==================== VOICE RECORDING ====================

    private void startRecording() {
        audioFilePath = getExternalFilesDir(Environment.DIRECTORY_MUSIC).getAbsolutePath() +
                "/AUDIO_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".3gp";

        // Pastikan direktori ada
        File musicDir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (!musicDir.exists()) {
            musicDir.mkdirs();
        }

        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        mediaRecorder.setOutputFile(audioFilePath);

        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;

            Button voiceBtn = findViewById(R.id.btn_add_voice);
            voiceBtn.setText("STOP REKAM");
            voiceBtn.setBackgroundColor(0xFFE74C3C);
            voiceBtn.setTextColor(0xFFFFFFFF);
            voiceBtn.setContentDescription("Stop merekam pesan suara");

            Toast.makeText(this, "Merekam... Klik STOP untuk selesai", Toast.LENGTH_LONG).show();
            findViewById(android.R.id.content).announceForAccessibility("Merekam pesan suara, klik tombol stop untuk selesai");
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal memulai rekaman: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
                isRecording = false;

                Button voiceBtn = findViewById(R.id.btn_add_voice);
                voiceBtn.setText("Suara");
                voiceBtn.setBackgroundColor(0xFF5B9BD5);
                voiceBtn.setTextColor(0xFFFFFFFF);
                voiceBtn.setContentDescription("Rekam pesan suara");

                dbHelper.saveHopeBoxItem("voice", audioFilePath, "");
                loadItems();

                Toast.makeText(this, "Rekaman suara tersimpan!", Toast.LENGTH_SHORT).show();
                findViewById(android.R.id.content).announceForAccessibility("Pesan suara berhasil direkam dan disimpan");
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Gagal menyimpan rekaman", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ==================== TEXT MESSAGE ====================

    private void showAddTextDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_text, null);
        EditText textInput = dialogView.findViewById(R.id.hope_text_input);

        builder.setView(dialogView)
                .setTitle("Tambah Pesan Positif")
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String text = textInput.getText().toString().trim();
                    if (!text.isEmpty()) {
                        dbHelper.saveHopeBoxItem("text", "", text);
                        loadItems();
                        Toast.makeText(this, "Pesan positif tersimpan!", Toast.LENGTH_SHORT).show();
                        findViewById(android.R.id.content).announceForAccessibility("Pesan berhasil disimpan");
                    } else {
                        Toast.makeText(this, "Pesan tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // ==================== LOAD & PLAY ====================

    private void loadItems() {
        List<Map<String, String>> items = dbHelper.getHopeBoxItems();
        if (adapter == null) {
            adapter = new HopeBoxAdapter(items);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateData(items);
        }

        if (items.isEmpty()) {
            Toast.makeText(this, "Kotak harapan masih kosong. Tambahkan kenangan baik!", Toast.LENGTH_SHORT).show();
        }
    }

    private void playAudio(String filePath) {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(filePath);
            mediaPlayer.prepare();
            mediaPlayer.start();
            Toast.makeText(this, "Memutar rekaman...", Toast.LENGTH_SHORT).show();
            findViewById(android.R.id.content).announceForAccessibility("Memutar pesan suara");

            mediaPlayer.setOnCompletionListener(mp -> {
                Toast.makeText(this, "Selesai memutar", Toast.LENGTH_SHORT).show();
            });
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal memutar rekaman", Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== ADAPTER ====================

    class HopeBoxAdapter extends RecyclerView.Adapter<HopeBoxAdapter.ViewHolder> {

        private List<Map<String, String>> items;

        public HopeBoxAdapter(List<Map<String, String>> items) {
            this.items = items;
        }

        public void updateData(List<Map<String, String>> newItems) {
            this.items = newItems;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_hope_box, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Map<String, String> item = items.get(position);
            String type = item.get("type");
            String date = item.get("date");
            String time = item.get("time");
            String content = item.get("content");
            String filePath = item.get("file_path");

            // Format tanggal
            try {
                Date dateObj = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date);
                String formattedDate = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID")).format(dateObj);
                holder.dateTime.setText(formattedDate + " • " + time);
            } catch (Exception e) {
                holder.dateTime.setText(date + " " + time);
            }

            String itemDescription = "";

            switch (type) {
                case "photo":
                    holder.typeIcon.setText("[FOTO KENANGAN]");
                    holder.typeIcon.setTextColor(0xFF3498DB);
                    holder.contentPreview.setText("Ketuk untuk melihat foto");
                    itemDescription = "Foto kenangan dari tanggal " + date + ". Ketuk untuk melihat.";
                    holder.contentPreview.setContentDescription(itemDescription);
                    holder.itemView.setContentDescription(itemDescription);
                    holder.itemView.setOnClickListener(v -> {
                        try {
                            File photoFile = new File(filePath);
                            if (photoFile.exists()) {
                                Uri photoUri = FileProvider.getUriForFile(HopeBoxActivity.this,
                                        getPackageName() + ".provider", photoFile);
                                Intent viewIntent = new Intent(Intent.ACTION_VIEW);
                                viewIntent.setDataAndType(photoUri, "image/*");
                                viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                startActivity(viewIntent);
                            } else {
                                Toast.makeText(HopeBoxActivity.this, "File foto tidak ditemukan", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(HopeBoxActivity.this, "Gagal membuka foto", Toast.LENGTH_SHORT).show();
                        }
                    });
                    break;

                case "voice":
                    holder.typeIcon.setText("[PESAN SUARA]");
                    holder.typeIcon.setTextColor(0xFFE67E22);
                    holder.contentPreview.setText("Ketuk untuk memutar rekaman");
                    itemDescription = "Pesan suara dari tanggal " + date + ". Ketuk untuk memutar.";
                    holder.contentPreview.setContentDescription(itemDescription);
                    holder.itemView.setContentDescription(itemDescription);
                    holder.itemView.setOnClickListener(v -> {
                        File audioFile = new File(filePath);
                        if (audioFile.exists()) {
                            playAudio(filePath);
                        } else {
                            Toast.makeText(HopeBoxActivity.this, "File rekaman tidak ditemukan", Toast.LENGTH_SHORT).show();
                        }
                    });
                    break;

                case "text":
                    holder.typeIcon.setText("[PESAN POSITIF]");
                    holder.typeIcon.setTextColor(0xFF2ECC71);
                    String previewText = content.length() > 80 ?
                            content.substring(0, 80) + "..." : content;
                    holder.contentPreview.setText(previewText);
                    itemDescription = "Pesan: " + previewText + ". Dari tanggal " + date + ". Ketuk untuk membaca lengkap.";
                    holder.contentPreview.setContentDescription(itemDescription);
                    holder.itemView.setContentDescription(itemDescription);
                    holder.itemView.setOnClickListener(v -> {
                        new AlertDialog.Builder(HopeBoxActivity.this)
                                .setTitle("Pesan Positif")
                                .setMessage(content + "\n\n" + date + " • " + time)
                                .setPositiveButton("Tutup", null)
                                .show();
                    });
                    break;
            }

            // Long click untuk hapus
            holder.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(HopeBoxActivity.this)
                        .setTitle("Hapus Kenangan")
                        .setMessage("Apakah kamu yakin ingin menghapus kenangan ini?")
                        .setPositiveButton("Hapus", (dialog, which) -> {
                            int itemId = Integer.parseInt(item.get("id"));
                            // Hapus file fisik jika ada
                            if (type.equals("photo") || type.equals("voice")) {
                                File file = new File(filePath);
                                if (file.exists()) {
                                    file.delete();
                                }
                            }
                            dbHelper.deleteHopeBoxItem(itemId);
                            loadItems();
                            Toast.makeText(HopeBoxActivity.this, "Kenangan dihapus", Toast.LENGTH_SHORT).show();
                            findViewById(android.R.id.content).announceForAccessibility("Item dihapus dari kotak harapan");
                        })
                        .setNegativeButton("Batal", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return items != null ? items.size() : 0;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView typeIcon, contentPreview, dateTime;

            ViewHolder(View itemView) {
                super(itemView);
                typeIcon = itemView.findViewById(R.id.type_icon);
                contentPreview = itemView.findViewById(R.id.content_preview);
                dateTime = itemView.findViewById(R.id.date_time);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (mediaRecorder != null) {
            try {
                mediaRecorder.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
            mediaRecorder = null;
        }
    }
}