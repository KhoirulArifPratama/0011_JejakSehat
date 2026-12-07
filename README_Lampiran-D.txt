Lampiran D: Diagram UML - JejakSehat SRS v1.1

File utama: JejakSehat_SRS_0011_with_diagrams.pdf (42 halaman)

Struktur halaman:
  Halaman 31  : Divider "Lampiran D: Diagram UML"
  Halaman 32  : ERD (Entity Relationship Diagram) - Section 6.1.1
  Halaman 33  : Use Case Diagram - Section 6.1.1
  Halaman 34  : Activity Diagram - Registrasi & Login (Section 3.1)
  Halaman 35  : Activity Diagram - Perpanjangan Sesi & Logout (Section 3.1.2)
  Halaman 36  : Activity Diagram - Kelola Kunjungan (Section 3.5)
  Halaman 37  : Activity Diagram - Kelola Dokumen Medis (Section 3.6)
  Halaman 38  : Activity Diagram - Kelola Faskes (Admin) (Section 3.7)
  Halaman 39  : Activity Diagram - Kelola Anggota Keluarga (Section 3.3)
  Halaman 40  : Activity Diagram - Kelola Riwayat Kesehatan (Section 3.4)
  Halaman 41  : Kamus Data (1/2) - Section 6.1.2
  Halaman 42  : Kamus Data (2/2) - Section 6.1.2

Tentukan ukuran:
  - Semua diagram: A3 landscape (1191 x 842 pt)
  - Halaman Kamus Data (halaman ke-10 draw.io): A0 landscape sebelum dipotong
  - Halaman divider: A4 portrait

Catatan perbaikan terakhir:
  - ID entitas ERD difix (users, rt, anggota_keluarga, riwayat, kunjungan, faskes, dokumen_medis)
    sehingga garis relasi tidak menyambung ke kotak judul.
  - Use Case: box sistem lebar x=200..1100 agar Pasien berada di dalam.
  - Use Case: Admin terhubung ke UC08/UC10 + catatan UC02/UC07/UC06.
  - Faskes: cabang "Ya" → Tolak (409), "Tidak" → Hapus Faskes.
  - Kamus Data: kolom Tipe lebar 33% dengan overflow-wrap:anywhere.
  - ENUM values di-kamus data diformat agar terbaca penuh.

Sumber gambar: Dihasil dari draw.io (multi-page file), diexport ke PDF 10 halaman,
lalu disusun ulang ke A3 landscape melalui PyMuPDF dan digabung ke SRS asli.