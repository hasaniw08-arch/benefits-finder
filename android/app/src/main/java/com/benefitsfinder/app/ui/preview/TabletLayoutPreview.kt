package com.benefitsfinder.app.ui.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.benefitsfinder.app.ui.theme.BenefitsFinderTheme

@Preview(name = "Tablet tabs 840dp", widthDp = 840, heightDp = 200, showBackground = true)
@Composable
private fun CategoryTabsTablet840Preview() {
    BenefitsFinderTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Benefits Finder") })
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(padding)
                    .padding(16.dp),
            ) {
                CategoryTabsPreviewContent(selectedIndex = 1)
            }
        }
    }
}
