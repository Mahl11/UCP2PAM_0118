# Backend RESTful API — TernakKU (UCP 2 PAM 2026)

- **Nama :** Ilham Saputra
- **NIM :** 20240140118
- **Branch :** `backend` (RESTful API Node.js + Express + Sequelize + MySQL)
- **Sumber Backend:** `https://github.com/PascalPPshaa/ternak-be.git`

## Menjalankan Backend Secara Lokal

1. Pastikan MySQL (XAMPP port `3306`) sudah aktif dan buat database:
   ```sql
   CREATE DATABASE IF NOT EXISTS ternak;
   ```
2. Salin konfigurasi environment dari `.env.example` ke `.env`:
   ```powershell
   copy .env.example .env
   ```
3. Install dependensi:
   ```bash
   npm install
   ```
4. Jalankan server pada port `3000` (tabel `Accounts` dan `Hewans` dibuat otomatis oleh `sequelize.sync()`):
   ```bash
   npm start
   ```

## Daftar Endpoint Utama (`http://localhost:3000`)

- `GET /health` — Cek status server & koneksi MySQL
- `POST /api/v1/auth/register` — Daftar akun (`username`, `email`, `password`)
- `POST /api/v1/auth/login` — Login & dapatkan JWT token (`email`, `password`)
- `GET /api/v1/hewan` — Ambil seluruh data hewan (`Authorization: Bearer <token>`)
- `GET /api/v1/hewan/:id` — Detail hewan berdasarkan ID (`Authorization: Bearer <token>`)
- `POST /api/v1/hewan` — Tambah hewan baru (`Authorization: Bearer <token>`)
- `PUT /api/v1/hewan/:id` — Perbarui data hewan (`Authorization: Bearer <token>`)
- `DELETE /api/v1/hewan/:id` — Hapus data hewan (`Authorization: Bearer <token>`)
