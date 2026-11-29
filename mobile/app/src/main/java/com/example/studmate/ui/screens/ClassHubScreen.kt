package com.example.studmate.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.studmate.data.local.ClassEntity
import com.example.studmate.data.local.MaterialEntity
import com.example.studmate.data.local.SessionEntity
import com.example.studmate.data.repo.PostItem
import com.example.studmate.domain.ClassFormat
import com.example.studmate.domain.MaterialType
import com.example.studmate.ui.components.Avatar
import com.example.studmate.ui.components.ButtonKind
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.FeedbackBanner
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillTone
import com.example.studmate.ui.components.ProgressBar
import com.example.studmate.ui.components.ScreenHeader
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.SmTextField
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.ClassHubViewModel
import com.example.studmate.util.NativeIntents
import com.example.studmate.util.QrUtils
import com.example.studmate.util.formatDate
import com.example.studmate.util.formatDayTime
import com.example.studmate.util.relativeTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassHubScreen(
    viewModel: ClassHubViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val summary by viewModel.summary.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val enrollment by viewModel.enrollment.collectAsState()
    val attendance by viewModel.attendance.collectAsState()
    val materials by viewModel.materials.collectAsState()
    val announcements by viewModel.announcements.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val eligibility by viewModel.certEligibility.collectAsState()
    val ui by viewModel.uiState.collectAsState()

    var tab by remember { mutableIntStateOf(0) }
    var showTicket by remember { mutableStateOf(false) }
    var certCelebration by remember { mutableStateOf(false) }

    LaunchedEffect(ui.certPdfFile) {
        val file = ui.certPdfFile ?: return@LaunchedEffect
        certCelebration = true
        NativeIntents.shareFile(context, file, "application/pdf", "Sertifikat StudMate: ${summary?.cls?.title.orEmpty()}")
    }

    val cls = summary?.cls
    val now = System.currentTimeMillis()
    val next = sessions.filter { !it.isDone && it.startAt + it.durationMinutes * 60_000L > now }.minByOrNull { it.startAt }
    val attendedIds = attendance.map { it.sessionId }.toSet()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(cls?.title ?: "Class Hub", onBack, subtitle = summary?.organizer?.displayOrganizerName?.let { "bersama $it" })
        FeedbackBanner(ui.error ?: ui.successMessage, ui.error != null, viewModel::clearMessages, Modifier.padding(horizontal = Space.screen))

        if (cls == null) {
            EmptyState("📭", "Kelas tidak ditemukan", "Tarik untuk memuat ulang dari server.")
            return@Column
        }

        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = Space.xl)) {
            item { NextSessionCard(cls, next, sessions.isNotEmpty(), onTicket = { showTicket = true }) }

            item {
                val total = sessions.size
                val pct = if (total == 0) 0 else attendance.size * 100 / total
                SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.s)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Caption("Kehadiranmu")
                            Text("${attendance.size}/$total sesi", style = MaterialTheme.typography.headlineSmall.merge(Numeric))
                        }
                        Text("$pct%", style = MaterialTheme.typography.titleLarge.merge(Numeric),
                            color = if (pct >= cls.minAttendancePercent) StudMate.colors.success else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(Space.s))
                    ProgressBar(if (total == 0) 0f else attendance.size / total.toFloat(),
                        color = if (pct >= cls.minAttendancePercent) StudMate.colors.success else MaterialTheme.colorScheme.primary)
                    if (cls.hasCertificate) {
                        Spacer(Modifier.height(Space.xs))
                        Caption("Minimal ${cls.minAttendancePercent}% untuk sertifikat")
                    }
                    Spacer(Modifier.height(Space.m))
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                        sessions.forEach { s ->
                            val attended = s.id in attendedIds
                            Box(
                                Modifier.weight(1f).height(8.dp).clip(CircleShape).background(
                                    when {
                                        attended -> StudMate.colors.success
                                        s.isDone -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                            )
                        }
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = Space.screen, vertical = Space.m)) {
                    Segmented(listOf("Materi", "Info", "Diskusi", "Sertifikat"), tab) { tab = it }
                }
            }

            when (tab) {
                0 -> if (materials.isEmpty()) item { EmptyState("📚", "Belum ada materi", "Tutor akan mengunggah slide, PDF, atau rekaman di sini.") }
                else items(materials, key = { it.id }) { MaterialRow(it) { NativeIntents.openUrl(context, it.uri) } }

                1 -> if (announcements.isEmpty()) item { EmptyState("📢", "Belum ada pengumuman", "Info ruangan, perubahan jadwal, dan kabar kelas akan muncul di sini.") }
                else items(announcements, key = { it.id }) { a ->
                    SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.xs), elevated = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Campaign, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(Space.s))
                            Text(a.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Caption(relativeTime(a.createdAt))
                        }
                        Spacer(Modifier.height(Space.xs))
                        Text(a.message, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                2 -> item { DiscussionSection(posts, onSend = { content, parent -> viewModel.addPost(content, parent) }) }

                else -> item {
                    CertificateSection(
                        cls = cls,
                        certificateId = enrollment?.certificateId,
                        issuedAt = enrollment?.certificateIssuedAt,
                        eligible = eligibility?.eligible == true,
                        reason = eligibility?.reason,
                        claiming = ui.isClaimingCert,
                        onClaim = { viewModel.claimCertificate(context) },
                        onLinkedIn = {
                            val id = enrollment?.certificateId ?: return@CertificateSection
                            NativeIntents.openUrl(context, NativeIntents.linkedInCertificateUrl(cls.title, id, enrollment?.certificateIssuedAt ?: now))
                        },
                        canReview = attendance.isNotEmpty(),
                        onReview = viewModel::submitReview,
                    )
                }
            }
        }
    }

    if (showTicket) {
        ModalBottomSheet(onDismissRequest = { showTicket = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(Space.screen), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Tiket presensi", style = MaterialTheme.typography.headlineSmall)
                Caption("Tunjukkan ke tutor saat masuk kelas", Modifier.padding(top = Space.xxs))
                Spacer(Modifier.height(Space.l))
                val code = enrollment?.ticketCode.orEmpty()
                val bitmap = remember(code) { QrUtils.bitmap(QrUtils.ticketPayload(code), 640) }
                Box(Modifier.clip(MaterialTheme.shapes.large).background(Color.White).padding(Space.m)) {
                    Image(bitmap.asImageBitmap(), "QR tiket $code", Modifier.size(240.dp))
                }
                Spacer(Modifier.height(Space.m))
                Text(code, style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace))
                Caption("Naikkan kecerahan layar agar mudah dipindai", Modifier.padding(top = Space.xxs))
                Spacer(Modifier.height(Space.l))
                SmButton("Selesai", { showTicket = false }, Modifier.fillMaxWidth(), kind = ButtonKind.Secondary)
            }
        }
    }

    if (certCelebration) {
        SuccessSheet(
            title = "Selamat, kamu lulus! 🎓",
            body = "E-Sertifikat ${cls?.title.orEmpty()} sudah terbit. Pamerkan di LinkedIn biar dilirik recruiter.",
            cta = "Tambahkan ke LinkedIn",
            onCta = {
                certCelebration = false
                val id = enrollment?.certificateId
                if (cls != null && id != null) NativeIntents.openUrl(context, NativeIntents.linkedInCertificateUrl(cls.title, id, enrollment?.certificateIssuedAt ?: now))
            },
            onDismiss = { certCelebration = false },
        )
    }
}

@Composable
private fun NextSessionCard(cls: ClassEntity, next: SessionEntity?, hasSessions: Boolean, onTicket: () -> Unit) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    Surface(
        Modifier.padding(horizontal = Space.screen, vertical = Space.s).fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = cs.primary,
        contentColor = cs.onPrimary,
    ) {
        Column(Modifier.padding(Space.l)) {
            if (next == null) {
                Text(if (hasSessions) "Semua sesi selesai 🎉" else "Jadwal segera diumumkan", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(Space.xs))
                Text(
                    if (hasSessions) "Kerja bagus! Cek tab Sertifikat untuk klaim e-sertifikatmu." else "Tutor belum menambahkan jadwal pertemuan.",
                    style = MaterialTheme.typography.bodyMedium, color = cs.onPrimary.copy(alpha = 0.8f),
                )
                return@Column
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SESI ${next.orderIndex} · ${relativeTime(next.startAt).uppercase()}", style = MaterialTheme.typography.labelMedium, color = cs.onPrimary.copy(alpha = 0.72f), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(Space.xs))
            Text(next.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(Space.xxs))
            Text(formatDayTime(next.startAt), style = MaterialTheme.typography.bodyMedium, color = cs.onPrimary.copy(alpha = 0.8f))
            if (cls.location.isNotBlank()) Text(cls.location, style = MaterialTheme.typography.bodySmall, color = cs.onPrimary.copy(alpha = 0.72f))
            Spacer(Modifier.height(Space.m))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                val online = cls.format != ClassFormat.OFFLINE && cls.meetingLink.isNotBlank()
                HeroAction(if (online) Icons.Rounded.Videocam else Icons.Rounded.Map, if (online) "Gabung" else "Peta", Modifier.weight(1f)) {
                    if (online) NativeIntents.openUrl(context, cls.meetingLink) else NativeIntents.openMaps(context, cls.location.ifBlank { cls.university })
                }
                HeroAction(Icons.Rounded.CalendarMonth, "Kalender", Modifier.weight(1f)) { NativeIntents.addToCalendar(context, cls, next) }
                HeroAction(Icons.Rounded.QrCode2, "Tiket QR", Modifier.weight(1f), primary = true, onClick = onTicket)
            }
        }
    }
}

@Composable
private fun HeroAction(icon: ImageVector, label: String, modifier: Modifier = Modifier, primary: Boolean = false, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = MaterialTheme.shapes.medium,
        color = if (primary) cs.surface else cs.onPrimary.copy(alpha = 0.14f),
        contentColor = if (primary) cs.primary else cs.onPrimary,
    ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun MaterialRow(m: MaterialEntity, onOpen: () -> Unit) {
    val icon = when (m.type) {
        MaterialType.SLIDE -> Icons.Rounded.Slideshow
        MaterialType.PDF -> Icons.Rounded.PictureAsPdf
        MaterialType.RECORDING -> Icons.Rounded.OndemandVideo
        MaterialType.LINK -> Icons.Rounded.Link
    }
    SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.xxs), onClick = onOpen, elevated = false, contentPadding = PaddingValues(Space.s)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(Space.s))
            Column(Modifier.weight(1f)) {
                Text(m.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Caption("${m.type.label} · ${relativeTime(m.createdAt)}")
            }
            Icon(Icons.Rounded.Description, "Buka", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DiscussionSection(posts: List<PostItem>, onSend: (String, String?) -> Unit) {
    var draft by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<PostItem?>(null) }
    val roots = posts.filter { it.post.parentId == null }
    val replies = posts.filter { it.post.parentId != null }.groupBy { it.post.parentId }

    Column(Modifier.padding(horizontal = Space.screen).imePadding()) {
        SmCard(elevated = false) {
            if (replyTo != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Caption("Membalas ${replyTo?.user?.name ?: "peserta"}", Modifier.weight(1f))
                    IconButton({ replyTo = null }) { Icon(Icons.Rounded.Close, "Batal balas", Modifier.size(18.dp)) }
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                SmTextField(draft, { draft = it }, if (replyTo == null) "Tanya tutor atau teman sekelas" else "Balasanmu",
                    Modifier.weight(1f), placeholder = "Tulis di sini…", singleLine = false)
                Spacer(Modifier.width(Space.xs))
                Surface(
                    onClick = { if (draft.isNotBlank()) { onSend(draft, replyTo?.post?.id); draft = ""; replyTo = null } },
                    shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp),
                ) { Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.Send, "Kirim", tint = MaterialTheme.colorScheme.onPrimary) } }
            }
        }
        Spacer(Modifier.height(Space.m))
        if (roots.isEmpty()) {
            EmptyState("💬", "Mulai diskusi pertama", "Tanyakan materi yang belum jelas. Tutor dapat notifikasi setiap ada pertanyaan baru.")
        }
        roots.reversed().forEach { root ->
            PostBubble(root) { replyTo = root }
            replies[root.post.id].orEmpty().forEach { r -> PostBubble(r, Modifier.padding(start = Space.xl)) {} }
            Spacer(Modifier.height(Space.s))
        }
    }
}

@Composable
private fun PostBubble(item: PostItem, modifier: Modifier = Modifier, onReply: () -> Unit) {
    Row(modifier.fillMaxWidth().padding(vertical = Space.xxs)) {
        Avatar(item.user?.name ?: "Peserta", item.user?.avatarUri, 36.dp)
        Spacer(Modifier.width(Space.s))
        Column(Modifier.weight(1f)) {
            Column(
                Modifier.clip(MaterialTheme.shapes.medium)
                    .background(if (item.isOrganizer) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                    .padding(Space.s),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.user?.name ?: "Peserta", style = MaterialTheme.typography.labelLarge)
                    if (item.isOrganizer) { Spacer(Modifier.width(Space.xs)); Pill("Tutor", tone = PillTone.Accent) }
                }
                Spacer(Modifier.height(Space.xxs))
                Text(item.post.content, style = MaterialTheme.typography.bodyMedium)
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = Space.xs, top = Space.xxs)) {
                Caption(relativeTime(item.post.createdAt))
                if (item.post.parentId == null) {
                    Spacer(Modifier.width(Space.s))
                    Row(
                        Modifier.clip(CircleShape).clickable(onClick = onReply).padding(horizontal = Space.xs, vertical = Space.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Reply, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(Space.xxs))
                        Text("Balas", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun CertificateSection(
    cls: ClassEntity,
    certificateId: String?,
    issuedAt: Long?,
    eligible: Boolean,
    reason: String?,
    claiming: Boolean,
    onClaim: () -> Unit,
    onLinkedIn: () -> Unit,
    canReview: Boolean,
    onReview: (Int, String) -> Unit,
) {
    Column(Modifier.padding(horizontal = Space.screen)) {
        SmCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(MaterialTheme.shapes.medium).background(StudMate.colors.warningContainer), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.WorkspacePremium, null, tint = StudMate.colors.warning)
                }
                Spacer(Modifier.width(Space.s))
                Column(Modifier.weight(1f)) {
                    Text("E-Sertifikat kelulusan", style = MaterialTheme.typography.titleMedium)
                    Caption(if (cls.hasCertificate) "Terbit otomatis setelah syarat terpenuhi" else "Kelas ini tidak menyediakan sertifikat")
                }
            }
            Spacer(Modifier.height(Space.m))
            when {
                certificateId != null -> {
                    if (issuedAt != null) Caption("Terbit ${formatDate(issuedAt)}")
                    Text(certificateId, style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace))
                    Spacer(Modifier.height(Space.m))
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                        SmButton("Unduh PDF", onClaim, Modifier.weight(1f), kind = ButtonKind.Secondary, loading = claiming)
                        SmButton("LinkedIn", onLinkedIn, Modifier.weight(1f))
                    }
                }
                cls.hasCertificate -> {
                    Text(reason ?: "Memeriksa syarat…", style = MaterialTheme.typography.bodyMedium,
                        color = if (eligible) StudMate.colors.success else MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(Space.m))
                    SmButton("Klaim e-sertifikat", onClaim, Modifier.fillMaxWidth(), enabled = eligible, loading = claiming)
                }
            }
        }

        Spacer(Modifier.height(Space.l))
        Text("Ulasan kelas", style = MaterialTheme.typography.titleLarge)
        Caption("Hanya peserta yang sudah hadir yang bisa menulis ulasan.")
        Spacer(Modifier.height(Space.s))
        if (!canReview) {
            EmptyState("⭐", "Hadiri satu sesi dulu", "Setelah presensimu tercatat, kamu bisa memberi ulasan untuk tutor.")
        } else {
            var rating by remember { mutableIntStateOf(0) }
            var comment by remember { mutableStateOf("") }
            SmCard(elevated = false) {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.xs), modifier = Modifier.fillMaxWidth()) {
                    (1..5).forEach { i ->
                        IconButton({ rating = i }, Modifier.size(48.dp)) {
                            Icon(if (i <= rating) Icons.Rounded.Star else Icons.Rounded.StarOutline, "$i bintang",
                                tint = if (i <= rating) StudMate.colors.warning else MaterialTheme.colorScheme.outline, modifier = Modifier.size(36.dp))
                        }
                    }
                }
                Spacer(Modifier.height(Space.s))
                SmTextField(comment, { comment = it }, "Ceritakan pengalamanmu", placeholder = "Apa yang paling membantu?", singleLine = false, minLines = 3)
                Spacer(Modifier.height(Space.m))
                SmButton("Kirim ulasan", { onReview(rating, comment); comment = "" }, Modifier.fillMaxWidth(), enabled = rating > 0)
            }
        }
    }
}
