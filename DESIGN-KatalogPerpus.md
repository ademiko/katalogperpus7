# Desain UI: KatalogPerpus

Panduan desain untuk aplikasi Android KatalogPerpus (Kotlin, XML, Material Components). Referensi gaya: **UI flat bergaya "TODU"**, yaitu hijau lime, kartu hitam pekat, sudut sangat membulat, tanpa bayangan, dan tata letak kartu berukuran beragam (bento).

---

## 1. Karakter Visual

| Ciri | Penerapan di KatalogPerpus |
| --- | --- |
| Flat, tanpa bayangan | `cardElevation = 0dp`; kedalaman dibuat dari kontras warna, bukan shadow |
| Dua warna dominan | Lime (aksen) dan hitam (penekanan), di atas latar mint pucat |
| Sudut sangat membulat | Kartu 28dp, kartu kecil 20dp, tombol dan badge berbentuk pil |
| Bento grid | Statistik tampil sebagai kartu berukuran berbeda dalam satu baris |
| Kartu hitam sebagai "pusat perhatian" | Ringkasan stok dan tombol utama berlatar hitam |
| Ilustrasi geometris | Layar sambutan memakai bentuk setengah lingkaran lime dan hitam |
| Teks tebal dan besar | Judul dan angka statistik tebal; keterangan kecil berwarna abu |

Prinsip: **satu layar, satu titik fokus berwarna hitam**. Selebihnya lime dan mint agar mata tidak berpindah-pindah.

---

## 2. Palet Warna

Nilai diperkirakan dari gambar referensi; boleh disesuaikan sedikit.

| Token | Hex | Dipakai untuk |
| --- | --- | --- |
| `lime_500` | `#B2D44F` | Aksen utama, kartu penting, badge "Tersedia" |
| `lime_300` | `#CDE57F` | Kartu sekunder, chip tidak aktif, bingkai |
| `lime_100` | `#E7F6C4` | Latar bagian, area sampul kosong |
| `mint_surface` | `#F1FBE3` | Latar layar |
| `ink` | `#111412` | Kartu gelap, tombol utama, teks judul |
| `white` | `#FFFFFF` | Kolom input, kartu daftar, SearchView |
| `gray_text` | `#6B7566` | Teks keterangan |
| `orange_alert` | `#F0603A` | Status "Habis", tombol hapus, pesan galat |
| `gold_accent` | `#F2C230` | Penyorot kecil (opsional) |

**Pasangan warna yang aman dibaca**

- Teks `ink` di atas `lime_500` atau `lime_300`: kontras tinggi.
- Teks `lime_500` di atas `ink`: kontras tinggi.
- Jangan memakai teks lime di atas putih atau mint (terlalu pudar).
- Teks `gray_text` hanya di atas `mint_surface` atau `white`.

---

## 3. Tipografi

Font: **Plus Jakarta Sans** (alternatif: Poppins). Unduh lewat Google Fonts di Android Studio (Resource Manager, Font).

| Gaya | Ukuran | Berat | Contoh |
| --- | --- | --- | --- |
| Display | 32sp | Bold | Nama aplikasi di layar sambutan |
| Judul layar | 22sp | Bold | "Katalog Buku", "Tambah Buku" |
| Judul kartu | 16sp | SemiBold | Judul buku |
| Angka statistik | 28sp | ExtraBold | 128, 96, 12 |
| Isi | 14sp | Regular | Tahun terbit, label form |
| Keterangan | 12sp | Regular | Teks bantu, "Terakhir diperbarui" |
| Tombol dan badge | 14sp | SemiBold | "Tambah Buku", "Tersedia" |

Judul layar sambutan memakai `letterSpacing = 0.08` agar mirip tulisan "TODU" pada referensi.

---

## 4. Bentuk, Jarak, dan Grid

| Elemen | Nilai |
| --- | --- |
| Margin layar | 20dp kiri-kanan |
| Satuan jarak | kelipatan 8dp (8, 16, 24, 32) |
| Jarak antar kartu | 12dp |
| Radius kartu besar | 28dp |
| Radius kartu kecil dan sampul | 20dp / 16dp |
| Radius input | 20dp |
| Radius tombol dan badge | pil (50%) |
| Tinggi tombol utama | 56dp |
| Tinggi kolom input | 56dp |
| Ukuran tombol bulat (kembali) | 40dp |
| Ukuran sampul di daftar | 64 x 88dp |

**Detail khas (opsional):** beberapa kartu memakai sudut berbeda, misalnya sudut kanan atas dipotong lebih besar atau berlekuk kecil seperti kartu "Daily Goal" pada referensi. Gunakan `ShapeAppearance` dengan `cornerSizeTopRight` berbeda; jangan berlebihan, cukup pada satu kartu per layar.

---

## 5. Daftar Layar

| No | Layar | Kelas | Mode |
| --- | --- | --- | --- |
| 1 | Sambutan | `SplashActivity` | Terang |
| 2 | Beranda (daftar dan pencarian) | `MainActivity` | Terang |
| 3 | Form tambah / ubah buku | `FormBukuActivity` | Terang |
| 4 | Detail buku | `DetailBukuActivity` | Gelap |
| 5 | Kondisi khusus | di dalam layar di atas | Kosong, memuat, galat |

---

## 6. Rancangan Tiap Layar

### 6.1 Sambutan (Splash)

Terinspirasi layar TODU: ilustrasi geometris besar, nama aplikasi, satu tombol hitam.

```text
+----------------------------------+
|  o                               |
|       (   setengah lingkaran     |
|     hitam   )                    |
|   (  setengah lingkaran lime  )  |
|       (  segitiga putar   )      |
|                                  |
|        KATALOGPERPUS             |
|                                  |
|        [  Mulai   ->  ]          |  <- pil hitam, teks lime
|                                  |
|   Data tersimpan aman di cloud   |  <- 12sp abu
+----------------------------------+
```

- Latar `mint_surface`.
- Ilustrasi dibuat dari `VectorDrawable` (bentuk setengah lingkaran lime, hitam, dan titik-titik kecil pastel).
- Tombol "Mulai" membuka `MainActivity`. Tampil 1 kali, atau lewati otomatis setelah 1,5 detik.

### 6.2 Beranda (`MainActivity`)

```text
+----------------------------------+
|  Halo, Pustakawan          [ + ] |  <- judul 22sp + tombol bulat opsional
|  Katalog koleksi buku            |
|                                  |
|  ( Cari judul buku...        Q ) |  <- SearchView putih, pil
|                                  |
|  +--------------+ +-----+ +----+ |
|  | TOTAL BUKU   | |TERSE| |HABIS |
|  |    128       | | DIA | | 12 | |  <- bento: hitam | lime | orange
|  | (kartu hitam)| | 96  | |    | |
|  +--------------+ +-----+ +----+ |
|                                  |
|  [Semua] [Tersedia] [Habis]      |  <- segmented, aktif = pil hitam
|                                  |
|  +----------------------------+  |
|  | [sampul]  Laskar Pelangi   |  |
|  |  64x88    Tahun 2005       |  |
|  |           (Tersedia - 3)   |  |  <- badge lime
|  +----------------------------+  |
|  +----------------------------+  |
|  | [sampul]  Bumi Manusia     |  |
|  |           Tahun 1980       |  |
|  |           (Habis)          |  |  <- badge hitam, teks orange
|  +----------------------------+  |
|                                  |
|  [ +  Tambah Buku              ] |  <- bilah hitam penuh, menempel bawah
+----------------------------------+
```

**Komponen**

- **SearchView:** latar putih, radius 28dp, ikon kaca pembesar, debounce 400 ms.
- **Kartu statistik (bento):** tiga kartu dalam satu baris. Lebar 2 : 1 : 1. Kartu "Total" hitam dengan angka lime; kartu "Tersedia" lime dengan angka hitam; kartu "Habis" orange dengan angka putih.
- **Filter:** `MaterialButtonToggleGroup`, opsi aktif berlatar hitam dan teks lime, opsi tidak aktif putih.
- **Kartu buku (`MaterialCardView`):** latar putih, radius 24dp, tanpa stroke, tanpa elevasi. Sampul dengan sudut 16dp (`ShapeableImageView`).
- **Badge ketersediaan:** `Tersedia - n` lime dengan teks hitam; `Habis` hitam dengan teks orange.
- **Tombol bawah:** bilah hitam penuh lebar, tinggi 56dp, radius 28dp, ikon "+" lime di tengah atau ikon dan teks "Tambah Buku".
- **Kondisi kosong:** ilustrasi bentuk geometris kecil, teks "Belum ada buku" dan "Judul tidak ditemukan" saat pencarian tanpa hasil.

### 6.3 Form Tambah / Ubah Buku (`FormBukuActivity`)

```text
+----------------------------------+
|  (<)        Tambah Buku          |  <- tombol bulat hitam + judul tengah
|                                  |
|  +----------------------------+  |
|  |                            |  |
|  |      [ ikon kamera ]       |  |  <- kartu lime_300, tinggi 200dp
|  |   Ketuk untuk foto sampul  |  |     setelah foto: tampil preview
|  |                            |  |
|  +----------------------------+  |
|                                  |
|  Judul buku                      |
|  ( ____________________________ )|
|  Tahun terbit                    |
|  ( ____________________________ )|
|  Jumlah eksemplar                |
|  (  [ - ]       3       [ + ]   )|  <- stepper pil
|                                  |
|  [ Simpan                      ] |  <- bilah hitam penuh
+----------------------------------+
```

- Kartu sampul: ketuk membuka kamera (izin `CAMERA` diminta saat pertama). Setelah foto diambil, gambar mengisi kartu dan muncul tombol kecil "Ulangi".
- Kolom input: `TextInputLayout` gaya filled, latar putih, radius 20dp, tanpa garis bawah, label di atas kolom.
- Stepper eksemplar: dua tombol bulat (-/+) berlatar hitam dan angka di tengah; nilai minimum 0.
- Galat validasi tampil di bawah kolom dengan teks `orange_alert` 12sp.
- Saat menyimpan: tombol berubah menjadi indikator putar lime dan dinonaktifkan.

### 6.4 Detail Buku (`DetailBukuActivity`), mode gelap

Meniru layar "Goal" yang bernuansa hitam pada referensi.

```text
+----------------------------------+
|  (<)        Detail Buku          |  <- latar ink
|                                  |
|  +----------------------------+  |
|  |                            |  |
|  |     [ sampul besar ]       |  |  <- kartu lime, radius 28dp
|  |                            |  |
|  +----------------------------+  |
|                                  |
|  Laskar Pelangi                  |  <- putih 22sp bold
|                                  |
|  +-------+ +---------+ +-------+ |
|  | TAHUN | |EKSEMPLAR| |STATUS | |
|  | 2005  | |    3    | |Tersed.| |  <- tiga kartu lime
|  +-------+ +---------+ +-------+ |
|                                  |
|  [ Ubah ]          [ Hapus ]     |  <- lime solid | outline orange
+----------------------------------+
```

- Latar layar `ink`; kartu statistik `lime_500` dengan teks hitam.
- Tombol "Hapus" memakai garis orange dan membuka dialog konfirmasi (latar putih, sudut 28dp, tombol "Batal" abu dan "Hapus" orange).

---

## 7. Komponen dan Gaya

### 7.1 Tombol

| Jenis | Latar | Teks | Bentuk |
| --- | --- | --- | --- |
| Utama (bilah bawah) | `ink` | `lime_500` | Pil 56dp |
| Sekunder | `lime_500` | `ink` | Pil 48dp |
| Bahaya | Transparan, garis `orange_alert` 1,5dp | `orange_alert` | Pil 48dp |
| Ikon bulat | `ink` | ikon `lime_500` | Lingkaran 40dp |

### 7.2 Badge ketersediaan

| Kondisi | Latar | Teks |
| --- | --- | --- |
| `jumlah_eksemplar > 0` | `lime_500` | `ink`, "Tersedia - n" |
| `jumlah_eksemplar == 0` | `ink` | `orange_alert`, "Habis" |

### 7.3 Ikon

Gaya garis tebal 2dp, sudut membulat (Material Symbols Rounded). Ukuran 24dp; ikon pada tombol bulat 20dp.

### 7.4 Gerak (motion)

- Kartu ditekan: skala 0,97 selama 120 ms.
- Daftar muncul: fade-in dan geser 16dp dari bawah, 200 ms, bergantian 30 ms per item.
- Perpindahan layar: transisi geser Material (`MaterialSharedAxis`).
- Foto sampul dimuat dengan Glide memakai `crossFade(200)`.

---

## 8. Implementasi di Android Studio

### 8.1 `res/values/colors.xml`

```xml
<resources>
    <color name="lime_500">#B2D44F</color>
    <color name="lime_300">#CDE57F</color>
    <color name="lime_100">#E7F6C4</color>
    <color name="mint_surface">#F1FBE3</color>
    <color name="ink">#111412</color>
    <color name="white">#FFFFFF</color>
    <color name="gray_text">#6B7566</color>
    <color name="orange_alert">#F0603A</color>
</resources>
```

### 8.2 `res/values/themes.xml`

```xml
<style name="Theme.KatalogPerpus" parent="Theme.Material3.Light.NoActionBar">
    <item name="colorPrimary">@color/ink</item>
    <item name="colorOnPrimary">@color/lime_500</item>
    <item name="colorSecondary">@color/lime_500</item>
    <item name="colorOnSecondary">@color/ink</item>
    <item name="colorError">@color/orange_alert</item>
    <item name="android:windowBackground">@color/mint_surface</item>
    <item name="android:statusBarColor">@color/mint_surface</item>
    <item name="android:windowLightStatusBar">true</item>
    <item name="fontFamily">@font/plus_jakarta_sans</item>
    <item name="shapeAppearanceMediumComponent">@style/Shape.Rounded28</item>
</style>

<style name="Shape.Rounded28" parent="">
    <item name="cornerFamily">rounded</item>
    <item name="cornerSize">28dp</item>
</style>
```

### 8.3 Gaya kartu buku dan kartu gelap

```xml
<style name="Card.Flat" parent="Widget.Material3.CardView.Filled">
    <item name="cardBackgroundColor">@color/white</item>
    <item name="cardElevation">0dp</item>
    <item name="strokeWidth">0dp</item>
    <item name="shapeAppearance">@style/Shape.Rounded28</item>
</style>

<style name="Card.Ink" parent="Card.Flat">
    <item name="cardBackgroundColor">@color/ink</item>
</style>

<style name="Card.Lime" parent="Card.Flat">
    <item name="cardBackgroundColor">@color/lime_500</item>
</style>
```

### 8.4 Badge (`res/drawable/bg_badge_tersedia.xml`)

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/lime_500"/>
    <corners android:radius="50dp"/>
    <padding android:left="12dp" android:right="12dp"
             android:top="4dp" android:bottom="4dp"/>
</shape>
```

Buat `bg_badge_habis.xml` dengan `solid` `@color/ink`. Pilih drawable dan warna teks dari kode:

```kotlin
fun TextView.setStatus(stok: Int) {
    if (stok > 0) {
        text = "Tersedia - $stok"
        setBackgroundResource(R.drawable.bg_badge_tersedia)
        setTextColor(context.getColor(R.color.ink))
    } else {
        text = "Habis"
        setBackgroundResource(R.drawable.bg_badge_habis)
        setTextColor(context.getColor(R.color.orange_alert))
    }
}
```

### 8.5 Contoh item daftar (`item_buku.xml`)

```xml
<com.google.android.material.card.MaterialCardView
    style="@style/Card.Flat"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="12dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="12dp">

        <com.google.android.material.imageview.ShapeableImageView
            android:id="@+id/imgSampul"
            android:layout_width="64dp"
            android:layout_height="88dp"
            android:scaleType="centerCrop"
            app:shapeAppearanceOverlay="@style/Shape.Rounded16"/>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginStart="16dp"
            android:orientation="vertical">

            <TextView android:id="@+id/tvJudul"
                android:textSize="16sp" android:textStyle="bold"
                android:textColor="@color/ink"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:maxLines="2" android:ellipsize="end"/>

            <TextView android:id="@+id/tvTahun"
                android:textSize="12sp"
                android:textColor="@color/gray_text"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"/>

            <TextView android:id="@+id/tvStatus"
                android:textSize="12sp" android:textStyle="bold"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"/>
        </LinearLayout>
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### 8.6 Bilah tombol bawah

```xml
<com.google.android.material.button.MaterialButton
    android:id="@+id/btnTambah"
    android:layout_width="match_parent"
    android:layout_height="56dp"
    android:layout_margin="20dp"
    android:text="Tambah Buku"
    android:textColor="@color/lime_500"
    app:backgroundTint="@color/ink"
    app:cornerRadius="28dp"
    app:icon="@drawable/ic_add"
    app:iconTint="@color/lime_500"/>
```

---

## 9. Aset yang Perlu Disiapkan

| Aset | Keterangan |
| --- | --- |
| Font Plus Jakarta Sans | Regular, SemiBold, Bold, ExtraBold |
| Ilustrasi sambutan | Bentuk setengah lingkaran dan segitiga, format `VectorDrawable` atau SVG |
| Ilustrasi kosong | Bentuk geometris kecil untuk "Belum ada buku" |
| Ikon | Cari, tambah, kamera, kembali, ubah, hapus, buku (Material Symbols Rounded) |
| Ikon aplikasi | Latar lime dengan bentuk buku sederhana berwarna hitam |
| Gambar sampul cadangan | Kotak `lime_100` dengan ikon buku, dipakai bila `foto_sampul` kosong |

---

## 10. Aksesibilitas dan Dark Mode

- Area sentuh minimal 48 x 48dp untuk semua tombol.
- Semua gambar sampul memiliki `contentDescription` berisi judul buku.
- Status "Habis" tidak hanya dibedakan warna: teks "Habis" selalu tertulis.
- Ukuran teks memakai `sp` agar mengikuti pengaturan ukuran font sistem.
- Mode gelap: pakai latar `ink` dan kartu `#1C201C`, aksen tetap `lime_500`. Layar Detail sudah bernuansa gelap, sehingga bisa menjadi acuan untuk seluruh tema gelap.

---

## 11. Daftar Periksa Desain

- [ ] Semua kartu tanpa bayangan (`cardElevation = 0dp`).
- [ ] Hanya satu elemen hitam dominan per layar.
- [ ] Radius sudut konsisten (28 / 20 / 16dp, atau pil).
- [ ] Warna teks lolos kontras (tidak ada teks lime di atas putih).
- [ ] Margin layar 20dp dan jarak kelipatan 8dp.
- [ ] Keadaan kosong, memuat, dan galat sudah dirancang.
- [ ] Diuji di HP asli dengan ukuran font sistem besar.
