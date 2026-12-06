# UCP 2 PAM 2026 — TernakKU (Ekosistem Manajemen Peternakan)

- **Nama:** Ilham Saputra
- **NIM:** 20240140118
- **Kelas:** D
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (PAM) — Pertemuan 13 (UCP 2)

## Struktur Repository (Dual-Branch)

1. **Branch `main`** — Aplikasi Android berbasis **Kotlin Jetpack Compose**, **Navigation Compose** (Single-Activity), **MVVM + StateFlow**, **Retrofit2 + OkHttp AuthInterceptor**, dan **DataStore Preferences** (penyimpanan token sesi JWT tanpa Room Database).
2. **Branch `backend`** — RESTful API **Node.js + Express + Sequelize + MySQL** (`ternak-be`) dengan autentikasi 2 lapis (*Authentication* JWT & *Authorization* Bearer Middleware).

## Fitur Utama

- **Autentikasi JWT:** Registrasi akun (`POST /api/v1/auth/register`) & Login (`POST /api/v1/auth/login`) dengan penyimpanan token di DataStore serta auto-redirect saat server menolak otorisasi (`401`/`403`).
- **CRUDS Katalog Hewan Ternak:**
  - **Create & Update:** Form tambah/edit dengan validasi input, pemilih tanggal lahir (`YYYY-MM-DD`), dan chip status (`tersedia` / `terjual`).
  - **Read & Detail:** Daftar katalog hewan beserta ringkasan statistik (`Total`, `Tersedia`, `Terjual`) dan halaman detail lengkap.
  - **Delete:** Penghapusan data hewan dengan dialog konfirmasi (`AlertDialog`).
  - **Search & Filter:** Pencarian berdasarkan nama/jenis hewan dan filter status secara reaktif.

## Cara Menjalankan Aplikasi

1. Jalankan MySQL (port `3306`) dan buat database `ternak`, lalu jalankan server backend pada branch `backend`:
   ```powershell
   git checkout backend
   npm install
   node src/index.js
   ```
2. Kembali ke branch `main` untuk menjalankan aplikasi Android di Android Studio / Emulator (`BASE_URL`: `http://10.0.2.2:3000/api/v1/`).

## Preview Tampilan Aplikasi (Emulator Pixel 3a XL)

| Login | Register | Katalog TernakKU |
| :---: | :---: | :---: |
| ![Login](screenshots/01_login.png) | ![Register](screenshots/02_register.png) | ![Katalog](screenshots/03_katalog.png) |

| Detail Hewan | Form Tambah Ternak | Konfirmasi Hapus |
| :---: | :---: | :---: |
| ![Detail](screenshots/04_detail.png) | ![Form Tambah](screenshots/05_form_tambah.png) | ![Konfirmasi Hapus](screenshots/06_hapus_dialog.png) |
