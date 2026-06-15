package com.benefitsfinder.app.ui.preview

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.benefitsfinder.app.ui.BenefitCategory
import com.benefitsfinder.app.ui.icon
import com.benefitsfinder.app.ui.theme.BenefitsFinderTheme

@Composable
internal fun CategoryTabsPreviewContent(selectedIndex: Int = 2) {
    val categories = BenefitCategory.entries
    val useShortLabels = LocalConfiguration.current.screenWidthDp < 380

    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        edgePadding = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        categories.forEachIndexed { index, category ->
            Tab(
                selected = selectedIndex == index,
                onClick = {},
                icon = {
                    Icon(
                        imageVector = category.icon(),
                        contentDescription = null,
                    )
                },
                text = {
                    Text(
                        text = if (useShortLabels) category.shortLabel else category.label,
                        maxLines = 1,
                    )
                },
            )
        }
    }
}

@Preview(name = "Tabs 320dp", widthDp = 320, showBackground = true)
@Composable
private fun CategoryTabs320Preview() {
    BenefitsFinderTheme {
        CategoryTabsPreviewContent(selectedIndex = 2)
    }
}

@Preview(name = "Tabs 360dp", widthDp = 360, showBackground = true)
@Composable
private fun CategoryTabs360Preview() {
    BenefitsFinderTheme {
        CategoryTabsPreviewContent(selectedIndex = 2)
    }
}

@Preview(name = "Tabs 412dp", widthDp = 412, showBackground = true)
@Composable
private fun CategoryTabs412Preview() {
    BenefitsFinderTheme {
        CategoryTabsPreviewContent(selectedIndex = 2)
    }
}

@Preview(name = "Tabs 840dp tablet", widthDp = 840, showBackground = true)
@Composable
private fun CategoryTabs840Preview() {
    BenefitsFinderTheme {
        CategoryTabsPreviewContent(selectedIndex = 2)
    }
}
