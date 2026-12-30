package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.R
import com.example.jejaksehat.ui.AppTextField
import com.example.jejaksehat.ui.InlineError
import com.example.jejaksehat.ui.PillButton
import com.example.jejaksehat.ui.theme.CardBorder
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.Hairline
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.SurfaceSoft
import com.example.jejaksehat.ui.theme.Teal
import com.example.jejaksehat.util.Rules

@Composable
private fun AuthBackdrop(
    backgroundRes: Int,
    topShift: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE2F5EE), Color(0xFFF9FCFB))))
    ) {
        Image(
            painter = painterResource(backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(0.66f),
            contentScale = ContentScale.Crop
        )
        Box(
            Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .offset(x = 110.dp, y = (-120).dp)
                .background(
                    Brush.radialGradient(listOf(Emerald.copy(alpha = 0.20f), Color.Transparent)),
                    CircleShape
                )
        )
        Box(
            Modifier
                .size(260.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-110).dp, y = 96.dp)
                .background(
                    Brush.radialGradient(listOf(Teal.copy(alpha = 0.12f), Color.Transparent)),
                    CircleShape
                )
        )
        Box(
            Modifier
                .size(70.dp)
                .align(Alignment.TopEnd)
                .offset(x = (-28).dp, y = 92.dp)
                .background(Color.White.copy(alpha = 0.35f), CircleShape)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp + topShift, bottom = 36.dp),
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
private fun AuthCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(34.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 22.dp,
                shape = shape,
                ambientColor = EmeraldDark.copy(alpha = 0.10f),
                spotColor = EmeraldDark.copy(alpha = 0.14f)
            ),
        shape = shape,
        color = Color.White.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, Color.White),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    imeAction: ImeAction,
    placeholder: String? = null,
    onDone: (() -> Unit)? = null
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    AppTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        error = error,
        keyboardType = KeyboardType.Password,
        imeAction = imeAction,
        placeholder = placeholder,
        onDone = onDone,
        leadingIcon = Icons.Outlined.Lock,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailing = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visible) "Sembunyikan password" else "Lihat password",
                    modifier = Modifier.size(20.dp),
                    tint = Muted
                )
            }
        }
    )
}

@Composable
fun LoginScreen(
    vm: AppViewModel,
    onLoggedIn: () -> Unit,
    onGoRegister: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val savedEmail = vm.getRememberedEmail()
        val savedPassword = vm.getRememberedPassword()
        if (savedEmail.isNotBlank()) {
            email = savedEmail
            rememberMe = true
        }
        if (savedEmail.isNotBlank() && savedPassword.isNotBlank()) {
            password = savedPassword
        }
    }

    fun submit() {
        emailError = Rules.email(email)
        passwordError = if (password.isBlank()) "Password wajib diisi" else null
        formError = null
        if (emailError != null || passwordError != null) return
        submitting = true
        vm.login(email, password, rememberMe) { ok, message ->
            submitting = false
            if (ok) {
                onLoggedIn()
            } else {
                formError = message ?: "Tidak dapat masuk. Coba lagi."
            }
        }
    }

    AuthBackdrop(backgroundRes = R.drawable.bg_login) {
        AuthCard {
        // Brand header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(15.dp),
                        ambientColor = Emerald.copy(alpha = 0.20f),
                        spotColor = Emerald.copy(alpha = 0.24f)
                    )
                    .clip(RoundedCornerShape(15.dp))
                    .background(Mint),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo_mark),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.width(11.dp))
            Column {
                Text(
                    "JejakSehat",
                    style = MaterialTheme.typography.titleLarge,
                    color = EmeraldDark,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "REKAM MEDIS KELUARGA",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    letterSpacing = 1.2.sp
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            "Selamat datang kembali",
            style = MaterialTheme.typography.headlineMedium,
            color = Ink
        )
        Text(
            "Masuk untuk melihat rekam jejak kesehatan Anda.",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted
        )

        Spacer(Modifier.height(2.dp))
        if (formError != null) InlineError(formError!!)

        AppTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it; emailError = null; formError = null },
            error = emailError,
            keyboardType = KeyboardType.Email,
            placeholder = "nama@email.com",
            leadingIcon = Icons.Outlined.Email,
            imeAction = ImeAction.Next
        )
        PasswordField(
            label = "Kata sandi",
            value = password,
            onValueChange = { password = it; passwordError = null; formError = null },
            error = passwordError,
            placeholder = "Masukkan kata sandi",
            imeAction = ImeAction.Done,
            onDone = { submit() }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it },
                colors = CheckboxDefaults.colors(checkedColor = Emerald)
            )
            Column {
                Text(
                    "Ingat saya",
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Email & kata sandi tersimpan di perangkat ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }

        PillButton(
            text = "Masuk",
            onClick = { submit() },
            modifier = Modifier.fillMaxWidth(),
            loading = submitting
        )

        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Belum punya akun?", style = MaterialTheme.typography.bodySmall, color = Muted)
            TextButton(onClick = onGoRegister, enabled = !submitting) {
                Text("Daftar", color = Emerald, fontWeight = FontWeight.Bold)
            }
        }
        }
    }
}

@Composable
fun RegisterScreen(
    vm: AppViewModel,
    onRegistered: () -> Unit,
    onGoLogin: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var telepon by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var agreed by rememberSaveable { mutableStateOf(false) }

    var namaError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var teleponError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }

    fun submit() {
        namaError = Rules.name(nama)
        emailError = Rules.email(email)
        teleponError = Rules.phone(telepon, required = true)
        passwordError = Rules.password(password)
        formError = null
        if (!agreed) {
            formError = "Anda harus menyetujui Syarat & Ketentuan dan Kebijakan Privasi"
        }
        if (namaError != null || emailError != null || teleponError != null || passwordError != null || !agreed) return

        submitting = true
        vm.register(nama, email, telepon, password) { ok, message, code ->
            submitting = false
            if (ok) {
                vm.notify("Registrasi berhasil. Silakan masuk dengan akun baru Anda.")
                onRegistered()
            } else if (code == 409 || message?.contains("sudah terdaftar", ignoreCase = true) == true) {
                emailError = message ?: "Email sudah terdaftar"
            } else {
                formError = message ?: "Registrasi gagal. Coba lagi."
            }
        }
    }

    AuthBackdrop(backgroundRes = R.drawable.bg_register, topShift = 40.dp) {
        AuthCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(15.dp),
                        ambientColor = Emerald.copy(alpha = 0.20f),
                        spotColor = Emerald.copy(alpha = 0.24f)
                    )
                    .clip(RoundedCornerShape(15.dp))
                    .background(Mint),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo_mark),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "JejakSehat",
                    style = MaterialTheme.typography.titleLarge,
                    color = EmeraldDark,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "BUAT AKUN BARU",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    letterSpacing = 1.2.sp
                )
            }
            Box(
                Modifier
                    .size(42.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        ambientColor = EmeraldDark.copy(alpha = 0.10f),
                        spotColor = EmeraldDark.copy(alpha = 0.14f)
                    )
                    .clip(CircleShape)
                    .background(if (submitting) SurfaceSoft else Mint)
                    .clickable(enabled = !submitting) { onGoLogin() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    modifier = Modifier.size(20.dp),
                    tint = EmeraldDark
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            "Mulai catat jejak sehat Anda",
            style = MaterialTheme.typography.headlineSmall,
            color = Ink
        )
        Text(
            "Buat akun untuk menyimpan riwayat kesehatan keluarga dengan rapi.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted
        )

        Spacer(Modifier.height(2.dp))
        if (formError != null) InlineError(formError!!)

        AppTextField(
            label = "Nama lengkap",
            value = nama,
            onValueChange = { nama = it; namaError = null; formError = null },
            error = namaError,
            placeholder = "Nama lengkap Anda",
            leadingIcon = Icons.Outlined.Person,
            imeAction = ImeAction.Next
        )
        AppTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it; emailError = null; formError = null },
            error = emailError,
            keyboardType = KeyboardType.Email,
            placeholder = "nama@email.com",
            leadingIcon = Icons.Outlined.Email,
            imeAction = ImeAction.Next
        )
        AppTextField(
            label = "Nomor HP",
            value = telepon,
            onValueChange = { telepon = it; teleponError = null; formError = null },
            error = teleponError,
            keyboardType = KeyboardType.Phone,
            placeholder = "0812 3456 7890",
            leadingIcon = Icons.Outlined.Phone,
            imeAction = ImeAction.Next
        )
        PasswordField(
            label = "Kata sandi",
            value = password,
            onValueChange = { password = it; passwordError = null; formError = null },
            error = passwordError,
            placeholder = "Buat kata sandi",
            imeAction = ImeAction.Done,
            onDone = { submit() }
        )
        Text(
            "Minimal 8 karakter.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            fontSize = 12.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = agreed,
                onCheckedChange = { agreed = it; formError = null },
                colors = CheckboxDefaults.colors(checkedColor = Emerald)
            )
            Text(
                "Saya menyetujui Syarat & Ketentuan dan Kebijakan Privasi.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(4.dp))
        PillButton(
            text = "Daftar",
            onClick = { submit() },
            modifier = Modifier.fillMaxWidth(),
            loading = submitting
        )

        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sudah punya akun?", style = MaterialTheme.typography.bodySmall, color = Muted)
            TextButton(onClick = onGoLogin, enabled = !submitting) {
                Text("Masuk", color = Emerald, fontWeight = FontWeight.Bold)
            }
        }
        }
    }
}
