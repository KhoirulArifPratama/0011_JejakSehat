package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.LocalPharmacy
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.data.Catalog
import com.example.jejaksehat.data.Facility
import com.example.jejaksehat.data.HealthRecord
import com.example.jejaksehat.data.MedicalDocument
import com.example.jejaksehat.data.Visit
import com.example.jejaksehat.ui.Badge
import com.example.jejaksehat.ui.HairlineCard
import com.example.jejaksehat.ui.theme.Danger
import com.example.jejaksehat.ui.theme.DangerSoft
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldBright
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.Hairline
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.MintStrong
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.SuccessSoft
import com.example.jejaksehat.ui.theme.Teal
import com.example.jejaksehat.ui.theme.Warning
import com.example.jejaksehat.ui.theme.WarningSoft
import com.example.jejaksehat.util.Fmt

/** Ikon, warna aksen, dan latar lembut yang konsisten untuk setiap jenis faskes. */
fun facilityIcon(jenis: String): ImageVector = when (jenis) {
    "RUMAH_SAKIT" -> Icons.Outlined.LocalHospital
    "KLINIK" -> Icons.Outlined.MedicalServices
    "PUSKESMAS" -> Icons.Outlined.HealthAndSafety
    "LABORATORIUM" -> Icons.Outlined.Science
    "APOTEK" -> Icons.Outlined.LocalPharmacy
    else -> Icons.Outlined.LocalHospital
}

fun facilityAccent(jenis: String): Color = when (jenis) {
    "RUMAH_SAKIT" -> Emerald
    "KLINIK" -> Teal
    "PUSKESMAS" -> Color(0xFF2E9E6B)
    "LABORATORIUM" -> Color(0xFFB7791F)
    "APOTEK" -> Color(0xFF3B7DD8)
    else -> Emerald
}

fun facilitySoft(jenis: String): Color = when (jenis) {
    "RUMAH_SAKIT" -> Mint
    "KLINIK" -> Color(0xFFE2F3F4)
    "PUSKESMAS" -> Color(0xFFE4F6EC)
    "LABORATORIUM" -> Color(0xFFFCF3DF)
    "APOTEK" -> Color(0xFFE9F1FC)
    else -> Mint
}

@Composable
fun DateBadge(iso: String?, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .size(width = 54.dp, height = 58.dp)
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = EmeraldDark.copy(alpha = 0.18f),
                spotColor = EmeraldDark.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(EmeraldBright, Emerald, Teal))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            Fmt.day(iso),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = Color.White
        )
        Text(
            Fmt.monthShort(iso).uppercase(),
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.86f),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun VisitRow(visit: Visit, memberName: String?, onClick: () -> Unit) {
    HairlineCard(onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DateBadge(visit.tanggalKunjungan)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    visit.faskesNama ?: "Fasilitas kesehatan",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    listOfNotNull(
                        memberName?.takeIf { it.isNotBlank() },
                        visit.namaDokter?.takeIf { it.isNotBlank() }
                    ).joinToString(" • ").ifBlank { Fmt.prettyDate(visit.tanggalKunjungan) },
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val preview = visit.diagnosis?.takeIf { it.isNotBlank() } ?: visit.keluhan
                if (!preview.isNullOrBlank()) {
                    Text(
                        preview,
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Muted
            )
        }
    }
}

@Composable
fun RecordRow(
    record: HealthRecord,
    showMember: Boolean = false,
    onClick: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val allergy = record.kategori == "ALERGI"
    val statusColor = when (record.status) {
        "AKTIF" -> Warning to WarningSoft
        "TERKENDALI" -> Emerald to Mint
        "SEMBUH" -> EmeraldDark to SuccessSoft
        else -> Emerald to Mint
    }
    HairlineCard(onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .background(
                        Brush.linearGradient(
                            if (allergy) listOf(WarningSoft, Color(0xFFFFE6B0))
                            else listOf(Mint, MintStrong)
                        ),
                        RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (allergy) Icons.Outlined.WarningAmber else Icons.Outlined.Healing,
                    contentDescription = null,
                    modifier = Modifier.size(23.dp),
                    tint = if (allergy) Warning else EmeraldDark
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    record.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showMember && !record.anggotaNama.isNullOrBlank()) {
                    Text(
                        record.anggotaNama,
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                }
                Row(
                    Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(Catalog.label(Catalog.kategoriRiwayat, record.kategori))
                    Badge(
                        Catalog.label(Catalog.statusRiwayat, record.status),
                        background = statusColor.second,
                        foreground = statusColor.first
                    )
                    if (allergy && !record.tingkatKeparahan.isNullOrBlank()) {
                        Text(
                            Catalog.label(Catalog.keparahan, record.tingkatKeparahan),
                            style = MaterialTheme.typography.labelSmall,
                            color = Warning
                        )
                    }
                }
                if (!record.tanggalMulai.isNullOrBlank()) {
                    Text(
                        "Sejak ${Fmt.prettyDate(record.tanggalMulai)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus riwayat",
                        modifier = Modifier.size(20.dp),
                        tint = Danger
                    )
                }
            }
        }
    }
}

@Composable
fun DocumentRow(
    document: MedicalDocument,
    hasFile: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    HairlineCard(onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .background(Brush.linearGradient(listOf(Mint, MintStrong)), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Description,
                    contentDescription = null,
                    modifier = Modifier.size(23.dp),
                    tint = EmeraldDark
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    document.judul,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    Modifier.padding(top = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(Catalog.label(Catalog.jenisDokumen, document.jenis))
                    Text(
                        "${document.ukuranKb ?: 0} KB",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                }
                if (!hasFile) {
                    Text(
                        "Berkas tidak ditemukan di perangkat ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warning,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus dokumen",
                        modifier = Modifier.size(20.dp),
                        tint = Danger
                    )
                }
            } else {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Muted
                )
            }
        }
    }
}

@Composable
fun FacilityRow(
    facility: Facility,
    onClick: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    HairlineCard(onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val accent = facilityAccent(facility.jenis)
            val soft = facilitySoft(facility.jenis)
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(soft, soft.copy(alpha = 0.72f))))
                    .border(1.dp, accent.copy(alpha = 0.14f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    facilityIcon(facility.jenis),
                    contentDescription = null,
                    modifier = Modifier.size(23.dp),
                    tint = accent
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    facility.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    Modifier.padding(top = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(Catalog.label(Catalog.jenisFaskes, facility.jenis), soft, accent)
                    if (!facility.kota.isNullOrBlank()) {
                        Text(
                            facility.kota,
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted
                        )
                    }
                }
                if (!facility.alamat.isNullOrBlank()) {
                    Text(
                        facility.alamat,
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                if (!facility.telepon.isNullOrBlank()) {
                    Text(
                        facility.telepon,
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }
            }
            if (onEdit != null) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Mint)
                        .clickable(onClick = onEdit),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Ubah faskes",
                        modifier = Modifier.size(19.dp),
                        tint = EmeraldDark
                    )
                }
            }
            if (onEdit != null && onDelete != null) Spacer(Modifier.width(6.dp))
            if (onDelete != null) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(DangerSoft)
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus faskes",
                        modifier = Modifier.size(19.dp),
                        tint = Danger
                    )
                }
            }
        }
    }
}

@Composable
fun SmallEmptyCard(
    text: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    HairlineCard {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(actionLabel, color = Emerald, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
