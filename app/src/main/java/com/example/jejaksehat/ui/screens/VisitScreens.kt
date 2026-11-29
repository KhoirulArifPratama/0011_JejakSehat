package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.data.Catalog
import com.example.jejaksehat.data.VisitRequest
import com.example.jejaksehat.ui.AppDateField
import com.example.jejaksehat.ui.AppDropdown
import com.example.jejaksehat.ui.AppTextField
import com.example.jejaksehat.ui.ConfirmDialog
import com.example.jejaksehat.ui.ErrorState
import com.example.jejaksehat.ui.FormShell
import com.example.jejaksehat.ui.HairlineCard
import com.example.jejaksehat.ui.InlineError
import com.example.jejaksehat.ui.InfoRow
import com.example.jejaksehat.ui.ListShell
import com.example.jejaksehat.ui.LoadingState
import com.example.jejaksehat.ui.PageHeader
import com.example.jejaksehat.ui.SectionTitle
import com.example.jejaksehat.ui.theme.Danger
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.Hairline
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.util.Fmt
import com.example.jejaksehat.util.Rules

@Composable
fun VisitListScreen(
    vm: AppViewModel,
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit
) {
    val visits by vm.visits.collectAsState()
    val members by vm.members.collectAsState()

    var query by rememberSaveable { mutableStateOf("") }
    var memberFilter by rememberSaveable { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        vm.loadVisits()
        vm.loadMembers()
    }

    val memberNames = remember(members.data) { members.data.associate { it.id to it.namaLengkap } }
    val filtered = remember(visits.data, query, memberFilter, memberNames) {
        val q = query.trim().lowercase()
        visits.data.filter { visit ->
            val matchMember = memberFilter == 0 || visit.anggotaId == memberFilter
            val matchQuery = q.isEmpty() || listOfNotNull(
                visit.faskesNama,
                visit.namaDokter,
                visit.diagnosis,
                visit.keluhan,
                memberNames[visit.anggotaId]
            ).any { it.lowercase().contains(q) }
            matchMember && matchQuery
        }
    }

    ListShell(
        title = "Kunjungan",
        subtitle = "${visits.data.size} kunjungan tercatat",
        search = query,
        onSearch = { query = it },
        searchHint = "Cari faskes, diagnosis, atau dokter",
        loading = visits.loading,
        error = visits.error,
        isEmpty = filtered.isEmpty(),
        emptyTitle = if (query.isBlank() && memberFilter == 0) "Belum ada kunjungan" else "Kunjungan tidak ditemukan",
        emptyMessage = if (query.isBlank() && memberFilter == 0)
            "Catat kunjungan ke rumah sakit, klinik, atau puskesmas beserta keluhan dan diagnosisnya."
        else "Ubah kata kunci atau filter anggota.",
        emptyIcon = Icons.Outlined.EventNote,
        emptyActionLabel = if (query.isBlank() && memberFilter == 0) "Catat Kunjungan" else null,
        onEmptyAction = if (query.isBlank() && memberFilter == 0) onAdd else null,
        onRetry = { vm.loadVisits() },
        onRefresh = { vm.loadVisits(); vm.loadMembers() },
        actions = {
            FilledIconButton(
                onClick = onAdd,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Emerald,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Outlined.Add, "Catat kunjungan", Modifier.size(22.dp))
            }
        },
        filters = {
            if (members.data.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = memberFilter == 0,
                            onClick = { memberFilter = 0 },
                            label = { Text("Semua") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Mint,
                                selectedLabelColor = Emerald,
                                containerColor = Color.White,
                                labelColor = Muted
                            )
                        )
                    }
                    items(members.data, key = { "filter-${it.id}" }) { member ->
                        FilterChip(
                            selected = memberFilter == member.id,
                            onClick = { memberFilter = member.id },
                            label = {
                                Text(
                                    member.namaLengkap,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Mint,
                                selectedLabelColor = Emerald,
                                containerColor = Color.White,
                                labelColor = Muted
                            )
                        )
                    }
                }
            }
        }
    ) {
        items(filtered, key = { it.id }) { visit ->
            VisitRow(visit, memberNames[visit.anggotaId]) { onOpen(visit.id) }
        }
    }
}

@Composable
fun VisitFormScreen(
    vm: AppViewModel,
    visitId: Int,
    preselectMemberId: Int,
    onBack: () -> Unit
) {
    val visits by vm.visits.collectAsState()
    val members by vm.members.collectAsState()
    val facilities by vm.facilities.collectAsState()
    val records by vm.records.collectAsState()

    val existing = visits.data.firstOrNull { it.id == visitId }

    var anggota by rememberSaveable {
        mutableStateOf(
            existing?.anggotaId?.toString()
                ?: preselectMemberId.takeIf { it != 0 }?.toString()
                ?: ""
        )
    }
    var faskes by rememberSaveable { mutableStateOf(existing?.faskesId?.toString().orEmpty()) }
    var tanggal by rememberSaveable { mutableStateOf(existing?.tanggalKunjungan.orEmpty()) }
    var dokter by rememberSaveable { mutableStateOf(existing?.namaDokter.orEmpty()) }
    var keluhan by rememberSaveable { mutableStateOf(existing?.keluhan.orEmpty()) }
    var diagnosis by rememberSaveable { mutableStateOf(existing?.diagnosis.orEmpty()) }
    var tindakan by rememberSaveable { mutableStateOf(existing?.tindakanTerapi.orEmpty()) }
    var riwayatId by rememberSaveable { mutableStateOf(existing?.riwayatId?.toString().orEmpty()) }
    var catatan by rememberSaveable { mutableStateOf(existing?.catatan.orEmpty()) }

    var anggotaError by remember { mutableStateOf<String?>(null) }
    var faskesError by remember { mutableStateOf<String?>(null) }
    var tanggalError by remember { mutableStateOf<String?>(null) }
    var keluhanError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var initialized by rememberSaveable(visitId) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.loadMembers()
        vm.loadFacilities()
        vm.loadRecords()
        if (visitId != 0 && visits.data.isEmpty()) vm.loadVisits()
    }
    LaunchedEffect(existing?.id) {
        if (!initialized && existing != null) {
            anggota = existing.anggotaId.toString()
            faskes = existing.faskesId.toString()
            tanggal = existing.tanggalKunjungan
            dokter = existing.namaDokter.orEmpty()
            keluhan = existing.keluhan.orEmpty()
            diagnosis = existing.diagnosis.orEmpty()
            tindakan = existing.tindakanTerapi.orEmpty()
            riwayatId = existing.riwayatId?.toString().orEmpty()
            catatan = existing.catatan.orEmpty()
            initialized = true
        }
    }

    if (visitId != 0 && existing == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader("Ubah Kunjungan", onBack = onBack)
            if (visits.error != null) {
                ErrorState(visits.error!!) { vm.loadVisits() }
            } else if (visits.loading) {
                LoadingState()
            } else {
                ErrorState("Kunjungan tidak ditemukan.") { vm.loadVisits() }
            }
        }
        return
    }

    val memberRecords = records.data.filter { it.anggotaId == anggota.toIntOrNull() }
    val canSave = members.data.isNotEmpty() && facilities.data.isNotEmpty()

    fun save() {
        anggotaError = if (anggota.isBlank()) "Anggota keluarga wajib dipilih" else null
        faskesError = if (faskes.isBlank()) "Faskes wajib dipilih" else null
        tanggalError = when {
            tanggal.isBlank() -> "Tanggal kunjungan wajib diisi"
            else -> Rules.dateNotFuture(tanggal, "Tanggal kunjungan")
        }
        keluhanError = if (keluhan.isBlank() && diagnosis.isBlank())
            "Isi keluhan atau diagnosis" else null
        formError = null
        if (listOf(anggotaError, faskesError, tanggalError, keluhanError).any { it != null }) return

        saving = true
        val body = VisitRequest(
            anggotaId = anggota.toIntOrNull() ?: 0,
            faskesId = faskes.toIntOrNull() ?: 0,
            riwayatId = riwayatId.toIntOrNull(),
            tanggalKunjungan = tanggal,
            namaDokter = dokter.trim().ifBlank { null },
            keluhan = keluhan.trim().ifBlank { null },
            diagnosis = diagnosis.trim().ifBlank { null },
            tindakanTerapi = tindakan.trim().ifBlank { null },
            catatan = catatan.trim().ifBlank { null }
        )
        vm.saveVisit(visitId, body) { ok, message ->
            saving = false
            if (ok) onBack() else formError = message ?: "Gagal menyimpan kunjungan."
        }
    }

    FormShell(
        title = if (visitId == 0) "Catat Kunjungan" else "Ubah Kunjungan",
        onBack = onBack,
        saveEnabled = canSave,
        saving = saving,
        onSave = { save() }
    ) {
        if (formError != null) InlineError(formError!!)
        if (members.data.isEmpty()) {
            InlineError("Belum ada anggota keluarga. Tambahkan anggota terlebih dahulu.")
        }
        if (facilities.data.isEmpty()) {
            InlineError("Belum ada data faskes dari admin. Coba muat ulang nanti.")
        }

        AppDropdown(
            label = "Anggota keluarga",
            options = members.data.map { it.id.toString() to it.namaLengkap },
            selected = anggota.ifBlank { null },
            onSelect = {
                anggota = it
                riwayatId = ""
                anggotaError = null
            },
            error = anggotaError,
            enabled = visitId == 0
        )
        if (visitId != 0) {
            Text(
                "Anggota tidak dapat diubah saat mengedit kunjungan.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                fontSize = 11.sp
            )
        }
        AppDropdown(
            label = "Fasilitas kesehatan",
            options = facilities.data.map {
                it.id.toString() to (it.kota?.takeIf { k -> k.isNotBlank() }?.let { k -> "${it.nama} • $k" } ?: it.nama)
            },
            selected = faskes.ifBlank { null },
            onSelect = { faskes = it; faskesError = null },
            error = faskesError
        )
        AppDateField(
            label = "Tanggal kunjungan",
            value = tanggal,
            onChange = { tanggal = it; tanggalError = null },
            error = tanggalError,
            allowFuture = false
        )
        AppTextField(
            label = "Nama dokter (opsional)",
            value = dokter,
            onValueChange = { dokter = it }
        )
        AppTextField(
            label = "Keluhan",
            value = keluhan,
            onValueChange = { keluhan = it; keluhanError = null; formError = null },
            error = keluhanError,
            singleLine = false,
            minLines = 3
        )
        AppTextField(
            label = "Diagnosis",
            value = diagnosis,
            onValueChange = { diagnosis = it; keluhanError = null; formError = null },
            singleLine = false,
            minLines = 3
        )
        Text(
            "Minimal salah satu dari keluhan atau diagnosis wajib diisi.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            fontSize = 11.sp
        )
        AppTextField(
            label = "Tindakan / terapi (opsional)",
            value = tindakan,
            onValueChange = { tindakan = it },
            singleLine = false,
            minLines = 2
        )
        AppDropdown(
            label = "Riwayat penyakit terkait (opsional)",
            options = listOf("" to "Tidak terkait") + memberRecords.map { it.id.toString() to it.nama },
            selected = riwayatId,
            onSelect = { riwayatId = it },
            enabled = memberRecords.isNotEmpty()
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

@Composable
fun VisitDetailScreen(
    vm: AppViewModel,
    visitId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddDocument: () -> Unit,
    onOpenDocument: (Int) -> Unit
) {
    val visits by vm.visits.collectAsState()
    val members by vm.members.collectAsState()
    val documents by vm.documents.collectAsState()
    val records by vm.records.collectAsState()

    val visit = visits.data.firstOrNull { it.id == visitId }
    val memberName = members.data.firstOrNull { it.id == visit?.anggotaId }?.namaLengkap
    val relatedRecord = records.data.firstOrNull { it.id == visit?.riwayatId }
    val visitDocuments = documents.data.filter { it.kunjunganId == visitId }

    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.loadVisits()
        vm.loadMembers()
        vm.loadDocuments()
        vm.loadRecords()
    }

    if (visit == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader("Detail Kunjungan", onBack = onBack)
            if (visits.loading) LoadingState()
            else ErrorState("Kunjungan tidak ditemukan.") { vm.loadVisits() }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PageHeader(
                title = "Detail Kunjungan",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Outlined.Edit, "Ubah kunjungan", tint = Emerald)
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Outlined.DeleteOutline, "Hapus kunjungan", tint = Danger)
                    }
                }
            )
        }

        item {
            HairlineCard {
                Row(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DateBadge(visit.tanggalKunjungan)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            visit.faskesNama ?: "Fasilitas kesehatan",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Ink
                        )
                        Text(
                            visit.faskesAlamat.orEmpty().ifBlank { Fmt.prettyDate(visit.tanggalKunjungan) },
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                        if (!memberName.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Untuk $memberName",
                                style = MaterialTheme.typography.bodySmall,
                                color = Emerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        item {
            HairlineCard {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        "Informasi Kunjungan",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    InfoRow("Anggota", memberName ?: "-")
                    InfoRow("Faskes", visit.faskesNama ?: "-")
                    InfoRow("Tanggal", Fmt.prettyDate(visit.tanggalKunjungan))
                    InfoRow("Dokter", visit.namaDokter.orEmpty().ifBlank { "-" })
                    InfoRow("Riwayat terkait", relatedRecord?.nama ?: "-")
                }
            }
        }

        item {
            HairlineCard {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        "Catatan Medis",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    NoteBlock("Keluhan", visit.keluhan)
                    NoteBlock("Diagnosis", visit.diagnosis)
                    NoteBlock("Tindakan / terapi", visit.tindakanTerapi)
                    NoteBlock("Catatan", visit.catatan)
                }
            }
        }

        item {
            SectionTitle(
                "Dokumen Medis",
                actionLabel = "Tambah",
                onAction = onAddDocument
            )
        }

        if (visitDocuments.isEmpty()) {
            item {
                SmallEmptyCard(
                    text = "Belum ada dokumen medis untuk kunjungan ini. Tambahkan foto hasil lab, resep, atau radiologi.",
                    actionLabel = "Tambah Dokumen",
                    onAction = onAddDocument
                )
            }
        } else {
            items(visitDocuments, key = { "doc-${it.id}" }) { document ->
                DocumentRow(
                    document = document,
                    hasFile = vm.files.exists(document.namaBerkas),
                    onClick = { onOpenDocument(document.id) }
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Hapus kunjungan?",
            message = "Kunjungan pada ${Fmt.prettyDate(visit.tanggalKunjungan)} beserta seluruh dokumen medis terkait akan dihapus, termasuk berkas dokumen yang tersimpan di perangkat.",
            confirmLabel = "Hapus Kunjungan",
            onConfirm = {
                vm.deleteVisit(visit) { ok, _ ->
                    if (ok) onBack()
                }
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
private fun NoteBlock(label: String, value: String?) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = Muted
        )
        Text(
            value?.takeIf { it.isNotBlank() } ?: "-",
            style = MaterialTheme.typography.bodyMedium,
            color = Ink,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
