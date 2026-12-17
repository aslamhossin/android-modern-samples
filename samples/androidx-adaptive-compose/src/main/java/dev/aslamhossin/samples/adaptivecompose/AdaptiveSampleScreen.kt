package dev.aslamhossin.samples.adaptivecompose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdaptiveSampleScreen() {
    // Saved across fold/unfold, multi-window resize, and configuration changes.
    var selectedItemId by rememberSaveable { mutableIntStateOf(AdaptiveLayoutPolicy.sampleItems.first().id) }
    var posture by rememberSaveable { mutableStateOf(FoldPosture.FLAT) }
    var reviewerNotes by rememberSaveable { mutableStateOf("") }

    val items = AdaptiveLayoutPolicy.sampleItems
    val selectedItem = items.firstOrNull { it.id == selectedItemId } ?: items.first()

    Scaffold { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            val viewportWidthDp = maxWidth.value.toInt()
            val spec = AdaptiveLayoutPolicy.resolveSpec(
                widthDp = viewportWidthDp,
                posture = posture,
                preservesStateOnResize = true,
                supportsExternalInput = true,
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Adaptive Compose (Play Quality Tiers 1-3)",
                    style = MaterialTheme.typography.titleLarge,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text("${spec.widthClass.name} (${viewportWidthDp}dp)") },
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text(spec.achievedTier.label) },
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FoldPosture.entries.forEach { option ->
                        FilterChip(
                            selected = posture == option,
                            onClick = { posture = option },
                            label = { Text(option.name.replace('_', ' ')) },
                        )
                    }
                }

                if (spec.useDualPane) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AdaptiveTopicList(
                            items = items,
                            selectedId = selectedItem.id,
                            onSelect = { selectedItemId = it },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        AdaptiveDetailPane(
                            item = selectedItem,
                            notes = reviewerNotes,
                            onNotesChange = { reviewerNotes = it },
                            modifier = Modifier.weight(1.3f).fillMaxHeight(),
                        )
                    }
                } else {
                    AdaptiveTopicList(
                        items = items,
                        selectedId = selectedItem.id,
                        onSelect = { selectedItemId = it },
                        modifier = Modifier.weight(0.45f).fillMaxWidth(),
                    )
                    AdaptiveDetailPane(
                        item = selectedItem,
                        notes = reviewerNotes,
                        onNotesChange = { reviewerNotes = it },
                        modifier = Modifier.weight(0.55f).fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdaptiveTopicList(
    items: List<AdaptiveItem>,
    selectedId: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items, key = { it.id }) { item ->
            val isSelected = item.id == selectedId
            Card(
                onClick = { onSelect(item.id) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                    Text(item.summary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun AdaptiveDetailPane(
    item: AdaptiveItem,
    notes: String,
    onNotesChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            item.checklist.forEach { step ->
                Text("• $step", style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = { Text("Saved Draft Note (survives fold/rotation)") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
