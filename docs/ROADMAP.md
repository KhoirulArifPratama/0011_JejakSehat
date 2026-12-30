# Roadmap Pengembangan

## Minggu 1 — Fondasi

- Menyiapkan repository dan aturan file yang diabaikan.
- Menyiapkan project Android Compose.
- Menyiapkan struktur backend Express.
- Menyusun skema database dan autentikasi awal.
- Mendokumentasikan ruang lingkup dan arsitektur.

## Minggu 2 — Penguatan dan Integrasi Awal

- Mendokumentasikan kontrak endpoint dan konfigurasi environment.
- Memperkuat validasi input dan unit test.
- Menyiapkan panduan koneksi emulator ke backend.
- Menetapkan checklist kontribusi mingguan.

## Minggu 3 — Integrasi Android–Backend

- Memindahkan modul Android ke root project.
- Menambahkan Retrofit, Gson, DataStore, dan logging OkHttp.
- Menerapkan interceptor token dan refresh otomatis.
- Menyimpan sesi login beserta profil pengguna di DataStore.
- Menghubungkan seluruh layar CRUD ke REST API.
- Menyimpan dokumen medis di penyimpanan internal dengan validasi 5 MB JPG/PNG.
- Menegakkan pembatasan role Pasien dan Admin di backend.
- Menambahkan validasi keunikan faskes dan format telepon.
- Menyusun 14 skenario uji manual.

## Minggu 4 — Dokumentasi Diagram UML

- Menyusun 10 diagram UML: ERD, use case, tujuh activity diagram, dan kamus data.
- Menggambar diagram di draw.io sebagai satu berkas sumber yang dapat disunting ulang.
- Mengekspor seluruh diagram menjadi PDF vektor agar tetap tajam saat dicetak.
- Menyusun Lampiran D pada halaman A3 landscape dan menggabungkannya ke dokumen SRS.
- Menyelaraskan relasi aktor use case dengan tabel Lampiran B (Pasien ke logout, Admin ke login).
- Menambahkan peta halaman Lampiran D dan catatan penyisipan diagram.

## Minggu 5 — Pengujian dan Kesiapan Rilis

- Memisahkan aturan validasi backend ke modul `backend/src/validation.js`.
- Menambahkan unit test validasi backend dengan `node:test`.
- Menambahkan skrip `npm test` dan panduan menjalankan pengujian.
- Memperbarui status implementasi dan kesiapan rilis.

## Minggu 6 — Penyempurnaan UI dan Pengujian

- Memperluas cakupan unit test validasi Android dan backend.
- Menambahkan label aksesibilitas pada komponen antarmuka bersama.
- Mendokumentasikan panduan aksesibilitas dan tampilan adaptif.
- Menyiapkan verifikasi akhir alur utama sebelum rilis.

## Minggu 7 — Finalisasi dan Rilis

- Menetapkan versi rilis akhir aplikasi.
- Menyusun catatan rilis dan laporan verifikasi akhir.
- Memfinalkan checklist demo untuk kebutuhan presentasi.
- Memastikan seluruh dokumentasi dan riwayat commit sinkron dengan kondisi final.

## Tahap berikutnya

- Pengujian end-to-end otomatis dengan MySQL aktif.
- Penyempurnaan aksesibilitas dan tampilan adaptif.
- Pengujian regresi untuk alur autentikasi dan unggah dokumen.
- Persiapan demo akhir dan dokumentasi rilis.
