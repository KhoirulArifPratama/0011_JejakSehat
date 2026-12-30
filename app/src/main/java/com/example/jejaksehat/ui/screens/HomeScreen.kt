package com.example.jejaksehat.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.People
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.example.jejaksehat.ui.ProfileAvatar
import com.example.jejaksehat.ui.SectionTitle
import com.example.jejaksehat.ui.SkeletonList
import com.example.jejaksehat.ui.theme.CardBorder
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldBright
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.Hairline
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.MintStrong
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.PageBackground
import com.example.jejaksehat.ui.theme.PageBackgroundBrush
import com.example.jejaksehat.ui.theme.SuccessSoft
import com.example.jejaksehat.ui.theme.Teal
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
    onOpenFacilities: () -> Unit,
    onAddFacility: () -> Unit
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
        modifier = Modifier.fillMaxSize().background(PageBackgroundBrush)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp)
        ) {
        item {
            if (admin) {
                AdminHeader(user, onOpenProfile)
            } else {
                HomeHeader(user, onOpenProfile)
            }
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
                Spacer(Modifier.height(2.dp))
                AdminOverview(
                    facilities = facilities.data,
                    onOpenFacilities = onOpenFacilities,
                    onAddFacility = onAddFacility
                )
            }
        } else {
            item {
                PatientSummaryCard(
                    members = members.data.size,
                    visits = visits.data.size,
                    activeRecords = activeRecords.size
                )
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
                        icon = Icons.AutoMirrored.Outlined.EventNote,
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
private fun AdminHeader(
    user: User?,
    onOpenProfile: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Dashboard Admin",
                style = MaterialTheme.typography.headlineSmall,
                color = Ink,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Halo, ${user?.nama ?: "-"}",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier
                .size(54.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Emerald.copy(alpha = 0.28f),
                    spotColor = EmeraldDark.copy(alpha = 0.22f)
                )
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(EmeraldBright, Emerald, Teal)))
                .padding(2.5.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onOpenProfile),
            contentAlignment = Alignment.Center
        ) {
            InitialAvatar(user?.nama, 40.dp)
        }
    }
}

@Composable
private fun HomeHeader(
    user: User?,
    onOpenProfile: () -> Unit
) {
    val heroShape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = heroShape,
                ambientColor = EmeraldDark.copy(alpha = 0.24f),
                spotColor = EmeraldDark.copy(alpha = 0.30f)
            )
            .clip(heroShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF23D3A6), Color(0xFF0B9E7D), Color(0xFF07546A))
                )
            )
            .drawBehind {
                // Latar kartu: gradasi diagonal + glow lembut + geometri melengkung.
                val w = size.width
                val h = size.height

                // Kilau diagonal halus dari kiri atas.
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.62f, h)
                    )
                )
                // Glow hangat di kanan atas (di belakang avatar).
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.04f),
                        radius = h * 1.20f
                    ),
                    radius = h * 1.20f,
                    center = Offset(w * 0.88f, h * 0.04f)
                )
                // Glow mint lembut di kiri bawah.
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFB6FFE9).copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(w * 0.02f, h * 1.04f),
                        radius = h * 0.95f
                    ),
                    radius = h * 0.95f,
                    center = Offset(w * 0.02f, h * 1.04f)
                )

                // Cincin halus mengelilingi avatar (posisi avatar: kanan atas).
                val avatarCenter = Offset(w - 50.dp.toPx(), 48.dp.toPx())
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = 62.dp.toPx(),
                    center = avatarCenter,
                    style = Stroke(width = 1.2.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = 82.dp.toPx(),
                    center = avatarCenter,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Gelombang lembut di bagian bawah kartu.
                val wave = Path().apply {
                    moveTo(0f, h)
                    cubicTo(w * 0.18f, h * 0.78f, w * 0.44f, h * 1.06f, w * 0.72f, h * 0.84f)
                    cubicTo(w * 0.86f, h * 0.73f, w * 0.95f, h * 0.84f, w, h * 0.78f)
                    lineTo(w, h)
                    close()
                }
                drawPath(wave, Color.White.copy(alpha = 0.07f))
                val waveLine = Path().apply {
                    moveTo(0f, h)
                    cubicTo(w * 0.18f, h * 0.78f, w * 0.44f, h * 1.06f, w * 0.72f, h * 0.84f)
                    cubicTo(w * 0.86f, h * 0.73f, w * 0.95f, h * 0.84f, w, h * 0.78f)
                }
                drawPath(
                    path = waveLine,
                    color = Color.White.copy(alpha = 0.18f),
                    style = Stroke(width = 1.2.dp.toPx())
                )

                // Aksen titik cahaya kecil agar kartu terasa hidup.
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = 3.dp.toPx(),
                    center = Offset(w * 0.58f, h * 0.16f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.18f),
                    radius = 2.dp.toPx(),
                    center = Offset(w * 0.53f, h * 0.27f)
                )
            }
            .border(1.dp, Color.White.copy(alpha = 0.24f), heroShape)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .padding(bottom = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Selamat datang,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f),
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        user?.nama ?: "-",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 28.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(14.dp))
                ProfileAvatar(
                    name = user?.nama,
                    size = 60.dp,
                    onClick = onOpenProfile
                )
            }
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.18f),
                thickness = 1.dp
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(13.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.FolderShared,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Rekam medis keluarga",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        "Semua riwayat tersimpan rapi",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        lineHeight = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(Color.White.copy(alpha = 0.92f), CircleShape)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "PASIEN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PatientSummaryCard(members: Int, visits: Int, activeRecords: Int) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryMetricCard(
            value = members.toString(),
            label = "Anggota",
            icon = Icons.Outlined.People,
            iconTint = EmeraldDark,
            iconSoft = Mint to MintStrong,
            valueColor = EmeraldDark,
            modifier = Modifier.weight(1f)
        )
        SummaryMetricCard(
            value = visits.toString(),
            label = "Kunjungan",
            icon = Icons.AutoMirrored.Outlined.EventNote,
            iconTint = Teal,
            iconSoft = Color(0xFFE1F4F4) to Color(0xFFCDEBEB),
            valueColor = Teal,
            modifier = Modifier.weight(1f)
        )
        SummaryMetricCard(
            value = activeRecords.toString(),
            label = "Riwayat aktif",
            icon = Icons.Outlined.HealthAndSafety,
            iconTint = Warning,
            iconSoft = WarningSoft to Color(0xFFFFE7BB),
            valueColor = Warning,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryMetricCard(
    value: String,
    label: String,
    icon: ImageVector,
    iconTint: Color,
    iconSoft: Pair<Color, Color>,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = EmeraldDark.copy(alpha = 0.06f),
                spotColor = EmeraldDark.copy(alpha = 0.10f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color.White, iconSoft.first.copy(alpha = 0.35f))))
            .border(1.dp, CardBorder, shape)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(38.dp)
                .background(Brush.linearGradient(listOf(iconSoft.first, iconSoft.second)), RoundedCornerShape(13.dp))
                .border(
                    1.dp,
                    iconTint.copy(alpha = 0.12f),
                    RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, Modifier.size(19.dp), tint = iconTint)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            color = valueColor,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun StatCard(value: String, label: String, icon: ImageVector, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = EmeraldDark.copy(alpha = 0.08f),
                spotColor = EmeraldDark.copy(alpha = 0.13f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color.White, Mint.copy(alpha = 0.55f))))
            .border(1.dp, Hairline, shape)
            .padding(13.dp)
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(Brush.linearGradient(listOf(Mint, MintStrong)), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, Modifier.size(18.dp), tint = EmeraldDark)
        }
        Spacer(Modifier.height(11.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = EmeraldDark,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            maxLines = 2,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

@Composable
private fun MemberStrip(
    members: List<Member>,
    onAddMember: () -> Unit,
    onOpenMember: (Int) -> Unit
) {
    val cardShape = RoundedCornerShape(22.dp)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        item {
            Column(
                Modifier
                    .width(84.dp)
                    .shadow(
                        elevation = 5.dp,
                        shape = cardShape,
                        ambientColor = EmeraldDark.copy(alpha = 0.07f),
                        spotColor = EmeraldDark.copy(alpha = 0.10f)
                    )
                    .clip(cardShape)
                    .background(Color.White)
                    .border(1.dp, Hairline, cardShape)
                    .clickable(onClick = onAddMember)
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .background(Brush.linearGradient(listOf(EmeraldBright, Emerald, Teal)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Add, "Tambah anggota", Modifier.size(22.dp), tint = Color.White)
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    "Tambah",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldDark,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        items(members, key = { it.id }) { member ->
            Column(
                Modifier
                    .width(92.dp)
                    .shadow(
                        elevation = 5.dp,
                        shape = cardShape,
                        ambientColor = EmeraldDark.copy(alpha = 0.07f),
                        spotColor = EmeraldDark.copy(alpha = 0.10f)
                    )
                    .clip(cardShape)
                    .background(Color.White)
                    .border(1.dp, Hairline, cardShape)
                    .clickable { onOpenMember(member.id) }
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                InitialAvatar(member.namaLengkap, 46.dp)
                Spacer(Modifier.height(7.dp))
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
                    fontWeight = FontWeight.Normal,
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
                    Modifier
                        .size(44.dp)
                        .background(Brush.linearGradient(listOf(SuccessSoft, MintStrong)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Shield, null, Modifier.size(23.dp), tint = Emerald)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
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
                    Modifier
                        .size(42.dp)
                        .background(
                            Brush.linearGradient(listOf(WarningSoft, Color(0xFFFFE6B0))),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.WarningAmber, null, Modifier.size(22.dp), tint = Warning)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Riwayat Kesehatan Aktif",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Text(
                        "Pantau kondisi berikut pada kunjungan selanjutnya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Badge("${records.size}", WarningSoft, Warning)
            }
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                records.take(3).forEach { record ->
                    Row(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(WarningSoft.copy(alpha = 0.42f))
                            .clickable { onEditRecord(record.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(8.dp).background(Warning, CircleShape))
                        Spacer(Modifier.width(10.dp))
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
                                color = Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 1.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier.size(28.dp).background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                null,
                                Modifier.size(17.dp),
                                tint = Warning
                            )
                        }
                    }
                }
            }
            if (records.size > 3) {
                Text(
                    "+${records.size - 3} riwayat aktif lainnya",
                    style = MaterialTheme.typography.bodySmall,
                    color = Emerald,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 10.dp, start = 4.dp)
                )
            }
        }
    }
}

private data class JenisStat(val value: String, val label: String, val count: Int)

@Composable
private fun AdminOverview(
    facilities: List<Facility>,
    onOpenFacilities: () -> Unit,
    onAddFacility: () -> Unit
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
    val totalJenis = Catalog.jenisFaskes.size

    Column {
        AdminHeroCard(
            total = total,
            kotaCount = kotaCount,
            jenisTerpakai = jenisTerpakai,
            totalJenis = totalJenis,
            onOpen = onOpenFacilities,
            onAdd = onAddFacility
        )

        if (total == 0) {
            Spacer(Modifier.height(14.dp))
            AdminEmptyState(onAdd = onAddFacility)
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
private fun AdminHeroCard(
    total: Int,
    kotaCount: Int,
    jenisTerpakai: Int,
    totalJenis: Int,
    onOpen: () -> Unit,
    onAdd: () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = EmeraldDark.copy(alpha = 0.24f),
                spotColor = EmeraldDark.copy(alpha = 0.30f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF23D3A6), Color(0xFF0B9E7D), Color(0xFF07546A))
                )
            )
            .drawBehind {
                // Desain serupa kartu pengguna: gradasi diagonal, glow, ring, dan gelombang.
                val w = size.width
                val h = size.height

                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.62f, h)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.04f),
                        radius = h * 1.20f
                    ),
                    radius = h * 1.20f,
                    center = Offset(w * 0.88f, h * 0.04f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFB6FFE9).copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(w * 0.02f, h * 1.04f),
                        radius = h * 0.95f
                    ),
                    radius = h * 0.95f,
                    center = Offset(w * 0.02f, h * 1.04f)
                )

                // Cincin dekoratif di kanan atas.
                val ringCenter = Offset(w * 0.96f, h * 0.02f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = 74.dp.toPx(),
                    center = ringCenter,
                    style = Stroke(width = 1.2.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = 104.dp.toPx(),
                    center = ringCenter,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Gelombang lembut di bagian bawah kartu.
                val wave = Path().apply {
                    moveTo(0f, h)
                    cubicTo(w * 0.18f, h * 0.78f, w * 0.44f, h * 1.06f, w * 0.72f, h * 0.84f)
                    cubicTo(w * 0.86f, h * 0.73f, w * 0.95f, h * 0.84f, w, h * 0.78f)
                    lineTo(w, h)
                    close()
                }
                drawPath(wave, Color.White.copy(alpha = 0.07f))
                val waveLine = Path().apply {
                    moveTo(0f, h)
                    cubicTo(w * 0.18f, h * 0.78f, w * 0.44f, h * 1.06f, w * 0.72f, h * 0.84f)
                    cubicTo(w * 0.86f, h * 0.73f, w * 0.95f, h * 0.84f, w, h * 0.78f)
                }
                drawPath(
                    path = waveLine,
                    color = Color.White.copy(alpha = 0.18f),
                    style = Stroke(width = 1.2.dp.toPx())
                )

                // Aksen titik cahaya kecil.
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = 3.dp.toPx(),
                    center = Offset(w * 0.62f, h * 0.14f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.18f),
                    radius = 2.dp.toPx(),
                    center = Offset(w * 0.56f, h * 0.25f)
                )
            }
            .border(1.dp, Color.White.copy(alpha = 0.24f), shape)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp)) {
            Text(
                "Total Fasilitas",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.86f),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    total.toString(),
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 46.sp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "terdaftar",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "$kotaCount kota · $jenisTerpakai/$totalJenis jenis faskes",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillButton(
                    "Kelola Faskes",
                    onOpen,
                    Modifier.weight(1f),
                    container = Color.White,
                    contentColor = EmeraldDark
                )
                Box(
                    Modifier
                        .size(52.dp)
                        .shadow(
                            elevation = 6.dp,
                            shape = CircleShape,
                            ambientColor = EmeraldDark.copy(alpha = 0.20f),
                            spotColor = EmeraldDark.copy(alpha = 0.26f)
                        )
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                        .clickable(onClick = onAdd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Add, "Tambah faskes", Modifier.size(24.dp), tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun AdminDistributionCard(stats: List<JenisStat>, total: Int) {
    HairlineCard {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
            stats.forEachIndexed { index, item ->
                if (index > 0) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Hairline)
                    Spacer(Modifier.height(12.dp))
                }
                val share = if (total == 0) 0f else item.count.toFloat() / total
                val active = item.count > 0
                val accent = facilityAccent(item.value)
                val soft = facilitySoft(item.value)
                val animatedShare by animateFloatAsState(
                    targetValue = share,
                    animationSpec = tween(650),
                    label = "share-${item.value}"
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (active) Brush.linearGradient(listOf(soft, soft.copy(alpha = 0.68f)))
                                else Brush.linearGradient(listOf(Mint.copy(alpha = 0.55f), Mint.copy(alpha = 0.35f)))
                            )
                            .border(
                                1.dp,
                                if (active) accent.copy(alpha = 0.14f) else CardBorder,
                                RoundedCornerShape(13.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            facilityIcon(item.value),
                            null,
                            Modifier.size(19.dp),
                            tint = if (active) accent else Muted
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                item.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (active) Ink else Muted,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                item.count.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) accent else Muted,
                                fontWeight = FontWeight.Bold
                            )
                            if (active) {
                                Text(
                                    " · ${"%.0f".format(share * 100)}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Muted
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) soft else Mint)
                        ) {
                            if (active) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(animatedShare.coerceIn(0.03f, 1f))
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(accent, accent.copy(alpha = 0.70f))
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEmptyState(onAdd: () -> Unit) {
    HairlineCard {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(68.dp)
                    .background(Brush.linearGradient(listOf(Mint, MintStrong)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.LocalHospital, null, Modifier.size(32.dp), tint = Emerald)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Belum ada fasilitas",
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Tambahkan rumah sakit, klinik, puskesmas, laboratorium, atau apotek agar pasien punya pilihan lokasi saat mencatat kunjungan.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            PillButton(
                text = "Tambah Faskes Pertama",
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Outlined.Add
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