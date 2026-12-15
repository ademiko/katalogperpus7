# KatalogPerpus — Backend PHP & Database Supabase

Backend REST API PHP (tanpa framework, cURL) dan skema database Supabase (PostgreSQL + Storage) untuk aplikasi Android **KatalogPerpus**.

## Struktur Folder

```text
katalogperpus/
├── api/
│   ├── .htaccess
│   ├── config.php
│   ├── config.local.example.php
│   ├── buku_list.php
│   ├── buku_detail.php
│   ├── buku_tambah.php
│   ├── buku_ubah.php
│   └── buku_hapus.php
├── sql/
│   └── schema.sql
├── .gitignore
└── README.md
```

## 1. Setup Database & Storage Supabase

1. Buat proyek baru di [supabase.com](https://supabase.com).
2. Buka **SQL Editor**, salin isi [`sql/schema.sql`](sql/schema.sql), lalu jalankan. Skrip tersebut akan membuat:
   - Tabel `public.buku` (`id`, `judul_buku`, `tahun_terbit`, `jumlah_eksemplar`, `foto_sampul`, `dibuat_pada`) beserta constraint dan indeks `idx_buku_judul`.
   - Row Level Security (RLS) aktif tanpa policy publik sehingga hanya `service_role` key yang bisa mengakses tabel.
   - Bucket Storage `sampul` dengan akses baca publik.
3. Buka **Project Settings → API**, catat **Project URL** dan **service_role** key.

## 2. Konfigurasi Backend PHP (XAMPP)

1. Salin `api/config.local.example.php` menjadi `api/config.local.php`:
   ```php
   <?php
   define('SUPABASE_URL', 'https://xxxx.supabase.co');
   define('SUPABASE_KEY', 'SERVICE_ROLE_KEY_ANDA');
   define('APP_TOKEN', 'token-rahasia-aplikasi');
   ```
   *(Alternatif: set environment variable `SUPABASE_URL`, `SUPABASE_SERVICE_ROLE_KEY`, dan `KATALOGPERPUS_APP_TOKEN`.)*
2. Pastikan Apache di XAMPP berjalan dan ekstensi `curl` serta `fileinfo` aktif di `php.ini`.
3. Base URL lokal: `http://localhost/katalogperpus/api/` (atau IP lokal laptop jika diakses dari HP Android pada jaringan Wi-Fi yang sama).

## 3. Daftar Endpoint

Semua endpoint wajib menyertakan header:
```text
X-App-Token: <APP_TOKEN>
```
Permintaan tanpa token atau token salah akan ditolak dengan HTTP `401`.

| Method | Endpoint | Deskripsi | Parameter |
| --- | --- | --- | --- |
| `GET` | `/api/buku_list.php` | Daftar buku (urut terbaru) | `q` (opsional, cari judul), `status` (opsional: `tersedia` / `habis`) |
| `GET` | `/api/buku_detail.php` | Detail satu buku | `id` (wajib) |
| `POST` | `/api/buku_tambah.php` | Tambah buku & unggah sampul | `judul_buku`, `tahun_terbit`, `jumlah_eksemplar`, `foto_sampul` (file JPG/PNG max 2 MB, opsional) |
| `POST` | `/api/buku_ubah.php` | Ubah buku & ganti sampul | `id` (wajib), `judul_buku`, `tahun_terbit`, `jumlah_eksemplar`, `foto_sampul` (opsional) |
| `POST` | `/api/buku_hapus.php` | Hapus buku & file sampulnya | `id` (wajib) |
