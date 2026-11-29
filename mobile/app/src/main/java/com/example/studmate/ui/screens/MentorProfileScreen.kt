package com.example.studmate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.studmate.data.repo.CatalogRepository
import com.example.studmate.ui.components.AcademicRoleBadge
import com.example.studmate.ui.components.Avatar
import com.example.studmate.ui.components.ButtonKind
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.ClassCard
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillTone
import com.example.studmate.ui.components.ScreenHeader
import com.example.studmate.ui.components.SectionHeader
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.StatTile
import com.example.studmate.ui.components.VerifiedCampusBadge
import com.example.studmate.util.NativeIntents
import com.example.studmate.util.formatDate
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MentorProfileScreen(
    mentorId: String,
    catalogRepo: CatalogRepository,
    onBack: () -> Unit,
    onClassClick: (String) -> Unit,
) {
    val context = LocalContext.current
    val mentor by catalogRepo.mentor(mentorId).collectAsState(initial = null)
    val classes by catalogRepo.classesBy(mentorId).collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader("Profil tutor", onBack)
        val m = mentor
        if (m == null) {
            EmptyState("🧑‍🏫", "Profil belum tersedia", "Tarik untuk memuat ulang, atau coba lagi nanti.")
            return@Column
        }
        val u = m.user
        LazyColumn(contentPadding = PaddingValues(bottom = Space.xl)) {
            item {
                Column(Modifier.fillMaxWidth().padding(Space.screen), horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(u.displayOrganizerName, u.avatarUri, 96.dp)
                    Spacer(Modifier.height(Space.m))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(u.displayOrganizerName, style = MaterialTheme.typography.headlineSmall)
                        if (u.isVerified) { Spacer(Modifier.width(Space.xxs)); VerifiedCampusBadge(compact = true) }
                    }
                    Caption(listOf(u.major, u.university).filter { it.isNotBlank() }.joinToString(" · "), maxLines = 2)
                    Spacer(Modifier.height(Space.s))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs, Alignment.CenterHorizontally)) {
                        AcademicRoleBadge(u.academicRole)
                        if (u.isVerified) VerifiedCampusBadge()
                        if (m.isNew) Pill("Tutor baru", tone = PillTone.Accent)
                    }
                    if (u.bio.isNotBlank()) {
                        Spacer(Modifier.height(Space.m))
                        Text(u.bio, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                    }
                    if (u.portfolioUrl.isNotBlank()) {
                        Spacer(Modifier.height(Space.m))
                        SmButton("Lihat portofolio", { NativeIntents.openUrl(context, u.portfolioUrl) }, kind = ButtonKind.Secondary, icon = Icons.Rounded.Link, compact = true)
                    }
                }
            }
            item {
                SmCard(Modifier.padding(horizontal = Space.screen)) {
                    Row {
                        StatTile("${m.classCount}", "kelas", Modifier.weight(1f))
                        StatTile("${m.studentCount}", "murid", Modifier.weight(1f))
                        StatTile(if (m.reviewCount > 0) String.format(Locale.US, "%.1f", m.avgRating) else "–", "${m.reviewCount} ulasan", Modifier.weight(1f))
                    }
                    m.firstClassAt?.let { Spacer(Modifier.height(Space.s)); Caption("Mengajar sejak ${formatDate(it)}") }
                }
            }
            item {
                SectionHeader("Kelas yang diajar", Modifier.padding(start = Space.screen, end = Space.screen, top = Space.l, bottom = Space.s), subtitle = "${classes.size} kelas")
            }
            if (classes.isEmpty()) item { EmptyState("📚", "Belum ada kelas aktif", "Ikuti tutor ini dan cek lagi nanti.") }
            items(classes, key = { it.cls.id }) { s ->
                ClassCard(s, { onClassClick(s.cls.id) }, Modifier.padding(horizontal = Space.screen, vertical = Space.xs))
            }
        }
    }
}
