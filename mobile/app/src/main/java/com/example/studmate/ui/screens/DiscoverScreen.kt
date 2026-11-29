package com.example.studmate.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studmate.domain.Catalog
import com.example.studmate.domain.Category
import com.example.studmate.domain.ClassFormat
import com.example.studmate.domain.ClassSummary
import com.example.studmate.domain.MentorStats
import com.example.studmate.ui.components.Avatar
import com.example.studmate.ui.components.Banner
import com.example.studmate.ui.components.BannerTone
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.ClassCard
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.FilterBottomSheet
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillTone
import com.example.studmate.ui.components.SectionHeader
import com.example.studmate.ui.components.SelectChip
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.SmIconButton
import com.example.studmate.ui.components.SmTextField
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.VerifiedCampusBadge
import com.example.studmate.ui.components.emoji
import com.example.studmate.ui.components.shortLabel
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.DiscoverViewModel
import com.example.studmate.util.DAY
import com.example.studmate.util.formatDayTime
import com.example.studmate.util.priceLabel
import java.time.LocalTime
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    viewModel: DiscoverViewModel,
    onClassClick: (String) -> Unit,
    onMentorClick: (String) -> Unit,
    onNavigateCompare: () -> Unit,
    onNavigateNotifications: () -> Unit,
    unreadNotifCount: Int = 0,
    syncing: Boolean = false,
    syncError: String? = null,
    onRefresh: () -> Unit = {},
) {
    val user by viewModel.currentUser.collectAsState()
    val radarLocal by viewModel.radarLocal.collectAsState()
    val filter by viewModel.filterState.collectAsState()
    val classes by viewModel.filteredClasses.collectAsState()
    val compareList by viewModel.compareList.collectAsState()
    val mentors by viewModel.risingMentors.collectAsState()
    val forYou by viewModel.forYou.collectAsState()

    var showFilter by remember { mutableStateOf(false) }
    val browsing = filter.query.isBlank() && filter.activeCount == 0
    val today = filter.dateFrom != null

    if (showFilter) {
        FilterBottomSheet(filter, onApply = { viewModel.updateFilter(it); showFilter = false }, onDismiss = { showFilter = false })
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PullToRefreshBox(isRefreshing = syncing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = if (compareList.isNotEmpty()) 112.dp else Space.xl),
            ) {
                item {
                    Row(
                        Modifier.fillMaxWidth().statusBarsPadding().padding(start = Space.screen, end = Space.m, top = Space.m),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Caption(greeting())
                            Text("Hai, ${user?.name?.substringBefore(' ') ?: "Mahasiswa"} 👋", style = MaterialTheme.typography.headlineSmall)
                        }
                        BadgedBox(badge = { if (unreadNotifCount > 0) Badge { Text(unreadNotifCount.coerceAtMost(9).toString()) } }) {
                            SmIconButton(Icons.Rounded.NotificationsNone, "Notifikasi", onNavigateNotifications)
                        }
                    }
                }

                item {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.m),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        SmTextField(
                            filter.query, viewModel::setQuery, "Cari kelas",
                            modifier = Modifier.weight(1f),
                            placeholder = "Mata kuliah, tutor, kampus…",
                            leadingIcon = Icons.Rounded.Search,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            trailing = if (filter.query.isNotEmpty()) ({ IconButton({ viewModel.setQuery("") }) { Icon(Icons.Rounded.Close, "Hapus") } }) else null,
                        )
                        Spacer(Modifier.width(Space.xs))
                        BadgedBox(badge = { if (filter.activeCount > 0) Badge { Text("${filter.activeCount}") } }) {
                            Surface(
                                onClick = { showFilter = true },
                                shape = RoundedCornerShape(16.dp),
                                color = if (filter.activeCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (filter.activeCount > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(56.dp),
                            ) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Tune, "Filter") } }
                        }
                    }
                }

                if (syncError != null && classes.isEmpty()) {
                    item { Banner(syncError, Modifier.padding(horizontal = Space.screen), tone = BannerTone.Offline, action = "Coba lagi", onAction = onRefresh) }
                }

                // Search is never a blank screen: suggest popular courses until the user types.
                if (filter.query.isBlank()) {
                    item {
                        LazyRow(contentPadding = PaddingValues(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                            items(Catalog.standardCourses.take(8)) { course ->
                                SelectChip(course, false, { viewModel.setQuery(course) })
                            }
                        }
                    }
                }

                item {
                    Row(Modifier.padding(horizontal = Space.screen, vertical = Space.m), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                        SelectChip("🏫 Kampusku", radarLocal, { viewModel.setRadarLocal(true) })
                        SelectChip("🇮🇩 Seluruh Indonesia", !radarLocal, { viewModel.setRadarLocal(false) })
                    }
                }

                if (browsing) {
                    item {
                        SectionHeader("Jelajahi kategori", Modifier.padding(horizontal = Space.screen))
                        Spacer(Modifier.height(Space.s))
                        LazyRow(contentPadding = PaddingValues(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                            items(Category.entries) { c -> CategoryTile(c) { viewModel.toggleCategory(c) } }
                        }
                        Spacer(Modifier.height(Space.l))
                    }
                    if (forYou.isNotEmpty()) {
                        item {
                            SectionHeader("Untuk kamu", Modifier.padding(horizontal = Space.screen), subtitle = "Sesuai minat belajarmu")
                            Spacer(Modifier.height(Space.s))
                            LazyRow(contentPadding = PaddingValues(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                items(forYou, key = { it.cls.id }) { CompactClassCard(it) { onClassClick(it.cls.id) } }
                            }
                            Spacer(Modifier.height(Space.l))
                        }
                    }
                    if (mentors.isNotEmpty()) {
                        item {
                            SectionHeader("Tutor naik daun", Modifier.padding(horizontal = Space.screen), subtitle = "Kakak tingkat terverifikasi")
                            Spacer(Modifier.height(Space.s))
                            LazyRow(contentPadding = PaddingValues(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                items(mentors.sortedByDescending { it.score }.take(8), key = { it.user.id }) { MentorCard(it) { onMentorClick(it.user.id) } }
                            }
                            Spacer(Modifier.height(Space.l))
                        }
                    }
                }

                item {
                    SectionHeader(
                        if (browsing) "Semua kelas" else "Hasil pencarian",
                        Modifier.padding(horizontal = Space.screen),
                        subtitle = "${classes.size} kelas ditemukan",
                    )
                    Spacer(Modifier.height(Space.s))
                    LazyRow(contentPadding = PaddingValues(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                        item { SelectChip("Semua", filter.formats.isEmpty() && !today, { viewModel.updateFilter(filter.copy(formats = emptySet(), dateFrom = null, dateTo = null)) }) }
                        item { SelectChip("Online", ClassFormat.ONLINE in filter.formats, { viewModel.toggleFormat(ClassFormat.ONLINE) }) }
                        item { SelectChip("Tatap muka", ClassFormat.OFFLINE in filter.formats, { viewModel.toggleFormat(ClassFormat.OFFLINE) }) }
                        item {
                            SelectChip("Minggu ini", today, {
                                val now = System.currentTimeMillis()
                                viewModel.updateFilter(if (today) filter.copy(dateFrom = null, dateTo = null) else filter.copy(dateFrom = now, dateTo = now + 7 * DAY))
                            })
                        }
                    }
                    Spacer(Modifier.height(Space.m))
                }

                if (classes.isEmpty()) {
                    item {
                        EmptyState(
                            "🔍", "Belum ada kelas yang cocok",
                            if (radarLocal) "Coba perluas cakupan ke seluruh Indonesia atau kurangi filter." else "Coba kata kunci lain atau reset filter.",
                            action = if (radarLocal) "Cari di seluruh Indonesia" else "Reset filter",
                            onAction = { if (radarLocal) viewModel.setRadarLocal(false) else viewModel.updateFilter(com.example.studmate.domain.FilterState()) },
                        )
                    }
                } else {
                    items(classes, key = { it.cls.id }) { s ->
                        ClassCard(
                            s,
                            onClick = { onClassClick(s.cls.id) },
                            modifier = Modifier.padding(horizontal = Space.screen, vertical = Space.xs),
                            isInCompare = s.cls.id in compareList,
                            onCompareToggle = { viewModel.toggleCompare(s.cls.id) },
                        )
                    }
                }
            }
        }

        // Compare tray sits in the thumb zone once something is marked.
        AnimatedVisibility(
            compareList.isNotEmpty(),
            Modifier.align(Alignment.BottomCenter).padding(Space.m),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            Surface(
                onClick = onNavigateCompare,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.onSurface,
                contentColor = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(horizontal = Space.m, vertical = Space.s), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${compareList.size} kelas ditandai", style = MaterialTheme.typography.titleMedium)
                        Text("Maks. 3 kelas · bandingkan berdampingan", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(viewModel::clearCompare) { Icon(Icons.Rounded.Close, "Hapus semua") }
                    Row(
                        Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(horizontal = Space.m, vertical = Space.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Bandingkan", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(Space.xxs))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..18 -> "Selamat sore"
    else -> "Selamat malam"
}


@Composable
private fun CategoryTile(category: Category, onClick: () -> Unit) {
    val tone = StudMate.colors.tone(category)
    Surface(onClick = onClick, shape = MaterialTheme.shapes.large, color = tone.container, modifier = Modifier.width(104.dp)) {
        Column(Modifier.padding(Space.s)) {
            Text(category.emoji, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(Space.l))
            Text(category.shortLabel, style = MaterialTheme.typography.labelLarge, color = tone.content)
        }
    }
}

@Composable
private fun CompactClassCard(s: ClassSummary, onClick: () -> Unit) {
    val tone = StudMate.colors.tone(s.cls.category)
    SmCard(Modifier.width(240.dp), onClick = onClick, contentPadding = PaddingValues(Space.m)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(MaterialTheme.shapes.small).background(tone.container), contentAlignment = Alignment.Center) {
                Text(s.cls.category.emoji)
            }
            Spacer(Modifier.width(Space.s))
            Column(Modifier.weight(1f)) {
                Text(s.cls.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Caption(s.organizer?.displayOrganizerName ?: "Tutor", maxLines = 1)
            }
        }
        Spacer(Modifier.height(Space.s))
        Caption(formatDayTime(s.cls.startAt), maxLines = 1)
        Spacer(Modifier.height(Space.xs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                priceLabel(s.cls.priceAt(System.currentTimeMillis())),
                style = MaterialTheme.typography.titleMedium.merge(Numeric),
                color = if (s.cls.isFree) StudMate.colors.success else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (s.remaining in 1..4) Pill("Sisa ${s.remaining}", tone = PillTone.Warning)
        }
    }
}

@Composable
private fun MentorCard(m: MentorStats, onClick: () -> Unit) {
    SmCard(Modifier.width(176.dp), onClick = onClick) {
        Avatar(m.user.displayOrganizerName, m.user.avatarUri, 56.dp)
        Spacer(Modifier.height(Space.s))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(m.user.displayOrganizerName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, false))
            if (m.user.isVerified) { Spacer(Modifier.width(Space.xxs)); VerifiedCampusBadge(compact = true) }
        }
        Caption(m.user.academicRole, maxLines = 1)
        Spacer(Modifier.height(Space.s))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (m.reviewCount > 0) {
                Icon(Icons.Rounded.Star, null, tint = StudMate.colors.warning, modifier = Modifier.size(16.dp))
                Text(String.format(Locale.US, " %.1f", m.avgRating), style = MaterialTheme.typography.labelLarge.merge(Numeric))
                Spacer(Modifier.width(Space.xs))
            }
            Caption("${m.studentCount} murid")
        }
        if (m.isNew) {
            Spacer(Modifier.height(Space.xs))
            Pill("Tutor baru", tone = PillTone.Accent)
        }
    }
}
