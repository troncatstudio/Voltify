package com.example.viewmodel

import android.app.Application
import android.bluetooth.BluetoothAdapter
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.FeedbackTone
import com.example.audio.SoundFeedbackPlayer
import com.example.bluetooth.VoltifyBluetoothManager
import com.example.data.VoltifyPreferencesRepository
import com.example.model.AmpLimitMode
import com.example.model.AppThemeStyle
import com.example.model.BluetoothDeviceInfo
import com.example.model.ConnectionState
import com.example.model.GraphPoint
import com.example.model.IncomingEsp32Packet
import com.example.model.MemoryPreset
import com.example.model.VoltifyUiState
import com.example.model.ShutdownOption
import com.example.protocol.VoltifyProtocol
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

class VoltifyViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = VoltifyPreferencesRepository(application)
    val bluetoothManager = VoltifyBluetoothManager(application)
    private val soundPlayer = SoundFeedbackPlayer(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<VoltifyUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            bluetoothManager.connectionState.collect { connState ->
                _uiState.update { it.copy(connectionState = connState) }
            }
        }
        viewModelScope.launch {
            bluetoothManager.incomingPackets.collect { incoming ->
                when (incoming) {
                    is IncomingEsp32Packet.FullTelemetry -> {
                        val packet = incoming.packet
                        _uiState.update { state ->
                            val newPoint = GraphPoint(
                                timestampMs = packet.timestampMs,
                                volt = packet.currentVolt,
                                amp = packet.currentAmp,
                                watt = packet.currentWatt
                            )
                            val updatedHistory = (state.graphPoints + newPoint).takeLast(MAX_GRAPH_POINTS)
                            state.copy(
                                currentVolt = packet.currentVolt,
                                currentAmp = packet.currentAmp,
                                currentWatt = packet.currentWatt,
                                currentEnergy = packet.currentEnergy,
                                telemetrySetVolt = packet.setVolt,
                                telemetrySetAmp = packet.setAmp,
                                regulationMode = packet.regulationMode,
                                graphPoints = updatedHistory
                            )
                        }
                    }

                    is IncomingEsp32Packet.SetPointUpdate -> {
                        _uiState.update { state ->
                            state.copy(
                                telemetrySetVolt = incoming.setVolt,
                                telemetrySetAmp = incoming.setAmp
                            )
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            bluetoothManager.bleDevices.collect { devices ->
                _uiState.update { it.copy(bleDevices = devices) }
            }
        }
        viewModelScope.launch {
            bluetoothManager.isScanningBle.collect { scanning ->
                _uiState.update { it.copy(isScanningBle = scanning) }
            }
        }
        viewModelScope.launch {
            bluetoothManager.statusMessages.collect { message ->
                _snackbarEvents.tryEmit(message)
            }
        }
    }

    private fun loadInitialState(): VoltifyUiState {
        val params = prefs.loadParameterConfig()
        return VoltifyUiState(
            savedMacAddress = prefs.loadMacAddress(),
            soundFeedbackEnabled = prefs.isSoundFeedbackEnabled(),
            selectedTheme = prefs.loadAppTheme(),
            isDisplayOn = prefs.isDisplayOn(),
            isOutputOn = prefs.isOutputOn(),
            parameterConfig = params,
            protectionVoltInput = formatTwoDecimals(params.protectionVoltage),
            shutdownValueInput = params.shutdownValue.toString(),
            isWattGraphEnabled = prefs.isWattGraphEnabled(),
            memoryPresets = prefs.loadMemoryPresets(),
            pairedDevices = bluetoothManager.getPairedDevices()
        )
    }

    fun playClickSound(tone: FeedbackTone = FeedbackTone.CLICK) {
        soundPlayer.play(tone, _uiState.value.soundFeedbackEnabled)
    }

    fun onConnectDisconnectClick(onNeedPermissions: () -> Unit, onNeedMacAddress: () -> Unit) {
        val state = _uiState.value
        playClickSound(FeedbackTone.CLICK)
        when (state.connectionState) {
            is ConnectionState.Connected, is ConnectionState.Connecting -> {
                bluetoothManager.disconnect()
            }

            is ConnectionState.Disconnected -> {
                if (!bluetoothManager.hasConnectPermission()) {
                    onNeedPermissions()
                    return
                }
                if (!bluetoothManager.isBluetoothEnabled()) {
                    _snackbarEvents.tryEmit("Please turn on Bluetooth to connect")
                    return
                }
                val mac = state.savedMacAddress.trim()
                if (mac.isEmpty()) {
                    onNeedMacAddress()
                    return
                }
                bluetoothManager.connect(mac)
            }
        }
    }

    fun connectDirectToSavedMac() {
        val state = _uiState.value
        if (state.savedMacAddress.isNotBlank() && bluetoothManager.hasConnectPermission()) {
            bluetoothManager.connect(state.savedMacAddress)
        }
    }

    fun toggleDisplay() {
        val nextOn = !_uiState.value.isDisplayOn
        playClickSound(if (nextOn) FeedbackTone.TOGGLE_ON else FeedbackTone.TOGGLE_OFF)
        _uiState.update { it.copy(isDisplayOn = nextOn) }
        prefs.saveDisplayOn(nextOn)
        val cmd = VoltifyProtocol.buildDisplayCommand(nextOn)
        transmitCommand(cmd, label = if (nextOn) "Display ON" else "Display OFF")
    }

    fun toggleOutput() {
        val nextOn = !_uiState.value.isOutputOn
        playClickSound(if (nextOn) FeedbackTone.TOGGLE_ON else FeedbackTone.TOGGLE_OFF)
        _uiState.update { it.copy(isOutputOn = nextOn) }
        prefs.saveOutputOn(nextOn)
        val cmd = VoltifyProtocol.buildOutputCommand(nextOn)
        transmitCommand(cmd, label = if (nextOn) "Output ON" else "Output OFF")
    }

    fun toggleCardFlip() {
        playClickSound(FeedbackTone.CLICK)
        _uiState.update { it.copy(isCardFlippedToGraph = !it.isCardFlippedToGraph) }
    }

    fun setCardSide(showGraph: Boolean) {
        if (_uiState.value.isCardFlippedToGraph == showGraph) return
        playClickSound(FeedbackTone.CLICK)
        _uiState.update { it.copy(isCardFlippedToGraph = showGraph) }
    }

    fun toggleWattGraph(enabled: Boolean) {
        playClickSound(if (enabled) FeedbackTone.TOGGLE_ON else FeedbackTone.TOGGLE_OFF)
        _uiState.update { it.copy(isWattGraphEnabled = enabled) }
        prefs.saveWattGraphEnabled(enabled)
    }

    fun updateSetVolt(value: Float) {
        val rounded = roundToTwoDecimals(value.coerceIn(MIN_VOLT, MAX_VOLT))
        _uiState.update { state ->
            val updated = state.parameterConfig.copy(setVolt = rounded)
            prefs.saveParameterConfig(updated)
            state.copy(parameterConfig = updated, activeMemoryPresetIndex = null)
        }
    }

    fun stepSetVolt(delta: Float) {
        playClickSound(FeedbackTone.CLICK)
        updateSetVolt(_uiState.value.parameterConfig.setVolt + delta)
    }

    fun updateSetAmp(value: Float) {
        val rounded = roundToTwoDecimals(value.coerceIn(0f, MAX_AMP))
        _uiState.update { state ->
            val updated = state.parameterConfig.copy(setAmp = rounded)
            prefs.saveParameterConfig(updated)
            state.copy(parameterConfig = updated, activeMemoryPresetIndex = null)
        }
    }

    fun stepSetAmp(delta: Float) {
        playClickSound(FeedbackTone.CLICK)
        updateSetAmp(_uiState.value.parameterConfig.setAmp + delta)
    }

    fun updateAmpLimitMode(mode: AmpLimitMode) {
        playClickSound(FeedbackTone.CLICK)
        _uiState.update { state ->
            val updated = state.parameterConfig.copy(ampLimitMode = mode)
            prefs.saveParameterConfig(updated)
            state.copy(parameterConfig = updated)
        }
    }

    fun updateAmpLimitValue(value: Float) {
        val rounded = roundToTwoDecimals(value.coerceIn(0f, MAX_AMP))
        _uiState.update { state ->
            val updated = state.parameterConfig.copy(ampLimitValue = rounded)
            prefs.saveParameterConfig(updated)
            state.copy(parameterConfig = updated)
        }
    }

    fun stepAmpLimitValue(delta: Float) {
        playClickSound(FeedbackTone.CLICK)
        updateAmpLimitValue(_uiState.value.parameterConfig.ampLimitValue + delta)
    }

    fun updateProtectionVoltInput(input: String) {
        val filtered = filterDecimalInput(input)
        val parsed = filtered.toFloatOrNull()
        _uiState.update { state ->
            val updatedConfig = if (parsed != null) {
                state.parameterConfig.copy(
                    protectionVoltage = roundToTwoDecimals(parsed.coerceIn(0f, 650f))
                )
            } else {
                state.parameterConfig
            }
            if (parsed != null) prefs.saveParameterConfig(updatedConfig)
            state.copy(
                protectionVoltInput = filtered,
                parameterConfig = updatedConfig
            )
        }
    }

    fun updateShutdownOption(option: ShutdownOption) {
        playClickSound(FeedbackTone.CLICK)
        _uiState.update { state ->
            val updated = state.parameterConfig.copy(shutdownOption = option)
            prefs.saveParameterConfig(updated)
            state.copy(parameterConfig = updated)
        }
    }

    fun updateShutdownValueInput(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(5)
        val parsed = digitsOnly.toIntOrNull()
        _uiState.update { state ->
            val updatedConfig = if (parsed != null) {
                state.parameterConfig.copy(shutdownValue = parsed.coerceIn(0, 65535))
            } else {
                state.parameterConfig.copy(shutdownValue = 0)
            }
            prefs.saveParameterConfig(updatedConfig)
            state.copy(
                shutdownValueInput = digitsOnly,
                parameterConfig = updatedConfig
            )
        }
    }

    fun sendParameters() {
        playClickSound(FeedbackTone.SEND_CONFIRM)
        val state = _uiState.value
        val protVolt = state.protectionVoltInput.toFloatOrNull()
            ?.coerceIn(0f, 650f)
            ?: state.parameterConfig.protectionVoltage
        val shutdownVal = state.shutdownValueInput.toIntOrNull()
            ?.coerceIn(0, 65535)
            ?: state.parameterConfig.shutdownValue

        val finalConfig = state.parameterConfig.copy(
            protectionVoltage = roundToTwoDecimals(protVolt),
            shutdownValue = shutdownVal
        )
        prefs.saveParameterConfig(finalConfig)

        _uiState.update {
            it.copy(
                parameterConfig = finalConfig,
                protectionVoltInput = formatTwoDecimals(finalConfig.protectionVoltage),
                shutdownValueInput = finalConfig.shutdownValue.toString()
            )
        }

        val packet = VoltifyProtocol.buildSendParameterCommand(finalConfig)
        transmitCommand(packet, label = "Parameters sent")
    }

    fun onMemoryPresetPressed(preset: MemoryPreset) {
        playClickSound(FeedbackTone.SEND_CONFIRM)
        _uiState.update { state ->
            val updatedConfig = state.parameterConfig.copy(
                setVolt = preset.setVolt,
                setAmp = preset.setAmp
            )
            prefs.saveParameterConfig(updatedConfig)
            state.copy(
                parameterConfig = updatedConfig,
                activeMemoryPresetIndex = preset.index
            )
        }
        val packet = VoltifyProtocol.buildMemoryCommand(preset.setVolt, preset.setAmp)
        transmitCommand(packet, label = "${preset.name} applied")
    }

    fun saveMemoryPreset(preset: MemoryPreset) {
        playClickSound(FeedbackTone.SEND_CONFIRM)
        val sanitized = preset.copy(
            name = preset.name.trim().ifEmpty { "Preset ${preset.index + 1}" },
            setVolt = roundToTwoDecimals(preset.setVolt.coerceIn(MIN_VOLT, MAX_VOLT)),
            setAmp = roundToTwoDecimals(preset.setAmp.coerceIn(0f, MAX_AMP))
        )
        prefs.saveMemoryPreset(sanitized)
        _uiState.update { state ->
            val updatedList = state.memoryPresets.map { existing ->
                if (existing.index == sanitized.index) sanitized else existing
            }
            state.copy(memoryPresets = updatedList)
        }
        _snackbarEvents.tryEmit("Saved preset \"${sanitized.name}\"")
    }

    fun saveMacAddress(rawMac: String): Boolean {
        val cleaned = rawMac.trim().uppercase(Locale.US)
        if (!BluetoothAdapter.checkBluetoothAddress(cleaned)) {
            playClickSound(FeedbackTone.TOGGLE_OFF)
            _snackbarEvents.tryEmit("Invalid MAC format. Use XX:XX:XX:XX:XX:XX")
            return false
        }
        playClickSound(FeedbackTone.SEND_CONFIRM)
        prefs.saveMacAddress(cleaned)
        _uiState.update { it.copy(savedMacAddress = cleaned) }
        _snackbarEvents.tryEmit("Saved MAC $cleaned for direct connect")
        return true
    }

    fun selectDeviceForDirectConnect(device: BluetoothDeviceInfo) {
        playClickSound(FeedbackTone.SEND_CONFIRM)
        val cleaned = device.address.trim().uppercase(Locale.US)
        prefs.saveMacAddress(cleaned)
        _uiState.update { it.copy(savedMacAddress = cleaned) }
        bluetoothManager.stopBleScan()
        _snackbarEvents.tryEmit("Selected ${device.name} ($cleaned)")
    }

    fun setSoundFeedbackEnabled(enabled: Boolean) {
        prefs.saveSoundFeedbackEnabled(enabled)
        _uiState.update { it.copy(soundFeedbackEnabled = enabled) }
        if (enabled) {
            soundPlayer.play(FeedbackTone.TOGGLE_ON, enabled = true)
        }
    }

    fun setAppTheme(theme: AppThemeStyle) {
        if (_uiState.value.selectedTheme == theme) return
        playClickSound(FeedbackTone.CLICK)
        prefs.saveAppTheme(theme)
        _uiState.update { it.copy(selectedTheme = theme) }
    }

    fun refreshPairedDevices() {
        _uiState.update { it.copy(pairedDevices = bluetoothManager.getPairedDevices()) }
    }

    fun startBleScan() {
        playClickSound(FeedbackTone.CLICK)
        bluetoothManager.startBleScan()
    }

    fun stopBleScan() {
        playClickSound(FeedbackTone.CLICK)
        bluetoothManager.stopBleScan()
    }

    private fun transmitCommand(bytes: ByteArray, label: String) {
        val hex = VoltifyProtocol.formatHex(bytes)
        _uiState.update { it.copy(lastCommandHex = hex) }
        viewModelScope.launch {
            val sent = bluetoothManager.sendBytes(bytes)
            if (sent) {
                _snackbarEvents.tryEmit("$label ($hex)")
            } else if (_uiState.value.connectionState !is ConnectionState.Connected) {
                _snackbarEvents.tryEmit("Saved locally · Connect Bluetooth to send $label")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothManager.release()
        soundPlayer.release()
    }

    companion object {
        const val MIN_VOLT = 1.5f
        const val MAX_VOLT = 40.0f
        const val MAX_AMP = 20.0f
        private const val MAX_GRAPH_POINTS = 60

        private fun roundToTwoDecimals(value: Float): Float =
            (value * 100f).roundToInt() / 100f

        private fun formatTwoDecimals(value: Float): String =
            String.format(Locale.US, "%.2f", value)

        private fun filterDecimalInput(raw: String): String {
            var seenDot = false
            val sb = StringBuilder()
            for (ch in raw) {
                if (ch.isDigit()) {
                    sb.append(ch)
                } else if (ch == '.' && !seenDot) {
                    seenDot = true
                    sb.append(ch)
                }
            }
            return sb.toString().take(7)
        }
    }
}
