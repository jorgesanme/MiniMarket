package com.jorge.testingandroid.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jorge.testingandroid.R
import com.jorge.testingandroid.core.domain.model.ThemeMode
import com.jorge.testingandroid.core.presentation.components.MarketTopAppBar
import com.jorge.testingandroid.core.testing.UiTestTag
import com.jorge.testingandroid.core.testing.UiTestTag.SETTING_IN_STOCK_SWITCH
import com.jorge.testingandroid.core.testing.UiTestTag.SETTING_TAX_SWITCH


@Preview
@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        uiState = uiState,
        onBack = onBack,
        onInStockOnlyChanged = { newState -> settingsViewModel.setInStockOnly(newState) },
        onThemeModeChanged = { themeMode -> settingsViewModel.setThemeMode(themeMode)}

    )
}

@Composable
fun SettingsContent(
    uiState: SettingsUiState = SettingsUiState(),
    onBack: () -> Unit = {},
    onInStockOnlyChanged: (Boolean) -> Unit = {},
    onThemeModeChanged: (ThemeMode) -> Unit = {},
) {
    Scaffold(
        topBar = {
            MarketTopAppBar(
                title = stringResource(R.string.settings_screen_title),
                onBackSelected = { onBack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("settings_content")
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Filtros y visualización",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = Bold,
                        )
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically

                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_screen_only_stock_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = Bold
                            )
                            Text(
                                modifier = Modifier,
                                text = stringResource(R.string.settings_screen_only_stock_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            modifier = Modifier.testTag(SETTING_IN_STOCK_SWITCH),
                            checked = uiState.inStockOnly,
                            onCheckedChange = onInStockOnlyChanged
                        )
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically

                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_screen_include_taxes_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                modifier = Modifier,
                                text = stringResource(R.string.settings_screen_include_taxes_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            modifier = Modifier.testTag(SETTING_TAX_SWITCH),
                            checked = false,
                            onCheckedChange = {}

                        )
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DarkMode,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_screen_appearance_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    HorizontalDivider()

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_screen_appearance_theme_title),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = Bold
                        )
                        Text(
                            modifier = Modifier,
                            text = stringResource(R.string.settings_screen_appearance_theme_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SegmentedButton(
                                modifier = Modifier.testTag(UiTestTag.settingsThemeOption("system")),
                                shape = SegmentedButtonDefaults.itemShape(0, 3),
                                onClick = {onThemeModeChanged(ThemeMode.SYSTEM)},
                                selected = uiState.themeMode == ThemeMode.SYSTEM,
                                label = {Text("Sistema")}
                            )
                            SegmentedButton(
                                modifier = Modifier.testTag(UiTestTag.settingsThemeOption("dark")),
                                shape = SegmentedButtonDefaults.itemShape(1, 3),
                                onClick = {onThemeModeChanged(ThemeMode.DARK)},
                                selected = uiState.themeMode == ThemeMode.DARK,
                                label = {Text("Oscuro")}
                            )
                            SegmentedButton(
                                modifier = Modifier.testTag(UiTestTag.settingsThemeOption("light")),
                                shape = SegmentedButtonDefaults.itemShape(2, 3),
                                onClick = {onThemeModeChanged(ThemeMode.LIGHT)},
                                selected = uiState.themeMode == ThemeMode.LIGHT,
                                label = {Text("Claro")}
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    SettingsContent(
        SettingsUiState(),
        {},
        {},
        {}
        )
}