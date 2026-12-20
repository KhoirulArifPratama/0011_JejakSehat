# Panduan Aksesibilitas dan Tampilan Adaptif

Dokumen ini merangkum praktik aksesibilitas dan tampilan adaptif yang diterapkan pada aplikasi JejakSehat.

## Prinsip

- Setiap ikon aksi memiliki `contentDescription` yang menjelaskan fungsinya.
- Elemen dekoratif (avatar, ikon status) tetap memberi konteks tanpa membebani pembaca layar.
- Target sentuh tombol utama minimal 48 dp dan tombol simpan berukuran penuh selebar layar.
- Palet warna mempertahankan kontras teks terhadap latar putih, termasuk saat mode terang aktif.
- Setiap form menampilkan pesan kesalahan tepat di bawah field yang bermasalah.
- Status loading, kosong, dan kesalahan dibedakan secara visual dan tekstual.

## Komponen Bersama

| Komponen | Perlakuan aksesibilitas |
| --- | --- |
| `InitialAvatar` | Diberi `contentDescription` "Avatar {inisial}" agar inisial pengguna terbaca pembaca layar. |
| `SearchBar` | Ikon pencarian memiliki deskripsi "Cari"; tombol hapus memiliki deskripsi "Hapus pencarian". |
| `PageHeader` | Tombol kembali memiliki deskripsi "Kembali". |
| `PillButton` | Tinggi 52 dp dan menampilkan label "Memproses..." saat loading. |
| `EmptyState` | Judul dan pesan ditampilkan sebagai teks, bukan hanya ikon. |
| `ErrorState` | Pesan galat disertai tombol "Coba lagi". |
| `AppTextField` | Pesan kesalahan ditampilkan lewat `supportingText`. |

## Tampilan Adaptif

- Tata letak memakai `Column` dan `LazyColumn` dengan padding horizontal konsisten 18 dp.
- Bagian atas dan bawah mengikuti `statusBarsPadding()` dan `navigationBarsPadding()`.
- Form menggunakan `imePadding()` agar field tidak tertutup keyboard saat diisi.
- Daftar panjang memakai `PullToRefreshBox` untuk pembaruan tanpa memuat ulang layar.

## Pemeriksaan Manual

1. Aktifkan TalkBack lalu pastikan setiap tombol utama dan ikon aksi terbaca.
2. Perbesar ukuran font sistem dan pastikan teks tidak terpotong.
3. Uji pada emulator berukuran kecil dan tablet untuk memastikan navigasi tetap dapat dijangkau.
4. Pastikan pesan error tetap terbaca saat kontras ditingkatkan.
