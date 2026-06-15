package com.benefitsfinder.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class EligibilityFilterState(
    val veteran: Boolean,
    val disabled: Boolean,
    val lowIncome: Boolean,
    val unemployed: Boolean,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EligibilityFilterChips(
    veteranLabel: String,
    disabledLabel: String,
    lowIncomeLabel: String,
    unemployedLabel: String,
    state: EligibilityFilterState,
    onToggleVeteran: (Boolean) -> Unit,
    onToggleDisabled: (Boolean) -> Unit,
    onToggleLowIncome: (Boolean) -> Unit,
    onToggleUnemployed: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = state.veteran,
            onClick = { onToggleVeteran(!state.veteran) },
            label = { Text(veteranLabel) },
        )
        FilterChip(
            selected = state.disabled,
            onClick = { onToggleDisabled(!state.disabled) },
            label = { Text(disabledLabel) },
        )
        FilterChip(
            selected = state.lowIncome,
            onClick = { onToggleLowIncome(!state.lowIncome) },
            label = { Text(lowIncomeLabel) },
        )
        FilterChip(
            selected = state.unemployed,
            onClick = { onToggleUnemployed(!state.unemployed) },
            label = { Text(unemployedLabel) },
        )
    }
}
