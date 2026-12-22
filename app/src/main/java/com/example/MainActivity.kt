package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LeggioTab
import com.example.ui.LeggioUiState
import com.example.ui.LeggioViewModel
import com.example.ui.components.SectionPillChip
import com.example.ui.components.SimulatedDateBanner
import com.example.ui.screens.RehearsalsScreen
import com.example.ui.screens.RepertoireScreen
import com.example.ui.screens.WelcomeSectionScreen
import com.example.ui.sheets.AbsenceMessageSheet
import com.example.ui.sheets.SectionPickerSheet
import com.example.ui.sheets.SettingsSheet
import com.example.ui.theme.Avorio
import com.example.ui.theme.BluArdesia
import com.example.ui.theme.BluArdesiaContainer
import com.example.ui.theme.LeggioTheme
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaContainer
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Avorio.toArgb(),
                Avorio.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                Avorio.toArgb(),
                Avorio.toArgb()
            )
        )
        setContent {
            LeggioTheme {
                LeggioApp()
            }
        }
    }
}

@Composable
fun LeggioApp(viewModel: LeggioViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.absence_snackbar_copied)

    val selectedSection = uiState.selectedSection

    if (selectedSection == null) {
        WelcomeSectionScreen(
            onSelectSection = { section ->
                viewModel.selectSection(section)
            },
            onOpenSettings = { viewModel.openSettingsSheet() }
        )
    } else {
        // Back from Repertorio tab returns cleanly to Prove
        BackHandler(enabled = uiState.activeTab == LeggioTab.REPERTORIO) {
            viewModel.selectTab(LeggioTab.PROVE)
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Avorio)
        ) {
            val useRail = maxWidth >= 720.dp

            Scaffold(
                containerColor = Avorio,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        LeggioBottomBar(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        LeggioNavigationRail(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        LeggioTopBar(
                            selectedSection = selectedSection,
                            onOpenSectionSheet = viewModel::openSectionSheet,
                            onOpenSettingsSheet = viewModel::openSettingsSheet
                        )

                        if (uiState.fakeDateEnabled) {
                            SimulatedDateBanner(
                                fakeDateMillis = uiState.fakeDateMillis,
                                onClick = viewModel::openSettingsSheet
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

                        Crossfade(
                            targetState = uiState.activeTab,
                            modifier = Modifier.weight(1f),
                            label = "leggioTabCrossfade"
                        ) { tab ->
                            when (tab) {
                                LeggioTab.PROVE -> RehearsalsScreen(
                                    uiState = uiState,
                                    onOpenAbsenceSheet = viewModel::openAbsenceSheet
                                )
                                LeggioTab.REPERTORIO -> RepertoireScreen(
                                    uiState = uiState,
                                    onToggleStudied = viewModel::togglePieceStudied,
                                    onOpenSectionSheet = viewModel::openSectionSheet
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Section switcher modal sheet
    if (uiState.showSectionSheet) {
        SectionPickerSheet(
            selectedSection = uiState.selectedSection,
            onSelectSection = { section ->
                viewModel.selectSection(section)
                scope.launch {
                    snackbarHostState.showSnackbar("Sezione impostata: ${section.displayName}")
                }
            },
            onDismiss = viewModel::closeSectionSheet
        )
    }

    // Elena absence message modal sheet
    val absenceTarget = uiState.nextAbsenceTarget
    if (uiState.showAbsenceSheet && absenceTarget != null && selectedSection != null) {
        AbsenceMessageSheet(
            targetEvent = absenceTarget,
            section = selectedSection,
            onMessageCopied = {
                scope.launch {
                    snackbarHostState.showSnackbar(copiedMessage)
                }
            },
            onDismiss = viewModel::closeAbsenceSheet
        )
    }

    // Discreet Settings sheet ("Data finta di sistema")
    if (uiState.showSettingsSheet) {
        SettingsSheet(
            selectedSection = uiState.selectedSection,
            fakeDateEnabled = uiState.fakeDateEnabled,
            fakeDateMillis = uiState.fakeDateMillis,
            onOpenSectionPicker = viewModel::openSectionSheet,
            onToggleFakeDate = viewModel::setFakeDateEnabled,
            onSetFakeDateMillis = { viewModel.setFakeDateMillis(it, enableImmediately = true) },
            onResetRealTime = viewModel::resetToRealTime,
            onDismiss = viewModel::closeSettingsSheet
        )
    }
}

@Composable
private fun LeggioTopBar(
    selectedSection: com.example.data.VoiceSection,
    onOpenSectionSheet: () -> Unit,
    onOpenSettingsSheet: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = BluArdesia
            )
            Text(
                text = "${stringResource(R.string.choir_name)} · ${stringResource(R.string.choir_years)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SectionPillChip(
                section = selectedSection,
                onClick = onOpenSectionSheet
            )
            IconButton(
                onClick = onOpenSettingsSheet,
                modifier = Modifier.testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = BluArdesia
                )
            }
        }
    }
}

@Composable
private fun LeggioBottomBar(
    activeTab: LeggioTab,
    onSelectTab: (LeggioTab) -> Unit
) {
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars
        ) {
            NavigationBarItem(
                selected = activeTab == LeggioTab.PROVE,
                onClick = { onSelectTab(LeggioTab.PROVE) },
                modifier = Modifier.testTag("tab_prove"),
                icon = {
                    Icon(
                        imageVector = if (activeTab == LeggioTab.PROVE) {
                            Icons.Rounded.CalendarMonth
                        } else {
                            Icons.Outlined.CalendarMonth
                        },
                        contentDescription = stringResource(R.string.nav_rehearsals)
                    )
                },
                label = { Text(stringResource(R.string.nav_rehearsals)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BluArdesia,
                    selectedTextColor = BluArdesia,
                    indicatorColor = TerracottaContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            NavigationBarItem(
                selected = activeTab == LeggioTab.REPERTORIO,
                onClick = { onSelectTab(LeggioTab.REPERTORIO) },
                modifier = Modifier.testTag("tab_repertorio"),
                icon = {
                    Icon(
                        imageVector = if (activeTab == LeggioTab.REPERTORIO) {
                            Icons.Rounded.LibraryMusic
                        } else {
                            Icons.Outlined.LibraryMusic
                        },
                        contentDescription = stringResource(R.string.nav_repertoire)
                    )
                },
                label = { Text(stringResource(R.string.nav_repertoire)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BluArdesia,
                    selectedTextColor = BluArdesia,
                    indicatorColor = TerracottaContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun LeggioNavigationRail(
    activeTab: LeggioTab,
    onSelectTab: (LeggioTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationRailItem(
            selected = activeTab == LeggioTab.PROVE,
            onClick = { onSelectTab(LeggioTab.PROVE) },
            icon = {
                Icon(
                    imageVector = if (activeTab == LeggioTab.PROVE) {
                        Icons.Rounded.CalendarMonth
                    } else {
                        Icons.Outlined.CalendarMonth
                    },
                    contentDescription = stringResource(R.string.nav_rehearsals)
                )
            },
            label = { Text(stringResource(R.string.nav_rehearsals)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = BluArdesia,
                selectedTextColor = BluArdesia,
                indicatorColor = TerracottaContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        NavigationRailItem(
            selected = activeTab == LeggioTab.REPERTORIO,
            onClick = { onSelectTab(LeggioTab.REPERTORIO) },
            icon = {
                Icon(
                    imageVector = if (activeTab == LeggioTab.REPERTORIO) {
                        Icons.Rounded.LibraryMusic
                    } else {
                        Icons.Outlined.LibraryMusic
                    },
                    contentDescription = stringResource(R.string.nav_repertoire)
                )
            },
            label = { Text(stringResource(R.string.nav_repertoire)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = BluArdesia,
                selectedTextColor = BluArdesia,
                indicatorColor = TerracottaContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
