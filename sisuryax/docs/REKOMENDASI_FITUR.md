# 🌟 Daftar Rekomendasi & Tracking Fitur SisuryaX

Dokumen roadmap fitur SisuryaX. Daftar ini dilengkapi dengan kotak centang `[x]` untuk fitur yang sudah selesai dan `[ ]` untuk fitur yang siap dieksekusi selanjutnya.

---

## 📌 Prinsip Utama Arsitektur SisuryaX
1. **Zero / Ultra-Low Firebase Burden:** Firebase RTDB hanya menangani sinyal perintah teks berukuran sangat kecil. File berat (audio, gambar, log, dump) ditangani langsung oleh Server Backend (RAM/Temp Cache) tanpa membebani kuota Firebase.
2. **Liquid Glass UI:** Menggunakan komponen kartu kaca transparan, border halus, blur efek, serta ikon material vektor tanpa emoji kaku.
3. **Non-Destructive Update:** Penambahan fitur baru tidak boleh merusak, merombak, atau mematahkan fitur lama yang sudah stabil.

---

## ✅ Fitur yang Sudah Selesai (Completed)

- [x] **File Manager Explorer** (Membaca struktur folder, SD card, dan direktori file HP target).
- [x] **Buka URL Otomatis** (Membuka tautan web langsung di browser target).
- [x] **🔔 Log Notifikasi Masuk (Realtime)** (Membaca notifikasi WhatsApp, Gmail, sistem, dll. secara realtime dari HP target + tombol Hapus/Clear All).
- [x] **🎙️ Rekam Suara Sekitar HP Target (Ambient Mic Record)**
  - Pilihan durasi: 10 detik, 30 detik, 60 detik, dan durasi kustom.
  - Teks tombol: "REKAM" (saat merekam: "MEREKAM...").
  - 100% Temp Only: File langsung terhapus dari HP target setelah upload.
  - Auto-play: Hasil rekaman otomatis langsung terputar di HP Admin seketika.

---

## 🚀 Daftar Rekomendasi Fitur Baru (Ready to Implement)

### 📸 Kategori 1: Surveillance & Visual Remote
- [ ] **1. Tangkap Foto Senyap (Silent Camera Snapshot - Temp Only)**
  - Ambil foto kamera depan / belakang secara diam-diam tanpa preview, tanpa suara shutter, dan tanpa flash.
  - Foto dikirim via Backend RAM Cache dan langsung tampil di popup Admin, file lokal target langsung dihapus (*Zero Footprint*).
- [ ] **2. Tangkapan Layar Langsung (Silent Screenshot - Temp Only)**
  - Mengambil cuplikan screenshot layar yang sedang aktif di HP target saat itu juga secara real-time.
  - Gambar langsung muncul di dialog Liquid Glass Admin.
- [ ] **3. Fake Screen Off / Layar Palsu (Blackout Overlay)**
  - Menampilkan overlay hitam pekat 100% fullscreen di HP target yang membuat target mengira HP-nya mati/layar mati, padahal sistem di latar belakang tetap aktif.
- [ ] **4. Live Screen Stream (WebRTC Video Streaming)**
  - Menyiarkan layar HP target secara live video streaming ke dashboard Admin SisuryaX menggunakan jalur WebRTC relay backend.

---

### 🔊 Kategori 2: Audio & Audio Control Remote
- [ ] **5. Pengatur Volume Jarak Jauh (Audio Volume Remote Slider)**
  - Slider interaktif di Admin untuk mengatur volume target (Media, Ringtone, Alarm, Notifikasi) dari 0% sampai 100%.
  - Dilengkapi tombol *Mute Instant* (senyapkan semua suara) dan tombol *Max Volume* (100% volume penuh sebelum memutar TTS/Musik).
- [ ] **6. Sirine Alarm Darurat (Loud Siren Alert)**
  - Membunyikan nada sirine kencang terus-menerus di HP target meski HP dalam keadaan mode Getar/Hening (*Do Not Disturb bypass*).
- [ ] **7. Rekam Panggilan Otomatis (Call Audio Sniffer)**
  - Otomatis merekam suara saat ada panggilan telepon aktif dan mengirimkannya ke backend RAM cache.

---

### ⚙️ Kategori 3: System Control & Quick Action
- [x] **8. Kunci Layar Target (Lock Screen Remote / LOCKER)**
  - Mengunci layar HP target seketika dengan PIN kustom 6 digit dari dashboard Admin.
  - Target terkunci dengan Fullscreen Overlay yang memblokir navigasi hingga PIN 6 digit yang benar dimasukkan.
  - Admin memiliki opsi "Buka Paksa" (Force Unlock) instan via Remote RTDB.
- [x] **9. Buka Aplikasi Terpasang (Quick App Launcher)**
  - Di dalam daftar *APLIKASI*, hanya menampilkan nama aplikasi dengan tombol *"Buka"* untuk meluncurkan aplikasi tertentu (misal: WhatsApp, YouTube, Setelan) langsung di layar target. (Selesai diimplementasikan)
- [ ] **10. Kirim SMS Jarak Jauh (Remote SMS Dispatcher)**
  - Mengetik nomor tujuan dan pesan teks dari Admin, lalu HP target yang mengirimkan SMS secara langsung.
- [ ] **11. Set / Inject Clipboard (Tempel Teks ke Target)**
  - Mengirimkan teks atau tautan URL dari Admin agar langsung disalin ke clipboard target.
- [ ] **12. Custom System Alert Dialog (Pop-up Peringatan Sistem)**
  - Menampilkan dialog peringatan sistem resmi di layar HP target dengan judul dan isi pesan bebas dari Admin (misal: *"Peringatan Sistem: Baterai Memerlukan Kalibrasi"*).

---

### 📊 Kategori 4: Intelijen Perangkat & Sensor Realtime
- [ ] **13. Info Baterai & Daya Detail (Live Battery Health)**
  - Menampilkan persentase daya, status colokan (*AC/USB/Wireless Charging*), suhu baterai (°C), dan voltase.
- [ ] **14. Live Hardware Sensors (Sensor Cahaya & Gerak)**
  - **Sensor Cahaya (Lux):** Mengetahui apakah HP sedang di dalam saku/tas (0 lux) atau di ruangan terang.
  - **Akselerometer (Gerakan):** Mengetahui apakah HP diam di meja atau sedang dibawa berjalan/bergerak.
- [ ] **15. Ping & Status Jaringan (Network Latency Meter)**
  - Mengukur ping (ms) antara HP target dan backend, serta mendeteksi SSID Wi-Fi atau jaringan seluler yang digunakan.
- [x] **16. Lokasi GPS Instan (Live Coordinates / Map View)**
  - Menampilkan titik koordinat latitude & longitude realtime target dengan tampilan peta interaktif dan tombol langsung buka rute di Google Maps. (Selesai diimplementasikan)
- [ ] **17. Keylogger via Accessibility Service**
  - Mencatat input ketikan teks target di aplikasi apa pun (chat, pencarian, catatan) dan menyimpannya secara offline sebelum disinkronkan ke backend.
