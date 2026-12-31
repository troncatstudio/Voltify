package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.FeedbackTone
import com.example.model.MemoryPreset
import com.example.ui.components.EditMemoryPresetDialog
import com.example.ui.components.FlippableParameterGraphCard
import com.example.ui.components.MemoryPresetsSection
import com.example.ui.components.QuickControlRoundedCard
import com.example.ui.components.TelemetrySectionGrid
import com.example.ui.components.VoltifyAppHeader
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.VoltifyTheme
import com.example.ui.theme.VoltifyThemedBackdrop
import com.example.viewmodel.VoltifyViewModel
import kotlinx.coroutines.launch

private enum class VoltifyDestination {
    DASHBOARD,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            VoltifyApp()
        }
    }
}

@Composable
fun VoltifyApp(
    viewModel: VoltifyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var currentDestination by remember { mutableStateOf(VoltifyDestination.DASHBOARD) }
    var editingPreset by remember { mutableStateOf<MemoryPreset?>(null) }
    var pendingConnectAfterPermission by remember { mutableStateOf(false) }

    val msgPermRequired = stringResource(R.string.msg_permission_required)
    val msgNoMac = stringResource(R.string.msg_no_mac_configured)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val anyGranted = results.values.any { it }
        if (anyGranted) {
            viewModel.refreshPairedDevices()
            if (pendingConnectAfterPermission) {
                pendingConnectAfterPermission = false
                if (uiState.savedMacAddress.isBlank()) {
                    currentDestination = VoltifyDestination.SETTINGS
                    coroutineScope.launch { snackbarHostState.showSnackbar(msgNoMac) }
                } else {
                    viewModel.connectDirectToSavedMac()
                }
            }
        } else {
            pendingConnectAfterPermission = false
            coroutineScope.launch { snackbarHostState.showSnackbar(msgPermRequired) }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    VoltifyTheme(themeStyle = uiState.selectedTheme) {
    AnimatedContent(
        targetState = currentDestination,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "voltify_screen_transition"
    ) { destination ->
        when (destination) {
            VoltifyDestination.DASHBOARD -> {
                VoltifyThemedBackdrop {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        VoltifyAppHeader(
                            connectionState = uiState.connectionState,
                            savedMacAddress = uiState.savedMacAddress,
                            onConnectDisconnectClick = {
                                viewModel.onConnectDisconnectClick(
                                    onNeedPermissions = {
                                        pendingConnectAfterPermission = true
                                        permissionLauncher.launch(
                                            viewModel.bluetoothManager.requiredPermissions()
                                        )
                                    },
                                    onNeedMacAddress = {
                                        currentDestination = VoltifyDestination.SETTINGS
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(msgNoMac)
                                        }
                                    }
                                )
                            },
                            onSettingsClick = {
                                viewModel.playClickSound(FeedbackTone.CLICK)
                                viewModel.refreshPairedDevices()
                                currentDestination = VoltifyDestination.SETTINGS
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // 2. Rounded CardView (Display + Output)
                            QuickControlRoundedCard(
                                isDisplayOn = uiState.isDisplayOn,
                                isOutputOn = uiState.isOutputOn,
                                onToggleDisplay = viewModel::toggleDisplay,
                                onToggleOutput = viewModel::toggleOutput
                            )

                            // 3. Section 1: Uniform 2x2 Telemetry Grid (Volt, Amp, Watt + CC/CV, Energy)
                            TelemetrySectionGrid(
                                currentVolt = uiState.currentVolt,
                                currentAmp = uiState.currentAmp,
                                currentWatt = uiState.currentWatt,
                                currentEnergy = uiState.currentEnergy,
                                setVolt = uiState.telemetrySetVolt,
                                setAmp = uiState.telemetrySetAmp,
                                regulationMode = uiState.regulationMode,
                                graphPoints = uiState.graphPoints
                            )

                            // 4 & 5. Flippable CardView (Side A: Parameter / Side B: Live Graph)
                            FlippableParameterGraphCard(
                                isFlippedToGraph = uiState.isCardFlippedToGraph,
                                parameterConfig = uiState.parameterConfig,
                                protectionVoltInput = uiState.protectionVoltInput,
                                shutdownValueInput = uiState.shutdownValueInput,
                                isWattGraphEnabled = uiState.isWattGraphEnabled,
                                graphPoints = uiState.graphPoints,
                                onFlipClick = viewModel::toggleCardFlip,
                                onSetVoltChange = viewModel::updateSetVolt,
                                onStepSetVolt = viewModel::stepSetVolt,
                                onSetAmpChange = viewModel::updateSetAmp,
                                onStepSetAmp = viewModel::stepSetAmp,
                                onAmpLimitModeChange = viewModel::updateAmpLimitMode,
                                onAmpLimitValueChange = viewModel::updateAmpLimitValue,
                                onStepAmpLimitValue = viewModel::stepAmpLimitValue,
                                onProtectionVoltInputChange = viewModel::updateProtectionVoltInput,
                                onShutdownOptionChange = viewModel::updateShutdownOption,
                                onShutdownValueInputChange = viewModel::updateShutdownValueInput,
                                onSendClick = viewModel::sendParameters,
                                onToggleWattGraph = viewModel::toggleWattGraph
                            )

                            // 6. Section 2: Horizontal 3x2 Memory Preset Buttons
                            MemoryPresetsSection(
                                presets = uiState.memoryPresets,
                                activePresetIndex = uiState.activeMemoryPresetIndex,
                                onPresetClick = viewModel::onMemoryPresetPressed,
                                onPresetLongClick = { preset ->
                                    viewModel.playClickSound(FeedbackTone.LONG_PRESS)
                                    editingPreset = preset
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
                }
            }

            VoltifyDestination.SETTINGS -> {
                SettingsScreen(
                    savedMacAddress = uiState.savedMacAddress,
                    soundFeedbackEnabled = uiState.soundFeedbackEnabled,
                    selectedTheme = uiState.selectedTheme,
                    pairedDevices = uiState.pairedDevices,
                    bleDevices = uiState.bleDevices,
                    isScanningBle = uiState.isScanningBle,
                    onBackClick = {
                        viewModel.playClickSound(FeedbackTone.CLICK)
                        currentDestination = VoltifyDestination.DASHBOARD
                    },
                    onSaveMacAddress = viewModel::saveMacAddress,
                    onToggleSoundFeedback = viewModel::setSoundFeedbackEnabled,
                    onSelectTheme = viewModel::setAppTheme,
                    onOpenDevicePicker = {
                        if (!viewModel.bluetoothManager.hasConnectPermission() ||
                            !viewModel.bluetoothManager.hasScanPermission()
                        ) {
                            permissionLauncher.launch(
                                viewModel.bluetoothManager.requiredPermissions()
                            )
                        } else {
                            viewModel.refreshPairedDevices()
                        }
                    },
                    onStartBleScan = {
                        if (!viewModel.bluetoothManager.hasScanPermission()) {
                            permissionLauncher.launch(
                                viewModel.bluetoothManager.requiredPermissions()
                            )
                        } else {
                            viewModel.startBleScan()
                        }
                    },
                    onStopBleScan = viewModel::stopBleScan,
                    onSelectDevice = viewModel::selectDeviceForDirectConnect
                )
            }
        }
    }

    editingPreset?.let { presetToEdit ->
        EditMemoryPresetDialog(
            preset = presetToEdit,
            onDismiss = {
                viewModel.playClickSound(FeedbackTone.CLICK)
                editingPreset = null
            },
            onSave = { updated ->
                viewModel.saveMemoryPreset(updated)
                editingPreset = null
            }
        )
    }
    }
}
