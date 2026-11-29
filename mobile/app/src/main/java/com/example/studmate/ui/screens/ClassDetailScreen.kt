package com.example.studmate.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.studmate.data.local.ClassEntity
import com.example.studmate.data.local.SessionEntity
import com.example.studmate.data.local.UserEntity
import com.example.studmate.data.repo.ReviewItem
import com.example.studmate.domain.ClassFormat
import com.example.studmate.domain.ClassStatus
import com.example.studmate.domain.EnrollmentStatus
import com.example.studmate.domain.PaymentMethod
import com.example.studmate.ui.components.AcademicGradeBadge
import com.example.studmate.ui.components.Avatar
import com.example.studmate.ui.components.Banner
import com.example.studmate.ui.components.BannerTone
import com.example.studmate.ui.components.ButtonKind
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.Celebration
import com.example.studmate.ui.components.EarlyBirdBadge
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.EscrowBadge
import com.example.studmate.ui.components.FormatChip
import com.example.studmate.ui.components.InfoRow
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillRaw
import com.example.studmate.ui.components.ProgressBar
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.SmIconButton
import com.example.studmate.ui.components.SmInset
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.StatTile
import com.example.studmate.ui.components.VerifiedCampusBadge
import com.example.studmate.ui.components.emoji
import com.example.studmate.ui.components.shortLabel
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.ClassDetailViewModel
import com.example.studmate.util.NativeIntents
import com.example.studmate.util.durationLabel
import com.example.studmate.util.formatDayTime
import com.example.studmate.util.formatShortDate
import com.example.studmate.util.priceLabel
import com.example.studmate.util.relativeTime
import com.example.studmate.util.rupiah
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ClassDetailScreen(
    viewModel: ClassDetailViewModel,
    onBack: () -> Unit,
    onOpenHub: (String) -> Unit,
    onOpenMentor: (String) -> Unit,
) {
    val context = LocalContext.current
    val summary by viewModel.summary.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val reviews by viewModel.reviews.collectAsState()
    val enrollment by viewModel.enrollment.collectAsState()
    val ui by viewModel.uiState.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    var tab by remember { mutableIntStateOf(0) }
    var showPayment by remember { mutableStateOf(false) }

    LaunchedEffect(ui.pendingEnrollment) { if (ui.pendingEnrollment != null) showPayment = true }

    val s = summary
    if (s == null) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            com.example.studmate.ui.components.ScreenHeader("Detail kelas", onBack)
            EmptyState("📭", "Kelas tidak ditemukan", "Kelas ini mungkin sudah dihapus atau belum dipublikasikan.", action = "Kembali", onAction = onBack)
        }
        return
    }
    val cls = s.cls
    val now = System.currentTimeMillis()
    val price = cls.priceAt(now)
    val tone = StudMate.colors.tone(cls.category)
    val isOwner = user?.id == cls.organizerId
    val joined = enrollment?.status == EnrollmentStatus.ACTIVE || enrollment?.status == EnrollmentStatus.COMPLETED
    val pending = enrollment?.status == EnrollmentStatus.PENDING_PAYMENT

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 120.dp)) {
            item {
                Box(Modifier.fillMaxWidth().height(232.dp).background(tone.container)) {
                    if (!cls.coverUri.isNullOrBlank() && cls.coverUri.startsWith("http")) {
                        AsyncImage(cls.coverUri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Text(cls.category.emoji, style = MaterialTheme.typography.displayLarge, modifier = Modifier.align(Alignment.Center).padding(top = Space.l))
                    }
                    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(Space.m)) {
                        SmIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", onBack)
                        Spacer(Modifier.weight(1f))
                        SmIconButton(Icons.Rounded.Share, "Bagikan kelas", { viewModel.sharePromoCard(context) })
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = Space.screen, vertical = Space.l)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                        PillRaw("${cls.category.emoji} ${cls.category.shortLabel}", tone.container, tone.content)
                        FormatChip(cls.format)
                        Pill(cls.programType.label)
                        if (cls.isEarlyBird(now)) EarlyBirdBadge()
                    }
                    Spacer(Modifier.height(Space.m))
                    Text(cls.title, style = MaterialTheme.typography.displaySmall)
                    if (cls.topicSummary.isNotBlank()) {
                        Spacer(Modifier.height(Space.xs))
                        Text(cls.topicSummary, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (s.reviewCount > 0) {
                        Spacer(Modifier.height(Space.s))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, null, tint = StudMate.colors.warning, modifier = Modifier.size(20.dp))
                            Text(String.format(Locale.US, " %.1f", s.rating), style = MaterialTheme.typography.titleMedium.merge(Numeric))
                            Caption("  ·  ${s.reviewCount} ulasan  ·  ${s.enrolled} peserta")
                        }
                    }
                }
            }

            item {
                OrganizerRow(s.organizer, cls) { s.organizer?.id?.let(onOpenMentor) }
            }

            item {
                SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.m)) {
                    Row {
                        StatTile(if (cls.startAt > 0) formatShortDate(cls.startAt) else "Fleksibel", "Mulai", Modifier.weight(1f), icon = Icons.Rounded.CalendarMonth)
                        StatTile("${s.sessionCount}×", durationLabel(s.totalMinutes), Modifier.weight(1f), icon = Icons.Rounded.Schedule)
                        StatTile("${s.remaining}", "kursi tersisa", Modifier.weight(1f), icon = Icons.Rounded.EventSeat,
                            valueColor = if (s.remaining in 0..4) StudMate.colors.warning else MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.height(Space.m))
                    ProgressBar(if (cls.quota > 0) s.enrolled.toFloat() / cls.quota else 0f)
                    Spacer(Modifier.height(Space.xs))
                    Caption("${s.enrolled} dari ${cls.quota} kursi terisi")
                    HorizontalDivider(Modifier.padding(vertical = Space.m), color = MaterialTheme.colorScheme.outlineVariant)
                    InfoRow(
                        if (cls.format == ClassFormat.ONLINE) Icons.Rounded.QrCode2 else Icons.Rounded.LocationOn,
                        if (cls.format == ClassFormat.ONLINE) "Online" else "Lokasi",
                        cls.location.ifBlank { cls.university },
                        onClick = if (cls.format != ClassFormat.ONLINE && cls.location.isNotBlank()) ({ NativeIntents.openMaps(context, cls.location) }) else null,
                    )
                    if (cls.hasCertificate) {
                        InfoRow(Icons.Rounded.WorkspacePremium, "Sertifikat resmi", "Hadir minimal ${cls.minAttendancePercent}% sesi")
                    }
                    InfoRow(Icons.Rounded.Shield, "Pembayaran escrow", "Dana diteruskan ke tutor setelah kelas berjalan")
                }
            }

            item {
                Column(Modifier.padding(horizontal = Space.screen)) {
                    Segmented(listOf("Silabus", "Tentang", "Ulasan (${reviews.size})"), tab) { tab = it }
                    Spacer(Modifier.height(Space.m))
                }
            }

            when (tab) {
                0 -> if (sessions.isEmpty()) {
                    item { EmptyState("🗓️", "Silabus belum tersedia", "Tutor akan menambahkan jadwal pertemuan segera.") }
                } else {
                    items(sessions, key = { it.id }) { session ->
                        SessionTimelineRow(session, isLast = session == sessions.last())
                    }
                }
                1 -> item { AboutSection(cls) }
                else -> if (reviews.isEmpty()) {
                    item { EmptyState("💬", "Belum ada ulasan", "Ulasan hanya bisa ditulis oleh peserta yang sudah hadir, jadi semuanya asli.") }
                } else {
                    item { RatingSummary(s.rating, reviews) }
                    items(reviews, key = { it.review.id }) { ReviewRow(it) }
                }
            }
        }

        // ---- Sticky action bar (thumb zone) ----
        Surface(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 16.dp,
        ) {
            Column(Modifier.navigationBarsPadding().padding(horizontal = Space.screen, vertical = Space.s)) {
                ui.error?.let { Banner(it, tone = BannerTone.Error, action = "Tutup", onAction = viewModel::clearMessages); Spacer(Modifier.height(Space.xs)) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            priceLabel(price),
                            style = MaterialTheme.typography.headlineSmall.merge(Numeric),
                            color = if (price <= 0) StudMate.colors.success else MaterialTheme.colorScheme.onSurface,
                        )
                        if (cls.isEarlyBird(now)) {
                            Text(rupiah(cls.price), style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else Caption(if (price <= 0) "Tanpa biaya" else "untuk ${s.sessionCount} sesi")
                    }
                    val (label, action, enabled) = when {
                        isOwner -> Cta("Kelas milikmu", {}, false)
                        joined -> Cta("Buka Class Hub", { onOpenHub(cls.id) }, true)
                        pending -> Cta("Selesaikan bayar", { showPayment = true }, true)
                        cls.status != ClassStatus.PUBLISHED -> Cta("Pendaftaran ditutup", {}, false)
                        s.isFull -> Cta("Kursi penuh", {}, false)
                        else -> Cta(if (price <= 0) "Daftar gratis" else "Daftar sekarang", { viewModel.enroll(); Unit }, true)
                    }
                    SmButton(label, action, Modifier.width(196.dp), enabled = enabled, loading = ui.isEnrolling && !showPayment)
                }
            }
        }
    }

    if (showPayment) {
        val e = ui.pendingEnrollment ?: enrollment
        PaymentSheet(
            cls = cls,
            amount = e?.amount ?: price,
            user = user,
            loading = ui.isEnrolling,
            onDismiss = { showPayment = false },
            onPay = { viewModel.pay(it) },
        )
    }
    ui.successMessage?.let { msg ->
        LaunchedEffect(msg) { showPayment = false }
        SuccessSheet(
            title = if (price > 0) "Pembayaran berhasil!" else "Kamu terdaftar! 🎉",
            body = msg,
            cta = "Buka Class Hub",
            onCta = { viewModel.clearMessages(); onOpenHub(cls.id) },
            onDismiss = viewModel::clearMessages,
        )
    }
}

private data class Cta(val label: String, val action: () -> Unit, val enabled: Boolean)

@Composable
private fun OrganizerRow(organizer: UserEntity?, cls: ClassEntity, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.padding(horizontal = Space.screen).fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.padding(Space.m), verticalAlignment = Alignment.CenterVertically) {
            Avatar(organizer?.displayOrganizerName ?: "Tutor", organizer?.avatarUri, 48.dp)
            Spacer(Modifier.width(Space.s))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(organizer?.displayOrganizerName ?: "Peer Tutor", style = MaterialTheme.typography.titleMedium)
                    if (organizer?.isVerified == true) { Spacer(Modifier.width(Space.xxs)); VerifiedCampusBadge(compact = true) }
                }
                Caption("${organizer?.academicRole ?: "Tutor"} · ${organizer?.university?.ifBlank { null } ?: cls.university}", maxLines = 1)
                Spacer(Modifier.height(Space.xxs))
                AcademicGradeBadge(cls.courseGrade)
            }
            Icon(Icons.Rounded.ChevronRight, "Lihat profil tutor", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Visual timeline instead of a text list of dates. */
@Composable
private fun SessionTimelineRow(session: SessionEntity, isLast: Boolean) {
    val done = session.isDone
    Row(Modifier.padding(horizontal = Space.screen).fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(32.dp).clip(CircleShape)
                    .background(if (done) StudMate.colors.success else MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (done) Icon(Icons.Rounded.Check, "Selesai", tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(18.dp))
                else Text("${session.orderIndex}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            if (!isLast) Box(Modifier.width(2.dp).height(64.dp).background(MaterialTheme.colorScheme.outlineVariant))
        }
        Spacer(Modifier.width(Space.m))
        Column(Modifier.weight(1f).padding(bottom = Space.m)) {
            Text(session.title, style = MaterialTheme.typography.titleMedium)
            Caption("${formatDayTime(session.startAt)} · ${durationLabel(session.durationMinutes)}")
            if (session.description.isNotBlank()) {
                Spacer(Modifier.height(Space.xxs))
                Text(session.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutSection(cls: ClassEntity) {
    Column(Modifier.padding(horizontal = Space.screen)) {
        Text(cls.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
        if (cls.benefits.isNotEmpty()) {
            Spacer(Modifier.height(Space.l))
            Text("Yang kamu dapatkan", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(Space.s))
            cls.benefits.forEach { b ->
                Row(Modifier.padding(vertical = Space.xxs), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(StudMate.colors.successContainer), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Check, null, tint = StudMate.colors.success, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(Space.s))
                    Text(b, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        if (cls.tags.isNotEmpty()) {
            Spacer(Modifier.height(Space.l))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                cls.tags.forEach { Pill("#$it") }
            }
        }
    }
}

@Composable
private fun RatingSummary(rating: Double, reviews: List<ReviewItem>) {
    SmCard(Modifier.padding(horizontal = Space.screen).padding(bottom = Space.m)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(88.dp)) {
                Text(String.format(Locale.US, "%.1f", rating), style = MaterialTheme.typography.displaySmall.merge(Numeric))
                Caption("${reviews.size} ulasan")
            }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                (5 downTo 1).forEach { star ->
                    val count = reviews.count { it.review.rating == star }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Caption("$star", Modifier.width(12.dp))
                        Spacer(Modifier.width(Space.xs))
                        ProgressBar(if (reviews.isEmpty()) 0f else count.toFloat() / reviews.size, Modifier.weight(1f), color = StudMate.colors.warning)
                    }
                    Spacer(Modifier.height(Space.xxs))
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(item: ReviewItem) {
    Column(Modifier.padding(horizontal = Space.screen, vertical = Space.s)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(item.user?.name ?: "Peserta", item.user?.avatarUri, 36.dp)
            Spacer(Modifier.width(Space.s))
            Column(Modifier.weight(1f)) {
                Text(item.user?.name ?: "Peserta", style = MaterialTheme.typography.titleMedium)
                Caption(relativeTime(item.review.createdAt))
            }
            Row { repeat(5) { i -> Icon(Icons.Rounded.Star, null, Modifier.size(16.dp), tint = if (i < item.review.rating) StudMate.colors.warning else MaterialTheme.colorScheme.outlineVariant) } }
        }
        if (item.review.comment.isNotBlank()) {
            Spacer(Modifier.height(Space.xs))
            Text(item.review.comment, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
        }
        Spacer(Modifier.height(Space.s))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

private fun PaymentMethod.icon(): ImageVector = when (this) {
    PaymentMethod.QRIS -> Icons.Rounded.QrCode2
    PaymentMethod.GOPAY, PaymentMethod.DANA, PaymentMethod.SHOPEEPAY -> Icons.Rounded.Wallet
    else -> Icons.Rounded.AccountBalance
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentSheet(
    cls: ClassEntity,
    amount: Long,
    user: UserEntity?,
    loading: Boolean,
    onDismiss: () -> Unit,
    onPay: (PaymentMethod) -> Unit,
) {
    var method by remember { mutableStateOf(PaymentMethod.QRIS) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding().padding(horizontal = Space.screen)) {
            Text("Checkout", style = MaterialTheme.typography.headlineSmall)
            Caption("Data pendaftar terisi otomatis dari profilmu")
            Spacer(Modifier.height(Space.m))
            SmInset {
                Text(cls.title, style = MaterialTheme.typography.titleMedium)
                Caption("${user?.name ?: "-"} · ${user?.email ?: "-"}")
                Caption(user?.university?.ifBlank { null } ?: cls.university)
            }
            Spacer(Modifier.height(Space.l))
            Text("Metode pembayaran", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.s))
            PaymentMethod.entries.forEach { m ->
                val selected = m == method
                Surface(
                    onClick = { method = m },
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().padding(vertical = Space.xxs),
                ) {
                    Row(Modifier.padding(horizontal = Space.m, vertical = Space.s), verticalAlignment = Alignment.CenterVertically) {
                        Icon(m.icon(), null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(Space.s))
                        Text(m.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (selected) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(Modifier.height(Space.m))
            Row(verticalAlignment = Alignment.CenterVertically) {
                EscrowBadge()
                Spacer(Modifier.width(Space.xs))
                Caption("Uang kembali penuh jika kamu batal sebelum kelas dimulai.", Modifier.weight(1f))
            }
            Spacer(Modifier.height(Space.m))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Total", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(priceLabel(amount), style = MaterialTheme.typography.headlineSmall.merge(Numeric))
            }
            Spacer(Modifier.height(Space.m))
            SmButton("Bayar ${priceLabel(amount)}", { onPay(method) }, Modifier.fillMaxWidth(), loading = loading)
            Caption("Mode simulasi: tidak ada saldo yang benar-benar terpotong.", Modifier.fillMaxWidth().padding(vertical = Space.s), maxLines = 2)
        }
    }
}

/** End-of-flow moment: celebration + one clear next step. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuccessSheet(title: String, body: String, cta: String, onCta: () -> Unit, onDismiss: () -> Unit, extra: @Composable () -> Unit = {}) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Space.screen, vertical = Space.m),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Celebration()
            Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(Space.xs))
            Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            extra()
            Spacer(Modifier.height(Space.l))
            SmButton(cta, onCta, Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.xs))
            SmButton("Nanti saja", onDismiss, Modifier.fillMaxWidth(), kind = ButtonKind.Ghost)
        }
    }
}
