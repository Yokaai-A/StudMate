package com.example.studmate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studmate.domain.EnrollmentStatus
import com.example.studmate.domain.LearningItem
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.CategoryMark
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillTone
import com.example.studmate.ui.components.ProgressBar
import com.example.studmate.ui.components.SelectChip
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.StatTile
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.LearningTab
import com.example.studmate.ui.viewmodel.MyLearningViewModel
import com.example.studmate.util.DAY
import com.example.studmate.util.formatDayTime
import com.example.studmate.util.relativeTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyLearningScreen(
    viewModel: MyLearningViewModel,
    onOpenHub: (String) -> Unit,
    onExplore: () -> Unit,
    onOpenDetail: (String) -> Unit = onOpenHub,
    syncing: Boolean = false,
    onRefresh: () -> Unit = {},
) {
    val tab by viewModel.selectedTab.collectAsState()
    val items by viewModel.filteredItems.collectAsState()
    val all by viewModel.allLearningItems.collectAsState()

    val now = System.currentTimeMillis()
    val upNext = all.filter { it.nextSessionAt != null && it.enrollment.status == EnrollmentStatus.ACTIVE }.minByOrNull { it.nextSessionAt!! }
    val thisWeek = all.count { (it.nextSessionAt ?: Long.MAX_VALUE) < now + 7 * DAY }
    val certificates = all.count { it.enrollment.certificateId != null }

    PullToRefreshBox(syncing, onRefresh, Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Space.xl)) {
            item {
                Column(Modifier.statusBarsPadding().padding(horizontal = Space.screen, vertical = Space.m)) {
                    Text("Kelasku", style = MaterialTheme.typography.displaySmall)
                    Caption("Jadwal dan progres belajarmu di satu tempat")
                }
            }
            if (all.isNotEmpty()) {
                item {
                    SmCard(Modifier.padding(horizontal = Space.screen)) {
                        Row {
                            StatTile("${all.count { it.enrollment.status == EnrollmentStatus.ACTIVE }}", "kelas aktif", Modifier.weight(1f))
                            StatTile("$thisWeek", "sesi minggu ini", Modifier.weight(1f))
                            StatTile("$certificates", "sertifikat", Modifier.weight(1f), valueColor = if (certificates > 0) StudMate.colors.success else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            upNext?.let { item ->
                item {
                    Spacer(Modifier.height(Space.m))
                    Surface(
                        onClick = { onOpenHub(item.summary.cls.id) },
                        modifier = Modifier.padding(horizontal = Space.screen).fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Row(Modifier.padding(Space.m), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("BERIKUTNYA · ${relativeTime(item.nextSessionAt!!).uppercase()}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f))
                                Spacer(Modifier.height(Space.xxs))
                                Text(item.summary.cls.title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatDayTime(item.nextSessionAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Buka Class Hub")
                        }
                    }
                }
            }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = Space.screen, vertical = Space.m), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                    items(LearningTab.entries) { t -> SelectChip(t.label, tab == t, { viewModel.selectTab(t) }) }
                }
            }
            if (items.isEmpty()) {
                item {
                    EmptyState(
                        if (all.isEmpty()) "🎒" else "🗂️",
                        if (all.isEmpty()) "Belum ada kelas" else "Kosong di tab ini",
                        if (all.isEmpty()) "Cari pendampingan mata kuliah dari kakak tingkat. Daftar cukup satu ketukan." else "Coba lihat tab lain.",
                        action = if (all.isEmpty()) "Jelajahi kelas" else null,
                        onAction = if (all.isEmpty()) onExplore else null,
                    )
                }
            } else {
                items(items, key = { it.enrollment.id }) { item ->
                    LearningCard(
                        item,
                        Modifier.padding(horizontal = Space.screen, vertical = Space.xs),
                        onClick = { if (item.enrollment.status == EnrollmentStatus.PENDING_PAYMENT) onOpenDetail(item.summary.cls.id) else onOpenHub(item.summary.cls.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LearningCard(item: LearningItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val cls = item.summary.cls
    val e = item.enrollment
    val total = item.summary.sessionCount
    SmCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryMark(cls.category)
            Spacer(Modifier.width(Space.s))
            Column(Modifier.weight(1f)) {
                Text(cls.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Caption(item.summary.organizer?.displayOrganizerName ?: "Tutor", maxLines = 1)
            }
            when {
                e.status == EnrollmentStatus.PENDING_PAYMENT -> Pill("Belum bayar", tone = PillTone.Warning)
                e.certificateId != null -> Pill("Lulus 🎓", tone = PillTone.Success)
                e.status == EnrollmentStatus.COMPLETED -> Pill("Selesai", tone = PillTone.Success)
                else -> Pill("Aktif", tone = PillTone.Accent)
            }
        }
        Spacer(Modifier.height(Space.m))
        if (item.nextSessionAt != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(Space.xxs))
                Text(formatDayTime(item.nextSessionAt), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(Space.s))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressBar(if (total == 0) 0f else item.attended / total.toFloat(), Modifier.weight(1f))
            Spacer(Modifier.width(Space.s))
            Caption("${item.attended}/$total hadir")
        }
    }
}
