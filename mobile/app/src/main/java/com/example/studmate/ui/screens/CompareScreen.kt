package com.example.studmate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.studmate.domain.ClassSummary
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.CategoryMark
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillTone
import com.example.studmate.ui.components.ScreenHeader
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.CompareViewModel
import com.example.studmate.util.durationLabel
import com.example.studmate.util.formatShortDate
import com.example.studmate.util.priceLabel
import java.util.Locale

/** Side-by-side comparison. The best value in each row is marked so the decision is obvious. */
@Composable
fun CompareScreen(
    viewModel: CompareViewModel,
    onBack: () -> Unit,
    onSelectClass: (String) -> Unit,
    onRemove: (String) -> Unit = { viewModel.remove(it) },
) {
    val list by viewModel.comparedClasses.collectAsState()
    val now = System.currentTimeMillis()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader("Bandingkan kelas", onBack, subtitle = if (list.isEmpty()) null else "${list.size} dari 3 kelas")
        if (list.size < 2) {
            EmptyState(
                "⚖️", "Tandai minimal 2 kelas",
                "Ketuk ikon ⇄ di kartu kelas pada Beranda untuk membandingkan harga, jadwal, dan rating tutor berdampingan.",
                action = "Ke Beranda", onAction = onBack,
            )
            if (list.size == 1) Caption("1 kelas sudah ditandai: ${list.first().cls.title}", Modifier.padding(horizontal = Space.screen))
            return@Column
        }

        val colWidth: Dp = if (list.size == 2) 168.dp else 148.dp
        val cheapest = list.minOf { it.cls.priceAt(now) }
        val bestRating = list.maxOf { it.rating }
        val soonest = list.filter { it.cls.startAt > now }.minOfOrNull { it.cls.startAt }
        val mostSeats = list.maxOf { it.remaining }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState()).padding(horizontal = Space.screen)) {
            Row {
                LabelCell("")
                list.forEach { s ->
                    SmCard(Modifier.width(colWidth).padding(end = Space.xs)) {
                        Box(Modifier.fillMaxWidth()) {
                            CategoryMark(s.cls.category, size = 40.dp)
                            IconButton({ onRemove(s.cls.id) }, Modifier.align(Alignment.TopEnd).size(32.dp)) { Icon(Icons.Rounded.Close, "Hapus", Modifier.size(18.dp)) }
                        }
                        Spacer(Modifier.height(Space.xs))
                        Text(s.cls.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Caption(s.organizer?.displayOrganizerName ?: "Tutor", maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(Space.m))
            CompareRow("Harga", list, colWidth) { s ->
                val p = s.cls.priceAt(now)
                ValueCell(priceLabel(p), p == cheapest, "Termurah")
            }
            CompareRow("Rating", list, colWidth) { s ->
                if (s.reviewCount == 0) Caption("Belum ada")
                else ValueCell(String.format(Locale.US, "★ %.1f", s.rating), s.rating == bestRating && bestRating > 0, "Terbaik", sub = "${s.reviewCount} ulasan")
            }
            CompareRow("Mulai", list, colWidth) { s ->
                ValueCell(if (s.cls.startAt > 0) formatShortDate(s.cls.startAt) else "Fleksibel", s.cls.startAt == soonest, "Tercepat")
            }
            CompareRow("Durasi", list, colWidth) { s -> ValueCell("${s.sessionCount} sesi", false, sub = durationLabel(s.totalMinutes)) }
            CompareRow("Format", list, colWidth) { s -> Text(s.cls.format.label, style = MaterialTheme.typography.bodyMedium) }
            CompareRow("Kursi", list, colWidth) { s -> ValueCell("${s.remaining} sisa", s.remaining == mostSeats && mostSeats > 0, "Paling lega") }
            CompareRow("Sertifikat", list, colWidth) { s ->
                Text(if (s.cls.hasCertificate) "Ya · min ${s.cls.minAttendancePercent}%" else "Tidak ada", style = MaterialTheme.typography.bodyMedium)
            }
            CompareRow("Nilai tutor", list, colWidth) { s -> Pill("Nilai ${s.cls.courseGrade}", tone = PillTone.Success) }
            CompareRow("Kampus", list, colWidth) { s -> Caption(s.cls.university, maxLines = 2) }
            Spacer(Modifier.height(Space.m))
            Row {
                LabelCell("")
                list.forEach { s -> SmButton("Lihat", { onSelectClass(s.cls.id) }, Modifier.width(colWidth).padding(end = Space.xs), compact = true) }
            }
            Spacer(Modifier.height(Space.xl))
        }
    }
}

@Composable
private fun LabelCell(text: String) {
    Box(Modifier.width(84.dp).padding(end = Space.xs, top = Space.s)) { Caption(text) }
}

@Composable
private fun CompareRow(label: String, list: List<ClassSummary>, colWidth: Dp, cell: @Composable (ClassSummary) -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        LabelCell(label)
        list.forEach { s -> Box(Modifier.width(colWidth).padding(end = Space.xs, top = Space.s, bottom = Space.s)) { cell(s) } }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun ValueCell(value: String, best: Boolean, bestLabel: String = "", sub: String? = null) {
    Column(
        Modifier.clip(MaterialTheme.shapes.small)
            .background(if (best) StudMate.colors.successContainer else androidx.compose.ui.graphics.Color.Transparent)
            .padding(if (best) Space.xs else 0.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium.merge(Numeric), color = if (best) StudMate.colors.success else MaterialTheme.colorScheme.onSurface)
        if (sub != null) Caption(sub)
        if (best && bestLabel.isNotEmpty()) Text(bestLabel, style = MaterialTheme.typography.labelMedium, color = StudMate.colors.success)
    }
}
