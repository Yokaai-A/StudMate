package com.example.studmate.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.studmate.ui.components.Avatar
import com.example.studmate.ui.components.Banner
import com.example.studmate.ui.components.BannerTone
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.Celebration
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.ProgressBar
import com.example.studmate.ui.components.ScreenHeader
import com.example.studmate.ui.components.SelectChip
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.SmTextField
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.OrganizerViewModel
import com.example.studmate.util.formatDayTime
import com.example.studmate.util.formatShortDate
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable
fun AttendanceScannerScreen(
    classId: String,
    viewModel: OrganizerViewModel,
    onBack: () -> Unit,
) {
    val attendees by remember(classId) { viewModel.attendeesFor(classId) }.collectAsState()
    val sessions by remember(classId) { viewModel.sessionsFor(classId) }.collectAsState()
    val classes by viewModel.myClasses.collectAsState()
    val ui by viewModel.uiState.collectAsState()
    val cls = classes.firstOrNull { it.cls.id == classId }?.cls

    // Keep the organizer's choice across syncs; default to the next session that is not done yet.
    var selectedId by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(sessions) {
        if (sessions.isNotEmpty() && sessions.none { it.id == selectedId }) {
            selectedId = (sessions.firstOrNull { !it.isDone } ?: sessions.last()).id
        }
    }
    val session = sessions.firstOrNull { it.id == selectedId }
    var manual by rememberSaveable { mutableStateOf("") }

    val scanner = rememberLauncherForActivityResult(ScanContract()) { result ->
        val contents = result.contents
        if (!contents.isNullOrBlank() && selectedId.isNotBlank()) viewModel.checkInByTicket(classId, selectedId, contents)
    }
    val present = attendees.count { selectedId in it.attendedSessionIds }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader("Presensi", onBack, subtitle = cls?.title)

        if (sessions.isEmpty()) {
            EmptyState("🗓️", "Belum ada sesi", "Tambahkan jadwal pertemuan di Edit kelas sebelum membuka presensi.")
            return@Column
        }

        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = Space.xl)) {
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = Space.screen, vertical = Space.s), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                    items(sessions, key = { it.id }) { s ->
                        SelectChip("S${s.orderIndex} · ${formatShortDate(s.startAt)}", s.id == selectedId, { selectedId = s.id }, leading = if (s.isDone) "✅" else null)
                    }
                }
            }

            item {
                SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.xs)) {
                    Text(session?.title.orEmpty(), style = MaterialTheme.typography.titleLarge)
                    Caption(session?.let { formatDayTime(it.startAt) }.orEmpty())
                    Spacer(Modifier.height(Space.m))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$present", style = MaterialTheme.typography.displaySmall.merge(Numeric))
                        Caption(" / ${attendees.size} hadir", Modifier.padding(bottom = Space.xs))
                    }
                    Spacer(Modifier.height(Space.xs))
                    ProgressBar(if (attendees.isEmpty()) 0f else present / attendees.size.toFloat(), color = StudMate.colors.success)
                    Spacer(Modifier.height(Space.l))
                    SmButton(
                        "Pindai tiket QR",
                        {
                            scanner.launch(ScanOptions().apply {
                                setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                                setPrompt("Arahkan kamera ke QR tiket peserta")
                                setBeepEnabled(true)
                                setOrientationLocked(false)
                            })
                        },
                        Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.QrCodeScanner,
                        loading = ui.isLoading,
                    )
                    Spacer(Modifier.height(Space.m))
                    Row(verticalAlignment = Alignment.Bottom) {
                        SmTextField(
                            manual, { manual = it.uppercase() }, "Atau ketik kode tiket", Modifier.weight(1f),
                            placeholder = "SM-XXXXXXXX", leadingIcon = Icons.Rounded.ConfirmationNumber,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
                        )
                        Spacer(Modifier.width(Space.xs))
                        Surface(
                            onClick = { if (manual.isNotBlank()) { viewModel.checkInByTicket(classId, selectedId, manual); manual = "" } },
                            shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(56.dp),
                        ) { Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.Login, "Catat hadir", tint = MaterialTheme.colorScheme.primary) } }
                    }
                }
            }

            item {
                AnimatedVisibility(ui.checkInResult != null, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                    SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.xs).fillMaxWidth(), color = StudMate.colors.successContainer, elevated = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Celebration(size = 48.dp)
                            Text(ui.checkInResult.orEmpty(), style = MaterialTheme.typography.titleMedium, color = StudMate.colors.success, modifier = Modifier.weight(1f))
                        }
                    }
                }
                LaunchedEffect(ui.checkInResult) {
                    if (ui.checkInResult != null) { kotlinx.coroutines.delay(3_000); viewModel.clearMessages() }
                }
                ui.error?.let { Banner(it, Modifier.padding(horizontal = Space.screen, vertical = Space.xs), tone = BannerTone.Error, action = "Tutup", onAction = viewModel::clearMessages) }
                ui.successMessage?.let { Banner(it, Modifier.padding(horizontal = Space.screen, vertical = Space.xs), tone = BannerTone.Success, action = "Tutup", onAction = viewModel::clearMessages) }
            }

            session?.let { s ->
                item {
                    SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.xs), elevated = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Sesi selesai", style = MaterialTheme.typography.titleMedium)
                                Caption(if (sessions.count { !it.isDone } == 1 && !s.isDone) "Ini sesi terakhir — dana escrow cair ke dompetmu" else "Tandai setelah kelas berakhir")
                            }
                            Switch(s.isDone, { viewModel.setSessionDone(classId, s.id, it) })
                        }
                    }
                }
            }

            item { Text("Peserta (${attendees.size})", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = Space.screen, top = Space.l, bottom = Space.xs)) }
            if (attendees.isEmpty()) item { EmptyState("🙋", "Belum ada peserta", "Bagikan kelasmu agar mahasiswa mendaftar.") }
            items(attendees, key = { it.enrollment.id }) { a ->
                val here = selectedId in a.attendedSessionIds
                Row(Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.xs), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(a.user?.name ?: "Peserta", a.user?.avatarUri, 40.dp)
                    Spacer(Modifier.width(Space.s))
                    Column(Modifier.weight(1f)) {
                        Text(a.user?.name ?: "Peserta", style = MaterialTheme.typography.titleMedium)
                        Text(a.enrollment.ticketCode, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Caption("${a.attendedSessionIds.size}/${sessions.size}")
                    Spacer(Modifier.width(Space.xs))
                    if (here) Icon(Icons.Rounded.Check, null, tint = StudMate.colors.success, modifier = Modifier.size(16.dp))
                    Checkbox(here, { viewModel.toggleAttendance(a.enrollment.id, selectedId, it) })
                }
            }
        }
    }
}
