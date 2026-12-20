package com.example.jejaksehat.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.ui.theme.Danger
import com.example.jejaksehat.ui.theme.DangerSoft
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.Hairline
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.MintStrong
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.util.Fmt
import java.time.LocalDate

@Composable
fun InitialAvatar(name: String?, size: Dp = 44.dp, background: Color = Mint, foreground: Color = Emerald) {
    Box(
        Modifier.size(size).background(background, CircleShape)
            .semantics { contentDescription = "Avatar ${Fmt.initials(name)}" },
        contentAlignment = Alignment.Center
    ) {
        Text(
            Fmt.initials(name),
            color = foreground,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp
        )
    }
}

@Composable
fun HairlineCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Hairline)
    ) {
        Column(content = content)
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    container: Color = Emerald,
    contentColor: Color = Color.White
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = contentColor),
        contentPadding = PaddingValues(horizontal = 22.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = contentColor, strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
            Text("Memproses...", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        } else {
            if (icon != null) {
                Icon(icon, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun PillOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Hairline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Emerald),
        contentPadding = PaddingValues(horizontal = 18.dp)
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Badge(text: String, background: Color = Mint, foreground: Color = Emerald) {
    Text(
        text,
        color = foreground,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.background(background, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Cari...",
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().height(52.dp),
        singleLine = true,
        placeholder = { Text(placeholder, color = Muted, fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Outlined.Search, "Cari", Modifier.size(20.dp), tint = Muted) },
        trailingIcon = if (value.isNotEmpty()) {
            { IconButton({ onValueChange("") }) { Icon(Icons.Outlined.Clear, "Hapus pencarian", Modifier.size(18.dp), tint = Muted) } }
        } else null,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Emerald,
            unfocusedBorderColor = Hairline,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Emerald
        )
    )
}

@Composable
fun PageHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = Ink) }
            Spacer(Modifier.width(2.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Ink)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 2.dp))
            }
        }
        actions()
    }
}

@Composable
fun SectionTitle(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
        if (actionLabel != null && onAction != null) {
            Text(
                actionLabel,
                color = Emerald,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clickable { onAction() }.padding(4.dp)
            )
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector = Icons.Outlined.Inbox,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(104.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(64.dp), tint = Emerald)
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = Ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodySmall, color = Muted, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            PillButton(actionLabel, onAction)
        }
    }
}

/** Alias eksplisit untuk komponen empty state yang dipakai di seluruh layar daftar. */
@Composable
fun EmptyStateView(
    icon: ImageVector = Icons.Outlined.Inbox,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) = EmptyState(icon, title, message, actionLabel, onAction, modifier)

/**
 * Kerangka kartu berkilau (shimmer) yang menyerupai kartu data asli.
 * Dipakai saat UiState.Loading agar layar tidak terasa kosong.
 */
@Composable
fun ShimmerCard(modifier: Modifier = Modifier, height: Dp = 78.dp) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer-progress"
    )
    val base = MintStrong
    val highlight = Color.White
    val start = -300f + progress * 900f
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(start, 0f),
        end = Offset(start + 300f, 300f)
    )
    Surface(
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Hairline)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(CircleShape).background(brush))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Box(Modifier.fillMaxWidth(0.58f).height(13.dp).clip(RoundedCornerShape(7.dp)).background(brush))
                Spacer(Modifier.height(9.dp))
                Box(Modifier.fillMaxWidth(0.36f).height(11.dp).clip(RoundedCornerShape(6.dp)).background(brush))
            }
        }
    }
}

@Composable
fun SkeletonList(count: Int = 4, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(count) { ShimmerCard() }
    }
}

@Composable
fun LoadingState(message: String = "Memuat data...") {
    Column(
        Modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Emerald, strokeWidth = 3.dp)
        Spacer(Modifier.height(14.dp))
        Text(message, color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = Danger, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        PillOutlineButton("Coba lagi", onRetry, icon = Icons.Outlined.Refresh)
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Hapus",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, color = Muted) },
        confirmButton = {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDismiss()
                    onConfirm()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Danger)
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onDismiss) { Text("Batal") } },
        containerColor = Color.White
    )
}

@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    onDone: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            // Baris baru sering ikut terbawa saat menempel (paste) teks dari chat/aplikasi lain.
            // Pada field satu baris karakter itu tidak pernah valid, jadi dibuang.
            onValueChange(if (singleLine) raw.replace("\r", "").replace("\n", "") else raw)
        },
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        leadingIcon = leadingIcon?.let { { Icon(it, null, Modifier.size(20.dp)) } },
        trailingIcon = trailing,
        visualTransformation = visualTransformation,
        isError = error != null,
        supportingText = if (error != null) { { Text(error, color = Danger) } } else null,
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Emerald,
            unfocusedBorderColor = Hairline,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Emerald,
            focusedLabelColor = Emerald
        )
    )
}

@Composable
fun AppDropdown(
    label: String,
    options: List<Pair<String, String>>,
    selected: String?,
    onSelect: (String) -> Unit,
    error: String? = null,
    enabled: Boolean = true,
    placeholder: String = "Pilih"
) {
    var expanded by remember { mutableStateOf(false) }
    val text = options.firstOrNull { it.first == selected }?.second.orEmpty()
    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = text,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label) },
            placeholder = { Text(placeholder, color = Muted) },
            trailingIcon = { Icon(Icons.Outlined.ExpandMore, null, tint = Muted) },
            isError = error != null,
            supportingText = if (error != null) { { Text(error, color = Danger) } } else null,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Emerald,
                unfocusedBorderColor = Hairline,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedLabelColor = Emerald
            )
        )
        Box(Modifier.matchParentSize().clickable(enabled = enabled) { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, lbl) ->
                DropdownMenuItem(
                    text = { Text(lbl) },
                    onClick = { onSelect(value); expanded = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDateField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    error: String? = null,
    allowFuture: Boolean = false,
    enabled: Boolean = true
) {
    var show by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label) },
            placeholder = { Text("Pilih tanggal", color = Muted) },
            trailingIcon = { Icon(Icons.Outlined.CalendarMonth, null, tint = Muted) },
            isError = error != null,
            supportingText = if (error != null) { { Text(error, color = Danger) } } else null,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Emerald,
                unfocusedBorderColor = Hairline,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedLabelColor = Emerald
            )
        )
        Box(Modifier.matchParentSize().clickable(enabled = enabled) { show = true })
    }

    if (show) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = Fmt.isoToMillis(value),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    allowFuture || utcTimeMillis <= System.currentTimeMillis()
                override fun isSelectableYear(year: Int): Boolean =
                    allowFuture || year <= LocalDate.now().year
            }
        )
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton({
                    state.selectedDateMillis?.let { onChange(Fmt.millisToIso(it)) }
                    show = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton({ show = false }) { Text("Batal") } }
        ) {
            DatePicker(state)
        }
    }
}

private enum class ListPhase { Loading, Error, Empty, Content }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListShell(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    search: String,
    onSearch: (String) -> Unit,
    searchHint: String,
    loading: Boolean,
    error: String?,
    isEmpty: Boolean,
    emptyTitle: String,
    emptyMessage: String,
    emptyIcon: ImageVector = Icons.Outlined.Inbox,
    emptyActionLabel: String? = null,
    onEmptyAction: (() -> Unit)? = null,
    onRetry: () -> Unit,
    onRefresh: (() -> Unit)? = null,
    filters: (@Composable () -> Unit)? = null,
    list: LazyListScope.() -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
    ) {
        PageHeader(title, subtitle, onBack, actions)
        SearchBar(search, onSearch, searchHint)
        if (loading && !isEmpty) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp), color = Emerald, trackColor = Mint)
        }
        if (filters != null) {
            Spacer(Modifier.height(10.dp))
            filters()
        }
        Spacer(Modifier.height(10.dp))

        val phase = when {
            loading && isEmpty -> ListPhase.Loading
            error != null && isEmpty -> ListPhase.Error
            isEmpty -> ListPhase.Empty
            else -> ListPhase.Content
        }

        val content: @Composable BoxScope.() -> Unit = {
            AnimatedContent(
                targetState = phase,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(160)) },
                label = "list-phase"
            ) { p ->
                when (p) {
                    ListPhase.Loading -> Column(Modifier.fillMaxSize()) {
                        SkeletonList(count = 4)
                    }
                    ListPhase.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ErrorState(error ?: "Terjadi kesalahan", onRetry)
                    }
                    ListPhase.Empty -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateView(emptyIcon, emptyTitle, emptyMessage, emptyActionLabel, onEmptyAction)
                    }
                    ListPhase.Content -> LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) { list() }
                }
            }
        }

        if (onRefresh != null) {
            PullToRefreshBox(
                isRefreshing = loading && !isEmpty,
                onRefresh = onRefresh,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                content = content
            )
        } else {
            Box(Modifier.weight(1f).fillMaxWidth(), content = content)
        }
    }
}

@Composable
fun FormShell(
    title: String,
    onBack: () -> Unit,
    saveLabel: String = "Simpan",
    saveEnabled: Boolean,
    saving: Boolean,
    onSave: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(Modifier.fillMaxSize().background(Color.White).imePadding()) {
        Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 18.dp)) {
            PageHeader(title, onBack = onBack)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            content()
            Spacer(Modifier.height(8.dp))
        }
        Surface(color = Color.White, border = BorderStroke(1.dp, Hairline)) {
            Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp)) {
                PillButton(
                    saveLabel,
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave()
                    },
                    Modifier.fillMaxWidth(),
                    enabled = saveEnabled,
                    loading = saving
                )
            }
        }
    }
}

@Composable
fun InlineError(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DangerSoft,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Danger.copy(alpha = 0.25f))
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.ErrorOutline, null, Modifier.size(18.dp), tint = Danger)
            Spacer(Modifier.width(8.dp))
            Text(message, color = Danger, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, valueColor: Color = Ink) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
        Text(label, color = Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(120.dp))
        Text(value.ifBlank { "-" }, color = valueColor, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
