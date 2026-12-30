package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.data.Catalog
import com.example.jejaksehat.data.HealthRecord
import com.example.jejaksehat.data.Member
import com.example.jejaksehat.data.MemberRequest
import com.example.jejaksehat.ui.AppDateField
import com.example.jejaksehat.ui.AppDropdown
import com.example.jejaksehat.ui.AppTextField
import com.example.jejaksehat.ui.Badge
import com.example.jejaksehat.ui.ConfirmDialog
import com.example.jejaksehat.ui.ErrorState
import com.example.jejaksehat.ui.FormSection
import com.example.jejaksehat.ui.FormShell
import com.example.jejaksehat.ui.GradientIconButton
import com.example.jejaksehat.ui.HairlineCard
import com.example.jejaksehat.ui.HeaderIconButton
import com.example.jejaksehat.ui.InitialAvatar
import com.example.jejaksehat.ui.InlineError
import com.example.jejaksehat.ui.InfoCard
import com.example.jejaksehat.ui.InfoRow
import com.example.jejaksehat.ui.ListShell
import com.example.jejaksehat.ui.LoadingState
import com.example.jejaksehat.ui.PageHeader
import com.example.jejaksehat.ui.SectionTitle
import com.example.jejaksehat.ui.theme.Danger
import com.example.jejaksehat.ui.theme.DangerSoft
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.HeroGradient
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.MintStrong
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.PageBackground
import com.example.jejaksehat.ui.theme.PageBackgroundBrush
import com.example.jejaksehat.util.Fmt
import com.example.jejaksehat.util.Rules

@Composable
fun MemberListScreen(
    vm: AppViewModel,
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit
) {
    val members by vm.members.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadMembers() }

    val filtered = remember(members.data, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) members.data
        else members.data.filter {
            it.namaLengkap.lowercase().contains(q) ||
                Catalog.label(Catalog.hubungan, it.hubungan).lowercase().contains(q)
        }
    }

    ListShell(
        title = "Anggota Keluarga",
        subtitle = "${members.data.size} anggota terdaftar",
        search = query,
        onSearch = { query = it },
        searchHint = "Cari nama atau hubungan",
        loading = members.loading,
        error = members.error,
        isEmpty = filtered.isEmpty(),
        emptyTitle = if (query.isBlank()) "Belum ada anggota keluarga" else "Anggota tidak ditemukan",
        emptyMessage = if (query.isBlank())
            "Tambahkan anggota keluarga untuk mulai mencatat riwayat kesehatan dan kunjungan."
        else "Coba gunakan kata kunci lain.",
        emptyIcon = Icons.Outlined.People,
        emptyActionLabel = if (query.isBlank()) "Tambah Anggota" else null,
        onEmptyAction = if (query.isBlank()) onAdd else null,
        onRetry = { vm.loadMembers() },
        onRefresh = { vm.loadMembers() },
        actions = {
            GradientIconButton(
                icon = Icons.Outlined.Add,
                contentDescription = "Tambah anggota",
                onClick = onAdd
            )
        }
    ) {
        items(filtered, key = { it.id }) { member ->
            MemberCard(member) { onOpen(member.id) }
        }
    }
}

@Composable
private fun MemberCard(member: Member, onClick: () -> Unit) {
    HairlineCard(onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .background(
                        Brush.linearGradient(listOf(Mint, MintStrong)),
                        CircleShape
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                InitialAvatar(member.namaLengkap, 48.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    member.namaLengkap,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(Catalog.label(Catalog.hubungan, member.hubungan))
                    Text(
                        listOfNotNull(
                            Fmt.age(member.tanggalLahir)
                                .takeIf { !member.tanggalLahir.isNullOrBlank() },
                            Catalog.label(Catalog.jenisKelamin, member.jenisKelamin)
                                .takeIf { !member.jenisKelamin.isNullOrBlank() }
                        ).joinToString(" • ").ifBlank { "Belum ada data fisik" },
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(32.dp)
                    .background(Mint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = Emerald
                )
            }
        }
    }
}

@Composable
fun MemberFormScreen(
    vm: AppViewModel,
    memberId: Int,
    onBack: () -> Unit
) {
    val members by vm.members.collectAsState()
    val member = members.data.firstOrNull { it.id == memberId }

    var nama by rememberSaveable { mutableStateOf("") }
    var hubungan by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var jenisKelamin by rememberSaveable { mutableStateOf("") }
    var golonganDarah by rememberSaveable { mutableStateOf("") }
    var tinggi by rememberSaveable { mutableStateOf("") }
    var berat by rememberSaveable { mutableStateOf("") }
    var catatan by rememberSaveable { mutableStateOf("") }

    var namaError by remember { mutableStateOf<String?>(null) }
    var hubunganError by remember { mutableStateOf<String?>(null) }
    var tanggalError by remember { mutableStateOf<String?>(null) }
    var jenisKelaminError by remember { mutableStateOf<String?>(null) }
    var golonganDarahError by remember { mutableStateOf<String?>(null) }
    var tinggiError by remember { mutableStateOf<String?>(null) }
    var beratError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var initialized by rememberSaveable(memberId) { mutableStateOf(false) }

    LaunchedEffect(memberId) {
        if (memberId != 0 && members.data.isEmpty()) vm.loadMembers()
    }
    LaunchedEffect(member?.id) {
        if (!initialized && member != null) {
            nama = member.namaLengkap
            hubungan = member.hubungan
            tanggalLahir = member.tanggalLahir.orEmpty()
            jenisKelamin = member.jenisKelamin.orEmpty()
            golonganDarah = member.golonganDarah.orEmpty()
            tinggi = member.tinggiCm?.toString().orEmpty()
            berat = member.beratKg?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
            }.orEmpty()
            catatan = member.catatan.orEmpty()
            initialized = true
        }
    }

    if (memberId != 0 && member == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader(if (memberId == 0) "Tambah Anggota" else "Ubah Anggota", onBack = onBack)
            if (members.error != null) {
                ErrorState(members.error!!) { vm.loadMembers() }
            } else if (members.loading) {
                LoadingState()
            } else {
                ErrorState("Anggota tidak ditemukan.") { vm.loadMembers() }
            }
        }
        return
    }

    fun save() {
        namaError = Rules.required(nama, "Nama lengkap", 2)
        hubunganError = if (hubungan.isBlank()) "Hubungan wajib dipilih" else null
        tanggalError = Rules.dateNotFuture(tanggalLahir, "Tanggal lahir")
        jenisKelaminError = if (jenisKelamin.isBlank()) "Jenis kelamin wajib dipilih" else null
        golonganDarahError = if (golonganDarah.isBlank()) "Golongan darah wajib dipilih" else null
        tinggiError = Rules.optionalInt(tinggi, "Tinggi", 30, 250)
        beratError = Rules.optionalNumber(berat, "Berat", 1.0, 300.0)
        formError = null
        if (listOf(
                namaError, hubunganError, tanggalError, jenisKelaminError,
                golonganDarahError, tinggiError, beratError
            ).any { it != null }
        ) return

        saving = true
        val body = MemberRequest(
            namaLengkap = nama.trim(),
            hubungan = hubungan,
            tanggalLahir = tanggalLahir.ifBlank { null },
            jenisKelamin = jenisKelamin.ifBlank { null },
            golonganDarah = golonganDarah.ifBlank { null },
            tinggiCm = tinggi.toIntOrNull(),
            beratKg = berat.replace(',', '.').toDoubleOrNull(),
            catatan = catatan.trim().ifBlank { null }
        )
        vm.saveMember(memberId, body) { ok, message ->
            saving = false
            if (ok) onBack() else formError = message ?: "Gagal menyimpan anggota."
        }
    }

    FormShell(
        title = if (memberId == 0) "Tambah Anggota" else "Ubah Anggota",
        onBack = onBack,
        saveEnabled = true,
        saving = saving,
        onSave = { save() }
    ) {
        if (formError != null) InlineError(formError!!)

        FormSection("Data Diri", icon = Icons.Outlined.Person) {
            AppTextField(
                label = "Nama lengkap",
                value = nama,
                onValueChange = { nama = it; namaError = null; formError = null },
                error = namaError
            )
            AppDropdown(
                label = "Hubungan",
                options = Catalog.hubungan,
                selected = hubungan.ifBlank { null },
                onSelect = { hubungan = it; hubunganError = null },
                error = hubunganError
            )
            AppDateField(
                label = "Tanggal lahir",
                value = tanggalLahir,
                onChange = { tanggalLahir = it; tanggalError = null },
                error = tanggalError,
                allowFuture = false
            )
            AppDropdown(
                label = "Jenis kelamin",
                options = Catalog.jenisKelamin,
                selected = jenisKelamin.ifBlank { null },
                onSelect = { jenisKelamin = it; jenisKelaminError = null },
                error = jenisKelaminError
            )
            AppDropdown(
                label = "Golongan darah",
                options = Catalog.golonganDarah,
                selected = golonganDarah.ifBlank { null },
                onSelect = { golonganDarah = it; golonganDarahError = null },
                error = golonganDarahError
            )
        }

        FormSection("Data Fisik (opsional)", icon = Icons.Outlined.HealthAndSafety) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    label = "Tinggi (cm)",
                    value = tinggi,
                    onValueChange = { tinggi = it; tinggiError = null },
                    error = tinggiError,
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                AppTextField(
                    label = "Berat (kg)",
                    value = berat,
                    onValueChange = { berat = it; beratError = null },
                    error = beratError,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                "Tinggi 30-250 cm dan berat 1-300 kg bila diisi.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                fontSize = 11.sp
            )
        }

        FormSection("Catatan", icon = Icons.Outlined.Edit) {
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

@Composable
fun MemberDetailScreen(
    vm: AppViewModel,
    memberId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddRecord: () -> Unit,
    onEditRecord: (Int) -> Unit,
    onAddVisit: () -> Unit,
    onOpenVisit: (Int) -> Unit
) {
    val members by vm.members.collectAsState()
    val records by vm.records.collectAsState()
    val visits by vm.visits.collectAsState()

    val member = members.data.firstOrNull { it.id == memberId }
    val memberRecords = records.data.filter { it.anggotaId == memberId }
    val memberVisits = visits.data.filter { it.anggotaId == memberId }

    var showDelete by remember { mutableStateOf(false) }
    var pendingDeleteRecord by remember { mutableStateOf<HealthRecord?>(null) }

    LaunchedEffect(Unit) {
        vm.loadMembers()
        vm.loadRecords()
        vm.loadVisits()
    }

    if (member == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader("Detail Anggota", onBack = onBack)
            if (members.loading) LoadingState()
            else ErrorState("Anggota tidak ditemukan.") { vm.loadMembers() }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(PageBackgroundBrush).statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PageHeader(
                title = "Detail Anggota",
                onBack = onBack,
                actions = {
                    HeaderIconButton(
                        icon = Icons.Outlined.Edit,
                        contentDescription = "Ubah anggota",
                        onClick = onEdit
                    )
                    Spacer(Modifier.width(8.dp))
                    HeaderIconButton(
                        icon = Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus anggota",
                        onClick = { showDelete = true },
                        container = DangerSoft,
                        tint = Danger
                    )
                }
            )
        }

        item {
            val heroShape = RoundedCornerShape(28.dp)
            Box(
                Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = heroShape,
                        ambientColor = EmeraldDark.copy(alpha = 0.26f),
                        spotColor = EmeraldDark.copy(alpha = 0.32f)
                    )
                    .clip(heroShape)
                    .background(HeroGradient)
            ) {
                Box(
                    Modifier
                        .size(128.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 40.dp, y = (-44).dp)
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                )
                Box(
                    Modifier
                        .size(72.dp)
                        .align(Alignment.BottomStart)
                        .offset(x = (-22).dp, y = 28.dp)
                        .background(Color.White.copy(alpha = 0.07f), CircleShape)
                )
                Row(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(76.dp).background(Color.White.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        InitialAvatar(
                            member.namaLengkap,
                            64.dp,
                            background = Color.White,
                            foreground = EmeraldDark
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            member.namaLengkap,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            Catalog.label(Catalog.hubungan, member.hubungan),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.20f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            listOfNotNull(
                                Fmt.age(member.tanggalLahir)
                                    .takeIf { !member.tanggalLahir.isNullOrBlank() },
                                Catalog.label(Catalog.jenisKelamin, member.jenisKelamin)
                                    .takeIf { !member.jenisKelamin.isNullOrBlank() },
                                member.golonganDarah?.let {
                                    "Gol. ${Catalog.label(Catalog.golonganDarah, it)}"
                                }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                    }
                }
            }
        }

        item {
            InfoCard("Informasi", icon = Icons.Outlined.Person) {
                InfoRow(
                    "Tanggal lahir",
                    if (member.tanggalLahir.isNullOrBlank()) "-"
                    else "${Fmt.prettyDate(member.tanggalLahir)} (${Fmt.age(member.tanggalLahir)})"
                )
                InfoRow(
                    "Jenis kelamin",
                    Catalog.label(Catalog.jenisKelamin, member.jenisKelamin)
                        .ifBlank { "-" }
                )
                InfoRow(
                    "Golongan darah",
                    member.golonganDarah?.let { Catalog.label(Catalog.golonganDarah, it) } ?: "-"
                )
                InfoRow("Tinggi", member.tinggiCm?.let { "$it cm" } ?: "-")
                InfoRow(
                    "Berat",
                    member.beratKg?.let {
                        val value = if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                        "$value kg"
                    } ?: "-"
                )
                InfoRow("Catatan", member.catatan.orEmpty().ifBlank { "-" })
            }
        }

        item {
            SectionTitle(
                "Riwayat Kesehatan",
                actionLabel = "Tambah",
                onAction = onAddRecord
            )
        }

        if (memberRecords.isEmpty()) {
            item {
                MiniEmpty(
                    icon = Icons.Outlined.HealthAndSafety,
                    text = "Belum ada riwayat penyakit atau alergi untuk anggota ini.",
                    actionLabel = "Tambah Riwayat",
                    onAction = onAddRecord
                )
            }
        } else {
            items(memberRecords, key = { "record-${it.id}" }) { record ->
                RecordRow(
                    record = record,
                    onClick = { onEditRecord(record.id) },
                    onDelete = { pendingDeleteRecord = record }
                )
            }
        }

        item {
            SectionTitle(
                "Kunjungan",
                actionLabel = "Tambah",
                onAction = onAddVisit
            )
        }

        if (memberVisits.isEmpty()) {
            item {
                MiniEmpty(
                    icon = Icons.AutoMirrored.Outlined.EventNote,
                    text = "Belum ada kunjungan yang dicatat untuk anggota ini.",
                    actionLabel = "Catat Kunjungan",
                    onAction = onAddVisit
                )
            }
        } else {
            items(memberVisits, key = { "visit-${it.id}" }) { visit ->
                VisitRow(visit, member.namaLengkap) { onOpenVisit(visit.id) }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Hapus ${member.namaLengkap}?",
            message = "Seluruh riwayat kesehatan, kunjungan, dan dokumen medis milik anggota ini akan ikut terhapus, termasuk berkas dokumen yang tersimpan di perangkat. Tindakan ini tidak dapat dibatalkan.",
            confirmLabel = "Hapus Anggota",
            onConfirm = {
                vm.deleteMember(member) { ok, _ ->
                    if (ok) onBack()
                }
            },
            onDismiss = { showDelete = false }
        )
    }

    val recordToDelete = pendingDeleteRecord
    if (recordToDelete != null) {
        ConfirmDialog(
            title = "Hapus riwayat?",
            message = "Riwayat \"${recordToDelete.nama}\" akan dihapus. Kunjungan terkait tidak dihapus, hanya kaitannya ke riwayat ini yang dikosongkan.",
            confirmLabel = "Hapus Riwayat",
            onConfirm = {
                pendingDeleteRecord = null
                vm.deleteRecord(recordToDelete) { _, _ -> }
            },
            onDismiss = { pendingDeleteRecord = null }
        )
    }
}

@Composable
private fun MiniEmpty(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    HairlineCard {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(44.dp).background(Mint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(22.dp), tint = Emerald)
            }
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp)
            )
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(actionLabel, color = Emerald, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
