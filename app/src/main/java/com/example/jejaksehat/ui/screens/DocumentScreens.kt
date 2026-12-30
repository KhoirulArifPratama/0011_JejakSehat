package com.example.jejaksehat.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.data.Catalog
import com.example.jejaksehat.data.DocumentRequest
import com.example.jejaksehat.data.ImportedFile
import com.example.jejaksehat.ui.AppDateField
import com.example.jejaksehat.ui.AppDropdown
import com.example.jejaksehat.ui.AppTextField
import com.example.jejaksehat.ui.ConfirmDialog
import com.example.jejaksehat.ui.ErrorState
import com.example.jejaksehat.ui.FormSection
import com.example.jejaksehat.ui.FormShell
import com.example.jejaksehat.ui.HairlineCard
import com.example.jejaksehat.ui.HeaderIconButton
import com.example.jejaksehat.ui.InlineError
import com.example.jejaksehat.ui.InfoCard
import com.example.jejaksehat.ui.InfoRow
import com.example.jejaksehat.ui.LoadingState
import com.example.jejaksehat.ui.PageHeader
import com.example.jejaksehat.ui.PillOutlineButton
import com.example.jejaksehat.ui.theme.Danger
import com.example.jejaksehat.ui.theme.DangerSoft
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.Hairline
import com.example.jejaksehat.ui.theme.PageBackground
import com.example.jejaksehat.ui.theme.PageBackgroundBrush
import com.example.jejaksehat.ui.theme.Warning
import com.example.jejaksehat.ui.theme.WarningSoft
import com.example.jejaksehat.util.Fmt
import com.example.jejaksehat.util.Rules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun LocalImageFile(file: File, modifier: Modifier = Modifier) {
    val state by produceState<Pair<Boolean, ImageBitmap?>>(
        initialValue = false to null,
        file.absolutePath
    ) {
        val decoded = withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
        }
        value = true to decoded
    }
    Box(modifier.background(Mint), contentAlignment = Alignment.Center) {
        val (done, image) = state
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    if (done) Icons.Outlined.BrokenImage else Icons.Outlined.Image,
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                    tint = if (done) Warning else Emerald.copy(alpha = 0.5f)
                )
                Text(
                    if (done) "Tidak bisa menampilkan gambar" else "Memuat gambar...",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            }
        }
    }
}

/** Pratinjau gambar dokumen dengan pinch-to-zoom + pan dan indikator loading. */
@Composable
fun ZoomableLocalImage(file: File, modifier: Modifier = Modifier) {
    val state by produceState<Pair<Boolean, ImageBitmap?>>(
        initialValue = false to null,
        file.absolutePath
    ) {
        val decoded = withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
        }
        value = true to decoded
    }
    val (done, bitmap) = state

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 5f)
        offset = if (scale > 1f) offset + panChange else Offset.Zero
    }

    Box(
        modifier.background(if (bitmap != null) Color(0xFF0B1F18) else Mint),
        contentAlignment = Alignment.Center
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Pratinjau dokumen medis",
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                        .transformable(transformState),
                    contentScale = ContentScale.Fit
                )
                if (scale > 1.02f) {
                    Text(
                        "Perbesar ${(scale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            !done -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(Modifier.size(28.dp), color = Emerald, strokeWidth = 2.5.dp)
                Spacer(Modifier.height(10.dp))
                Text("Memuat gambar...", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.BrokenImage, null, Modifier.size(40.dp), tint = Warning)
                Spacer(Modifier.height(8.dp))
                Text("Tidak bisa menampilkan gambar", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentFormScreen(
    vm: AppViewModel,
    kunjunganId: Int,
    documentId: Int,
    onBack: () -> Unit
) {
    val documents by vm.documents.collectAsState()
    val visits by vm.visits.collectAsState()
    val existing = documents.data.firstOrNull { it.id == documentId }
    val effectiveKunjunganId = if (kunjunganId != 0) kunjunganId else existing?.kunjunganId ?: 0
    val visit = visits.data.firstOrNull { it.id == effectiveKunjunganId }

    var judul by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggal by rememberSaveable { mutableStateOf(Fmt.todayIso()) }
    var catatan by rememberSaveable { mutableStateOf("") }
    var picked by remember { mutableStateOf<ImportedFile?>(null) }
    var cameraTemp by remember { mutableStateOf<File?>(null) }
    var importing by remember { mutableStateOf(false) }

    var judulError by remember { mutableStateOf<String?>(null) }
    var jenisError by remember { mutableStateOf<String?>(null) }
    var fileError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var initialized by rememberSaveable(documentId) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.loadDocuments()
        vm.loadVisits()
        if (documentId != 0 && documents.data.isEmpty()) vm.loadDocuments()
    }
    LaunchedEffect(existing?.id) {
        if (!initialized && existing != null) {
            judul = existing.judul
            jenis = existing.jenis
            tanggal = existing.tanggalDokumen.orEmpty().ifBlank { Fmt.todayIso() }
            catatan = existing.catatan.orEmpty()
            initialized = true
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            importing = true
            vm.importGallery(uri, effectiveKunjunganId) { file, error ->
                importing = false
                if (file != null) {
                    picked = file
                    fileError = null
                } else {
                    fileError = error ?: "Berkas tidak bisa diproses"
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val temp = cameraTemp
        if (success && temp != null) {
            importing = true
            vm.importCamera(temp, effectiveKunjunganId) { file, error ->
                importing = false
                if (file != null) {
                    picked = file
                    fileError = null
                } else {
                    fileError = error ?: "Foto tidak bisa diproses"
                }
            }
        } else {
            temp?.delete()
        }
        cameraTemp = null
    }

    var showSourceSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showSourceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSourceSheet = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)
            ) {
                Text(
                    "Tambah Berkas Gambar",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink
                )
                Text(
                    "Pilih sumber gambar untuk dokumen medis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
                Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillOutlineButton(
                            text = "Galeri",
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !importing,
                            icon = Icons.Outlined.PhotoLibrary
                        )
                        PillOutlineButton(
                            text = "Kamera",
                            onClick = {
                                runCatching {
                                    val (uri, file) = vm.files.newCameraTarget()
                                    cameraTemp = file
                                    cameraLauncher.launch(uri)
                                }.onFailure {
                                    cameraTemp = null
                                    fileError = "Kamera tidak tersedia di perangkat ini"
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !importing,
                            icon = Icons.Outlined.PhotoCamera
                        )
                    }
                }
        }
    }

    if (documentId != 0 && existing == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader("Ubah Dokumen", onBack = onBack)
            if (documents.loading) LoadingState()
            else ErrorState("Dokumen tidak ditemukan.") { vm.loadDocuments() }
        }
        return
    }

    val existingFile = existing?.let { vm.files.file(it.namaBerkas) }
    val newFile = picked?.let { vm.files.file(it.name) }

    fun save() {
        judulError = Rules.required(judul, "Judul dokumen", 1)
        jenisError = if (jenis.isBlank()) "Jenis dokumen wajib dipilih" else null
        fileError = if (documentId == 0 && picked == null) "Berkas gambar wajib dipilih" else null
        formError = null
        if (listOf(judulError, jenisError, fileError).any { it != null }) return

        val meta = picked ?: existing?.let {
            ImportedFile(
                name = it.namaBerkas,
                mime = it.mimeType ?: "image/jpeg",
                sizeKb = it.ukuranKb ?: 0
            )
        }
        if (meta == null) {
            fileError = "Berkas gambar wajib dipilih"
            return
        }

        saving = true
        val body = DocumentRequest(
            kunjunganId = effectiveKunjunganId,
            judul = judul.trim(),
            jenis = jenis,
            namaBerkas = meta.name,
            mimeType = meta.mime,
            ukuranKb = meta.sizeKb,
            tanggalDokumen = tanggal.ifBlank { null },
            catatan = catatan.trim().ifBlank { null }
        )
        vm.saveDocument(documentId, body) { ok, message ->
            saving = false
            if (ok) onBack() else formError = message ?: "Gagal menyimpan dokumen."
        }
    }

    FormShell(
        title = if (documentId == 0) "Tambah Dokumen" else "Ubah Dokumen",
        onBack = onBack,
        saveEnabled = true,
        saving = saving,
        onSave = { save() }
    ) {
        if (formError != null) InlineError(formError!!)
        if (!visit?.faskesNama.isNullOrBlank()) {
            Text(
                "Kunjungan: ${visit?.faskesNama} • ${Fmt.prettyDate(visit?.tanggalKunjungan)}",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
        }

        FormSection("Informasi Dokumen", icon = Icons.Outlined.Description) {
            AppTextField(
                label = "Judul dokumen",
                value = judul,
                onValueChange = { judul = it; judulError = null; formError = null },
                error = judulError
            )
            AppDropdown(
                label = "Jenis dokumen",
                options = Catalog.jenisDokumen,
                selected = jenis.ifBlank { null },
                onSelect = { jenis = it; jenisError = null },
                error = jenisError
            )
            AppDateField(
                label = "Tanggal dokumen (opsional)",
                value = tanggal,
                onChange = { tanggal = it },
                allowFuture = true
            )
        }

        FormSection("Berkas Gambar", icon = Icons.Outlined.Image) {
                Text(
                    "Hanya JPG atau PNG, maksimal 5 MB.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    fontSize = 11.sp
                )

                val previewFile = newFile ?: existingFile
                when {
                    importing -> Box(
                        Modifier.fillMaxWidth().height(150.dp)
                            .clip(RoundedCornerShape(14.dp)).background(Mint),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Emerald, strokeWidth = 2.dp)
                    }
                    previewFile != null && previewFile.exists() -> {
                        LocalImageFile(
                            file = previewFile,
                            modifier = Modifier.fillMaxWidth().height(190.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            "${previewFile.name} • ${previewFile.length() / 1024} KB",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                            modifier = Modifier.padding(top = 8.dp),
                            maxLines = 1
                        )
                    }
                    else -> Box(
                        Modifier.fillMaxWidth().height(140.dp)
                            .clip(RoundedCornerShape(14.dp)).background(Mint),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.Image,
                                contentDescription = null,
                                modifier = Modifier.size(34.dp),
                                tint = Emerald.copy(alpha = 0.6f)
                            )
                            Text(
                                "Belum ada berkas dipilih",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted
                            )
                        }
                    }
                }

                if (documentId == 0) {
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillOutlineButton(
                            text = "Galeri",
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !importing,
                            icon = Icons.Outlined.PhotoLibrary
                        )
                        PillOutlineButton(
                            text = "Kamera",
                            onClick = {
                                runCatching {
                                    val (uri, file) = vm.files.newCameraTarget()
                                    cameraTemp = file
                                    cameraLauncher.launch(uri)
                                }.onFailure {
                                    cameraTemp = null
                                    fileError = "Kamera tidak tersedia di perangkat ini"
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !importing,
                            icon = Icons.Outlined.PhotoCamera
                        )
                    }
                    if (fileError != null) {
                        Text(
                            fileError!!,
                            color = Danger,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                } else {
                    Text(
                        "Berkas tidak dapat diganti saat mengedit. Hapus dokumen lalu buat ulang bila perlu mengganti berkas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    if (existingFile != null && !existingFile.exists()) {
                        Text(
                            "Berkas tidak ditemukan di perangkat ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Warning,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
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
fun DocumentDetailScreen(
    vm: AppViewModel,
    documentId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val documents by vm.documents.collectAsState()
    val visits by vm.visits.collectAsState()

    val document = documents.data.firstOrNull { it.id == documentId }
    val visit = visits.data.firstOrNull { it.id == document?.kunjunganId }

    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.loadDocuments()
        vm.loadVisits()
    }

    if (document == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader("Detail Dokumen", onBack = onBack)
            if (documents.loading) LoadingState()
            else ErrorState("Dokumen tidak ditemukan.") { vm.loadDocuments() }
        }
        return
    }

    val file = vm.files.file(document.namaBerkas)
    val exists = file.exists()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(PageBackgroundBrush).statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PageHeader(
                title = "Detail Dokumen",
                onBack = onBack,
                actions = {
                    HeaderIconButton(
                        icon = Icons.Outlined.Edit,
                        contentDescription = "Ubah dokumen",
                        onClick = onEdit
                    )
                    Spacer(Modifier.width(8.dp))
                    HeaderIconButton(
                        icon = Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus dokumen",
                        onClick = { showDelete = true },
                        container = DangerSoft,
                        tint = Danger
                    )
                }
            )
        }

        item {
            if (exists) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Hairline),
                    shadowElevation = 10.dp
                ) {
                    LocalImageFile(
                        file = file,
                        modifier = Modifier.fillMaxWidth().padding(6.dp)
                            .heightIn(min = 220.dp, max = 460.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
            } else {
                HairlineCard {
                    Column(
                        Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.size(56.dp).background(WarningSoft, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.BrokenImage,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = Warning
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Berkas tidak ditemukan di perangkat ini",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Metadata dokumen tetap tersimpan di server, tetapi berkas gambarnya tidak ada pada penyimpanan lokal perangkat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        item {
            InfoCard("Informasi Dokumen", icon = Icons.Outlined.Description) {
                InfoRow("Judul", document.judul)
                InfoRow("Jenis", Catalog.label(Catalog.jenisDokumen, document.jenis))
                InfoRow("Tanggal", Fmt.prettyDate(document.tanggalDokumen))
                InfoRow("Ukuran", "${document.ukuranKb ?: 0} KB")
                InfoRow("Nama berkas", document.namaBerkas)
                InfoRow("Kunjungan", visit?.faskesNama ?: "-")
                InfoRow("Catatan", document.catatan.orEmpty().ifBlank { "-" })
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Hapus dokumen?",
            message = "Dokumen \"${document.judul}\" beserta berkas lokalnya akan dihapus permanen. Metadata di server juga akan dihapus.",
            confirmLabel = "Hapus Dokumen",
            onConfirm = {
                vm.deleteDocument(document) { ok, _ ->
                    if (ok) onBack()
                }
            },
            onDismiss = { showDelete = false }
        )
    }
}
