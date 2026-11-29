# Struktur Folder dan Skenario Uji JejakSehat

Dokumen ini merangkum struktur project Android, pembagian tanggung jawab lapisan kode, dan 14 skenario uji manual yang wajib lolos sebelum demo.

## 1. Struktur Folder

```text
JejakSehat/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/jejaksehat/
│       │   │   ├── data/
│       │   │   │   ├── Api.kt            # Retrofit, AuthInterceptor, TokenAuthenticator
│       │   │   │   ├── Models.kt         # DTO request dan response
│       │   │   │   ├── Repository.kt     # Pemanggilan API dan pemetaan error
│       │   │   │   ├── SessionStore.kt   # Token dan profil di DataStore
│       │   │   │   └── FileManager.kt    # Berkas dokumen dan FileProvider
│       │   │   ├── ui/
│       │   │   │   ├── Components.kt     # SearchBar, dialog, empty state
│       │   │   │   ├── screens/          # Splash, Auth, Home, Anggota, Riwayat,
│       │   │   │   │                     # Kunjungan, Dokumen, Faskes, Profil
│       │   │   │   └── theme/            # Warna, tipografi, dan tema Material 3
│       │   │   ├── util/Fmt.kt           # Format tanggal, umur, dan angka
│       │   │   ├── AppViewModel.kt       # Sesi, daftar data, dan pesan global
│       │   │   ├── JejakSehatApp.kt      # NavHost dan bottom navigation
│       │   │   ├── MainActivity.kt
│       │   │   └── Validation.kt
│       │   └── res/
│       ├── test/                         # Unit test validasi
│       └── androidTest/                  # Instrumented test
├── backend/                              # Express, schema.sql, seeder admin
├── docs/                                 # Arsitektur dan roadmap
├── DOCUMENTASI/                          # Dokumen ini
├── gradle/                               # Version catalog dan wrapper
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## 2. Penanganan Kasus Pinggiran dan 14 Skenario Uji Wajib

Pastikan aplikasi lolos seluruh skenario berikut tanpa *force close* atau *crash*.

### Skenario 1: Register dan Login

- **Register**: email baru otomatis masuk sebagai `PASIEN`. Jika email sudah terdaftar (`409`), tampilkan pesan error di bawah field email.
- **Login**: jika password salah (`401`), tampilkan pesan kesalahan tanpa mereset input email.

### Skenario 2: Auto-Refresh dan Sesi Kedaluwarsa

- Saat access token kedaluwarsa (`401`), `TokenAuthenticator` otomatis memanggil `/api/auth/refresh` dan mengulang request yang tertunda.
- Jika refresh token tidak valid atau dicabut, hapus token di DataStore dan arahkan pengguna ke layar login.

### Skenario 3: Pembatasan Menu dan Akses Role

- Untuk role `PASIEN`, menu kelola pada layar faskes disembunyikan.
- Untuk role `ADMIN`, hanya tampilkan `Kelola Faskes` dan `Profil` di Beranda.
- Backend menolak request data medis dari role `ADMIN` dengan status `403`.

### Skenario 4: Konflik Penghapusan Faskes (`409`)

- Saat Admin menghapus faskes dan server mengembalikan status `409`, tampilkan pesan jelas bahwa faskes masih digunakan pada data kunjungan.

### Skenario 5: Cascade Delete Lokal saat Hapus Anggota atau Kunjungan

- Saat Pasien mengonfirmasi hapus anggota atau kunjungan, selain memanggil endpoint `DELETE`, `FileManager` menghapus seluruh berkas gambar lokal milik dokumen medis yang terhubung.

### Skenario 6: Berkas Lokal Hilang atau Perangkat Berbeda

- Saat membuka detail dokumen, cek eksistensi file melalui `FileManager`. Jika file fisik sudah dihapus manual atau pengguna login di perangkat lain, jangan *crash*; tampilkan placeholder dan teks **"Berkas tidak ditemukan di perangkat ini"**.

### Skenario 7: Offline atau Server Error

- Jika koneksi terputus atau server gagal merespons, tangkap exception di repository dan tampilkan pesan galat melalui Snackbar dengan tombol aksi **"Coba lagi"**.

### Skenario 8: Validasi Field per Field

- Setiap form menampilkan pesan error di bawah field yang salah.
- Tombol simpan nonaktif saat loading atau saat masih ada field yang error.
- Validasi berlaku untuk register, login, anggota, riwayat, kunjungan, dokumen, dan faskes.

### Skenario 9: Validasi 5 MB JPG/PNG pada Unggah Dokumen

- Saat mengunggah gambar, validasi maksimal 5 MB dan format hanya JPG/PNG.
- Jika melebihi batas atau format salah, tampilkan error di bawah area unggah.

### Skenario 10: Keunikan Faskes (`409`)

- `POST`/`PUT /api/faskes` dengan kombinasi nama dan kota yang duplikat mengembalikan status `409` dengan pesan `"Faskes dengan nama dan kota tersebut sudah terdaftar"`.

### Skenario 11: Validasi Telepon pada Faskes

- Input `telepon` hanya menerima angka, spasi, `+`, dan `-`.

### Skenario 12: Tanggal Kunjungan Tidak Boleh Masa Depan

- Date picker pada form kunjungan tidak boleh memilih tanggal di masa depan.

### Skenario 13: Minimal Salah Satu dari Keluhan atau Diagnosis

- Pada form kunjungan, minimal salah satu dari `keluhan` atau `diagnosis` wajib terisi.

### Skenario 14: Manual Resubmit Mutasi

- Form memungkinkan pengiriman ulang secara manual, tetapi tidak ada auto-retry otomatis agar tidak terjadi duplikasi data.

## 3. Daftar Rute Navigasi Compose

| No | Route | Screen | Akses |
| --- | --- | --- | --- |
| 1 | `splash` | SplashScreen | Semua |
| 2 | `login` | LoginScreen | Semua |
| 3 | `register` | RegisterScreen | Semua (otomatis PASIEN) |
| 4 | `home` | HomeScreen | Semua (role-aware) |
| 5 | `anggota` | MemberListScreen | PASIEN |
| 6 | `anggota/form?id=` | MemberFormScreen | PASIEN |
| 7 | `anggota/{id}` | MemberDetailScreen | PASIEN |
| 8 | `riwayat/form?anggotaId=&id=` | RecordFormScreen | PASIEN |
| 9 | `kunjungan` | VisitListScreen | PASIEN |
| 10 | `kunjungan/form?id=&anggotaId=` | VisitFormScreen | PASIEN |
| 11 | `kunjungan/{id}` | VisitDetailScreen | PASIEN |
| 12 | `dokumen/form?kunjunganId=&id=` | DocumentFormScreen | PASIEN |
| 13 | `dokumen/{id}` | DocumentDetailScreen | PASIEN |
| 14 | `faskes` | FacilityListScreen | Semua (kelola hanya ADMIN) |
| 15 | `faskes/detail/{id}` | FacilityDetailScreen | Semua |
| 16 | `faskes/form?id=` | FacilityFormScreen | ADMIN |
| 17 | `profil` | ProfileScreen | Semua |

## 4. Alur Uji End-to-End (Happy Path)

1. **Register** lalu otomatis login sebagai PASIEN.
2. **Login** memeriksa sesi lewat `splash` dan mengarah ke `home`.
3. **Home (PASIEN)** menampilkan bottom navigation: Beranda, Anggota, Kunjungan, Faskes.
4. **Home (ADMIN)** menampilkan akses Kelola Faskes dan Profil.
5. **Tambah Anggota** lalu isi form, simpan, dan pastikan muncul di daftar.
6. **Catat Kunjungan** dengan memilih anggota, faskes, dan tanggal, lalu simpan.
7. **Unggah Dokumen** dari galeri atau kamera, validasi 5 MB, lalu lihat di detail kunjungan.
8. **Hapus Anggota** melalui dialog konfirmasi, cascade delete lokal, lalu hapus dari server.
9. **Admin Hapus Faskes** dan pastikan pesan `409` muncul jika masih digunakan.
10. **Logout** membersihkan DataStore dan kembali ke layar login.

## 5. Catatan Implementasi Teknis

- **Pesan global**: Snackbar dengan aksi "Coba lagi" dikendalikan melalui alur pesan di `AppViewModel`.
- **Status loading**: setiap daftar memakai status loading, sukses, dan error di dalam `StateFlow`.
- **Navigasi berbasis role**: rute Pasien dibungkus `PatientOnlyRoute`, sedangkan aksi faskes hanya tersedia untuk Admin.
- **Penyimpanan berkas**: gambar disimpan di `filesDir/dokumen/` dengan nama `dok_{kunjunganId}_{timestamp}.jpg` atau `.png`; kamera memakai berkas sementara di `cacheDir/camera/` melalui `FileProvider`.
- **Pencarian dan filter**: dilakukan di sisi klien pada daftar yang sudah dimuat, dengan dukungan query `q` dari backend.
- **Penanganan error**: error jaringan memunculkan Snackbar "Coba lagi"; `401` memicu refresh token; `409` menampilkan pesan konkret; `500` menampilkan pesan umum.

## 6. Cara Menjalankan Uji Skenario

```bash
# 1. Jalankan backend
cd backend
npm install
# Impor backend/schema.sql ke MySQL, lalu:
npm run seed:admin
npm start

# 2. Hubungkan emulator ke backend
adb reverse tcp:3000 tcp:3000

# 3. Jalankan aplikasi dari root project
./gradlew installDebug

# 4. Uji alur register, login, CRUD, unggah dokumen, dan pembatasan role
```

## 7. Status Kesiapan

| Komponen | Status |
| --- | --- |
| Skema database | Selesai |
| Rute backend | Selesai |
| Struktur Android | Selesai (17 rute, navigasi, bottom bar) |
| Integrasi Retrofit dan DataStore | Selesai |
| 14 skenario uji | Terdefinisi |
| Build debug | Berhasil |
| Unit test | Berhasil |
| Login sampai beranda | Terverifikasi |
