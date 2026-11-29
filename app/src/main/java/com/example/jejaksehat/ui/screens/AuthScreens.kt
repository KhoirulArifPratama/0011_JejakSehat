package com.example.jejaksehat.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jejaksehat.AppViewModel
import com.example.jejaksehat.R
import com.example.jejaksehat.ui.AppTextField
import com.example.jejaksehat.ui.InlineError
import com.example.jejaksehat.ui.PillButton
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.Hairline
import com.example.jejaksehat.ui.theme.Ink
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.util.Rules

@Composable
private fun AuthBackdrop(
    backgroundRes: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Image(
            painter = painterResource(backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(top = 120.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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
    var rememberMe by rememberSaveable { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val savedEmail = vm.getRememberedEmail()
        if (savedEmail.isNotBlank()) {
            email = savedEmail
            rememberMe = true
        }
    }

    fun submit() {
        emailError = Rules.email(email)
        passwordError = if (password.isBlank()) "Password wajib diisi" else null
        formError = null
        if (emailError != null || passwordError != null) return
        submitting = true
        vm.login(email, password) { ok, message ->
            submitting = false
            if (ok) {
                scope.launch {
                    if (rememberMe) vm.saveRememberedEmail(email) else vm.clearRememberedEmail()
                }
                onLoggedIn()
            } else {
                formError = message ?: "Tidak dapat masuk. Coba lagi."
            }
        }
    }

    AuthBackdrop(backgroundRes = R.drawable.bg_login) {
        // Top Header Logo + Jejak Sehat
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.app_logo_mark),
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Jejak Sehat",
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldDark,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }

        Spacer(Modifier.height(4.dp))
        Text(
            "Selamat datang kembali",
            style = MaterialTheme.typography.headlineMedium,
            color = Ink,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Masuk untuk melihat rekam jejak kesehatan Anda.",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted
        )

        Spacer(Modifier.height(4.dp))
        if (formError != null) InlineError(formError!!)

        AppTextField(
            label = "Email atau nomor HP",
            value = email,
            onValueChange = { email = it; emailError = null; formError = null },
            error = emailError,
            keyboardType = KeyboardType.Email,
            placeholder = "nama@email.com",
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
            Text(
                "Ingat saya",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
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
    var passwordError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }

    fun submit() {
        namaError = Rules.required(nama, "Nama lengkap", 3)
        emailError = Rules.email(email)
        passwordError = Rules.password(password)
        formError = null
        if (!agreed) {
            formError = "Anda harus menyetujui Syarat & Ketentuan dan Kebijakan Privasi"
        }
        if (namaError != null || emailError != null || passwordError != null || !agreed) return

        submitting = true
        vm.register(nama, email, password) { ok, message, code ->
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

    AuthBackdrop(backgroundRes = R.drawable.bg_register) {
        TextButton(
            onClick = onGoLogin,
            enabled = !submitting,
            modifier = Modifier.height(30.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(18.dp), tint = Emerald)
            Spacer(Modifier.width(6.dp))
            Text("Kembali", color = Emerald)
        }

        Text(
            "Buat akun baru",
            style = MaterialTheme.typography.headlineMedium,
            color = Ink,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Mulai catat dan pantau rekam jejak kesehatan Anda.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted
        )

        Spacer(Modifier.height(4.dp))
        if (formError != null) InlineError(formError!!)

        AppTextField(
            label = "Nama lengkap",
            value = nama,
            onValueChange = { nama = it; namaError = null; formError = null },
            error = namaError,
            placeholder = "Nama lengkap Anda",
            imeAction = ImeAction.Next
        )
        AppTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it; emailError = null; formError = null },
            error = emailError,
            keyboardType = KeyboardType.Email,
            placeholder = "nama@email.com",
            imeAction = ImeAction.Next
        )
        AppTextField(
            label = "Nomor HP",
            value = telepon,
            onValueChange = { telepon = it; formError = null },
            keyboardType = KeyboardType.Phone,
            placeholder = "0812 3456 7890",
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
