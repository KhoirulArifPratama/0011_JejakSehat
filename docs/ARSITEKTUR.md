# Landasan Arsitektur

## Komponen

- **Android app**: Kotlin, Jetpack Compose, Material 3, dan Navigation Compose.
- **Backend**: Node.js dan Express sebagai REST API.
- **Database**: MySQL dengan skema pada `backend/schema.sql`.
- **Authentication**: JWT access token dan refresh token.
- **Penyimpanan lokal**: DataStore untuk sesi dan penyimpanan internal untuk berkas dokumen.
- **Jaringan**: Retrofit + Gson dengan OkHttp interceptor.

## Alur utama

1. Pengguna membuka aplikasi Android.
2. Splash screen memeriksa token pada DataStore.
3. Pengguna melakukan login atau register.
4. Access token disisipkan pada header `Authorization` untuk setiap request.
5. Jika server membalas `401`, refresh token dipakai untuk memperbarui access token dan request diulang.
6. Aplikasi menampilkan dashboard sesuai role Pasien atau Admin.
7. Data keluarga, riwayat kesehatan, kunjungan, dokumen, dan faskes dikelola melalui REST API.
8. Backend memeriksa role dan kepemilikan data sebelum menjalankan operasi.

## Lapisan Android

- `data/Api.kt` — definisi endpoint Retrofit, interceptor token, dan refresh otomatis.
- `data/Repository.kt` — pemanggilan API dan pemetaan error ke pesan yang dapat ditampilkan.
- `data/SessionStore.kt` — penyimpanan token dan profil pengguna di DataStore.
- `data/FileManager.kt` — impor gambar, kamera, dan pembersihan berkas lokal.
- `data/Models.kt` — DTO request dan response.
- `AppViewModel.kt` — status sesi, daftar data, loading, dan pesan global.
- `ui/` — komponen bersama dan layar Compose.

## Prinsip pengembangan

- Fitur dikembangkan bertahap dan diuji sebelum integrasi berikutnya.
- Informasi sensitif tidak disimpan di repository; gunakan `.env` lokal.
- Backend tetap menjadi sumber kebenaran untuk role dan kepemilikan data.
- Perubahan besar dicatat pada README dan commit dengan pesan yang spesifik.
