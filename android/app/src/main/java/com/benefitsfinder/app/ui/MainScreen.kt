package com.benefitsfinder.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.benefitsfinder.app.R
import com.benefitsfinder.app.ui.components.BenefitProgramCard
import com.benefitsfinder.app.ui.components.EligibilityFilterChips
import com.benefitsfinder.app.ui.components.EligibilityFilterState
import com.benefitsfinder.app.ui.components.FacilityCards
import com.benefitsfinder.app.ui.components.LicenseDialog
import com.benefitsfinder.app.ui.components.ServiceLinksFooter
import com.benefitsfinder.app.ui.util.AssetLicenses
import com.benefitsfinder.app.viewmodel.BenefitsUiState
import com.benefitsfinder.app.viewmodel.BenefitsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun MainScreen(
    viewModel: BenefitsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val categories = BenefitCategory.entries
    val selectedIndex = categories.indexOf(uiState.category)
    var showFontLicense by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val fontLicenseText = remember(context) {
        AssetLicenses.read(context, AssetLicenses.SOURCE_SANS_3)
    }
    val activity = context as? androidx.activity.ComponentActivity
    val windowSizeClass = if (activity != null) {
        calculateWindowSizeClass(activity)
    } else {
        null
    }
    val isTwoPane = windowSizeClass?.widthSizeClass?.isExpandedWidth() == true

    if (showFontLicense) {
        LicenseDialog(
            title = stringResource(R.string.font_license_title),
            licenseText = fontLicenseText,
            onDismiss = { showFontLicense = false },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.app_name)) })
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                ServiceLinksFooter(links = uiState.serviceLinks)
                if (uiState.disclaimer.isNotBlank()) {
                    Text(
                        text = uiState.disclaimer,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.font_license_link),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable { showFontLicense = true },
                )
            }
        },
    ) { padding ->
        if (isTwoPane) {
            TwoPaneBenefitsLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                uiState = uiState,
                selectedIndex = selectedIndex,
                categories = categories,
                viewModel = viewModel,
            )
        } else {
            SinglePaneBenefitsLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                uiState = uiState,
                selectedIndex = selectedIndex,
                categories = categories,
                viewModel = viewModel,
            )
        }
    }
}

@Composable
private fun TwoPaneBenefitsLayout(
    uiState: BenefitsUiState,
    selectedIndex: Int,
    categories: List<BenefitCategory>,
    viewModel: BenefitsViewModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight()
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SearchAndFiltersSection(
                uiState = uiState,
                selectedIndex = selectedIndex,
                categories = categories,
                viewModel = viewModel,
            )
        }
        VerticalDivider(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 8.dp),
        )
        LazyColumn(
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            resultsItems(uiState = uiState, viewModel = viewModel)
            item {
                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}

@Composable
private fun SinglePaneBenefitsLayout(
    uiState: BenefitsUiState,
    selectedIndex: Int,
    categories: List<BenefitCategory>,
    viewModel: BenefitsViewModel,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SearchAndFiltersSection(
                uiState = uiState,
                selectedIndex = selectedIndex,
                categories = categories,
                viewModel = viewModel,
            )
        }
        resultsItems(uiState = uiState, viewModel = viewModel)
        item {
            Spacer(modifier = Modifier.height(120.dp))
        }
    }
}

@Composable
private fun SearchAndFiltersSection(
    uiState: BenefitsUiState,
    selectedIndex: Int,
    categories: List<BenefitCategory>,
    viewModel: BenefitsViewModel,
) {
    OutlinedTextField(
        value = uiState.zipCode,
        onValueChange = viewModel::onZipChange,
        label = { Text(stringResource(R.string.zip_hint)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        isError = uiState.zipError != null,
        supportingText = uiState.zipError?.let { error ->
            { Text(error) }
        },
    )
    Button(
        onClick = viewModel::onSearchClicked,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Text(stringResource(R.string.search))
    }
    uiState.location?.let { location ->
        Text(
            text = "${location.county}, ${location.state_name}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
    uiState.locationWarning?.let { warning ->
        Text(
            text = warning,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 4.dp),
        )
    }

    val useShortLabels = LocalConfiguration.current.screenWidthDp < 380
    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        edgePadding = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        categories.forEachIndexed { index, category ->
            Tab(
                selected = selectedIndex == index,
                onClick = { viewModel.onCategorySelected(category) },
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

    Text(
        text = stringResource(R.string.eligibility_filters),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp),
    )
    EligibilityFilterChips(
        veteranLabel = stringResource(R.string.veteran),
        disabledLabel = stringResource(R.string.disabled),
        lowIncomeLabel = stringResource(R.string.low_income),
        unemployedLabel = stringResource(R.string.unemployed),
        state = EligibilityFilterState(
            veteran = uiState.veteran,
            disabled = uiState.disabled,
            lowIncome = uiState.lowIncome,
            unemployed = uiState.unemployed,
        ),
        onToggleVeteran = viewModel::onToggleVeteran,
        onToggleDisabled = viewModel::onToggleDisabled,
        onToggleLowIncome = viewModel::onToggleLowIncome,
        onToggleUnemployed = viewModel::onToggleUnemployed,
    )
}

private fun androidx.compose.foundation.lazy.LazyListScope.resultsItems(
    uiState: BenefitsUiState,
    viewModel: BenefitsViewModel,
) {
    if (uiState.isLoading) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }

    uiState.errorMessage?.let { message ->
        item {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }

    if (!uiState.isLoading && uiState.errorMessage == null && uiState.facilities.isNotEmpty()) {
        item {
            FacilityCards(facilities = uiState.facilities)
        }
    }

    if (!uiState.isLoading && uiState.programs.isEmpty() && uiState.location != null) {
        item {
            Text(
                text = stringResource(R.string.no_results),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }

    items(uiState.programs, key = { it.id }) { program ->
        BenefitProgramCard(
            program = program,
            expanded = uiState.expandedProgramId == program.id,
            activeFilterTags = activeTagsFromFilters(
                veteran = uiState.veteran,
                disabled = uiState.disabled,
                lowIncome = uiState.lowIncome,
                unemployed = uiState.unemployed,
            ),
            onClick = { viewModel.onProgramClicked(program.id) },
            onTagFilterToggled = viewModel::onTagFilterToggled,
        )
    }
}
