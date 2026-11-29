package com.example.studmate.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.example.studmate.domain.ClassSummary
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.util.formatDayTime
import com.example.studmate.util.rupiah
import java.util.Locale

/**
 * Catalog card. Hierarchy: title → price → when / who. Seats-left only turns loud when it matters
 * (≤ 4 left or full), so the warning color keeps its meaning.
 */
@Composable
fun ClassCard(
    summary: ClassSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isInCompare: Boolean = false,
    onCompareToggle: (() -> Unit)? = null,
) {
    val cls = summary.cls
    val now = System.currentTimeMillis()
    val price = cls.priceAt(now)
    val earlyBird = cls.isEarlyBird(now)
    val tone = StudMate.colors.tone(cls.category)

    SmCard(modifier = modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        // Cover: category tone + emoji, or the organizer's own image.
        Box(
            Modifier.fillMaxWidth().height(104.dp).background(tone.container),
        ) {
            if (!cls.coverUri.isNullOrBlank() && cls.coverUri.startsWith("http")) {
                AsyncImage(cls.coverUri, null, Modifier.fillMaxWidth().height(104.dp), contentScale = ContentScale.Crop)
            } else {
                Text(cls.category.emoji, style = MaterialTheme.typography.displaySmall, modifier = Modifier.align(Alignment.CenterEnd).padding(end = Space.l))
            }
            Row(Modifier.padding(Space.s), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                PillRaw(cls.category.shortLabel, MaterialTheme.colorScheme.surface, tone.content)
                if (earlyBird) EarlyBirdBadge()
            }
            if (onCompareToggle != null) {
                Surface(
                    onClick = onCompareToggle,
                    modifier = Modifier.align(Alignment.TopEnd).padding(Space.xs).size(44.dp),
                    shape = CircleShape,
                    color = if (isInCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (isInCompare) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isInCompare) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.CompareArrows,
                            if (isInCompare) "Hapus dari perbandingan" else "Tambah ke perbandingan",
                            Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Column(Modifier.padding(Space.m)) {
            Text(cls.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (cls.topicSummary.isNotBlank()) {
                Spacer(Modifier.height(Space.xxs))
                Caption(cls.topicSummary, maxLines = 1)
            }
            Spacer(Modifier.height(Space.s))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(summary.organizer?.displayOrganizerName ?: "Tutor", summary.organizer?.avatarUri, size = 24.dp)
                Spacer(Modifier.width(Space.xs))
                Text(
                    summary.organizer?.displayOrganizerName ?: "Peer Tutor",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (summary.organizer?.isVerified == true) {
                    Spacer(Modifier.width(Space.xxs))
                    VerifiedCampusBadge(compact = true)
                }
                if (summary.reviewCount > 0) {
                    Spacer(Modifier.width(Space.s))
                    Icon(Icons.Rounded.Star, null, tint = StudMate.colors.warning, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(String.format(Locale.US, "%.1f", summary.rating), style = MaterialTheme.typography.labelLarge.merge(Numeric))
                    Caption(" (${summary.reviewCount})")
                }
            }
            Spacer(Modifier.height(Space.xs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(Space.xxs))
                Caption("${formatDayTime(cls.startAt)} · ${cls.format.label}", maxLines = 1)
            }

            Spacer(Modifier.height(Space.m))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (price <= 0) "Gratis" else rupiah(price),
                        style = MaterialTheme.typography.titleLarge.merge(Numeric),
                        color = if (price <= 0) StudMate.colors.success else MaterialTheme.colorScheme.onSurface,
                    )
                    if (earlyBird) {
                        Text(
                            rupiah(cls.price),
                            style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                SeatsLeft(summary.remaining, cls.quota)
            }
        }
    }
}

@Composable
fun SeatsLeft(remaining: Int, quota: Int, modifier: Modifier = Modifier) {
    val urgent = remaining in 1..4
    Column(modifier.width(112.dp), horizontalAlignment = Alignment.End) {
        Text(
            when {
                remaining == 0 -> "Kursi penuh"
                urgent -> "Sisa $remaining kursi!"
                else -> "$remaining kursi tersisa"
            },
            style = MaterialTheme.typography.labelMedium,
            color = when {
                remaining == 0 -> MaterialTheme.colorScheme.error
                urgent -> StudMate.colors.warning
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Spacer(Modifier.height(Space.xxs))
        ProgressBar(
            if (quota > 0) (quota - remaining).toFloat() / quota else 0f,
            Modifier.clip(CircleShape),
            color = if (remaining == 0) MaterialTheme.colorScheme.error else if (urgent) StudMate.colors.warning else MaterialTheme.colorScheme.primary,
        )
    }
}
