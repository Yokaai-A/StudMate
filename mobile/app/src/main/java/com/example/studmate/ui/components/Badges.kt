package com.example.studmate.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.studmate.domain.Category
import com.example.studmate.domain.ClassFormat
import com.example.studmate.domain.PaymentStatus
import com.example.studmate.ui.theme.StudMate

/** One emoji per category, used on covers and category tiles so every class reads at a glance. */
val Category.emoji: String
    get() = when (this) {
        Category.ACADEMIC -> "📐"
        Category.TECH -> "💻"
        Category.BUSINESS -> "📊"
        Category.LANGUAGE -> "🗣️"
        Category.DESIGN -> "🎨"
        Category.CAREER -> "🚀"
    }

val Category.shortLabel: String
    get() = when (this) {
        Category.ACADEMIC -> "Akademik"
        Category.TECH -> "Tech"
        Category.BUSINESS -> "Bisnis"
        Category.LANGUAGE -> "Bahasa"
        Category.DESIGN -> "Desain"
        Category.CAREER -> "Karir"
    }

val ClassFormat.icon: ImageVector
    get() = when (this) {
        ClassFormat.ONLINE -> Icons.Rounded.Computer
        ClassFormat.OFFLINE -> Icons.Rounded.Groups
        ClassFormat.HYBRID -> Icons.Rounded.Hub
    }

@Composable
fun VerifiedCampusBadge(modifier: Modifier = Modifier, compact: Boolean = false) {
    if (compact) {
        Icon(Icons.Rounded.Verified, "Kampus terverifikasi", tint = MaterialTheme.colorScheme.primary, modifier = modifier.size(16.dp))
    } else {
        Pill("Verified Campus", modifier, PillTone.Accent, Icons.Rounded.Verified)
    }
}

@Composable
fun EscrowBadge(modifier: Modifier = Modifier, text: String = "Dana aman di escrow") {
    Pill(text, modifier, PillTone.Success, Icons.Rounded.Shield)
}

@Composable
fun EarlyBirdBadge(modifier: Modifier = Modifier) {
    Pill("Early bird", modifier, PillTone.Warning, Icons.Rounded.Bolt)
}

@Composable
fun AcademicGradeBadge(grade: String, modifier: Modifier = Modifier) {
    Pill("Nilai $grade", modifier, PillTone.Success, Icons.Rounded.WorkspacePremium)
}

@Composable
fun AcademicRoleBadge(role: String, modifier: Modifier = Modifier) {
    Pill(role, modifier, PillTone.Neutral)
}

@Composable
fun FormatChip(format: ClassFormat, modifier: Modifier = Modifier) {
    Pill(format.label, modifier, PillTone.Neutral, format.icon)
}

@Composable
fun CategoryChip(category: Category, modifier: Modifier = Modifier) {
    val tone = StudMate.colors.tone(category)
    PillRaw("${category.emoji} ${category.shortLabel}", tone.container, tone.content, modifier)
}

@Composable
fun PaymentStatusPill(status: PaymentStatus, modifier: Modifier = Modifier) {
    val tone = when (status) {
        PaymentStatus.FREE -> PillTone.Neutral
        PaymentStatus.UNPAID -> PillTone.Warning
        PaymentStatus.HELD -> PillTone.Accent
        PaymentStatus.RELEASED -> PillTone.Success
        PaymentStatus.REFUNDED -> PillTone.Danger
    }
    Pill(status.label, modifier, tone)
}

/** Soft category-colored square holding the category emoji: the consistent visual for a class. */
@Composable
fun CategoryMark(category: Category, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 48.dp) {
    val tone = StudMate.colors.tone(category)
    Box(
        modifier.size(size).clip(MaterialTheme.shapes.medium).background(tone.container),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Text(category.emoji, style = if (size >= 64.dp) MaterialTheme.typography.displaySmall else MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun UnreadDot(modifier: Modifier = Modifier) {
    Box(modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
}
