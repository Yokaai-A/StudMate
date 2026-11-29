package com.example.studmate.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studmate.data.local.SessionEntity
import com.example.studmate.domain.AppConfig
import com.example.studmate.domain.Catalog
import com.example.studmate.domain.Category
import com.example.studmate.domain.ClassFormat
import com.example.studmate.domain.ProgramType
import com.example.studmate.ui.components.Banner
import com.example.studmate.ui.components.BannerTone
import com.example.studmate.ui.components.ButtonKind
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.PickerField
import com.example.studmate.ui.components.ProgressBar
import com.example.studmate.ui.components.ScreenHeader
import com.example.studmate.ui.components.SelectChip
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.SmInset
import com.example.studmate.ui.components.SmTextField
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.emoji
import com.example.studmate.ui.components.shortLabel
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.BuilderUiState
import com.example.studmate.ui.viewmodel.ClassBuilderViewModel
import com.example.studmate.util.DAY
import com.example.studmate.util.durationLabel
import com.example.studmate.util.formatDayTime
import com.example.studmate.util.rupiah
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

private val STEPS = listOf("Mata kuliah", "Format", "Jadwal", "Harga")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClassBuilderScreen(
    viewModel: ClassBuilderViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val st by viewModel.uiState.collectAsState()
    var step by remember { mutableIntStateOf(0) }
    var published by remember { mutableStateOf(false) }
    var showAddSession by remember { mutableStateOf(false) }

    LaunchedEffect(st.savedClassId) { if (st.savedClassId != null && !published) onSaved() }

    fun basic(
        title: String = st.title, topic: String = st.topicSummary, grade: String = st.courseGrade, desc: String = st.description,
        category: Category = st.category, type: ProgramType = st.programType, format: ClassFormat = st.format,
        university: String = st.university, location: String = st.location, link: String = st.meetingLink,
    ) = viewModel.updateBasicInfo(title, topic, grade, desc, category, type, format, university, location, link, st.coverStyle)

    fun ticket(
        free: Boolean = st.isFree, price: Long = st.price, eb: Boolean = st.hasEarlyBird, ebPrice: Long = st.earlyBirdPrice,
        ebDays: Int = st.earlyBirdDays, quota: Int = st.quota, cert: Boolean = st.hasCertificate, min: Int = st.minAttendancePercent,
    ) = viewModel.updateTicketInfo(free, price, eb, ebPrice, ebDays, quota, cert, min)

    val canNext = when (step) {
        0 -> st.title.isNotBlank() && st.titleWarning == null && st.description.isNotBlank()
        1 -> st.university.isNotBlank() && (st.format == ClassFormat.OFFLINE || st.meetingLink.isNotBlank() || st.location.isNotBlank())
        2 -> st.sessions.isNotEmpty()
        else -> st.isFree || st.price > 0
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        ScreenHeader(if (viewModel.editingClassId == null) "Buat kelas" else "Edit kelas", onBack, subtitle = "${step + 1}/4 · ${STEPS[step]}")
        ProgressBar((step + 1) / 4f, Modifier.padding(horizontal = Space.screen))

        AnimatedContent(step, Modifier.weight(1f), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "builder-step") { s ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Space.screen)) {
                when (s) {
                    0 -> {
                        SmTextField(st.title, { basic(title = it) }, "Nama mata kuliah", placeholder = "mis. Struktur Data",
                            isError = st.titleWarning != null, supporting = st.titleWarning ?: "Pakai nama resmi matkul, tanpa kode atau kata promosi")
                        Spacer(Modifier.height(Space.xs))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                            Catalog.standardCourses.take(6).forEach { SelectChip(it, st.title == it, { basic(title = it) }) }
                        }
                        Spacer(Modifier.height(Space.l))
                        SmTextField(st.topicSummary, { basic(topic = it) }, "Fokus topik", placeholder = "mis. Tree, Graph & Big-O")
                        Spacer(Modifier.height(Space.l))
                        Label("Nilai matkul yang kamu raih")
                        Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) { listOf("A", "A-", "B+").forEach { SelectChip(it, st.courseGrade == it, { basic(grade = it) }) } }
                        Spacer(Modifier.height(Space.l))
                        Label("Kategori")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                            Category.entries.forEach { SelectChip(it.shortLabel, st.category == it, { basic(category = it) }, leading = it.emoji) }
                        }
                        Spacer(Modifier.height(Space.l))
                        Label("Jenis program")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                            ProgramType.entries.forEach { SelectChip(it.label, st.programType == it, { basic(type = it) }) }
                        }
                        Spacer(Modifier.height(Space.l))
                        SmTextField(st.description, { basic(desc = it) }, "Deskripsi", placeholder = "Apa yang dipelajari dan untuk siapa kelas ini?", singleLine = false, minLines = 4)
                    }
                    1 -> {
                        Label("Format kelas")
                        Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) { ClassFormat.entries.forEach { SelectChip(it.label, st.format == it, { basic(format = it) }) } }
                        Spacer(Modifier.height(Space.l))
                        PickerField("Kampus", st.university, Catalog.universities, { basic(university = it) })
                        Spacer(Modifier.height(Space.l))
                        if (st.format != ClassFormat.ONLINE) {
                            SmTextField(st.location, { basic(location = it) }, "Lokasi", placeholder = "mis. Lab Komputer Gd. B R.204")
                            Spacer(Modifier.height(Space.m))
                        }
                        if (st.format != ClassFormat.OFFLINE) {
                            SmTextField(st.meetingLink, { basic(link = it) }, "Link meeting", placeholder = "https://meet.google.com/…",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), supporting = "Hanya terlihat oleh peserta terdaftar")
                            if (st.format == ClassFormat.ONLINE) {
                                Spacer(Modifier.height(Space.m))
                                SmTextField(st.location, { basic(location = it) }, "Platform", placeholder = "mis. Google Meet")
                            }
                        }
                        Spacer(Modifier.height(Space.l))
                        BenefitsEditor(st.benefits, viewModel::setBenefits)
                    }
                    2 -> {
                        Text("Jadwal pertemuan", style = MaterialTheme.typography.titleLarge)
                        Caption("Peserta dapat pengingat H-1 dan 15 menit sebelum tiap sesi.")
                        Spacer(Modifier.height(Space.m))
                        st.sessions.sortedBy { it.startAt }.forEachIndexed { i, se ->
                            SessionRow(se, i + 1) { viewModel.removeSession(st.sessions.indexOf(se)) }
                            Spacer(Modifier.height(Space.xs))
                        }
                        Spacer(Modifier.height(Space.xs))
                        SmButton("Tambah sesi", { showAddSession = true }, Modifier.fillMaxWidth(), kind = ButtonKind.Secondary, icon = Icons.Rounded.Add)
                        if (st.sessions.isNotEmpty()) {
                            Spacer(Modifier.height(Space.m))
                            Caption("Total ${st.sessions.size} sesi · ${durationLabel(st.sessions.sumOf { it.durationMinutes })}")
                        }
                    }
                    else -> PricingStep(st, ::ticket)
                }
            }
        }

        st.error?.let { Banner(it, Modifier.padding(horizontal = Space.screen), tone = BannerTone.Error, action = "Tutup", onAction = viewModel::clearError) }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            if (step == 3) {
                SmButton("Simpan draft", { published = false; viewModel.save(publish = false) }, Modifier.weight(1f), kind = ButtonKind.Secondary, enabled = !st.isSaving)
                SmButton("Terbitkan", { published = true; viewModel.save(publish = true) }, Modifier.weight(1.4f), enabled = canNext, loading = st.isSaving && published)
            } else {
                if (step > 0) SmButton("Kembali", { step-- }, Modifier.weight(1f), kind = ButtonKind.Secondary)
                SmButton("Lanjut", { step++ }, Modifier.weight(1.4f), enabled = canNext)
            }
        }
    }

    if (showAddSession) {
        AddSessionSheet(
            nextIndex = st.sessions.size + 1,
            defaultStart = (st.sessions.maxOfOrNull { it.startAt }?.plus(7 * DAY)) ?: (System.currentTimeMillis() + 2 * DAY),
            onDismiss = { showAddSession = false },
            onAdd = { t, d, start, dur -> viewModel.addSession(t, d, start, dur); showAddSession = false },
        )
    }

    if (published && st.savedClassId != null) {
        SuccessSheet(
            title = "Kelasmu tayang! 🚀",
            body = "${st.title} sekarang bisa ditemukan mahasiswa di Beranda. Bagikan ke grup angkatan biar cepat penuh.",
            cta = "Ke Tutor Studio",
            onCta = onSaved,
            onDismiss = onSaved,
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
    Spacer(Modifier.height(Space.xs))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BenefitsEditor(benefits: List<String>, onChange: (List<String>) -> Unit) {
    var draft by remember { mutableStateOf("") }
    Text("Yang didapat peserta", style = MaterialTheme.typography.titleMedium)
    Caption("Contoh: rangkuman PDF, latihan soal, rekaman sesi")
    Spacer(Modifier.height(Space.s))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
        benefits.forEach { b ->
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Row(Modifier.padding(start = Space.s), verticalAlignment = Alignment.CenterVertically) {
                    Text(b, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    IconButton({ onChange(benefits - b) }, Modifier.size(36.dp)) { Icon(Icons.Rounded.Close, "Hapus $b", Modifier.size(16.dp)) }
                }
            }
        }
    }
    Spacer(Modifier.height(Space.s))
    Row(verticalAlignment = Alignment.Bottom) {
        SmTextField(draft, { draft = it }, "Tambah benefit", Modifier.weight(1f), placeholder = "mis. Bank soal UTS")
        Spacer(Modifier.width(Space.xs))
        Surface(
            onClick = { if (draft.isNotBlank()) { onChange(benefits + draft); draft = "" } },
            shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp),
        ) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, "Tambah", tint = MaterialTheme.colorScheme.onPrimary) } }
    }
}

@Composable
private fun SessionRow(se: SessionEntity, number: Int, onRemove: () -> Unit) {
    SmCard(elevated = false, contentPadding = androidx.compose.foundation.layout.PaddingValues(Space.s)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Text("$number", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(Space.s))
            Column(Modifier.weight(1f)) {
                Text(se.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Caption("${formatDayTime(se.startAt)} · ${durationLabel(se.durationMinutes)}", maxLines = 1)
            }
            IconButton(onRemove) { Icon(Icons.Rounded.DeleteOutline, "Hapus sesi", tint = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun PricingStep(st: BuilderUiState, ticket: (Boolean, Long, Boolean, Long, Int, Int, Boolean, Int) -> Unit) {
    fun t(free: Boolean = st.isFree, price: Long = st.price, eb: Boolean = st.hasEarlyBird, ebPrice: Long = st.earlyBirdPrice,
          ebDays: Int = st.earlyBirdDays, quota: Int = st.quota, cert: Boolean = st.hasCertificate, min: Int = st.minAttendancePercent) =
        ticket(free, price, eb, ebPrice, ebDays, quota, cert, min)

    Label("Biaya")
    Segmented(listOf("Berbayar", "Gratis"), if (st.isFree) 1 else 0) { t(free = it == 1, price = if (it == 1) 0 else st.price.coerceAtLeast(20_000)) }
    AnimatedVisibility(!st.isFree) {
        Column {
            Spacer(Modifier.height(Space.m))
            MoneyField("Harga per peserta", st.price) { t(price = it) }
            Spacer(Modifier.height(Space.xs))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                listOf(15_000L, 20_000L, 25_000L, 35_000L, 50_000L).forEach { SelectChip(rupiah(it), st.price == it, { t(price = it) }) }
            }
            val net = st.price * (100 - AppConfig.PLATFORM_FEE_PERCENT) / 100
            Spacer(Modifier.height(Space.s))
            SmInset {
                Row { Caption("Kamu terima per peserta", Modifier.weight(1f)); Text(rupiah(net), style = MaterialTheme.typography.titleMedium.merge(Numeric), color = StudMate.colors.success) }
                Caption("Setelah biaya platform ${AppConfig.PLATFORM_FEE_PERCENT}%. Dana cair setelah sesi terakhir selesai.")
            }
            Spacer(Modifier.height(Space.m))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Harga early bird", style = MaterialTheme.typography.titleMedium)
                    Caption("Diskon untuk pendaftar awal")
                }
                Switch(st.hasEarlyBird, { t(eb = it, ebPrice = if (it && st.earlyBirdPrice == 0L) st.price * 8 / 10 else st.earlyBirdPrice) })
            }
            AnimatedVisibility(st.hasEarlyBird) {
                Column {
                    Spacer(Modifier.height(Space.s))
                    MoneyField("Harga early bird", st.earlyBirdPrice) { t(ebPrice = it) }
                    Spacer(Modifier.height(Space.s))
                    Label("Berlaku selama")
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) { listOf(1, 3, 7).forEach { d -> SelectChip("$d hari", st.earlyBirdDays == d, { t(ebDays = d) }) } }
                }
            }
        }
    }
    Spacer(Modifier.height(Space.l))
    Label("Kuota peserta")
    Stepper(st.quota, 1..200) { t(quota = it) }
    Spacer(Modifier.height(Space.l))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("E-Sertifikat", style = MaterialTheme.typography.titleMedium)
            Caption("Terbit otomatis untuk peserta yang memenuhi kehadiran")
        }
        Switch(st.hasCertificate, { t(cert = it) })
    }
    if (st.hasCertificate) {
        Spacer(Modifier.height(Space.s))
        Label("Minimal kehadiran")
        Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) { listOf(50, 75, 100).forEach { p -> SelectChip("$p%", st.minAttendancePercent == p, { t(min = p) }) } }
    }
}

@Composable
private fun MoneyField(label: String, value: Long, onChange: (Long) -> Unit) {
    SmTextField(
        if (value <= 0) "" else value.toString(), { onChange(it.filter(Char::isDigit).take(9).toLongOrNull() ?: 0) }, label,
        placeholder = "0", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        supporting = if (value > 0) rupiah(value) else null,
    )
}

@Composable
private fun Stepper(value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(onClick = { onChange((value - 5).coerceIn(range)) }, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(48.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Remove, "Kurangi 5") }
        }
        Text("$value", style = MaterialTheme.typography.headlineSmall.merge(Numeric), modifier = Modifier.width(88.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Surface(onClick = { onChange((value + 5).coerceIn(range)) }, shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(48.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, "Tambah 5", tint = MaterialTheme.colorScheme.primary) }
        }
        Spacer(Modifier.width(Space.m))
        Caption("kursi")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSessionSheet(nextIndex: Int, defaultStart: Long, onDismiss: () -> Unit, onAdd: (String, String, Long, Int) -> Unit) {
    val zone = ZoneId.systemDefault()
    var title by remember { mutableStateOf("Pertemuan $nextIndex") }
    var desc by remember { mutableStateOf("") }
    var start by remember { mutableLongStateOf(defaultStart) }
    var duration by remember { mutableIntStateOf(90) }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    val local = Instant.ofEpochMilli(start).atZone(zone)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding().imePadding().padding(horizontal = Space.screen)) {
            Text("Sesi $nextIndex", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(Space.l))
            SmTextField(title, { title = it }, "Judul sesi", placeholder = "mis. Binary Search Tree")
            Spacer(Modifier.height(Space.m))
            SmTextField(desc, { desc = it }, "Ringkasan (opsional)", placeholder = "Apa yang dibahas?", singleLine = false)
            Spacer(Modifier.height(Space.m))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                SmButton(com.example.studmate.util.formatDate(start), { pickDate = true }, Modifier.weight(1.4f), kind = ButtonKind.Secondary, icon = Icons.Rounded.CalendarMonth)
                SmButton(com.example.studmate.util.formatTime(start), { pickTime = true }, Modifier.weight(1f), kind = ButtonKind.Secondary, icon = Icons.Rounded.Schedule)
            }
            Spacer(Modifier.height(Space.m))
            Label("Durasi")
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) { listOf(60, 90, 120, 180).forEach { d -> SelectChip(durationLabel(d), duration == d, { duration = d }) } }
            Spacer(Modifier.height(Space.l))
            SmButton("Tambahkan", { onAdd(title.trim(), desc.trim(), start, duration) }, Modifier.fillMaxWidth(), enabled = title.isNotBlank() && start > System.currentTimeMillis())
            if (start <= System.currentTimeMillis()) Caption("Pilih waktu di masa depan", Modifier.padding(top = Space.xs), color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(Space.l))
        }
    }

    if (pickDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = local.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton({
                    state.selectedDateMillis?.let { ms ->
                        val d = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                        start = d.atTime(local.toLocalTime()).atZone(zone).toInstant().toEpochMilli()
                    }
                    pickDate = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton({ pickDate = false }) { Text("Batal") } },
        ) { DatePicker(state) }
    }
    if (pickTime) {
        val state = rememberTimePickerState(initialHour = local.hour, initialMinute = local.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pickTime = false },
            confirmButton = {
                TextButton({
                    val d: LocalDate = local.toLocalDate()
                    start = d.atTime(LocalTime.of(state.hour, state.minute)).atZone(zone).toInstant().toEpochMilli()
                    pickTime = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton({ pickTime = false }) { Text("Batal") } },
            text = { TimePicker(state) },
        )
    }
}
