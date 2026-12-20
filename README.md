# JejakSehat

Aplikasi Android Jetpack Compose untuk mengelola rekam medis keluarga, didukung REST API Node.js/Express dan database MySQL.

## Struktur Project

- `app/` — modul Android Kotlin/Jetpack Compose.
- `backend/` — REST API Express, skema MySQL, dan seeder admin.
- `docs/` — catatan arsitektur dan roadmap pengembangan.
- `DOCUMENTASI/` — struktur folder dan skenario pengujian aplikasi.
- `gradle/` — version catalog dan Gradle wrapper.

Android dan backend berada dalam satu repository, tetapi memiliki folder dan konfigurasi terpisah.

## Roadmap Per Minggu

### Week 1 — Fondasi Project

Week 1 menyiapkan struktur Android, backend Express, skema database awal, autentikasi JWT, serta dokumentasi kontribusi.

### Week 2 — Penguatan dan Integrasi Awal

Week 2 melanjutkan fondasi dengan fokus pada dokumentasi API, konfigurasi lingkungan yang aman, validasi data, pengujian, dan kesiapan integrasi Android–backend.

- [x] Penataan roadmap dan status implementasi
- [x] Konfigurasi environment backend terdokumentasi
- [x] Kontrak endpoint API terdokumentasi
- [x] Validasi input dan pengujian diperkuat
- [x] Konfigurasi Android emulator dan `adb reverse` dijelaskan
- [ ] Integrasi penuh sinkronisasi data Android–backend
- [ ] Pengujian end-to-end dengan MySQL aktif

### Week 3 — Integrasi Android–Backend

Week 3 memindahkan modul Android ke root project dan mengganti data demo lokal dengan REST API sungguhan. Sesi login, penanganan token, CRUD, unggah dokumen, serta pembatasan role kini berjalan end-to-end.

- [x] Modul Android dipindahkan dari `android-app/` ke root project
- [x] Klien Retrofit + Gson dengan pencatatan request
- [x] Interceptor Bearer token dan refresh otomatis saat `401`
- [x] Sesi login dan data pengguna tersimpan di DataStore
- [x] Repository + `StateFlow` dengan pola MVVM
- [x] Navigasi 16 rute dan bottom navigation khusus Pasien
- [x] CRUD anggota, riwayat, kunjungan, dokumen, dan faskes melalui API
- [x] Unggah dokumen JPG/PNG maksimal 5 MB dari galeri atau kamera
- [x] Backend menolak akses data medis untuk role Admin
- [x] Validasi faskes unik (nama + kota) dan format telepon
- [x] Dokumentasi 14 skenario uji wajib
- [ ] Pengujian end-to-end otomatis dengan MySQL aktif

### Week 4 — Dokumentasi Diagram UML

Week 4 melengkapi dokumen SRS dengan sepuluh diagram perancangan yang disusun ulang di draw.io dan disajikan sebagai Lampiran D. Diagram diekspor sebagai PDF vektor sehingga tetap tajam saat dicetak maupun di-zoom.

- [x] ERD lima entitas utama beserta relasi antar-entitas
- [x] Use case diagram yang selaras dengan tabel aktor Lampiran B
- [x] Tujuh activity diagram untuk alur utama aplikasi
- [x] Kamus data dalam bentuk tabel yang terbaca
- [x] Ekspor vektor ke PDF dan penyusunan Lampiran D pada halaman A3 landscape
- [x] Peta halaman dan catatan penyisipan diagram ke SRS

### Week 5 — Pengujian dan Kesiapan Rilis

Week 5 berfokus pada pengujian otomatis level unit dan perapian jalur rilis. Aturan validasi backend dipisahkan ke modul tersendiri agar dapat diuji tanpa koneksi MySQL, lalu dijalankan melalui `npm test` di folder `backend/`.

- [x] Validasi backend dipisahkan ke modul `backend/src/validation.js`
- [x] Pengujian unit validasi tanggal, telepon, dan email dengan `node:test`
- [x] Skrip `npm test` pada backend
- [x] Panduan menjalankan pengujian diperbarui
- [x] Status implementasi minggu 5 dicatat
- [ ] Pengujian end-to-end otomatis dengan MySQL aktif

### Week 6 — Penyempurnaan UI dan Pengujian

Week 6 menyempurnakan pengalaman pengguna dan memperkuat cakupan pengujian. Komponen antarmuka bersama diberi label aksesibilitas, kasus batas validasi ditambahkan pada unit test Android maupun backend, dan panduan aksesibilitas didokumentasikan.

- [x] Unit test validasi Android diperluas untuk email, nama, relasi, batas tinggi/berat, dan ukuran dokumen
- [x] Unit test validasi backend ditambah untuk tahun kabisat, format tanggal, nomor telepon, dan email
- [x] Label aksesibilitas ditambahkan pada avatar dan kolom pencarian
- [x] Panduan aksesibilitas dan tampilan adaptif didokumentasikan pada `docs/AKSESIBILITAS.md`
- [x] Status implementasi minggu 6 dicatat

## Fitur Utama

- Splash screen yang memeriksa token sebelum membuka beranda.
- Register dan login dengan validasi per field serta pesan error yang jelas.
- Dashboard role-aware untuk Pasien dan Admin.
- CRUD anggota keluarga, riwayat penyakit/alergi, kunjungan, dan faskes.
- Pencarian lokal pada setiap daftar data.
- Dokumen medis disimpan di penyimpanan internal aplikasi; server menyimpan metadatanya.
- Konfirmasi sebelum menghapus data, termasuk peringatan `409` saat faskes masih dipakai.
- Snackbar global dengan aksi "Coba lagi" untuk kegagalan jaringan.

## Matriks Akses

| Fitur | PASIEN | ADMIN |
| --- | --- | --- |
| Beranda | Ya | Ya |
| Anggota keluarga | Ya | Tidak |
| Riwayat kesehatan | Ya | Tidak |
| Kunjungan | Ya | Tidak |
| Dokumen medis | Ya | Tidak |
| Faskes | Lihat | Kelola |
| Profil | Ya | Ya |

Pembatasan ini diterapkan di aplikasi dan diverifikasi kembali oleh backend.

## Arsitektur Aplikasi

- **UI** — Jetpack Compose + Material 3, tanpa XML layout.
- **State** — `AppViewModel` menyimpan sesi, daftar data, status loading, dan pesan global.
- **Data** — `data/Api.kt` (Retrofit), `data/Repository.kt` (pemetaan error), `data/SessionStore.kt` (DataStore), `data/FileManager.kt` (berkas lokal), dan `data/Models.kt` (DTO).
- **Navigasi** — Navigation Compose dengan rute bertipe dan penjagaan role.
- **Autentikasi** — access token pada header `Authorization`; `401` memicu refresh token dan mengulang request. Jika refresh gagal, sesi dibersihkan dan pengguna kembali ke login.
- **Berkas** — gambar dokumen disimpan di `filesDir/dokumen/`; kamera memakai `FileProvider` dan berkas sementara di `cacheDir/camera/`.

## Menjalankan

### Android

Buka root project di Android Studio, tunggu Gradle sync, lalu jalankan modul `app` pada emulator Android API 26+.

Base URL API dapat diubah lewat `gradle.properties`:

```properties
API_BASE_URL=http://10.0.2.2:3000/api/
```

Nilai bawaan `http://127.0.0.1:3000/api/` cocok bila emulator dihubungkan dengan:

```bash
adb reverse tcp:3000 tcp:3000
```

### Menjalankan Backend

1. Salin `backend/.env.example` menjadi `backend/.env` dan isi kredensial MySQL serta secret JWT.
2. Jalankan `backend/schema.sql` pada database MySQL.
3. Jalankan `npm install`, `npm run seed:admin`, lalu `npm start` dari folder `backend/`.
4. Gunakan `backend/API.md` sebagai referensi kontrak endpoint.

Jangan commit file `.env`, password, token, atau dependency hasil instalasi.

APK debug dihasilkan di:

`app/build/outputs/apk/debug/app-debug.apk`

## Akun Demo

- Pasien: gunakan email biasa yang valid dan password minimal 8 karakter.
- Admin: gunakan email yang mengandung kata `admin` dan password minimal 8 karakter.

Seeder membuat akun Admin tanpa register publik:

```text
Email: admin@jejaksehat.local
Password: Admin12345
```

## Backend API

Base URL API: `http://localhost:3000/api`

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`
- `POST /auth/logout`
- `GET /auth/me`
- `GET|POST|PUT|DELETE /anggota` (khusus Pasien)
- `GET|POST|PUT|DELETE /riwayat` (khusus Pasien)
- `GET|POST|PUT|DELETE /kunjungan` (khusus Pasien)
- `GET|POST|PUT|DELETE /dokumen` (khusus Pasien)
- `GET /faskes` (semua role), `POST|PUT|DELETE /faskes` (khusus Admin)

Endpoint daftar mendukung query `q` untuk pencarian. Backend memeriksa role dan kepemilikan data pada setiap request.

## Pengujian

```bash
# Unit test Android
./gradlew test

# Build APK debug
./gradlew assembleDebug

# Unit test backend (tanpa MySQL)
cd backend && npm test
```

Pengujian backend memakai `node:test` bawaan Node.js dan tidak membutuhkan koneksi database. Berkas uji berada di `backend/test/`, dengan sumber aturan validasi di `backend/src/validation.js`.

Skenario uji manual lengkap (14 kasus, termasuk `401`, `409`, berkas hilang, dan validasi 5 MB) tersedia di `DOCUMENTASI/0011_JejakSehat/Android_Struktur_dan_14_Skenario_Uji.md`.

## Status Implementasi

- [x] Jetpack Compose + Material 3
- [x] Navigation Compose dan bottom navigation role-aware
- [x] Login/register dan sesi DataStore
- [x] Dashboard role-aware
- [x] CRUD anggota keluarga
- [x] CRUD fasilitas kesehatan
- [x] CRUD riwayat kesehatan
- [x] CRUD kunjungan
- [x] CRUD dokumen medis dan penyimpanan berkas lokal
- [x] Pencarian pada data utama
- [x] Build debug dan unit test berhasil
- [x] Pengujian unit validasi backend (`npm test`)
- [x] Backend Express + skema MySQL
- [x] Endpoint JWT register/login/refresh/logout/me
- [x] Endpoint anggota dan faskes dengan otorisasi role
- [x] Retrofit dan interceptor token
- [x] Refresh token otomatis dan pengalihan ke login
- [ ] Pengujian end-to-end otomatis dengan MySQL aktif
