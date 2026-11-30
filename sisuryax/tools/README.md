# Panduan Folder: `tools/`

## Fungsi Folder
Direktori ini digunakan untuk menyimpan seluruh **skrip bantu (utility scripts)**, automasi deploy, integrasi Cloudflare, migrasi DNS, dan diagnostik server SisuryaX.

## Aturan & Cara Simpan File
1. **Jenis File**: Semua skrip otomatisasi Node.js (`*.js`), PowerShell (`*.ps1`), bash (`*.sh`), atau Python (`*.py`) yang digunakan untuk deployment, testing port/konektivitas, update tunnel, atau perbaikan kode.
2. **Jangan Simpan di Root / Backend**: Jangan meninggalkan skrip testing/deploy sementara di folder utama project atau di dalam `backend/`. Pindahkan ke `tools/` agar codebase produksi tetap bersih.
3. **Eksekusi Skrip**: Skrip di folder ini umumnya mengimpor `ssh2` atau dependensi lain dari `backend/node_modules/` atau CLI global (`cf`, `cloudflared`, `adb`).

## Daftar Isi Berkas Saat Ini
- `add_dns.js` : Skrip penambah DNS CNAME Cloudflare untuk domain `fuckk.my.id`.
- `update_tunnel_config.js` : Skrip pembaruan ingress Cloudflare Tunnel ke backend `http://127.0.0.1:3000`.
- `start_cf_tunnel_service.js` : Skrip instalasi & aktivasi service `cloudflared` systemd di VPS.
- `deploy_step1.js` : Instalasi environment & dependensi awal di VPS (Node 20, PM2, nginx).
- `deploy_step2.js` : Upload source code backend dan menjalankan service PM2 di VPS.
- `deploy_step3_ssl.js` : Konfigurasi reverse proxy Nginx dan SSL Certbot.
- `install_cloudflared_vps.js` : Unduh dan konfigurasi binary `cloudflared` di VPS.
- `run_cf_quick.js` : Eksekusi quick tunnel trycloudflare di VPS via PM2.
- `test_vps.js` : Pengecekan awal koneksi SSH dan spesifikasi sistem Ubuntu VPS.
- `check_cf.js` : Pengecekan binary Cloudflare di server.
- `check_firewall.js` : Pengecekan UFW & IPTables firewall server.
- `check_info.js` : Pengecekan berkas dan info OS VPS.
- `check_ip.js` : Pengecekan IP publik dan konfigurasi netplan VPS.
- `check_nat.js` : Pengecekan antarmuka jaringan dan tabel routing VPS.
- `check_ports.js` : Pengecekan port listening aktif (`ss -tulpn`) di VPS.
- `check_sshd.js` : Pengecekan konfigurasi port OpenSSH server.
- `rebuild_screen.js` : Skrip generator / penyusun ulang tampilan `DeviceControlScreen.kt`.

