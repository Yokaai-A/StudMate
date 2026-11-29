package com.example.studmate.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.studmate.domain.Category
import com.example.studmate.domain.ClassFormat
import com.example.studmate.domain.FilterState
import com.example.studmate.domain.PriceFilter
import com.example.studmate.domain.ProgramType
import com.example.studmate.domain.SortOption
import com.example.studmate.ui.theme.Numeric
import com.example.studmate.util.rupiah

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    filter: FilterState,
    onApply: (FilterState) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var state by remember { mutableStateOf(filter) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Space.screen),
            ) {
                Text("Filter & urutkan", style = MaterialTheme.typography.headlineSmall)
                Caption("Pilih yang paling cocok dengan jadwal dan budgetmu")

                Group("Urutkan") {
                    SortOption.entries.forEach { SelectChip(it.label, state.sort == it, { state = state.copy(sort = it) }) }
                }
                Group("Kategori") {
                    Category.entries.forEach { c ->
                        SelectChip(c.shortLabel, c in state.categories, {
                            state = state.copy(categories = if (c in state.categories) state.categories - c else state.categories + c)
                        }, leading = c.emoji)
                    }
                }
                Group("Format") {
                    ClassFormat.entries.forEach { f ->
                        SelectChip(f.label, f in state.formats, {
                            state = state.copy(formats = if (f in state.formats) state.formats - f else state.formats + f)
                        })
                    }
                }
                Group("Jenis program") {
                    ProgramType.entries.forEach { p ->
                        SelectChip(p.label, p in state.types, {
                            state = state.copy(types = if (p in state.types) state.types - p else state.types + p)
                        })
                    }
                }
                Group("Harga") {
                    PriceFilter.entries.forEach { SelectChip(it.label, state.price == it, { state = state.copy(price = it) }) }
                }
                if (state.price != PriceFilter.FREE) {
                    Spacer(Modifier.height(Space.m))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Caption("Harga maksimal", Modifier.weight(1f))
                        Text(
                            if (state.maxPrice >= FilterState.MAX_PRICE) "Tanpa batas" else rupiah(state.maxPrice),
                            style = MaterialTheme.typography.titleMedium.merge(Numeric),
                        )
                    }
                    // A slider is fine here: it is a coarse, occasional choice, not precise data entry.
                    Slider(
                        value = state.maxPrice.toFloat(),
                        onValueChange = { state = state.copy(maxPrice = (it / 10_000).toLong() * 10_000) },
                        valueRange = 0f..FilterState.MAX_PRICE.toFloat(),
                    )
                }
                Spacer(Modifier.height(Space.l))
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.m),
                horizontalArrangement = Arrangement.spacedBy(Space.s),
            ) {
                SmButton("Reset", { state = FilterState(query = filter.query) }, Modifier.weight(1f), kind = ButtonKind.Secondary)
                SmButton(
                    if (state.activeCount > 0) "Terapkan (${state.activeCount})" else "Terapkan",
                    { onApply(state) },
                    Modifier.weight(2f),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Spacer(Modifier.height(Space.l))
    Text(title, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(Space.s))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) { content() }
}
