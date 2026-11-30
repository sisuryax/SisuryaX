# Panduan Folder: `firebase/`

## Fungsi Folder
Direktori ini digunakan untuk menyimpan seluruh **konfigurasi Firebase**, aturan keamanan database (Security Rules), indeks, dan skema struktur data Realtime Database untuk SisuryaX.

## Berkas Terkait
- `database.rules.json` : Aturan izin baca/tulis Realtime Database (RTDB) yang mengamankan node `devices/`, `controls/`, `users/`, dsb.
- `firebase.json` : Konfigurasi root deployment Firebase CLI. *(Catatan: Di root project tetap disimpan salinan `firebase.json` dan `database.rules.json` agar perintah `firebase deploy --only database` dapat dieksekusi secara instan dari root).*

## Aturan & Cara Simpan File
1. **Perubahan Rules**: Jika memodifikasi aturan keamanan database, selalu perbarui file `database.rules.json` di folder ini dan di root, lalu deploy via Firebase CLI.
2. **Skema & Seed Data**: Jika ada export skema database JSON atau sampel struktur data node, simpan di dalam folder ini.
3. **Keamanan**: Jangan menyimpan file kredensial privat (seperti service account JSON dengan private key admin) ke repo publik.

