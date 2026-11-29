package com.example.studmate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.studmate.data.local.NotificationEntity
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.ScreenHeader
import com.example.studmate.ui.components.SmIconButton
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.UnreadDot
import com.example.studmate.ui.viewmodel.ProfileViewModel
import com.example.studmate.util.DAY
import com.example.studmate.util.relativeTime

private fun NotificationEntity.emoji() = when (type) {
    "ENROLL" -> "🎉"
    "REMINDER" -> "⏰"
    "CERTIFICATE" -> "🎓"
    "ANNOUNCEMENT" -> "📢"
    "MATERIAL" -> "📄"
    "FORUM" -> "💬"
    "ATTENDANCE" -> "✅"
    "PAYMENT" -> "💳"
    "PAYOUT" -> "💰"
    "REVIEW" -> "⭐"
    "VERIFY" -> "🛡️"
    "OTP" -> "🔐"
    else -> "🔔"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationInboxScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onOpenClass: (String) -> Unit,
) {
    val notifications by viewModel.notifications.collectAsState()
    val syncing by viewModel.syncing.collectAsState()
    val now = System.currentTimeMillis()
    val groups = notifications.groupBy {
        when {
            now - it.createdAt < DAY -> "Hari ini"
            now - it.createdAt < 7 * DAY -> "Minggu ini"
            else -> "Sebelumnya"
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader("Notifikasi", onBack, subtitle = notifications.count { !it.isRead }.let { if (it > 0) "$it belum dibaca" else "Semua sudah dibaca" }) {
            if (notifications.any { !it.isRead }) SmIconButton(Icons.Rounded.DoneAll, "Tandai semua dibaca", viewModel::markNotificationsRead)
        }
        PullToRefreshBox(syncing, viewModel::refresh, Modifier.fillMaxSize()) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Space.xl)) {
                if (notifications.isEmpty()) {
                    item { EmptyState("🔔", "Belum ada notifikasi", "Pengingat kelas, pengumuman tutor, dan status pembayaran akan muncul di sini.") }
                }
                listOf("Hari ini", "Minggu ini", "Sebelumnya").forEach { label ->
                    val list = groups[label].orEmpty()
                    if (list.isNotEmpty()) {
                        item { Caption(label.uppercase(), Modifier.padding(start = Space.screen, top = Space.m, bottom = Space.xs)) }
                        items(list, key = { it.id }) { n ->
                            NotificationRow(n) { n.classId?.let(onOpenClass) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(n: NotificationEntity, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = n.classId != null, onClick = onClick)
            .background(if (n.isRead) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            .padding(horizontal = Space.screen, vertical = Space.s),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.size(44.dp).clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surface), contentAlignment = Alignment.Center) {
            Text(n.emoji(), style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.width(Space.s))
        Column(Modifier.weight(1f)) {
            Text(n.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(n.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            Spacer(Modifier.height(Space.xxs))
            Caption(relativeTime(n.createdAt))
        }
        if (!n.isRead) { Spacer(Modifier.width(Space.xs)); UnreadDot(Modifier.padding(top = Space.xs)) }
    }
}
