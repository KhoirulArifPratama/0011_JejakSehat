package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.data.Catalog
import com.example.jejaksehat.data.Facility
import com.example.jejaksehat.data.FacilityRequest
import com.example.jejaksehat.ui.AppDropdown
import com.example.jejaksehat.ui.AppTextField
import com.example.jejaksehat.ui.Badge
import com.example.jejaksehat.ui.ConfirmDialog
import com.example.jejaksehat.ui.ErrorState
import com.example.jejaksehat.ui.FormSection
import com.example.jejaksehat.ui.FormShell
import com.example.jejaksehat.ui.GradientIconButton
import com.example.jejaksehat.ui.HairlineCard
import com.example.jejaksehat.ui.InfoCard
import com.example.jejaksehat.ui.InfoRow
import com.example.jejaksehat.ui.InlineError
import com.example.jejaksehat.ui.ListShell
import com.example.jejaksehat.ui.LoadingState
import com.example.jejaksehat.ui.PageHeader
import com.example.jejaksehat.ui.PillButton
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.HeroGradient
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.PageBackground
import com.example.jejaksehat.ui.theme.PageBackgroundBrush
import com.example.jejaksehat.util.Rules

@Composable
fun FacilityListScreen(
    vm: AppViewModel,
    isAdmin: Boolean,
    showBack: Boolean,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onOpenDetail: (Int) -> Unit
) {
    val facilities by vm.facilities.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var jenisFilter by rememberSaveable { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Facility?>(null) }

    LaunchedEffect(Unit) { vm.loadFacilities() }

    val filtered = remember(facilities.data, query, jenisFilter) {
        val q = query.trim().lowercase()
        facilities.data.filter { facility ->
            val matchJenis = jenisFilter.isBlank() || facility.jenis == jenisFilter
            val matchQuery = q.isEmpty() || listOfNotNull(
                facility.nama,
                facility.kota,
                facility.alamat,
                facility.telepon
            ).any { it.lowercase().contains(q) }
            matchJenis && matchQuery
        }
    }

    ListShell(
        title = "Fasilitas Kesehatan",
        subtitle = "${facilities.data.size} faskes terdaftar",
        onBack = if (showBack) onBack else null,
        search = query,
        onSearch = { query = it },
        searchHint = "Cari nama, kota, atau alamat",
        loading = facilities.loading,
        error = facilities.error,
        isEmpty = filtered.isEmpty(),
        emptyTitle = if (query.isBlank() && jenisFilter.isBlank()) "Belum ada data faskes" else "Faskes tidak ditemukan",
        emptyMessage = if (query.isBlank() && jenisFilter.isBlank())
            if (isAdmin) "Tambahkan rumah sakit, klinik, puskesmas, laboratorium, atau apotek."
            else "Data fasilitas kesehatan belum tersedia. Hubungi admin."
        else "Coba kata kunci atau jenis faskes lain.",
        emptyIcon = Icons.Outlined.LocalHospital,
        emptyActionLabel = if (isAdmin && query.isBlank() && jenisFilter.isBlank()) "Tambah Faskes" else null,
        onEmptyAction = if (isAdmin && query.isBlank() && jenisFilter.isBlank()) onAdd else null,
        onRetry = { vm.loadFacilities() },
        onRefresh = { vm.loadFacilities() },
        actions = {
            if (isAdmin) {
                GradientIconButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = "Tambah faskes",
                    onClick = onAdd
                )
            }
        },
        filters = {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = jenisFilter.isBlank(),
                        onClick = { jenisFilter = "" },
                        label = { Text("Semua") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Emerald,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Muted
                        )
                    )
                }
                items(Catalog.jenisFaskes, key = { "jenis-${it.first}" }) { (value, label) ->
                    FilterChip(
                        selected = jenisFilter == value,
                        onClick = { jenisFilter = value },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Emerald,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Muted
                        )
                    )
                }
            }
        }
    ) {
        items(filtered, key = { it.id }) { facility ->
            FacilityRow(
                facility = facility,
                onClick = { onOpenDetail(facility.id) },
                onEdit = if (isAdmin) ({ onEdit(facility.id) }) else null,
                onDelete = if (isAdmin) ({ pendingDelete = facility }) else null
            )
        }
    }

    if (isAdmin) {
        val facility = pendingDelete
        if (facility != null) {
            ConfirmDialog(
                title = "Hapus ${facility.nama}?",
                message = "Faskes akan dihapus dari data master. Jika faskes masih dipakai oleh kunjungan pasien, server akan menolak penghapusan dan data kunjungan tetap aman.",
                confirmLabel = "Hapus Faskes",
                onConfirm = {
                    vm.deleteFacility(facility) { ok, _ ->
                        if (ok) vm.notify("Faskes berhasil dihapus.")
                    }
                },
                onDismiss = { pendingDelete = null }
            )
        }
    }
}

@Composable
fun FacilityFormScreen(
    vm: AppViewModel,
    facilityId: Int,
    onBack: () -> Unit
) {
    val facilities by vm.facilities.collectAsState()
    val existing = facilities.data.firstOrNull { it.id == facilityId }

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var alamat by rememberSaveable { mutableStateOf("") }
    var kota by rememberSaveable { mutableStateOf("") }
    var telepon by rememberSaveable { mutableStateOf("") }

    var namaError by remember { mutableStateOf<String?>(null) }
    var jenisError by remember { mutableStateOf<String?>(null) }
    var teleponError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var initialized by rememberSaveable(facilityId) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (facilityId != 0 && facilities.data.isEmpty()) vm.loadFacilities()
    }
    LaunchedEffect(existing?.id) {
        if (!initialized && existing != null) {
            nama = existing.nama
            jenis = existing.jenis
            alamat = existing.alamat.orEmpty()
            kota = existing.kota.orEmpty()
            telepon = existing.telepon.orEmpty()
            initialized = true
        }
    }

    if (facilityId != 0 && existing == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader("Ubah Faskes", onBack = onBack)
            if (facilities.error != null) {
                ErrorState(facilities.error!!) { vm.loadFacilities() }
            } else if (facilities.loading) {
                LoadingState()
            } else {
                ErrorState("Faskes tidak ditemukan.") { vm.loadFacilities() }
            }
        }
        return
    }

    fun save() {
        namaError = Rules.required(nama, "Nama faskes", 1)
        jenisError = if (jenis.isBlank()) "Jenis faskes wajib dipilih" else null
        teleponError = Rules.phone(telepon)

        val duplicate = facilities.data.any {
            it.id != facilityId &&
                it.nama.equals(nama.trim(), ignoreCase = true) &&
                it.kota.orEmpty().trim().equals(kota.trim(), ignoreCase = true)
        }
        if (duplicate && namaError == null) {
            namaError = "Kombinasi nama dan kota sudah terdaftar"
        }
        formError = null
        if (listOf(namaError, jenisError, teleponError).any { it != null }) return

        saving = true
        val body = FacilityRequest(
            nama = nama.trim(),
            jenis = jenis,
            alamat = alamat.trim().ifBlank { null },
            kota = kota.trim().ifBlank { null },
            telepon = telepon.trim().ifBlank { null }
        )
        vm.saveFacility(facilityId, body) { ok, message ->
            saving = false
            if (ok) onBack() else formError = message ?: "Gagal menyimpan faskes."
        }
    }

    FormShell(
        title = if (facilityId == 0) "Tambah Faskes" else "Ubah Faskes",
        onBack = onBack,
        saveEnabled = true,
        saving = saving,
        onSave = { save() }
    ) {
        if (formError != null) InlineError(formError!!)

        FormSection("Informasi Faskes", icon = Icons.Outlined.LocalHospital) {
            AppTextField(
                label = "Nama faskes",
                value = nama,
                onValueChange = { nama = it; namaError = null; formError = null },
                error = namaError
            )
            AppDropdown(
                label = "Jenis",
                options = Catalog.jenisFaskes,
                selected = jenis.ifBlank { null },
                onSelect = { jenis = it; jenisError = null },
                error = jenisError
            )
            AppTextField(
                label = "Kota",
                value = kota,
                onValueChange = { kota = it; namaError = null }
            )
            AppTextField(
                label = "Alamat (opsional)",
                value = alamat,
                onValueChange = { alamat = it },
                singleLine = false,
                minLines = 2
            )
            AppTextField(
                label = "Telepon (opsional)",
                value = telepon,
                onValueChange = { telepon = it; teleponError = null },
                error = teleponError,
                keyboardType = KeyboardType.Phone
            )
            Text(
                "Kombinasi nama dan kota harus unik. Telepon hanya boleh berisi angka, spasi, +, dan -.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun FacilityDetailScreen(
    vm: AppViewModel,
    facilityId: Int,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null
) {
    val facilities by vm.facilities.collectAsState()
    val facility = facilities.data.firstOrNull { it.id == facilityId }

    LaunchedEffect(Unit) {
        if (facilities.data.isEmpty()) vm.loadFacilities()
    }

    Column(
        Modifier.fillMaxSize().background(PageBackgroundBrush).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)
    ) {
        PageHeader("Detail Faskes", onBack = onBack)
        when {
            facility != null -> {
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
                            .size(136.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 44.dp, y = (-48).dp)
                            .background(Color.White.copy(alpha = 0.08f), CircleShape)
                    )
                    Box(
                        Modifier
                            .size(78.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = 24.dp, y = 30.dp)
                            .background(Color.White.copy(alpha = 0.07f), CircleShape)
                    )
                    Column(Modifier.fillMaxWidth().padding(22.dp)) {
                        Box(
                            Modifier
                                .size(58.dp)
                                .background(Color.White.copy(alpha = 0.20f), RoundedCornerShape(18.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                facilityIcon(facility.jenis),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp),
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            facility.nama,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            Catalog.label(Catalog.jenisFaskes, facility.jenis),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.20f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                InfoCard("Informasi Faskes", icon = Icons.Outlined.LocalHospital) {
                    InfoRow("Jenis layanan", Catalog.label(Catalog.jenisFaskes, facility.jenis))
                    InfoRow("Kota", facility.kota.orEmpty().ifBlank { "-" })
                    InfoRow("Alamat", facility.alamat.orEmpty().ifBlank { "-" })
                    InfoRow("Telepon", facility.telepon.orEmpty().ifBlank { "-" })
                }
                if (onEdit != null) {
                    Spacer(Modifier.height(14.dp))
                    PillButton(
                        text = "Ubah Faskes",
                        onClick = onEdit,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
            facilities.error != null -> ErrorState(facilities.error!!) { vm.loadFacilities() }
            facilities.loading -> LoadingState()
            else -> ErrorState("Faskes tidak ditemukan.") { vm.loadFacilities() }
        }
    }
}
