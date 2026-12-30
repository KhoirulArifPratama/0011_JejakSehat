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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.BuildConfig
import com.example.jejaksehat.ui.Badge
import com.example.jejaksehat.ui.ConfirmDialog
import com.example.jejaksehat.ui.InfoCard
import com.example.jejaksehat.ui.InfoRow
import com.example.jejaksehat.ui.PageHeader
import com.example.jejaksehat.ui.PillButton
import com.example.jejaksehat.ui.ProfileAvatar
import com.example.jejaksehat.ui.theme.Danger
import com.example.jejaksehat.ui.theme.DangerSoft
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.HeroGradient
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.PageBackground
import com.example.jejaksehat.ui.theme.PageBackgroundBrush
import com.example.jejaksehat.ui.theme.Warning
import com.example.jejaksehat.ui.theme.WarningSoft
import java.util.Locale

@Composable
fun ProfileScreen(
    vm: AppViewModel,
    onBack: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val session by vm.session.collectAsState()
    val storage by vm.storage.collectAsState()
    val user = session.user
    val admin = user?.role == "ADMIN"

    var showLogout by remember { mutableStateOf(false) }
    var loggingOut by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.refreshStorage()
        if (!admin) vm.loadDocuments()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(PageBackgroundBrush).statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PageHeader("Profil", onBack = onBack)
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
                    .border(1.dp, Color.White.copy(alpha = 0.18f), heroShape)
            ) {
                Box(
                    Modifier
                        .size(132.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 42.dp, y = (-46).dp)
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                )
                Box(
                    Modifier
                        .size(76.dp)
                        .align(Alignment.BottomStart)
                        .offset(x = (-24).dp, y = 30.dp)
                        .background(Color.White.copy(alpha = 0.07f), CircleShape)
                )
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ProfileAvatar(name = user?.nama, size = 80.dp)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        user?.nama ?: "-",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        user?.email ?: "-",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                            .border(1.dp, Color.White.copy(alpha = 0.26f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Box(
                            Modifier
                                .size(5.dp)
                                .background(Color.White.copy(alpha = 0.95f), CircleShape)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (admin) "ADMIN" else "PASIEN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }

        item {
            InfoCard("Informasi Akun", icon = Icons.Outlined.Person) {
                InfoRow("Nama lengkap", user?.nama ?: "-")
                InfoRow("Email", user?.email ?: "-")
                InfoRow("Nomor HP", user?.telepon ?: "-")
                InfoRow("Role", if (admin) "ADMIN" else "PASIEN")
            }
        }

        item {
            InfoCard("Penyimpanan Lokal", icon = Icons.Outlined.FolderOpen) {
                InfoRow("Jumlah berkas", "${storage.fileCount} berkas")
                InfoRow("Total ukuran", formatSize(storage.totalKb))
                InfoRow("Lokasi", "filesDir/dokumen")
                Text(
                    "Berkas dokumen medis disimpan di penyimpanan internal aplikasi. Server hanya menyimpan metadata dokumen (nama berkas, tipe, dan ukuran).",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        item {
            InfoCard("Tentang Aplikasi", icon = Icons.Outlined.HealthAndSafety) {
                InfoRow("Versi", BuildConfig.VERSION_NAME)
                InfoRow("Server API", BuildConfig.API_BASE_URL)
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            PillButton(
                text = "Keluar",
                onClick = { showLogout = true },
                modifier = Modifier.fillMaxWidth(),
                loading = loggingOut,
                icon = Icons.AutoMirrored.Outlined.Logout,
                container = DangerSoft,
                contentColor = Danger
            )
        }

        item {
            Text(
                "JejakSehat • Rekam Medis Keluarga",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showLogout) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            message = "Refresh token akan dicabut di server dan sesi lokal dihapus. Anda perlu masuk kembali untuk mengakses data.",
            confirmLabel = "Keluar",
            onConfirm = {
                loggingOut = true
                vm.logout {
                    loggingOut = false
                    onLoggedOut()
                }
            },
            onDismiss = { showLogout = false }
        )
    }
}

private fun formatSize(kb: Long): String =
    if (kb >= 1024) String.format(Locale.forLanguageTag("id-ID"), "%.1f MB", kb / 1024.0)
    else "$kb KB"
