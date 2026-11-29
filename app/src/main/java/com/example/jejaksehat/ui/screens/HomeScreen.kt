package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.LocalPharmacy
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.data.Catalog
import com.example.jejaksehat.data.Facility
import com.example.jejaksehat.data.HealthRecord
import com.example.jejaksehat.data.Member
import com.example.jejaksehat.data.User
import com.example.jejaksehat.ui.Badge
import com.example.jejaksehat.ui.HairlineCard
import com.example.jejaksehat.ui.InitialAvatar
import com.example.jejaksehat.ui.PillButton
import com.example.jejaksehat.ui.SectionTitle
import com.example.jejaksehat.ui.SkeletonList
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.Hairline
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.SuccessSoft
import com.example.jejaksehat.ui.theme.Warning
import com.example.jejaksehat.ui.theme.WarningSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpenProfile: () -> Unit,
    onOpenMembers: () -> Unit,
    onAddMember: () -> Unit,
    onOpenMember: (Int) -> Unit,
    onOpenVisits: () -> Unit,
    onOpenVisit: (Int) -> Unit,
    onEditRecord: (Int) -> Unit,
    onOpenFacilities: () -> Unit
) {
    val session by vm.session.collectAsState()
    val members by vm.members.collectAsState()
    val records by vm.records.collectAsState()
    val visits by vm.visits.collectAsState()
    val facilities by vm.facilities.collectAsState()

    val user = session.user
    val admin = user?.role == "ADMIN"
    val memberNames = remember(members.data) { members.data.associate { it.id to it.namaLengkap } }
    val activeRecords = records.data.filter { it.status == "AKTIF" }
    val loading = members.loading || visits.loading || records.loading || facilities.loading

    LaunchedEffect(Unit) { vm.refreshAll() }

    val initialLoading = loading &&
        members.data.isEmpty() && visits.data.isEmpty() &&
        facilities.data.isEmpty() && records.data.isEmpty()

    PullToRefreshBox(
        isRefreshing = loading && !initialLoading,
        onRefresh = { vm.refreshAll() },
        modifier = Modifier.fillMaxSize().background(Color.White)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
        ) {
        item {
            HomeHeader(user, admin, onOpenProfile)
        }

        if (initialLoading) {
            item {
                Spacer(Modifier.height(14.dp))
                SkeletonList(count = 3)
            }
        } else {
        if (loading) {
            item {
                LinearProgressIndicator(
                    Modifier.fillMaxWidth().height(2.dp).padding(top = 6.dp),
                    color = Emerald,
                    trackColor = Mint
                )
            }
        }

        if (admin) {
            item {
                Spacer(Modifier.height(10.dp))
                AdminOverview(
                    facilities = facilities.data,
                    onOpenFacilities = onOpenFacilities
                )
            }
        } else {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        members.data.size.toString(),
                        "Anggota keluarga",
                        Icons.Outlined.People,
                        Modifier.weight(1f)
                    )
                    StatCard(
                        visits.data.size.toString(),
                        "Kunjungan",
                        Icons.Outlined.EventNote,
                        Modifier.weight(1f)
                    )
                    StatCard(
                        activeRecords.size.toString(),
                        "Riwayat aktif",
                        Icons.Outlined.HealthAndSafety,
                        Modifier.weight(1f)
                    )
                }
            }
        }

        // Data medis pasien tidak pernah dirender untuk akun Admin.
        if (!admin) {
            item {
                SectionTitle("Anggota Keluarga", "Kelola", onOpenMembers)
                MemberStrip(members.data, onAddMember, onOpenMember)
            }

            item {
                Spacer(Modifier.height(6.dp))
                ActiveRecordsCard(activeRecords, onEditRecord)
            }

            item {
                SectionTitle("Kunjungan Terbaru", "Lihat semua", onOpenVisits)
            }

            if (visits.data.isEmpty()) {
                item {
                    EmptyHint(
                        icon = Icons.Outlined.EventNote,
                        title = "Belum ada kunjungan",
                        message = "Catat kunjungan ke fasilitas kesehatan agar riwayat medis keluarga tetap rapi.",
                        actionLabel = "Buka Kunjungan",
                        onAction = onOpenVisits
                    )
                }
            } else {
                items(visits.data.take(3), key = { it.id }) { visit ->
                    VisitRow(visit, memberNames[visit.anggotaId]) { onOpenVisit(visit.id) }
                }
            }
        }
        }

        item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun HomeHeader(
    user: User?,
    admin: Boolean,
    onOpenProfile: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Halo,", style = MaterialTheme.typography.bodyMedium, color = Muted)
            Text(
                user?.nama ?: "-",
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(7.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(
                    if (admin) "ADMIN" else "PASIEN",
                    background = if (admin) WarningSoft else Mint,
                    foreground = if (admin) Warning else Emerald
                )
                Text(
                    if (admin) "Pengelola fasilitas kesehatan" else "Selamat datang kembali",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            }
        }
        Box(Modifier.clickable(onClick = onOpenProfile)) {
            InitialAvatar(user?.nama, 54.dp)
        }
    }
}

@Composable
fun StatCard(value: String, label: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Mint.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, Hairline)
    ) {
        Column(Modifier.padding(12.dp)) {
            Box(
                Modifier.size(28.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(16.dp), tint = Emerald)
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = EmeraldDark)
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                maxLines = 2,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun MemberStrip(
    members: List<Member>,
    onAddMember: () -> Unit,
    onOpenMember: (Int) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(
                Modifier.width(72.dp).clickable(onClick = onAddMember),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(56.dp)
                        .background(Mint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Add, "Tambah anggota", Modifier.size(26.dp), tint = Emerald)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Tambah",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        items(members, key = { it.id }) { member ->
            Column(
                Modifier.width(76.dp).clickable { onOpenMember(member.id) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                InitialAvatar(member.namaLengkap, 56.dp)
                Spacer(Modifier.height(6.dp))
                Text(
                    member.namaLengkap,
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    Catalog.label(Catalog.hubungan, member.hubungan),
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ActiveRecordsCard(records: List<HealthRecord>, onEditRecord: (Int) -> Unit) {
    if (records.isEmpty()) {
        HairlineCard {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(40.dp).background(SuccessSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Shield, null, Modifier.size(22.dp), tint = Emerald)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Tidak ada riwayat aktif",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Text(
                        "Semua kondisi tercatat terkendali atau sudah sembuh.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                }
            }
        }
        return
    }

    HairlineCard {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(34.dp).background(WarningSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.WarningAmber, null, Modifier.size(19.dp), tint = Warning)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "Riwayat Kesehatan Aktif",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                Badge("${records.size}", WarningSoft, Warning)
            }
            Text(
                "Pantau kondisi berikut pada kunjungan selanjutnya.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
            )
            records.take(3).forEachIndexed { index, record ->
                if (index > 0) HorizontalDivider(color = Hairline)
                Row(
                    Modifier.fillMaxWidth()
                        .clickable { onEditRecord(record.id) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            record.nama,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Ink,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            listOfNotNull(
                                record.anggotaNama,
                                Catalog.label(Catalog.kategoriRiwayat, record.kategori)
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        null,
                        Modifier.size(18.dp),
                        tint = Muted
                    )
                }
            }
            if (records.size > 3) {
                Text(
                    "+${records.size - 3} riwayat aktif lainnya",
                    style = MaterialTheme.typography.bodySmall,
                    color = Emerald,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

private data class JenisStat(val value: String, val label: String, val count: Int)

private fun jenisIcon(value: String): ImageVector = when (value) {
    "RUMAH_SAKIT" -> Icons.Outlined.LocalHospital
    "KLINIK" -> Icons.Outlined.MedicalServices
    "PUSKESMAS" -> Icons.Outlined.HealthAndSafety
    "LABORATORIUM" -> Icons.Outlined.Science
    "APOTEK" -> Icons.Outlined.LocalPharmacy
    else -> Icons.Outlined.LocalHospital
}

@Composable
private fun AdminOverview(
    facilities: List<Facility>,
    onOpenFacilities: () -> Unit
) {
    val stats = remember(facilities) {
        Catalog.jenisFaskes.map { (value, label) ->
            JenisStat(value, label, facilities.count { it.jenis == value })
        }
    }
    val total = facilities.size
    val kotaCount = remember(facilities) {
        facilities.mapNotNull { it.kota?.trim()?.takeIf(String::isNotEmpty) }
            .distinctBy { it.lowercase() }
            .size
    }
    val jenisTerpakai = stats.count { it.count > 0 }

    Column {
        AdminHeroCard(total = total, kotaCount = kotaCount, jenisTerpakai = jenisTerpakai, onOpen = onOpenFacilities)

        if (total == 0) {
            Spacer(Modifier.height(14.dp))
            AdminEmptyState()
        } else {
            SectionTitle("Distribusi Fasilitas")
            AdminDistributionCard(stats = stats, total = total)

            SectionTitle("Fasilitas Terbaru", "Kelola", onOpenFacilities)
            facilities.take(3).forEach { facility ->
                FacilityRow(facility, onClick = onOpenFacilities)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun AdminHeroCard(total: Int, kotaCount: Int, jenisTerpakai: Int, onOpen: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Emerald, EmeraldDark)))
    ) {
        // Ornamen lembut agar kartu ringkasan tidak terlihat datar.
        Box(
            Modifier
                .size(150.dp)
                .offset(x = 240.dp, y = (-56).dp)
                .background(Color.White.copy(alpha = 0.07f), CircleShape)
        )
        Box(
            Modifier
                .size(96.dp)
                .offset(x = (-24).dp, y = 150.dp)
                .background(Color.White.copy(alpha = 0.06f), CircleShape)
        )

        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(38.dp).background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.LocalHospital, null, Modifier.size(20.dp), tint = Color.White)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "Data master fasilitas kesehatan",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    total.toString(),
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 42.sp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "fasilitas terdaftar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroChip("$kotaCount Kota")
                HeroChip("$jenisTerpakai Jenis")
            }

            Spacer(Modifier.height(18.dp))
            PillButton(
                "Kelola Faskes",
                onOpen,
                Modifier.fillMaxWidth(),
                container = Color.White,
                contentColor = EmeraldDark
            )
        }
    }
}

@Composable
private fun HeroChip(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.20f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
private fun AdminDistributionCard(stats: List<JenisStat>, total: Int) {
    HairlineCard {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            stats.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(color = Hairline, modifier = Modifier.padding(vertical = 12.dp))
                }
                val share = if (total == 0) 0f else item.count.toFloat() / total
                val active = item.count > 0

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(36.dp)
                            .background(if (active) Mint else Mint.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            jenisIcon(item.value),
                            null,
                            Modifier.size(18.dp),
                            tint = if (active) Emerald else Muted
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                item.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (active) Ink else Muted,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                if (active) "${item.count} · ${"%.0f".format(share * 100)}%" else "0",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) EmeraldDark else Muted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { share },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Emerald,
                            trackColor = Mint
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEmptyState() {
    HairlineCard {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(60.dp).background(Mint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.LocalHospital, null, Modifier.size(28.dp), tint = Emerald)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Belum ada fasilitas",
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Tambahkan rumah sakit, klinik, puskesmas, laboratorium, atau apotek agar pasien punya pilihan lokasi saat mencatat kunjungan.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EmptyHint(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    HairlineCard {
        Column(
            Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(52.dp).background(Mint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(26.dp), tint = Emerald)
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                PillButton(actionLabel, onAction)
            }
        }
    }
}