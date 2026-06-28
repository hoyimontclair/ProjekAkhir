# App Mental Care

Kamilia Hoyi
231011400182
06TPLP004

Aplikasi mobile Android sederhana untuk membantu individu dengan kondisi kesehatan mental (BPD, Bipolar, Anxiety, Depresi) dalam memantau dan mengelola kondisi emosional sehari-hari.

## Daftar Isi

- [Tentang Aplikasi](#tentang-aplikasi)
- [Fitur](#fitur)
- [Tangkapan Layar](#tangkapan-layar)
- [Teknologi](#teknologi)
- [Struktur Proyek](#struktur-proyek)
- [Cara Install](#cara-install)
- [Cara Penggunaan](#cara-penggunaan)
- [Aksesibilitas](#aksesibilitas)
- [Build Sendiri](#build-sendiri)
- [Lisensi](#lisensi)
- [Kontak](#kontak)

## Tentang Aplikasi

Mental Care adalah aplikasi *offline-first* yang dirancang sebagai alat bantu pendamping kesehatan mental. Aplikasi ini bukan pengganti terapi profesional, melainkan tools yang membantu pengguna:

- Mencatat dan melacak suasana hati harian
- Mendapatkan panduan grounding saat krisis
- Menjaga rutinitas dasar tetap terjaga
- Menyimpan kenangan positif sebagai penguat mental
- Membagikan laporan kepada tenaga kesehatan

> ⚠️ **Disclaimer:** Aplikasi ini tidak menyediakan diagnosis medis, terapi, atau konsultasi psikologis.

## Fitur

### 1. Catat Suasana Hati (Mood Logger)
- 5 level mood: Sangat Baik, Baik, Biasa, Buruk, Sangat Buruk
- Catatan harian opsional
- Tercatat dengan tanggal dan jam otomatis
- Tombol "Selesai" untuk konfirmasi sebelum menyimpan

### 2. Tombol Darurat - Grounding Cepat
- Teknik grounding 5-4-3-2-1 yang direkomendasikan psikolog
- 5 langkah: Lihat, Raba, Dengar, Cium, Rasa
- Tampilan layar hitam tanpa distraksi
- Bisa diakses kapan saja, tanpa internet

### 3. Rutinitas Harian
- 3 checklist sederhana: Makan, Minum Obat, Keluar Rumah
- Progress tracker visual (0/3 - 3/3)
- Tidak auto-save, perlu klik "Selesai"
- Data untuk memantau kepatuhan obat

### 4. Kotak Harapan (Hope Box)
- **Foto Kenangan** - Ambil dari kamera atau pilih dari galeri
- **Pesan Suara** - Rekam dan putar ulang pesan penyemangat
- **Pesan Positif** - Tulis afirmasi atau kutipan untuk diri sendiri
- Semua item tercatat dengan tanggal
- Long-press untuk menghapus

### 📊 5. Ekspor Laporan PDF
- Ringkasan mood mingguan otomatis
- Statistik: rata-rata mood, frekuensi, indikator bintang
- Format PDF profesional dengan watermark
- Share langsung via WhatsApp, Email, atau aplikasi lain

---

## Tangkapan Layar

```
┌─────────────────────────┐  ┌─────────────────────────┐
│   PENDAMPING MENTAL     │  │  Bagaimana suasana      │
│                         │  │  hatimu hari ini?       │
│  [SAYA BUTUH BANTUAN]   │  │                         │
│                         │  │  [Sangat Baik]          │
│  ┌ Catat Suasana Hati ┐ │  │  [Baik]                 │
│  └────────────────────┘ │  │  [Biasa]                │
│  ┌ Rutinitas Harian   ┐ │  │  [Buruk]                │
│  └────────────────────┘ │  │  [Sangat Buruk]         │
│  ┌ Kotak Harapan      ┐ │  │                         │
│  └────────────────────┘ │  │  [Ceritakan sedikit...] │
│  ┌ Bagikan Ringkasan  ┐ │  │                         │
│  └────────────────────┘ │  │  [     SELESAI     ]    │
│                         │  │                         │
└─────────────────────────┘  └─────────────────────────┘
    Halaman Utama               Catat Suasana Hati
```

---

## Teknologi

| Komponen | Teknologi |
|----------|-----------|
| **Bahasa** | Java 8 |
| **UI** | XML Layout, Material Design 3, ConstraintLayout |
| **Database** | SQLite (SQLiteOpenHelper) |
| **PDF** | Android PdfDocument API (built-in) |
| **Kamera** | Camera Intent + FileProvider |
| **Audio** | MediaRecorder + MediaPlayer |
| **Aksesibilitas** | TalkBack, AccessibilityService |
| **Build** | Gradle Kotlin DSL |
| **Min SDK** | API 27 (Android 8.1 Oreo) |
| **Target SDK** | API 34 (Android 14) |

---

## Struktur Proyek

```
ProjekAkhir/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/id/kamilia_hoyi/projekakhir/
│           │   ├── MainActivity.java              # Halaman utama & navigasi
│           │   ├── MoodLoggerActivity.java         # Pencatat suasana hati
│           │   ├── GroundingActivity.java          # Panduan grounding 5 langkah
│           │   ├── HopeBoxActivity.java            # Kotak harapan (foto/suara/pesan)
│           │   ├── RoutineTrackerActivity.java     # Checklist rutinitas harian
│           │   ├── ExportActivity.java             # Generate & share laporan PDF
│           │   ├── database/
│           │   │   └── DatabaseHelper.java         # Manajemen database SQLite
│           │   └── utils/
│           │       ├── AccessibilityUtils.java      # Helper aksesibilitas
│           │       └── PDFGenerator.java            # Pembuat file PDF
│           └── res/
│               ├── layout/
│               │   ├── activity_main.xml
│               │   ├── activity_mood_logger.xml
│               │   ├── activity_grounding.xml
│               │   ├── activity_routine_tracker.xml
│               │   ├── activity_hope_box.xml
│               │   ├── activity_export.xml
│               │   ├── item_hope_box.xml
│               │   └── dialog_add_text.xml
│               ├── values/
│               │   ├── colors.xml
│               │   ├── strings.xml
│               │   └── themes.xml
│               └── xml/
│                   └── file_paths.xml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Cara Install

### Install APK Langsung

1. Download file APK dari [Releases](https://github.com/hoyimontclair/ProjekAkhir/releases/tag/v1.0.0)
2. Buka file APK di HP Android
3. Izinkan instalasi dari sumber tidak dikenal
4. Klik Install
5. Buka aplikasi

### Syarat Minimum

- Android 8.1 (Oreo) atau lebih baru
- RAM 1GB+
- Ruang penyimpanan 50MB
- Kamera & mikrofon (opsional, untuk fitur Kotak Harapan)

---

## Cara Penggunaan

### Pertama Kali Buka
Aplikasi langsung menampilkan halaman utama tanpa perlu login/registrasi.

### Mencatat Mood
1. Buka menu **Catat Suasana Hati**
2. Pilih salah satu mood (Sangat Baik - Sangat Buruk)
3. Tulis catatan jika perlu
4. Klik **Selesai**

### Saat Krisis
1. Klik tombol merah **SAYA BUTUH BANTUAN**
2. Ikuti 5 langkah grounding satu per satu
3. Klik **Lanjut** untuk langkah berikutnya
4. Klik **Selesai** setelah tenang

### Menjaga Rutinitas
1. Buka **Rutinitas Harian**
2. Centang kegiatan yang sudah dilakukan
3. Klik **Selesai** untuk menyimpan

### Menambah Kenangan
1. Buka **Kotak Harapan**
2. Pilih jenis: Foto / Suara / Pesan
3. Untuk foto: pilih Kamera atau Galeri
4. Untuk suara: klik rekam, klik STOP jika selesai
5. Untuk pesan: tulis, klik Simpan

### Ekspor Laporan
1. Buka **Bagikan Ringkasan**
2. Lihat ringkasan mingguan
3. Klik **Bagikan ke Terapis**
4. Pilih aplikasi tujuan (WhatsApp, Email, dll)

---

## Aksesibilitas

Aplikasi dirancang dengan memperhatikan kebutuhan pengguna dengan keterbatasan:

| Fitur | Implementasi |
|-------|-------------|
| **TalkBack** | Semua elemen punya `contentDescription` |
| **Touch Target** | Minimal 48dp untuk semua tombol |
| **Kontras Warna** | Rasio minimal 4.5:1 |
| **Font** | Sans-serif, ukuran 16-24sp |
| **Navigasi** | Dukungan Switch Access & D-Pad |
| **Feedback** | Announcement suara untuk setiap aksi |
| **Tanpa Emoji** | Kompatibel dengan screen reader |

---

## Build Sendiri

### Prasyarat
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17
- Gradle 8.5

### Langkah Build

```bash
# Clone repository
git clone https://github.com/username/ProjekAkhir.git

# Buka di Android Studio
File → Open → Pilih folder ProjekAkhir

# Sync Gradle
File → Sync Project with Gradle Files

# Build APK
Build → Build Bundle(s) / APK(s) → Build APK(s)

# APK ada di
app/build/outputs/apk/debug/app-debug.apk
```

### Konfigurasi Penting

```kotlin
// app/build.gradle.kts
minSdk = 27        // Android 8.1
targetSdk = 34     // Android 14
applicationId = "id.kamilia_hoyi.projekakhir"
```

---

## Database

Aplikasi menggunakan SQLite dengan 3 tabel:

### Tabel: mood_logs
| Kolom | Tipe | Deskripsi |
|-------|------|-----------|
| id | INTEGER | Primary key auto increment |
| date | TEXT | Tanggal (YYYY-MM-DD) |
| time | TEXT | Jam (HH:mm) |
| mood_level | INTEGER | Level mood (1-5) |
| note | TEXT | Catatan user |

### Tabel: routine_tracker
| Kolom | Tipe | Deskripsi |
|-------|------|-----------|
| id | INTEGER | Primary key auto increment |
| date | TEXT | Tanggal (YYYY-MM-DD) |
| task1 | INTEGER | Makan (0/1) |
| task2 | INTEGER | Minum Obat (0/1) |
| task3 | INTEGER | Keluar Rumah (0/1) |

### Tabel: hope_box
| Kolom | Tipe | Deskripsi |
|-------|------|-----------|
| id | INTEGER | Primary key auto increment |
| type | TEXT | Jenis (photo/voice/text) |
| file_path | TEXT | Path file |
| content | TEXT | Isi pesan teks |
| date | TEXT | Tanggal (YYYY-MM-DD) |
| time | TEXT | Jam (HH:mm) |

---

## Izin yang Diperlukan

| Izin | Digunakan Untuk |
|------|----------------|
| `CAMERA` | Mengambil foto kenangan |
| `RECORD_AUDIO` | Merekam pesan suara |
| `READ_EXTERNAL_STORAGE` | Memilih foto dari galeri (Android 12-) |
| `READ_MEDIA_IMAGES` | Memilih foto dari galeri (Android 13+) |
| `POST_NOTIFICATIONS` | Notifikasi pengingat rutinitas (Android 13+) |

---

## Fitur Keamanan & Privasi

- ✅ 100% offline - data hanya di HP pengguna
- ✅ Tidak ada pengumpulan data
- ✅ Tidak ada koneksi internet
- ✅ Tidak ada iklan
- ✅ Tidak ada analitik
- ✅ FileProvider untuk share file aman
- ✅ File disimpan di storage pribadi aplikasi

---

## Batasan

- Aplikasi bukan alat diagnostik medis
- Tidak ada sinkronisasi cloud (semua data lokal)
- Tidak ada fitur backup otomatis
- Fitur kotak harapan memerlukan izin tambahan
- Audio menggunakan format 3GP (ukuran kecil)

---

## Rencana Pengembangan

- [ ] Backup & restore data
- [ ] Tema gelap (dark mode) otomatis
- [ ] Grafik mood visual
- [ ] Pengingat minum obat dengan alarm
- [ ] Ekspor ke format CSV
- [ ] Multi-bahasa (English)
- [ ] Widget layar utama

---

## Kontak

**Kamilia Hoyi**

- Email: hoyikamilia@email.com
- GitHub: [github.com/hoyimontclair(https://github.com/hoyimontclair)
