package com.example.jejaksehat.data

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    val telepon: String? = null
)

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val nama: String, val email: String, val telepon: String, val password: String)
data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User
)
data class RefreshRequest(@SerializedName("refresh_token") val refreshToken: String)
data class RefreshResponse(@SerializedName("access_token") val accessToken: String)

data class Member(
    val id: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val hubungan: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("jenis_kelamin") val jenisKelamin: String? = null,
    @SerializedName("golongan_darah") val golonganDarah: String? = null,
    @SerializedName("tinggi_cm") val tinggiCm: Int? = null,
    @SerializedName("berat_kg") val beratKg: Double? = null,
    val catatan: String? = null
)

data class MemberRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val hubungan: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("jenis_kelamin") val jenisKelamin: String? = null,
    @SerializedName("golongan_darah") val golonganDarah: String? = null,
    @SerializedName("tinggi_cm") val tinggiCm: Int? = null,
    @SerializedName("berat_kg") val beratKg: Double? = null,
    val catatan: String? = null
)

data class HealthRecord(
    val id: Int,
    @SerializedName("anggota_id") val anggotaId: Int,
    @SerializedName("anggota_nama") val anggotaNama: String? = null,
    val kategori: String,
    val nama: String,
    @SerializedName("tanggal_mulai") val tanggalMulai: String? = null,
    val status: String = "AKTIF",
    @SerializedName("tingkat_keparahan") val tingkatKeparahan: String? = null,
    @SerializedName("gejala_reaksi") val gejalaReaksi: String? = null,
    val catatan: String? = null
)

data class RecordRequest(
    @SerializedName("anggota_id") val anggotaId: Int,
    val kategori: String,
    val nama: String,
    @SerializedName("tanggal_mulai") val tanggalMulai: String? = null,
    val status: String = "AKTIF",
    @SerializedName("tingkat_keparahan") val tingkatKeparahan: String? = null,
    @SerializedName("gejala_reaksi") val gejalaReaksi: String? = null,
    val catatan: String? = null
)

data class Visit(
    val id: Int,
    @SerializedName("anggota_id") val anggotaId: Int,
    @SerializedName("faskes_id") val faskesId: Int,
    @SerializedName("riwayat_id") val riwayatId: Int? = null,
    @SerializedName("tanggal_kunjungan") val tanggalKunjungan: String,
    @SerializedName("nama_dokter") val namaDokter: String? = null,
    val keluhan: String? = null,
    val diagnosis: String? = null,
    @SerializedName("tindakan_terapi") val tindakanTerapi: String? = null,
    val catatan: String? = null,
    @SerializedName("faskes_nama") val faskesNama: String? = null,
    @SerializedName("faskes_alamat") val faskesAlamat: String? = null
)

data class VisitRequest(
    @SerializedName("anggota_id") val anggotaId: Int,
    @SerializedName("faskes_id") val faskesId: Int,
    @SerializedName("riwayat_id") val riwayatId: Int? = null,
    @SerializedName("tanggal_kunjungan") val tanggalKunjungan: String,
    @SerializedName("nama_dokter") val namaDokter: String? = null,
    val keluhan: String? = null,
    val diagnosis: String? = null,
    @SerializedName("tindakan_terapi") val tindakanTerapi: String? = null,
    val catatan: String? = null
)

data class MedicalDocument(
    val id: Int,
    @SerializedName("kunjungan_id") val kunjunganId: Int,
    val judul: String,
    val jenis: String,
    @SerializedName("nama_berkas") val namaBerkas: String,
    @SerializedName("mime_type") val mimeType: String? = null,
    @SerializedName("ukuran_kb") val ukuranKb: Int? = null,
    @SerializedName("tanggal_dokumen") val tanggalDokumen: String? = null,
    val catatan: String? = null
)

data class DocumentRequest(
    @SerializedName("kunjungan_id") val kunjunganId: Int,
    val judul: String,
    val jenis: String,
    @SerializedName("nama_berkas") val namaBerkas: String,
    @SerializedName("mime_type") val mimeType: String,
    @SerializedName("ukuran_kb") val ukuranKb: Int,
    @SerializedName("tanggal_dokumen") val tanggalDokumen: String? = null,
    val catatan: String? = null
)

data class Facility(
    val id: Int,
    val nama: String,
    val jenis: String,
    val alamat: String? = null,
    val kota: String? = null,
    val telepon: String? = null
)

data class FacilityRequest(
    val nama: String,
    val jenis: String,
    val alamat: String? = null,
    val kota: String? = null,
    val telepon: String? = null
)

/** Pilihan enum untuk dropdown; value dipakai API, label untuk UI. */
object Catalog {
    val hubungan = listOf(
        "DIRI_SENDIRI" to "Diri sendiri",
        "PASANGAN" to "Pasangan",
        "ANAK" to "Anak",
        "ORANG_TUA" to "Orang tua",
        "SAUDARA" to "Saudara",
        "LAINNYA" to "Lainnya"
    )
    val jenisKelamin = listOf("L" to "Laki-laki", "P" to "Perempuan")
    val golonganDarah = listOf(
        "A" to "A", "B" to "B", "AB" to "AB", "O" to "O", "TIDAK_TAHU" to "Tidak tahu"
    )
    val kategoriRiwayat = listOf("PENYAKIT" to "Penyakit", "ALERGI" to "Alergi")
    val statusRiwayat = listOf(
        "AKTIF" to "Aktif", "TERKENDALI" to "Terkendali", "SEMBUH" to "Sembuh"
    )
    val keparahan = listOf("RINGAN" to "Ringan", "SEDANG" to "Sedang", "BERAT" to "Berat")
    val jenisFaskes = listOf(
        "RUMAH_SAKIT" to "Rumah sakit",
        "KLINIK" to "Klinik",
        "PUSKESMAS" to "Puskesmas",
        "LABORATORIUM" to "Laboratorium",
        "APOTEK" to "Apotek"
    )
    val jenisDokumen = listOf(
        "HASIL_LAB" to "Hasil lab",
        "RESEP" to "Resep",
        "RADIOLOGI" to "Radiologi",
        "LAINNYA" to "Lainnya"
    )

    fun label(options: List<Pair<String, String>>, value: String?): String =
        options.firstOrNull { it.first == value }?.second ?: value.orEmpty()
}
