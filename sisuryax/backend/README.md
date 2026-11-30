# SisuryaX Backend (Socket.IO & WebRTC Gateway)

Backend berkinerja tinggi untuk kontrol perangkat realtime dan signaling WebRTC peer-to-peer tanpa ketergantungan pada Firebase Realtime Database.

## Fitur Utama
1. **Fitur Kontrol Cepat (Low Latency <30ms):**
   - Senter (Torch: `TORCH_ON`, `TORCH_STROBE`, `TORCH_OFF`)
   - Getaran (Vibrate: `VIBRATE_ON`, `VIBRATE_OFF`, `VIBRATE_TRIGGER`)
   - Telemetri realtime (Baterai, RAM, Storage, Status Online/Offline)
2. **WebRTC Signaling Gateway:**
   - Pertukaran SDP Offer / Answer
   - Pertukaran ICE Candidates untuk streaming kamera, layar, dan audio P2P
3. **Keamanan Anti-Hacker / Hardened Security:**
   - **Socket.IO Token Handshake:** Mencegah hacker terhubung tanpa `API_SECRET_TOKEN`.
   - **Anti-Flood & Rate Limiting:** Proteksi DoS/DDoS pada level HTTP (`express-rate-limit`) dan level WebSocket.
   - **Helmet Headers:** Proteksi dari XSS, clickjacking, MIME sniffing.
   - **Payload Sanitization:** Validasi ketat terhadap ukuran payload dan pencegahan prototype pollution.
   - **Room Isolation:** Setiap device dan admin hanya bisa berinteraksi di dalam room privat mereka sendiri.
4. **Tampilan Web Polos:**
   - Halaman root `GET /` menampilkan informasi status server minimalis dan bersih.

---

## Cara Menjalankan

### 1. Menjalankan Server Lokal
```bash
cd backend
npm start
```
Server akan berjalan di `http://localhost:3000`.

### 2. Menjalankan Cloudflare Tunnel untuk Pengujian Publik / Luar Jaringan
Untuk menguji koneksi dari perangkat Android di luar WiFi / jaringan seluler:
```bash
cd backend
npm run tunnel
```
Cloudflare akan memberikan URL HTTPS publik instan (misal `https://xxxx-xxxx.trycloudflare.com`). Salin URL tersebut sebagai host backend Anda.

---

## Format Koneksi Socket.IO

### Dari Client App (Android / Node):
```javascript
const socket = io("http://localhost:3000", {
  auth: {
    token: "sisuryax_secure_token_984fbc72a1e34589d0",
    role: "device",
    adminUid: "ZJdf2KPVcGSILpKvdFO92Dt3azV2",
    deviceId: "ASUS_I001DA"
  }
});
```

### Dari Admin App (Android / Web):
```javascript
const socket = io("http://localhost:3000", {
  auth: {
    token: "sisuryax_secure_token_984fbc72a1e34589d0",
    role: "admin",
    adminUid: "ZJdf2KPVcGSILpKvdFO92Dt3azV2"
  }
});

// Kirim perintah kontrol langsung:
socket.emit("control:send_command", {
  deviceId: "ASUS_I001DA",
  action: "TORCH_ON" // atau TORCH_STROBE, TORCH_OFF, VIBRATE_ON, VIBRATE_OFF
}, (response) => {
  console.log("Command Response:", response);
});
```
