package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.data.Catalog
import com.example.jejaksehat.data.RecordRequest
import com.example.jejaksehat.ui.AppDateField
import com.example.jejaksehat.ui.AppDropdown
import com.example.jejaksehat.ui.AppTextField
import com.example.jejaksehat.ui.ErrorState
import com.example.jejaksehat.ui.FormSection
import com.example.jejaksehat.ui.FormShell
import com.example.jejaksehat.ui.InlineError
import com.example.jejaksehat.ui.LoadingState
import com.example.jejaksehat.ui.PageHeader
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.util.Rules

@Composable
fun RecordFormScreen(
    vm: AppViewModel,
    recordId: Int,
    anggotaId: Int,
    onBack: () -> Unit
) {
    val members by vm.members.collectAsState()
    val records by vm.records.collectAsState()
    val existing = records.data.firstOrNull { it.id == recordId }

    var anggota by rememberSaveable {
        mutableStateOf(
            existing?.anggotaId?.toString()
                ?: anggotaId.takeIf { it != 0 }?.toString()
                ?: ""
        )
    }
    var nama by rememberSaveable { mutableStateOf("") }
    var kategori by rememberSaveable { mutableStateOf("") }
    var tanggalMulai by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("AKTIF") }
    var keparahan by rememberSaveable { mutableStateOf("") }
    var gejala by rememberSaveable { mutableStateOf("") }
    var catatan by rememberSaveable { mutableStateOf("") }

    var anggotaError by remember { mutableStateOf<String?>(null) }
    var namaError by remember { mutableStateOf<String?>(null) }
    var kategoriError by remember { mutableStateOf<String?>(null) }
    var tanggalError by remember { mutableStateOf<String?>(null) }
    var keparahanError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var initialized by rememberSaveable(recordId) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.loadMembers()
        if (recordId != 0 && records.data.isEmpty()) vm.loadRecords()
    }
    LaunchedEffect(existing?.id) {
        if (!initialized && existing != null) {
            anggota = existing.anggotaId.toString()
            nama = existing.nama
            kategori = existing.kategori
            tanggalMulai = existing.tanggalMulai.orEmpty()
            status = existing.status.ifBlank { "AKTIF" }
            keparahan = existing.tingkatKeparahan.orEmpty()
            gejala = existing.gejalaReaksi.orEmpty()
            catatan = existing.catatan.orEmpty()
            initialized = true
        }
    }

    if (recordId != 0 && existing == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader("Ubah Riwayat", onBack = onBack)
            if (records.error != null) {
                ErrorState(records.error!!) { vm.loadRecords() }
            } else if (records.loading) {
                LoadingState()
            } else {
                ErrorState("Riwayat tidak ditemukan.") { vm.loadRecords() }
            }
        }
        return
    }

    fun save() {
        anggotaError = if (anggota.isBlank()) "Anggota wajib dipilih" else null
        namaError = Rules.required(nama, "Nama penyakit/alergen", 1)
        kategoriError = if (kategori.isBlank()) "Kategori wajib dipilih" else null
        tanggalError = Rules.dateNotFuture(tanggalMulai, "Tanggal mulai")
        keparahanError = if (kategori == "ALERGI" && keparahan.isBlank())
            "Tingkat keparahan wajib diisi untuk alergi" else null
        formError = null
        if (listOf(anggotaError, namaError, kategoriError, tanggalError, keparahanError)
                .any { it != null }
        ) return

        saving = true
        val body = RecordRequest(
            anggotaId = anggota.toIntOrNull() ?: 0,
            kategori = kategori,
            nama = nama.trim(),
            tanggalMulai = tanggalMulai.ifBlank { null },
            status = status.ifBlank { "AKTIF" },
            tingkatKeparahan = keparahan.takeIf { kategori == "ALERGI" && it.isNotBlank() },
            gejalaReaksi = gejala.trim().ifBlank { null },
            catatan = catatan.trim().ifBlank { null }
        )
        vm.saveRecord(recordId, body) { ok, message ->
            saving = false
            if (ok) onBack() else formError = message ?: "Gagal menyimpan riwayat."
        }
    }

    FormShell(
        title = if (recordId == 0) "Tambah Riwayat" else "Ubah Riwayat",
        onBack = onBack,
        saveEnabled = members.data.isNotEmpty(),
        saving = saving,
        onSave = { save() }
    ) {
        if (formError != null) InlineError(formError!!)
        if (members.data.isEmpty()) {
            InlineError("Belum ada anggota keluarga. Tambahkan anggota terlebih dahulu.")
        }

        FormSection("Anggota", icon = Icons.Outlined.Person) {
            AppDropdown(
                label = "Anggota keluarga",
                options = members.data.map { it.id.toString() to it.namaLengkap },
                selected = anggota.ifBlank { null },
                onSelect = { anggota = it; anggotaError = null },
                error = anggotaError,
                enabled = recordId == 0
            )
            if (recordId != 0) {
                Text(
                    "Anggota tidak dapat diubah saat mengedit riwayat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }

        FormSection("Detail Riwayat", icon = Icons.Outlined.HealthAndSafety) {
            AppTextField(
                label = "Nama penyakit / alergen",
                value = nama,
                onValueChange = { nama = it; namaError = null; formError = null },
                error = namaError
            )
            AppDropdown(
                label = "Kategori",
                options = Catalog.kategoriRiwayat,
                selected = kategori.ifBlank { null },
                onSelect = {
                    kategori = it
                    kategoriError = null
                    keparahanError = null
                },
                error = kategoriError
            )
            AppDateField(
                label = "Tanggal mulai (opsional)",
                value = tanggalMulai,
                onChange = { tanggalMulai = it; tanggalError = null },
                error = tanggalError,
                allowFuture = false
            )
            AppDropdown(
                label = "Status",
                options = Catalog.statusRiwayat,
                selected = status.ifBlank { null },
                onSelect = { status = it }
            )
            if (kategori == "ALERGI") {
                AppDropdown(
                    label = "Tingkat keparahan",
                    options = Catalog.keparahan,
                    selected = keparahan.ifBlank { null },
                    onSelect = { keparahan = it; keparahanError = null },
                    error = keparahanError
                )
            }
        }

        FormSection("Gejala & Catatan", icon = Icons.Outlined.Edit) {
            AppTextField(
                label = "Gejala / reaksi (opsional)",
                value = gejala,
                onValueChange = { gejala = it },
                singleLine = false,
                minLines = 2
            )
            AppTextField(
                label = "Catatan (opsional)",
                value = catatan,
                onValueChange = { catatan = it },
                singleLine = false,
                minLines = 3
            )
        }
    }
}
