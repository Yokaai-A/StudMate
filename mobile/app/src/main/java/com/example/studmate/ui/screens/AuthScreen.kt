package com.example.studmate.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.studmate.data.repo.DemoAccounts
import com.example.studmate.ui.components.Avatar
import com.example.studmate.ui.components.Banner
import com.example.studmate.ui.components.BannerTone
import com.example.studmate.ui.components.ButtonKind
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmTextField
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.viewmodel.AuthViewModel
import com.example.studmate.util.GoogleSignIn

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onSuccess: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val context = LocalContext.current

    var registering by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val isRegister = registering == 1

    LaunchedEffect(currentUser) { if (currentUser != null) onSuccess() }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Soft brand glow behind the headline (blur + low opacity), the only decorative effect on the screen.
        val glow = MaterialTheme.colorScheme.primary
        Box(
            Modifier
                .size(420.dp)
                .align(Alignment.TopEnd)
                .offset(x = 140.dp, y = (-60).dp)
                .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(glow.copy(alpha = 0.16f), glow.copy(alpha = 0f)))),
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.screen),
        ) {
            Spacer(Modifier.height(Space.xl))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) { Text("S", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary) }
                Spacer(Modifier.width(Space.s))
                Text("StudMate", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(Space.xl))
            Text(
                if (isRegister) "Mulai belajar bareng kakak tingkat terbaik" else "Selamat datang kembali 👋",
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(Space.xs))
            Text(
                if (isRegister) "Satu akun untuk ikut kelas, presensi QR, dan sertifikat resmi."
                else "Masuk untuk lanjut ke kelas dan jadwalmu.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Space.l))
            Segmented(listOf("Masuk", "Daftar"), registering) { registering = it; viewModel.clearMessages() }
            Spacer(Modifier.height(Space.l))

            Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(Space.m)) {
                AnimatedVisibility(isRegister) {
                    SmTextField(
                        name, { name = it }, "Nama lengkap",
                        placeholder = "Sesuai KTM", leadingIcon = Icons.Rounded.Person,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    )
                }
                SmTextField(
                    email, { email = it }, "Email",
                    placeholder = "nama@kampus.ac.id", leadingIcon = Icons.Rounded.AlternateEmail,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                )
                SmTextField(
                    password, { password = it }, "Kata sandi",
                    placeholder = if (isRegister) "Minimal 6 karakter" else null,
                    leadingIcon = Icons.Rounded.Lock,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    trailing = {
                        IconButton({ showPassword = !showPassword }) {
                            Icon(if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, if (showPassword) "Sembunyikan" else "Tampilkan")
                        }
                    },
                )
            }

            uiState.error?.let { Spacer(Modifier.height(Space.m)); Banner(it, tone = BannerTone.Error) }
            uiState.infoMessage?.let { Spacer(Modifier.height(Space.m)); Banner(it, tone = BannerTone.Success) }

            Spacer(Modifier.height(Space.l))
            SmButton(
                if (isRegister) "Buat akun" else "Masuk",
                { if (isRegister) viewModel.register(name, email, password) else viewModel.login(email, password) },
                Modifier.fillMaxWidth(),
                loading = uiState.isLoading,
                enabled = email.isNotBlank() && password.isNotBlank() && (!isRegister || name.isNotBlank()),
            )
            if (GoogleSignIn.isConfigured) {
                Spacer(Modifier.height(Space.s))
                SmButton("Lanjut dengan Google", { viewModel.signInWithGoogle(context) }, Modifier.fillMaxWidth(), kind = ButtonKind.Secondary, enabled = !uiState.isLoading)
            }

            Spacer(Modifier.height(Space.xl))
            Text("Coba cepat dengan akun demo", style = MaterialTheme.typography.titleMedium)
            Caption("Data demo tersimpan di server StudMate")
            Spacer(Modifier.height(Space.s))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                items(DemoAccounts.all, key = { it.email }) { acc ->
                    Surface(
                        onClick = { viewModel.loginDemo(acc.email) },
                        enabled = !uiState.isLoading,
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(Modifier.padding(horizontal = Space.s, vertical = Space.xs), verticalAlignment = Alignment.CenterVertically) {
                            Avatar(acc.name, null, 32.dp)
                            Spacer(Modifier.width(Space.xs))
                            Column {
                                Text(acc.name, style = MaterialTheme.typography.labelLarge)
                                Caption(acc.role)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(Space.xl))
        }
    }
}

/** Two-option segmented control with a sliding-feel selected pill. */
@Composable
fun Segmented(options: List<String>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(Space.xxs),
    ) {
        options.forEachIndexed { i, label ->
            val active = i == selected
            Surface(
                onClick = { onSelect(i) },
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = if (active) 2.dp else 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
