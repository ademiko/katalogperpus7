# Project Brief: KatalogPerpus

Dec 15, 2026 @ade

## 1. Ringkasan Proyek

KatalogPerpus adalah aplikasi Android (Kotlin) untuk mendata koleksi buku perpustakaan beserta ketersediaan eksemplarnya, dengan foto sampul diambil langsung dari kamera HP. Data disimpan di database Supabase dan diakses lewat backend PHP berbentuk REST API.

| Item | Keterangan |
| --- | --- |
| Nama proyek | KatalogPerpus |
| Kelompok / bidang | Tim 7 / Pendidikan |
| Status | Belum mulai |
| Platform | Android (Android Studio, Kotlin) |
| Backend | PHP (REST API) |
| Database dan penyimpanan | Supabase (PostgreSQL dan Storage) |

**Latar belakang.** Pendataan buku secara manual (buku tulis atau spreadsheet) menyulitkan pencarian judul dan pengecekan stok eksemplar. Aplikasi ini memusatkan data di cloud sehingga bisa diakses dari beberapa perangkat dan tidak hilang bila HP rusak.

**Tujuan.**

- Mencatat buku: judul, tahun terbit, jumlah eksemplar, dan foto sampul.
- Memotret sampul buku langsung dari kamera HP.
- Mencari judul buku dengan cepat dan menampilkan hasilnya dalam CardView.
- Menyimpan data secara online di Supabase lewat API PHP.

**Ruang lingkup.** Termasuk: tambah, lihat, cari, ubah, dan hapus buku (CRUD), unggah foto sampul, serta penanda ketersediaan eksemplar. Di luar lingkup versi 1: login multi-pengguna, peminjaman anggota, denda, dan scan barcode ISBN.

## 2. Kebutuhan Fitur

Versi 1 mencakup tujuh fitur fungsional; empat di antaranya wajib karena tertulis di tugas.

| Kode | Fitur | Penjelasan | Prioritas |
| --- | --- | --- | --- |
| F1 | Tambah buku | Form judul\_buku, tahun\_terbit, jumlah\_eksemplar, dan foto\_sampul | Wajib |
| F2 | Foto sampul via kamera | Memotret sampul langsung dengan kamera HP, ada preview sebelum disimpan | Wajib |
| F3 | Daftar buku (CardView) | Setiap buku tampil sebagai kartu: sampul, judul, tahun, eksemplar | Wajib |
| F4 | Pencarian judul | Daftar tersaring saat pengguna mengetik | Wajib |
| F5 | Ubah dan hapus buku | Ketuk kartu untuk edit, hapus dengan dialog konfirmasi | Tinggi |
| F6 | Indikator ketersediaan | Badge hijau "Tersedia (n)" bila eksemplar > 0, merah "Habis" bila 0 | Tinggi |
| F7 | Validasi input | Judul wajib, tahun 4 digit dan tidak melebihi tahun berjalan, eksemplar >= 0 | Tinggi |

**Kebutuhan non-fungsional.**

- Daftar buku termuat dalam kurang dari 3 detik pada koneksi 4G.
- Foto dikompres ke maksimal 1024 px dan sekitar 300 KB sebelum diunggah.
- Aplikasi menampilkan pesan jelas saat tidak ada internet atau server gagal.
- Minimal Android 8.0 (API 26).
- Kunci rahasia Supabase tidak boleh ada di dalam aplikasi Android.

## 3. Arsitektur Sistem

Aplikasi Kotlin hanya berbicara dengan backend PHP; PHP yang meneruskan permintaan ke Supabase memakai service\_role key.

*Diagram: Kunci Supabase hanya ada di server PHP, bukan di aplikasi (arsitektur sistem · 3 lapis)*

Gambar menunjukkan tiga lapis: aplikasi Android, backend PHP, dan Supabase. Satu-satunya jalur langsung ke Supabase adalah Glide yang membaca gambar sampul dari URL publik Storage.

**Alur contoh: tambah buku.**

1. Aplikasi mengirim form dan foto (multipart) ke `buku_tambah.php` dengan header `X-App-Token`.
2. PHP memvalidasi data lalu mengunggah foto ke bucket `sampul`.
3. PHP menyimpan baris baru ke tabel `buku` berisi URL foto.
4. PHP membalas JSON; aplikasi memuat ulang daftar dan Glide menampilkan sampul dari URL tersebut.

## 4. Rancangan Database Supabase

Satu tabel `buku` di PostgreSQL Supabase dan satu bucket Storage bernama `sampul` untuk file foto.

| Kolom | Tipe | Keterangan |
| --- | --- | --- |
| id | bigint, primary key, auto | Identitas buku |
| judul\_buku | text, wajib | Judul buku |
| tahun\_terbit | smallint, wajib | Tahun terbit, 1000 sampai 2100 |
| jumlah\_eksemplar | integer, wajib, default 0 | Tidak boleh negatif |
| foto\_sampul | text | URL publik foto di Storage |
| dibuat\_pada | timestamptz, default now() | Waktu data dibuat |

```sql
create table buku (
  id bigint generated always as identity primary key,
  judul_buku text not null,
  tahun_terbit smallint not null check (tahun_terbit between 1000 and 2100),
  jumlah_eksemplar integer not null default 0 check (jumlah_eksemplar >= 0),
  foto_sampul text,
  dibuat_pada timestamptz not null default now()
);

create index idx_buku_judul on buku (lower(judul_buku));

-- Aktifkan RLS tanpa policy: akses anon ditolak,
-- hanya service_role (dipakai backend PHP) yang boleh.
alter table buku enable row level security;
```

**Storage.** Buat bucket `sampul` dengan akses baca publik agar aplikasi dapat menampilkan gambar lewat URL. Pengunggahan hanya dilakukan oleh backend PHP menggunakan service\_role key, jadi pengguna luar tidak bisa menulis ke bucket.

**Langkah setup.**

1. Buat proyek di supabase.com, catat Project URL dan service\_role key (Settings, API).
2. Jalankan SQL di atas pada SQL Editor.
3. Buat bucket `sampul` (Storage, New bucket, centang Public).

## 5. Rancangan REST API PHP

Backend PHP (cURL, tanpa framework) menjadi perantara: menerima permintaan dari Kotlin, lalu meneruskannya ke Supabase memakai service\_role key yang tersimpan hanya di server. Semua respons berformat JSON.

| Method | Endpoint | Fungsi | Parameter |
| --- | --- | --- | --- |
| GET | /api/buku\_list.php | Daftar buku, opsional pencarian judul | q (opsional) |
| GET | /api/buku\_detail.php | Satu buku | id |
| POST | /api/buku\_tambah.php | Tambah buku dan unggah sampul | judul\_buku, tahun\_terbit, jumlah\_eksemplar, foto\_sampul (file) |
| POST | /api/buku\_ubah.php | Ubah buku, sampul opsional | id, field yang diubah, foto\_sampul (opsional) |
| POST | /api/buku\_hapus.php | Hapus buku dan file sampulnya | id |

**Struktur folder.**

```text
api/
  config.php        <- URL dan key Supabase, fungsi sb_request()
  buku_list.php
  buku_detail.php
  buku_tambah.php
  buku_ubah.php
  buku_hapus.php
```

**config.php**

```php
<?php
const SUPABASE_URL = 'https://xxxx.supabase.co';
const SUPABASE_KEY = 'SERVICE_ROLE_KEY';   // rahasia, jangan di-commit ke Git
const APP_TOKEN    = 'token-rahasia-aplikasi';

header('Content-Type: application/json');
if (($_SERVER['HTTP_X_APP_TOKEN'] ?? '') !== APP_TOKEN) {
    http_response_code(401);
    exit(json_encode(['status' => false, 'pesan' => 'Tidak diizinkan']));
}

function sb_request(string $method, string $path, $body = null, array $extra = []): array {
    $ch = curl_init(SUPABASE_URL . $path);
    curl_setopt_array($ch, [
        CURLOPT_CUSTOMREQUEST  => $method,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_POSTFIELDS     => $body,
        CURLOPT_HTTPHEADER     => array_merge([
            'apikey: ' . SUPABASE_KEY,
            'Authorization: Bearer ' . SUPABASE_KEY,
        ], $extra),
    ]);
    $res  = curl_exec($ch);
    $code = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    return [$code, json_decode($res, true)];
}
```

**buku\_list.php** (daftar dan pencarian)

```php
<?php
require 'config.php';

$q    = trim($_GET['q'] ?? '');
$path = '/rest/v1/buku?select=*&order=id.desc';
if ($q !== '') {
    $path .= '&judul_buku=ilike.' . rawurlencode('*' . $q . '*');
}
[$code, $data] = sb_request('GET', $path);
echo json_encode(['status' => $code < 300, 'data' => $data]);
```

**buku\_tambah.php** (simpan data dan unggah sampul)

```php
<?php
require 'config.php';

$judul = trim($_POST['judul_buku'] ?? '');
$tahun = (int)($_POST['tahun_terbit'] ?? 0);
$stok  = (int)($_POST['jumlah_eksemplar'] ?? -1);
if ($judul === '' || $tahun < 1000 || $tahun > (int)date('Y') || $stok < 0) {
    http_response_code(422);
    exit(json_encode(['status' => false, 'pesan' => 'Data tidak valid']));
}

$url = null;
if (!empty($_FILES['foto_sampul']['tmp_name'])) {
    $f = $_FILES['foto_sampul'];
    $mime = mime_content_type($f['tmp_name']);
    if (!in_array($mime, ['image/jpeg', 'image/png']) || $f['size'] > 2 * 1024 * 1024) {
        http_response_code(422);
        exit(json_encode(['status' => false, 'pesan' => 'Foto harus JPG/PNG maksimal 2 MB']));
    }
    $nama = uniqid('sampul_') . ($mime === 'image/png' ? '.png' : '.jpg');
    sb_request('POST', "/storage/v1/object/sampul/$nama",
        file_get_contents($f['tmp_name']), ["Content-Type: $mime"]);
    $url = SUPABASE_URL . "/storage/v1/object/public/sampul/$nama";
}

[$code, $data] = sb_request('POST', '/rest/v1/buku', json_encode([
    'judul_buku' => $judul, 'tahun_terbit' => $tahun,
    'jumlah_eksemplar' => $stok, 'foto_sampul' => $url,
]), ['Content-Type: application/json', 'Prefer: return=representation']);

echo json_encode(['status' => $code < 300, 'data' => $data[0] ?? null]);
```

**Contoh respons daftar buku.**

```json
{
  "status": true,
  "data": [
    {
      "id": 12,
      "judul_buku": "Laskar Pelangi",
      "tahun_terbit": 2005,
      "jumlah_eksemplar": 3,
      "foto_sampul": "https://xxxx.supabase.co/storage/v1/object/public/sampul/sampul_abc.jpg"
    }
  ]
}
```

Endpoint ubah dan hapus memakai pola yang sama: ubah memakai `PATCH /rest/v1/buku?id=eq.{id}`, hapus memakai `DELETE /rest/v1/buku?id=eq.{id}` dan `DELETE /storage/v1/object/sampul/{nama_file}`.

## 6. Rancangan Aplikasi Android

Aplikasi memakai Kotlin dengan pola MVVM. Aplikasi hanya berbicara dengan API PHP lewat Retrofit dan tidak pernah memegang key Supabase.

**Layar.**

| Layar | Isi | Fitur terkait |
| --- | --- | --- |
| MainActivity | SearchView, RecyclerView berisi MaterialCardView, tombol tambah (FAB), tampilan kosong | F3, F4, F6 |
| FormBukuActivity | Input judul, tahun, eksemplar, preview sampul, tombol kamera, tombol simpan | F1, F2, F5, F7 |
| DetailBukuActivity (opsional) | Sampul besar, info lengkap, tombol ubah dan hapus | F5 |

**Library.**

| Kebutuhan | Library |
| --- | --- |
| Panggilan API | Retrofit, OkHttp, Gson converter |
| Memuat gambar sampul | Glide atau Coil |
| Daftar dan kartu | RecyclerView, Material Components (MaterialCardView) |
| Arsitektur | ViewModel, LiveData atau StateFlow, Coroutines |
| Kamera | `ActivityResultContracts.TakePicture` dan `FileProvider` |
| Kompres foto | `Bitmap.compress` dan `ExifInterface` untuk koreksi rotasi |

**Contoh antarmuka Retrofit.**

```kotlin
interface BukuApi {
    @GET("buku_list.php")
    suspend fun daftar(@Query("q") q: String? = null): ApiResponse<List<Buku>>

    @Multipart
    @POST("buku_tambah.php")
    suspend fun tambah(
        @Part("judul_buku") judul: RequestBody,
        @Part("tahun_terbit") tahun: RequestBody,
        @Part("jumlah_eksemplar") stok: RequestBody,
        @Part foto: MultipartBody.Part?
    ): ApiResponse<Buku>

    @FormUrlEncoded
    @POST("buku_hapus.php")
    suspend fun hapus(@Field("id") id: Long): ApiResponse<Unit>
}
```

**Alur ambil foto dan simpan.**

1. Pengguna menekan "Ambil Foto"; aplikasi meminta izin `CAMERA` bila belum ada.
2. Kamera menyimpan foto ke file sementara lewat `FileProvider`.
3. Aplikasi memutar foto sesuai EXIF, memperkecil sampai 1024 px, lalu menampilkan preview.
4. Saat "Simpan", foto dikirim sebagai multipart ke `buku_tambah.php`.
5. Setelah respons sukses, aplikasi kembali ke daftar dan memuat ulang data.

**Pencarian.** Ketikan pada SearchView ditunda sekitar 400 ms (debounce) sebelum memanggil `buku_list.php?q=...`, supaya server tidak dibanjiri permintaan di setiap huruf.

**Catatan pengaturan.** Tambahkan izin `INTERNET` dan `CAMERA` di AndroidManifest. Bila API memakai HTTP saat uji lokal, aktifkan `usesCleartextTraffic` hanya untuk mode debug; untuk rilis gunakan HTTPS.

## 7. Keamanan, Risiko, dan Solusi

Prinsip utamanya: service\_role key hanya ada di server PHP, karena key itu melewati semua aturan keamanan database.

**Langkah keamanan.**

- Simpan key di `config.php` di luar folder yang bisa diakses publik, atau di environment variable, dan masukkan ke `.gitignore`.
- API meminta header `X-App-Token`; permintaan tanpa token ditolak dengan kode 401.
- Validasi ulang semua input di PHP, termasuk jenis dan ukuran file foto.
- Gunakan HTTPS untuk semua panggilan dari aplikasi ke server.
- RLS tetap aktif pada tabel `buku` sebagai lapis pengaman terakhir.

Token aplikasi yang tertanam di APK masih bisa diekstrak orang yang mau membongkarnya. Untuk tugas kuliah ini cukup; bila dikembangkan, tambahkan login pengguna dengan Supabase Auth atau token per pengguna.

**Risiko dan solusi.**

| Risiko | Dampak | Solusi |
| --- | --- | --- |
| Hosting PHP belum ada | API tidak bisa diakses dari HP | Pakai hosting gratis (InfinityFree, 000webhost) atau XAMPP di laptop dengan IP lokal untuk demo |
| Koneksi internet lambat | Daftar dan unggah foto lama | Kompres foto, tampilkan progress, dan simpan cache daftar terakhir |
| Foto kamera terlalu besar atau miring | Unggah gagal atau gambar terbalik | Perkecil ke 1024 px dan koreksi EXIF sebelum kirim |
| Key Supabase bocor | Data bisa dihapus orang lain | Jangan commit key; bila bocor, ganti (rotate) key di dashboard Supabase |
| Proyek Supabase gratis ter-pause setelah lama tidak aktif | Database tidak merespons | Buka dashboard dan aktifkan kembali sebelum demo |
| Kamera tidak andal di emulator | Fitur F2 sulit diuji | Uji di HP asli |

## 8. Jadwal dan Pembagian Tugas

Usulan pengerjaan enam minggu, dengan database dan API selesai lebih dulu agar aplikasi langsung terhubung ke data asli. Sesuaikan lamanya dengan tenggat dari dosen.

*Diagram: Urutan kerja: database, API, aplikasi, lalu pengujian (usulan jadwal · 6 minggu)*

Integrasi di minggu 4 disorot karena kamera, kompres foto, dan unggah multipart paling sering bermasalah; sisakan waktu cadangan di minggu 5.

**Pembagian peran (usulan untuk empat anggota).**

| Peran | Tanggung jawab |
| --- | --- |
| Database dan backend | Setup Supabase, tabel dan bucket, semua endpoint PHP, keamanan key |
| UI Android | MainActivity, CardView, pencarian, form, badge ketersediaan |
| Kamera dan integrasi | Kamera, kompres foto, Retrofit, unggah multipart |
| Pengujian dan dokumentasi | 10 skenario uji, APK, laporan dan tangkapan layar |

Bila anggota kurang atau lebih dari empat, gabungkan atau pecah peran di atas; yang penting satu orang memegang backend dan satu orang memegang kamera karena keduanya paling teknis.

## 9. Kriteria Selesai dan Pengujian

Proyek dianggap selesai bila ketujuh fitur F1 sampai F7 berjalan di HP asli dengan data tersimpan di Supabase, dan semua skenario di bawah lulus.

| No | Skenario | Hasil yang diharapkan |
| --- | --- | --- |
| 1 | Tambah buku dengan foto dari kamera | Buku muncul di daftar dengan sampul; baris baru ada di tabel `buku`, file ada di bucket `sampul` |
| 2 | Simpan dengan judul kosong atau eksemplar negatif | Muncul pesan kesalahan, data tidak terkirim |
| 3 | Ketik sebagian judul di kolom pencarian | Daftar tersaring sesuai judul, tidak peka huruf besar-kecil |
| 4 | Cari judul yang tidak ada | Tampil pesan "Judul tidak ditemukan" |
| 5 | Eksemplar bernilai 0 | Kartu menampilkan badge merah "Habis" |
| 6 | Ubah jumlah eksemplar | Nilai baru tampil di daftar dan tersimpan di database |
| 7 | Hapus buku | Kartu hilang, baris dan file sampul terhapus |
| 8 | Tolak izin kamera | Aplikasi tidak crash dan menjelaskan cara mengaktifkan izin |
| 9 | Matikan internet lalu buka daftar | Muncul pesan tidak ada koneksi, bukan crash |
| 10 | Panggil API tanpa `X-App-Token` | Server membalas 401 |

**Deliverable.** Source code Android (repositori Git), folder `api/` PHP, skrip SQL tabel `buku`, file APK, dan laporan singkat berisi tangkapan layar tiap fitur.
