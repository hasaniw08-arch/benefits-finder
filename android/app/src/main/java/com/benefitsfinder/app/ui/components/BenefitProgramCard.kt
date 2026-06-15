package com.benefitsfinder.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.benefitsfinder.app.R
import com.benefitsfinder.app.data.model.BenefitProgram
import com.benefitsfinder.app.ui.formatBenefitTag
import com.benefitsfinder.app.ui.isFilterableBenefitTag
import com.benefitsfinder.app.ui.util.openUrl

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BenefitProgramCard(
    program: BenefitProgram,
    expanded: Boolean,
    activeFilterTags: Set<String>,
    onClick: () -> Unit,
    onTagFilterToggled: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick),
            ) {
                Text(
                    text = program.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = program.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            if (expanded) {
                if (program.tags.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        program.tags.forEach { tag ->
                            if (isFilterableBenefitTag(tag)) {
                                FilterChip(
                                    selected = tag in activeFilterTags,
                                    onClick = { onTagFilterToggled(tag) },
                                    label = { Text(formatBenefitTag(tag)) },
                                )
                            } else {
                                AssistChip(
                                    onClick = {},
                                    enabled = false,
                                    label = { Text(formatBenefitTag(tag)) },
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.tag_filter_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                program.links.forEach { link ->
                    Text(
                        text = link.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clickable { openUrl(context, link.url) },
                    )
                }
            }
        }
    }
}
