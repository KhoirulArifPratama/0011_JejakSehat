package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.BuildConfig
import com.example.jejaksehat.ui.Badge
import com.example.jejaksehat.ui.ConfirmDialog
import com.example.jejaksehat.ui.HairlineCard
import com.example.jejaksehat.ui.InitialAvatar
import com.example.jejaksehat.ui.InfoRow
import com.example.jejaksehat.ui.PageHeader
import com.example.jejaksehat.ui.PillButton
import com.example.jejaksehat.ui.theme.Danger
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.Muted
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
        modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PageHeader("Profil", onBack = onBack)
        }

        item {
            HairlineCard {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    InitialAvatar(user?.nama, 82.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        user?.nama ?: "-",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Ink
                    )
                    Text(
                        user?.email ?: "-",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Badge(
                        if (admin) "ADMIN" else "PASIEN",
                        background = if (admin) WarningSoft else Mint,
                        foreground = if (admin) Warning else Emerald
                    )
                }
            }
        }

        item {
            HairlineCard {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(30.dp).background(Mint, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Person,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = Emerald
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Informasi Akun",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    InfoRow("Nama lengkap", user?.nama ?: "-")
                    InfoRow("Email", user?.email ?: "-")
                    InfoRow("Role", if (admin) "ADMIN" else "PASIEN")
                }
            }
        }

        item {
            HairlineCard {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(30.dp).background(Mint, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = Emerald
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Penyimpanan Lokal",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                    }
                    Spacer(Modifier.height(8.dp))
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
        }

        item {
            HairlineCard {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(30.dp).background(Mint, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.HealthAndSafety,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = Emerald
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Tentang Aplikasi",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    InfoRow("Versi", BuildConfig.VERSION_NAME)
                    InfoRow("Server API", BuildConfig.API_BASE_URL)
                }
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
                container = Danger
            )
        }

        item {
            Text(
                "JejakSehat • Rekam Medis Keluarga",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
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
    if (kb >= 1024) String.format(Locale("id", "ID"), "%.1f MB", kb / 1024.0)
    else "$kb KB"
