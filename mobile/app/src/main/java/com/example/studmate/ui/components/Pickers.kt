package com.example.studmate.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A field that opens a searchable bottom sheet. Long lists (universities, majors) are picked,
 * not typed; a typed value is still accepted as "Lainnya" when nothing matches.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih",
    allowCustom: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
        Spacer(Modifier.height(Space.xs))
        Surface(
            onClick = { open = true },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Row(Modifier.padding(horizontal = Space.m, vertical = Space.m), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    value.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (value.isBlank()) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Icon(Icons.Rounded.ExpandMore, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (open) {
        var query by remember { mutableStateOf("") }
        val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val filtered = options.filter { it.contains(query.trim(), ignoreCase = true) }
        ModalBottomSheet(onDismissRequest = { open = false }, sheetState = sheet, containerColor = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(horizontal = Space.screen).navigationBarsPadding()) {
                Text(label, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(Space.m))
                SmTextField(query, { query = it }, "Cari", placeholder = "Ketik untuk mencari", leadingIcon = Icons.Rounded.Search)
                Spacer(Modifier.height(Space.s))
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(filtered, key = { it }) { opt ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onSelect(opt); open = false }
                                .padding(horizontal = Space.xs, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            if (opt == value) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                    if (allowCustom && query.isNotBlank() && filtered.none { it.equals(query.trim(), true) }) {
                        item {
                            Row(
                                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small)
                                    .clickable { onSelect(query.trim()); open = false }
                                    .padding(horizontal = Space.xs, vertical = 14.dp),
                            ) {
                                Text("Gunakan \"${query.trim()}\"", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(Space.m))
            }
        }
    }
}
