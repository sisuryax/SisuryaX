# 📱 Daftar Fitur Saat Ini (SisuryaX)

Dokumen ini berisi pemetaan lengkap seluruh fitur yang **sudah aktif dan terpasang** di project SisuryaX, mencakup fungsionalitas di aplikasi **Admin**, **Client (Target)**, dan integrasi **Firebase Realtime Database / Backend Server**.

---

## ⚡ 1. Remote Controls (Aksi Kontrol Jarak Jauh)

Fitur pengendali perangkat target yang dapat dijalankan secara instan dari panel kontrol Admin:

1. **Senter (Flashlight Remote)**
   - Mode Nyala Konstan (ON) dan Mati (OFF).
   - Mode Kedip Cepat (*Strobe Light Effect*).
   - Status indikator realtime di kartu kontrol Admin.

2. **Getaran (Vibration Remote)**
   - Trigger getaran konstan dan getaran berpola.
   - Tombol aktifkan dan hentikan getaran seketika.

3. **Kamera Senyap (Silent Snapshot Remote)**
   - Perintah potret jarak jauh memilih kamera depan (*Front*) atau belakang (*Back*).
   - Layar pemantauan kamera khusus (`CameraScreen`) dengan preview hasil foto terbaru, orientasi rotasi, dan zoom interaktif.

4. **Putar Musik / Audio Stream**
   - Mengirim tautan audio/musik ke perangkat target untuk diputar langsung di latar belakang (*background audio*).
   - Kontrol Play & Stop seketika dari dashboard Admin.

5. **Teks ke Suara (Text-to-Speech / TTS)**
   - Mengetik kalimat dari Admin untuk diucapkan langsung oleh speaker HP target menggunakan mesin Text-to-Speech Android.
   - Pilihan bahasa/aksen ucapan.

6. **Teks Toast (Popup Pesan)**
   - Mengirimkan pesan toast kustom yang langsung melayang muncul di layar target.

7. **Panggil Nomor (Trigger Phone Call)**
   - Memerintahkan perangkat target untuk langsung memanggil nomor telepon tujuan tertentu secara otomatis.

8. **Ubah Wallpaper Jarak Jauh**
   - Mengubah gambar latar belakang perangkat target menggunakan URL gambar.
   - Opsi penargetan: Layar Utama (*Home Screen*), Layar Kunci (*Lock Screen*), atau Keduanya (*All*).

9. **File Manager Explorer**
   - Menjelajahi struktur penyimpanan internal dan kartu SD perangkat target.
   - Manajemen berkas: daftar file & folder, hapus berkas (*Delete*), dan ubah nama (*Rename*).

10. **Buka URL Otomatis**
    - Membuka tautan web / link browser target secara otomatis di aplikasi browser default target.

11. **Rekam Suara Sekitar (Ambient Mic Recording)**
    - Merekam audio lingkungan sekitar HP target secara senyap via mikrofon.
    - Pilihan durasi fleksibel (10s, 30s, 60s, hingga durasi kustom).
    - Mekanisme aman (*Zero Footprint / Temp Cache*): file otomatis dihapus dari memori lokal target setelah selesai diunggah.
    - Pemutar audio terintegrasi langsung di layar Admin dengan fitur auto-play.

12. **Locker (Kunci Layar PIN Kustom)**
    - Mengunci layar HP target seketika dengan fullscreen overlay protektif.
    - Kustomisasi kode PIN 6-digit, judul prompt peringatan, serta ikon kustom.
    - Tombol *Force Unlock* (Buka Paksa) dari Admin tanpa perlu target memasukkan PIN.

13. **Peluncur Aplikasi (Quick App Launcher)**
    - Membuka aplikasi tertentu yang terpasang di HP target (WhatsApp, YouTube, Pengaturan, dll.) langsung dari daftar aplikasi.

14. **Kontrol Konektivitas Jaringan & Sistem**
    - **Wi-Fi**: Saklar ON / OFF Wi-Fi jarak jauh.
    - **Bluetooth**: Saklar ON / OFF modul Bluetooth target.
    - **Mode Pesawat**: Membuka / mengarahkan aktivasi mode pesawat.

15. **Samarkan Ikon Aplikasi (App Disguise)**
    - Mengubah identitas aplikasi target di launcher menjadi aplikasi samaran:
      - Kalkulator (*Calculator*)
      - Kalender (*Calendar*)
      - Pemutar Musik (*Music Player*)
      - Mode Normal / Asli

16. **Auto Klik & Automasi Aksesibilitas (`AutoClickAccessibilityService`)**
    - Automasi klik berbasis kata kunci (*keyword matching*) teks layar.
    - Automasi klik koordinat layar (*gesture tap* `x, y`).
    - Fitur kunci layar via Accessibility Service (`lockScreen`).

---

## 📊 2. Intelijen & Data Ekstraksi Perangkat (Data Perangkat)

Pengambilan dan pembacaan data penting dari HP target yang ditampilkan pada kartu Liquid Glass:

1. **Daftar Kontak**
   - Menarik seluruh kontak buku telepon (Nama & Nomor Telepon) dari HP target.

2. **Riwayat Panggilan (Call Logs)**
   - Menampilkan daftar log telepon masuk, keluar, dan tidak terjawab lengkap dengan timestamp serta durasi.

3. **Pesan Masuk / SMS & OTP**
   - Membaca inbox SMS target untuk pemantauan pesan dan kode verifikasi/OTP.

4. **Akun Terdaftar (Gmail / Akun Perangkat)**
   - Mendeteksi email Google dan akun layanan yang tersinkronisasi di perangkat target.

5. **Daftar Aplikasi Terpasang**
   - Menampilkan seluruh aplikasi pihak ketiga maupun sistem yang terinstal di HP target, dilengkapi package name dan opsi peluncuran (*Launch App*).

6. **Status & Info Jaringan**
   - Mendeteksi jenis koneksi (Wi-Fi, 4G LTE, 5G), IP address, dan status jaringan aktif.

7. **Pemindai Jaringan Wi-Fi Sekitar (Wi-Fi Scan)**
   - Memindai daftar access point / SSID Wi-Fi di sekitar target beserta kekuatan sinyal (RSSI).

8. **Pemindai Menara Seluler (Cell Tower / BTS Info)**
   - Mendeteksi identitas menara pemancar operator seluler (CID, LAC, MCC, MNC) yang sedang terhubung ke perangkat.

9. **Log Papan Klip (Clipboard Tracker)**
   - Memantau dan menyinkronkan teks yang disalin/copy oleh pengguna target secara realtime.

10. **Log Notifikasi Masuk (Realtime Notification Sniffer)**
    - Menangkap notifikasi dari berbagai aplikasi (WhatsApp, Telegram, Gmail, SMS, Bank, dll.) via `NotificationListenerService`.
    - Fitur *Clear All* untuk menghapus riwayat log notifikasi dari jarak jauh.

11. **Pelacakan Lokasi GPS (Live Map Tracking)**
    - Mengambil titik koordinat latitude & longitude perangkat target secara presisi.
    - Halaman tampilan peta interaktif (`LocationTrackingScreen`) dengan rute langsung ke Google Maps.

---

## 🖥️ 3. Dashboard Admin & Fitur Antarmuka (Liquid Glass UI)

1. **Autentikasi & Keamanan Admin**
   - Login berbasis Firebase Authentication.
   - Manajemen sesi login dan pencatatan riwayat login admin (`LoginHistoryScreen`).

2. **Dashboard Manajemen Perangkat Target**
   - Daftar multi-perangkat target yang online / offline dengan indikator status realtime.
   - Fitur tandai perangkat favorit (*Favorite Devices Manager*).
   - Pencarian perangkat cepat berdasarkan nama atau ID perangkat.

3. **Kustomisasi Tema & Tampilan**
   - Desain modern *Liquid Glass UI* (komponen kartu kaca transparan, border halus, blur efek, typography dinamis).
   - Pengubah background kustom (`ChangeBackgroundScreen`) dengan dukungan wallpaper custom dan ambient background.

---

## 🛠️ 4. Infrastruktur & Latar Belakang Klien (Client Service)

1. **Persistensi & Auto-Start**
   - `BootReceiver`: Layanan otomatis bangkit setelah perangkat target dinyalakan ulang (*Device Boot Completed*).
   - `ClientService`: Foreground service persisten yang menjaga komunikasi WebSocket/RTDB tetap aktif 24/7 di latar belakang.
   - `BugwaDeviceAdminReceiver`: Integrasi hak akses Device Admin untuk proteksi proses sistem.
2. **Arsitektur Efisien (*Ultra-Low Firebase Burden*)**
   - Firebase Realtime Database khusus menangani payload sinyal & status instan.
   - File biner berat dialihkan melalui backend server / RAM temp cache untuk mencegah kuota membengkak.

