package com.allchrono.presentation.watches

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.allchrono.domain.model.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    minPrice: String,
    maxPrice: String,
    sortOrder: SortOrder,
    onMinPriceChange: (String) -> Unit,
    onMaxPriceChange: (String) -> Unit,
    onSortOrderChange: (SortOrder) -> Unit,
    onClear: () -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(text = "Filter & Sort", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.size(20.dp))
            Text(text = "Price range", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.size(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = minPrice,
                    onValueChange = onMinPriceChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Minimum") },
                    prefix = { Text("$") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = maxPrice,
                    onValueChange = onMaxPriceChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Maximum") },
                    prefix = { Text("$") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }

            Spacer(modifier = Modifier.size(24.dp))
            Text(text = "Sort by", style = MaterialTheme.typography.labelLarge)

            Column(modifier = Modifier.selectableGroup()) {
                SortOptionRow(
                    label = "Default",
                    selected = sortOrder == SortOrder.DEFAULT,
                    onSelect = { onSortOrderChange(SortOrder.DEFAULT) },
                )
                SortOptionRow(
                    label = "Price: Low to High",
                    selected = sortOrder == SortOrder.PRICE_LOW_TO_HIGH,
                    onSelect = { onSortOrderChange(SortOrder.PRICE_LOW_TO_HIGH) },
                )
                SortOptionRow(
                    label = "Price: High to Low",
                    selected = sortOrder == SortOrder.PRICE_HIGH_TO_LOW,
                    onSelect = { onSortOrderChange(SortOrder.PRICE_HIGH_TO_LOW) },
                )
            }

            Spacer(modifier = Modifier.size(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f)) {
                    Text("Clear")
                }
                Button(onClick = onApply, modifier = Modifier.weight(1f)) {
                    Text("Apply")
                }
            }
        }
    }
}

@Composable
private fun SortOptionRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.size(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}
