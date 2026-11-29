package com.example.studmate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studmate.domain.ClassStatus
import com.example.studmate.domain.ClassSummary
import com.example.studmate.domain.MaterialType
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.CategoryMark
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.FeedbackBanner
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillTone
import com.example.studmate.ui.components.ProgressBar
import com.example.studmate.ui.components.SelectChip
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.SmTextField
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.StatTile
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.viewmodel.OrganizerViewModel
import com.example.studmate.util.formatDayTime
import com.example.studmate.util.rupiah

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrganizerStudioScreen(
    viewModel: OrganizerViewModel,
    onCreateClass: () -> Unit,
    onEditClass: (String) -> Unit,
    onScanAttendance: (String) -> Unit,
    onOpenWallet: () -> Unit,
    onSwitchToLearner: () -> Unit,
    syncing: Boolean = false,
    onRefresh: () -> Unit = {},
) {
    val user by viewModel.currentUser.collectAsState()
    val classes by viewModel.myClasses.collectAsState()
    val wallet by viewModel.walletSummary.collectAsState()
    val ui by viewModel.uiState.collectAsState()

    var status by remember { mutableStateOf(ClassStatus.PUBLISHED) }
    var announceFor by remember { mutableStateOf<ClassSummary?>(null) }
    var materialFor by remember { mutableStateOf<ClassSummary?>(null) }
    val visible = classes.filter { it.cls.status == status }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PullToRefreshBox(syncing, onRefresh, Modifier.fillMaxSize()) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 112.dp)) {
                item {
                    Row(Modifier.statusBarsPadding().padding(start = Space.screen, end = Space.m, top = Space.m), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Caption(user?.displayOrganizerName ?: "Tutor")
                            Text("Tutor Studio", style = MaterialTheme.typography.displaySmall)
                        }
                        SelectChip("Mode belajar", false, onSwitchToLearner, leading = "🎒")
                    }
                }
                item { FeedbackBanner(ui.error ?: ui.successMessage, ui.error != null, viewModel::clearMessages, Modifier.padding(horizontal = Space.screen, vertical = Space.xs)) }

                item {
                    Surface(
                        onClick = onOpenWallet,
                        modifier = Modifier.padding(horizontal = Space.screen, vertical = Space.m).fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.onSurface,
                        contentColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Column(Modifier.padding(Space.l)) {
                            Text("Saldo bisa dicairkan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                            Text(rupiah(wallet?.availableToWithdraw ?: 0), style = MaterialTheme.typography.displaySmall.merge(Numeric))
                            Spacer(Modifier.height(Space.xs))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${rupiah(wallet?.escrowHeld ?: 0)} masih di escrow", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
                                Text("Dompet", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.width(Space.xxs))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(16.dp))
                            }
                        }
                    }
                }

                item {
                    SmCard(Modifier.padding(horizontal = Space.screen)) {
                        Row {
                            StatTile("${classes.count { it.cls.status == ClassStatus.PUBLISHED }}", "kelas aktif", Modifier.weight(1f))
                            StatTile("${classes.sumOf { it.enrolled }}", "total peserta", Modifier.weight(1f))
                            val rated = classes.filter { it.reviewCount > 0 }
                            StatTile(
                                if (rated.isEmpty()) "–" else String.format(java.util.Locale.US, "%.1f", rated.sumOf { it.rating * it.reviewCount } / rated.sumOf { it.reviewCount }),
                                "rating", Modifier.weight(1f),
                            )
                        }
                    }
                }

                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = Space.screen, vertical = Space.m), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                        val tabs = listOf(ClassStatus.PUBLISHED to "Aktif", ClassStatus.DRAFT to "Draft", ClassStatus.COMPLETED to "Selesai")
                        items(tabs) { (st, label) -> SelectChip("$label (${classes.count { it.cls.status == st }})", status == st, { status = st }) }
                    }
                }

                if (visible.isEmpty()) {
                    item {
                        EmptyState(
                            when (status) { ClassStatus.DRAFT -> "📝"; ClassStatus.COMPLETED -> "🏁"; else -> "🚀" },
                            when (status) { ClassStatus.DRAFT -> "Tidak ada draft"; ClassStatus.COMPLETED -> "Belum ada kelas selesai"; else -> "Buka kelas pertamamu" },
                            if (status == ClassStatus.PUBLISHED) "Bagikan ilmu mata kuliah yang kamu kuasai. Pembayaran peserta aman di escrow." else "Kelas akan muncul di sini sesuai statusnya.",
                            action = if (status == ClassStatus.PUBLISHED) "Buat kelas" else null,
                            onAction = if (status == ClassStatus.PUBLISHED) onCreateClass else null,
                        )
                    }
                } else {
                    items(visible, key = { it.cls.id }) { s ->
                        StudioClassCard(
                            s,
                            onScan = { onScanAttendance(s.cls.id) },
                            onAnnounce = { announceFor = s },
                            onMaterial = { materialFor = s },
                            onEdit = { onEditClass(s.cls.id) },
                            onDelete = if (s.enrolled == 0) ({ viewModel.deleteClass(s.cls.id) }) else null,
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onCreateClass,
            icon = { Icon(Icons.Rounded.Add, null) },
            text = { Text("Buat kelas", style = MaterialTheme.typography.labelLarge) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(Space.m),
        )
    }

    announceFor?.let { s ->
        var title by remember(s.cls.id) { mutableStateOf("") }
        var body by remember(s.cls.id) { mutableStateOf("") }
        FormSheet("Umumkan ke peserta", "${s.enrolled} peserta ${s.cls.title} akan menerima notifikasi", { announceFor = null }) {
            SmTextField(title, { title = it }, "Judul", placeholder = "mis. Ruangan pindah ke B204")
            Spacer(Modifier.height(Space.m))
            SmTextField(body, { body = it }, "Pesan", placeholder = "Tulis detailnya…", singleLine = false, minLines = 3)
            Spacer(Modifier.height(Space.l))
            SmButton("Kirim pengumuman", { viewModel.broadcastAnnouncement(s.cls.id, title, body); announceFor = null }, Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && body.isNotBlank(), icon = Icons.Rounded.Campaign)
        }
    }

    materialFor?.let { s ->
        var title by remember(s.cls.id) { mutableStateOf("") }
        var uri by remember(s.cls.id) { mutableStateOf("") }
        var type by remember(s.cls.id) { mutableStateOf(MaterialType.PDF) }
        FormSheet("Tambah materi", s.cls.title, { materialFor = null }) {
            Text("Jenis", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(Space.xs))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs)) { MaterialType.entries.forEach { SelectChip(it.label, type == it, { type = it }) } }
            Spacer(Modifier.height(Space.m))
            SmTextField(title, { title = it }, "Judul materi", placeholder = "mis. Slide Pertemuan 2")
            Spacer(Modifier.height(Space.m))
            SmTextField(uri, { uri = it }, "Tautan", placeholder = "https://drive.google.com/…")
            Spacer(Modifier.height(Space.l))
            SmButton("Simpan materi", { viewModel.addMaterial(s.cls.id, title, type, uri); materialFor = null }, Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && uri.isNotBlank(), icon = Icons.Rounded.NoteAdd)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormSheet(title: String, subtitle: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding().imePadding().padding(horizontal = Space.screen)) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Caption(subtitle)
            Spacer(Modifier.height(Space.l))
            content()
            Spacer(Modifier.height(Space.l))
        }
    }
}

@Composable
private fun StudioClassCard(
    s: ClassSummary,
    onScan: () -> Unit,
    onAnnounce: () -> Unit,
    onMaterial: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val cls = s.cls
    SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.xs).fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryMark(cls.category)
            Spacer(Modifier.width(Space.s))
            Column(Modifier.weight(1f)) {
                Text(cls.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Caption(if (cls.startAt > 0) formatDayTime(cls.startAt) else "Jadwal belum diatur", maxLines = 1)
            }
            when (cls.status) {
                ClassStatus.DRAFT -> Pill("Draft")
                ClassStatus.COMPLETED -> Pill("Selesai", tone = PillTone.Success)
                ClassStatus.CANCELLED -> Pill("Batal", tone = PillTone.Danger)
                ClassStatus.PUBLISHED -> Pill("Tayang", tone = PillTone.Accent)
            }
        }
        Spacer(Modifier.height(Space.m))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${s.enrolled}", style = MaterialTheme.typography.titleLarge.merge(Numeric))
            Caption(" / ${cls.quota} peserta", Modifier.padding(bottom = 2.dp))
            Spacer(Modifier.weight(1f))
            Caption("${s.sessionCount} sesi · ${if (cls.isFree) "Gratis" else rupiah(cls.price)}")
        }
        Spacer(Modifier.height(Space.xs))
        ProgressBar(if (cls.quota > 0) s.enrolled.toFloat() / cls.quota else 0f)
        Spacer(Modifier.height(Space.m))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
            if (cls.status != ClassStatus.DRAFT) {
                StudioAction(Icons.Rounded.QrCodeScanner, "Presensi", Modifier.weight(1f), primary = true, onClick = onScan)
                StudioAction(Icons.Rounded.Campaign, "Umumkan", Modifier.weight(1f), onClick = onAnnounce)
                StudioAction(Icons.Rounded.NoteAdd, "Materi", Modifier.weight(1f), onClick = onMaterial)
            }
            StudioAction(Icons.Rounded.Edit, "Edit", Modifier.weight(1f), onClick = onEdit)
            if (onDelete != null && cls.status == ClassStatus.DRAFT) StudioAction(Icons.Rounded.DeleteOutline, "Hapus", Modifier.weight(1f), danger = true, onClick = onDelete)
        }
    }
}

@Composable
private fun StudioAction(icon: ImageVector, label: String, modifier: Modifier, primary: Boolean = false, danger: Boolean = false, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = MaterialTheme.shapes.medium,
        color = when { primary -> cs.primary; danger -> cs.errorContainer; else -> cs.primaryContainer },
        contentColor = when { primary -> cs.onPrimary; danger -> cs.onErrorContainer; else -> cs.onPrimaryContainer },
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
