# Data Dummy Demo JejakSehat

Data dummy ini disiapkan untuk mendemokan seluruh fitur, mulai dari register, login pasien, CRUD data medis, sampai login admin dan pengelolaan faskes.

## Cara Mengisi Data

1. Pastikan MySQL berjalan dan `backend/schema.sql` sudah dijalankan.
2. Isi `backend/.env`.
3. Dari folder `backend/`, jalankan:

```bash
npm install
npm run seed:demo
```

Seeder aman dijalankan ulang: data milik dua akun pasien demo akan dibuat ulang, sedangkan akun admin diperbarui. Seeder juga otomatis menambahkan kolom `users.telepon` jika database lama belum memilikinya.

## Akun Demo

| Peran | Email | Password | Nomor HP |
| --- | --- | --- | --- |
| Admin | `admin@jejaksehat.local` | `Admin12345` | `081200000001` |
| Pasien utama | `pasien@jejaksehat.local` | `Pasien12345` | `081234567890` |
| Pasien kedua | `budi@jejaksehat.local` | `Pasien12345` | `081298765432` |

Gunakan akun **pasien utama** untuk demo CRUD lengkap. Akun **pasien kedua** berguna untuk menunjukkan bahwa data setiap pasien terisolasi (tidak saling melihat anggota, riwayat, kunjungan, atau dokumen pasien lain).

## Isi Data Dummy

- **5 faskes** di Surabaya: RSUD Dr. Soetomo, Puskesmas Gubeng, Klinik Sehat Sentosa, Laboratorium Medika Utama, Apotek Sehat Bersama.
- **7 anggota keluarga**: 5 milik Raka Pratama dan 2 milik Budi Santoso, mencakup semua hubungan, jenis kelamin, golongan darah, tinggi, berat, dan catatan.
- **9 riwayat kesehatan**: penyakit dan alergi dengan status `AKTIF`, `TERKENDALI`, `SEMBUH` serta tingkat keparahan `RINGAN`, `SEDANG`, `BERAT`.
- **8 kunjungan** yang terhubung ke anggota keluarga, faskes, dan riwayat.
- **9 metadata dokumen medis** (`RESEP`, `HASIL_LAB`, `RADIOLOGI`, `LAINNYA`) yang terhubung ke kunjungan.

## Alur Demo yang Tercakup

1. **Register**: daftar akun baru, uji validasi nama (angka ditolak) dan nomor HP (huruf ditolak, 10-15 digit).
2. **Login Pasien**: masuk dengan `pasien@jejaksehat.local`, lihat profil beserta nomor HP.
3. **Anggota keluarga**: lihat, cari, tambah, ubah, dan hapus anggota (data awal 5 anggota).
4. **Riwayat**: filter penyakit/alergi, cari, tambah, ubah, hapus.
5. **Kunjungan**: lihat daftar kunjungan lengkap dengan faskes, cari, tambah, ubah, hapus.
6. **Dokumen**: lihat metadata dokumen dummy, lalu unggah dokumen JPG/PNG baru dari galeri/kamera untuk menguji penyimpanan berkas lokal.
7. **Isolasi data**: logout lalu login sebagai `budi@jejaksehat.local`, pastikan data Raka tidak terlihat.
8. **Admin**: login dengan `admin@jejaksehat.local`, kelola faskes (tambah, cari, ubah, hapus) dan uji konflik `409` dengan nama+kota yang sama.

Catatan: berkas gambar dokumen dummy hanya berupa metadata di database. Untuk menampilkan isi berkas di aplikasi, unggah gambar melalui menu dokumen saat demo.
