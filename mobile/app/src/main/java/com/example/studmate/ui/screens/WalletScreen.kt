package com.example.studmate.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studmate.ui.components.Banner
import com.example.studmate.ui.components.BannerTone
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.EmptyState
import com.example.studmate.ui.components.InfoRow
import com.example.studmate.ui.components.Pill
import com.example.studmate.ui.components.PillTone
import com.example.studmate.ui.components.ScreenHeader
import com.example.studmate.ui.components.SelectChip
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmCard
import com.example.studmate.ui.components.SmTextField
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.ui.theme.StudMate
import com.example.studmate.ui.viewmodel.WalletViewModel
import com.example.studmate.util.formatDateTime
import com.example.studmate.util.rupiah

private val DESTINATIONS = listOf("BCA", "Mandiri", "BNI", "BRI", "GoPay", "DANA", "ShopeePay")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    viewModel: WalletViewModel,
    onBack: () -> Unit,
) {
    val wallet by viewModel.walletSummary.collectAsState()
    val payouts by viewModel.payouts.collectAsState()
    val ui by viewModel.uiState.collectAsState()
    var showWithdraw by remember { mutableStateOf(false) }
    val available = wallet?.availableToWithdraw ?: 0

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader("Dompet", onBack, subtitle = "Escrow & pencairan dana")
        LazyColumn(contentPadding = PaddingValues(bottom = Space.xl)) {
            item {
                Surface(
                    Modifier.padding(horizontal = Space.screen, vertical = Space.s).fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                ) {
                    Column(Modifier.padding(Space.l)) {
                        Text("Saldo bisa dicairkan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                        Text(rupiah(available), style = MaterialTheme.typography.displaySmall.merge(Numeric))
                        Spacer(Modifier.height(Space.l))
                        SmButton("Tarik saldo", { showWithdraw = true }, Modifier.fillMaxWidth(), enabled = available >= 20_000, icon = Icons.Rounded.ArrowOutward)
                        if (available < 20_000) Text("Minimal penarikan Rp 20.000", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), modifier = Modifier.padding(top = Space.xs))
                    }
                }
            }
            item {
                ui.successMessage?.let { Banner(it, Modifier.padding(horizontal = Space.screen, vertical = Space.xs), tone = BannerTone.Success, action = "Tutup", onAction = viewModel::clearMessages) }
            }
            item {
                SmCard(Modifier.padding(horizontal = Space.screen, vertical = Space.s)) {
                    InfoRow(Icons.Rounded.Lock, "Masih di escrow (cair saat kelas selesai)", rupiah(wallet?.escrowHeld ?: 0))
                    InfoRow(Icons.Rounded.AccountBalance, "Total pendapatan kotor", rupiah(wallet?.grossTotal ?: 0))
                    InfoRow(Icons.Rounded.Percent, "Biaya platform 5%", rupiah(wallet?.platformFee ?: 0))
                    InfoRow(Icons.Rounded.ArrowOutward, "Sudah dicairkan", rupiah(wallet?.paidOut ?: 0))
                }
            }
            item { Text("Riwayat pencairan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = Space.screen, top = Space.l, bottom = Space.xs)) }
            if (payouts.isEmpty()) item { EmptyState("💸", "Belum ada pencairan", "Saldo dari kelas yang selesai bisa ditarik ke rekening atau e-wallet.") }
            items(payouts, key = { it.id }) { p ->
                Row(Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(MaterialTheme.shapes.medium).background(StudMate.colors.successContainer), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.ArrowOutward, null, tint = StudMate.colors.success)
                    }
                    Spacer(Modifier.width(Space.s))
                    Column(Modifier.weight(1f)) {
                        Text("${p.destination} · ${p.accountNumber.takeLast(4).padStart(p.accountNumber.length.coerceAtMost(8), '•')}", style = MaterialTheme.typography.titleMedium)
                        Caption(formatDateTime(p.createdAt))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("−${rupiah(p.amount)}", style = MaterialTheme.typography.titleMedium.merge(Numeric))
                        Pill(if (p.status == "SUCCESS") "Berhasil" else p.status, tone = if (p.status == "SUCCESS") PillTone.Success else PillTone.Warning)
                    }
                }
            }
        }
    }

    if (showWithdraw) {
        WithdrawSheet(
            available = available,
            loading = ui.isWithdrawing,
            error = ui.error,
            onDismiss = { showWithdraw = false; viewModel.clearMessages() },
            onSubmit = { amount, dest, acc -> viewModel.withdraw(amount, dest, acc) },
        )
        LaunchedEffect(ui.successMessage) { if (ui.successMessage != null) showWithdraw = false }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WithdrawSheet(available: Long, loading: Boolean, error: String?, onDismiss: () -> Unit, onSubmit: (Long, String, String) -> Unit) {
    var dest by remember { mutableStateOf(DESTINATIONS.first()) }
    var account by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf(available) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding().imePadding().padding(horizontal = Space.screen)) {
            Text("Tarik saldo", style = MaterialTheme.typography.headlineSmall)
            Caption("Tersedia ${rupiah(available)}")
            Spacer(Modifier.height(Space.l))
            Text("Tujuan", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(Space.xs))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                DESTINATIONS.forEach { SelectChip(it, dest == it, { dest = it }) }
            }
            Spacer(Modifier.height(Space.m))
            SmTextField(account, { account = it.filter(Char::isDigit) }, if (dest in listOf("GoPay", "DANA", "ShopeePay")) "Nomor HP" else "Nomor rekening",
                placeholder = "Hanya angka", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(Modifier.height(Space.m))
            SmTextField(if (amount <= 0) "" else amount.toString(), { amount = it.filter(Char::isDigit).take(9).toLongOrNull() ?: 0 }, "Nominal",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), supporting = if (amount > 0) rupiah(amount) else "Minimal Rp 20.000",
                isError = amount > available)
            Spacer(Modifier.height(Space.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                listOf(50, 100).forEach { pct -> SelectChip(if (pct == 100) "Semua" else "$pct%", amount == available * pct / 100, { amount = available * pct / 100 }) }
            }
            error?.let { Spacer(Modifier.height(Space.s)); Banner(it, tone = BannerTone.Error) }
            Spacer(Modifier.height(Space.l))
            SmButton("Tarik ${rupiah(amount)}", { onSubmit(amount, dest, account) }, Modifier.fillMaxWidth(),
                enabled = amount in 20_000..available && account.length >= 6, loading = loading)
            Caption("Mode simulasi: tidak ada transfer bank sungguhan.", Modifier.padding(vertical = Space.s))
        }
    }
}
