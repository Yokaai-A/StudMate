package com.example.studmate.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studmate.BuildConfig
import com.example.studmate.data.local.UserEntity
import com.example.studmate.data.repo.DemoAccounts
import com.example.studmate.domain.OrganizerType
import com.example.studmate.domain.ThemeMode
import com.example.studmate.domain.VerificationStatus
import com.example.studmate.ui.components.Avatar
import com.example.studmate.ui.components.Banner
import com.example.studmate.ui.components.BannerTone
import com.example.studmate.ui.components.ButtonKind
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.FeedbackBanner
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillTone
import com.example.studmate.ui.components.SelectChip
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.SmTextField
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.VerifiedCampusBadge
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.AuthViewModel
import com.example.studmate.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    authViewModel: AuthViewModel,
    onNavigateNotifications: () -> Unit,
) {
    val user by profileViewModel.currentUser.collectAsState()
    val organizerMode by profileViewModel.isOrganizerMode.collectAsState()
    val settings by profileViewModel.settings.collectAsState()
    val unread by profileViewModel.unreadCount.collectAsState()
    val profileError by profileViewModel.profileError.collectAsState()
    val authUi by authViewModel.uiState.collectAsState()

    var showVerify by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentPadding = PaddingValues(bottom = Space.xl)) {
        item {
            Column(Modifier.statusBarsPadding().padding(horizontal = Space.screen, vertical = Space.m)) {
                Text("Akun", style = MaterialTheme.typography.displaySmall)
            }
        }
        item {
            FeedbackBanner(profileError ?: if (!showVerify) authUi.infoMessage else null, profileError != null, authViewModel::clearMessages, Modifier.padding(horizontal = Space.screen, vertical = Space.xs))
        }
        item {
            SmCard(Modifier.padding(horizontal = Space.screen)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(user?.name ?: "?", user?.avatarUri, 64.dp)
                    Spacer(Modifier.width(Space.m))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(user?.name ?: "-", style = MaterialTheme.typography.titleLarge)
                            if (user?.isVerified == true) { Spacer(Modifier.width(Space.xxs)); VerifiedCampusBadge(compact = true) }
                        }
                        Caption(user?.email.orEmpty(), maxLines = 1)
                        Caption(listOfNotNull(user?.major?.ifBlank { null }, user?.semester?.let { "Semester $it" }).joinToString(" · "), maxLines = 1)
                    }
                    Surface(onClick = { showEdit = true }, shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Edit, "Edit profil", Modifier.size(20.dp)) }
                    }
                }
                Spacer(Modifier.height(Space.m))
                when (user?.verificationStatus) {
                    VerificationStatus.VERIFIED -> Banner("Terverifikasi lewat ${if (user?.verificationMethod == "KTM") "KTM" else user?.campusEmail ?: "email kampus"}", tone = BannerTone.Success)
                    VerificationStatus.PENDING -> Banner("KTM sedang ditinjau admin", tone = BannerTone.Info)
                    else -> Banner("Verifikasi kampus agar dipercaya peserta & bisa buka kelas", tone = BannerTone.Offline, action = "Verifikasi", onAction = { showVerify = true })
                }
            }
        }

        item {
            SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.m)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.School)
                    Spacer(Modifier.width(Space.s))
                    Column(Modifier.weight(1f)) {
                        Text("Mode Tutor", style = MaterialTheme.typography.titleMedium)
                        Caption(if (organizerMode) "Kelola kelas, presensi, dan dompet" else "Buka kelas sendiri & terima bayaran")
                    }
                    Switch(organizerMode, { profileViewModel.toggleOrganizerMode() })
                }
            }
        }

        item {
            SmCard(Modifier.padding(horizontal = Space.screen), contentPadding = PaddingValues(vertical = Space.xs)) {
                MenuRow(Icons.Rounded.NotificationsNone, "Notifikasi", if (unread > 0) "$unread baru" else null, onNavigateNotifications)
                HorizontalDivider(Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant)
                MenuRow(Icons.Rounded.Shield, "Verifikasi kampus", user?.verificationStatus?.let { if (it == VerificationStatus.VERIFIED) "Aktif" else null }) { showVerify = true }
                HorizontalDivider(Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant)
                MenuRow(Icons.Rounded.Edit, "Edit profil tutor", null) { showEdit = true }
            }
        }

        item {
            Text("Tampilan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = Space.screen, top = Space.l, bottom = Space.s))
            SmCard(Modifier.padding(horizontal = Space.screen)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Palette)
                    Spacer(Modifier.width(Space.s))
                    Text("Tema", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(Space.s))
                Segmented(ThemeMode.entries.map { it.label }, ThemeMode.entries.indexOf(settings.themeMode)) { profileViewModel.setThemeMode(ThemeMode.entries[it]) }
                Spacer(Modifier.height(Space.m))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Warna dinamis", style = MaterialTheme.typography.titleMedium)
                        Caption("Ikuti warna wallpaper (Android 12+)")
                    }
                    Switch(settings.dynamicColor, profileViewModel::setDynamicColor)
                }
            }
        }

        item {
            Text("Akun demo", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = Space.screen, top = Space.l))
            Caption("Ganti akun untuk mencoba alur peserta dan tutor", Modifier.padding(start = Space.screen, bottom = Space.s))
            LazyRow(contentPadding = PaddingValues(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                items(DemoAccounts.all, key = { it.email }) { acc ->
                    SelectChip(acc.name.substringBefore(' '), user?.email.equals(acc.email, true), { authViewModel.loginDemo(acc.email) })
                }
            }
        }

        item {
            Spacer(Modifier.height(Space.xl))
            SmButton("Keluar", { profileViewModel.logout() }, Modifier.fillMaxWidth().padding(horizontal = Space.screen), kind = ButtonKind.Danger, icon = Icons.AutoMirrored.Rounded.Logout)
            Caption("StudMate ${BuildConfig.VERSION_NAME} · ${BuildConfig.API_BASE_URL}", Modifier.fillMaxWidth().padding(Space.m), maxLines = 1)
        }
    }

    if (showVerify) VerifySheet(authViewModel) { showVerify = false }
    user?.let { u -> if (showEdit) EditProfileSheet(u, onSave = { b, p, t, n -> profileViewModel.updateProfile(b, p, t, n); showEdit = false }, onDismiss = { showEdit = false }) }
}

@Composable
private fun IconBox(icon: ImageVector) {
    Box(Modifier.size(44.dp).clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, trailing: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Space.m, vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBox(icon)
        Spacer(Modifier.width(Space.s))
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (trailing != null) Pill(trailing, tone = PillTone.Accent)
        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VerifySheet(vm: AuthViewModel, onDismiss: () -> Unit) {
    val ui by vm.uiState.collectAsState()
    val user by vm.currentUser.collectAsState()
    var method by remember { mutableIntStateOf(0) }
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }

    LaunchedEffect(user?.verificationStatus) {
        if (user?.verificationStatus == VerificationStatus.VERIFIED || user?.verificationStatus == VerificationStatus.PENDING) {
            if (ui.infoMessage != null) onDismiss()
        }
    }

    ModalBottomSheet(onDismissRequest = { vm.clearMessages(); onDismiss() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding().imePadding().padding(horizontal = Space.screen)) {
            Text("Verifikasi kampus", style = MaterialTheme.typography.headlineSmall)
            Caption("Badge Verified Campus membuat peserta lebih percaya dan membuka akses buat kelas.")
            Spacer(Modifier.height(Space.l))
            Segmented(listOf("Email kampus", "Foto KTM"), method) { method = it; vm.clearMessages() }
            Spacer(Modifier.height(Space.l))
            if (method == 0) {
                SmTextField(email, { email = it }, "Email kampus", placeholder = "nama@ui.ac.id", leadingIcon = Icons.Rounded.AlternateEmail,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), enabled = !ui.otpSent)
                if (ui.otpSent) {
                    Spacer(Modifier.height(Space.m))
                    SmTextField(code, { if (it.length <= 6) code = it.filter(Char::isDigit) }, "Kode 6 digit", placeholder = "••••••", leadingIcon = Icons.Rounded.Pin,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
                }
                ui.error?.let { Spacer(Modifier.height(Space.s)); Banner(it, tone = BannerTone.Error) }
                ui.infoMessage?.let { Spacer(Modifier.height(Space.s)); Banner(it, tone = BannerTone.Success) }
                Spacer(Modifier.height(Space.l))
                if (!ui.otpSent) SmButton("Kirim kode", { vm.requestCampusOtp(email) }, Modifier.fillMaxWidth(), enabled = email.endsWith(".ac.id"), loading = ui.isLoading)
                else SmButton("Verifikasi", { vm.verifyCampusOtp(code) }, Modifier.fillMaxWidth(), enabled = code.length == 6, loading = ui.isLoading)
                if (!email.endsWith(".ac.id") && email.isNotBlank()) Caption("Harus berakhiran .ac.id", Modifier.padding(top = Space.xs), color = StudMate.colors.warning)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Badge)
                    Spacer(Modifier.width(Space.s))
                    Caption("Foto KTM ditinjau admin. Di server pengembangan, KTM langsung disetujui.", Modifier.weight(1f))
                }
                ui.error?.let { Spacer(Modifier.height(Space.s)); Banner(it, tone = BannerTone.Error) }
                Spacer(Modifier.height(Space.l))
                SmButton("Kirim KTM (simulasi)", { vm.submitKtm("content://media/ktm_simulated.jpg") }, Modifier.fillMaxWidth(), loading = ui.isLoading)
            }
            Spacer(Modifier.height(Space.l))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(user: UserEntity, onSave: (String, String, OrganizerType, String) -> Unit, onDismiss: () -> Unit) {
    var bio by remember { mutableStateOf(user.bio) }
    var portfolio by remember { mutableStateOf(user.portfolioUrl) }
    var type by remember { mutableStateOf(user.organizerType) }
    var orgName by remember { mutableStateOf(user.organizationName) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding().imePadding().padding(horizontal = Space.screen)) {
            Text("Profil tutor", style = MaterialTheme.typography.headlineSmall)
            Caption("Ditampilkan di halaman kelas dan profil pengajarmu")
            Spacer(Modifier.height(Space.l))
            Text("Mengajar sebagai", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(Space.xs))
            Segmented(OrganizerType.entries.map { it.label }, OrganizerType.entries.indexOf(type)) { type = OrganizerType.entries[it] }
            if (type == OrganizerType.ORGANIZATION) {
                Spacer(Modifier.height(Space.m))
                SmTextField(orgName, { orgName = it }, "Nama organisasi", placeholder = "mis. BEM Fasilkom UI")
            }
            Spacer(Modifier.height(Space.m))
            SmTextField(bio, { bio = it }, "Bio singkat", placeholder = "Pengalaman, nilai, prestasi…", singleLine = false, minLines = 3)
            Spacer(Modifier.height(Space.m))
            SmTextField(portfolio, { portfolio = it }, "Tautan portofolio", placeholder = "https://linkedin.com/in/…", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
            Spacer(Modifier.height(Space.l))
            SmButton("Simpan", { onSave(bio, portfolio, type, orgName) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.l))
        }
    }
}
