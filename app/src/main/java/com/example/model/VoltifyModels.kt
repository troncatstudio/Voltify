package com.example.model

enum class AmpLimitMode(val displayName: String, val protocolByte: Byte) {
    MIN_AMP("MinAmp", 0x1B.toByte()),
    MAX_AMP("MaxAmp", 0x2B.toByte());

    companion object {
        fun fromKey(key: String?): AmpLimitMode =
            entries.firstOrNull { it.name == key } ?: MAX_AMP
    }
}

enum class ShutdownOption(
    val displayName: String,
    val unitLabel: String,
    val protocolByte: Byte
) {
    TIMER("Timer", "S", 0x1C.toByte()),
    TRIGGER_TIMER("Trigger Timer", "S", 0x2C.toByte()),
    ENERGY("Energy", "Wh", 0x3C.toByte());

    companion object {
        fun fromKey(key: String?): ShutdownOption =
            entries.firstOrNull { it.name == key } ?: TIMER
    }
}

enum class RegulationMode {
    UNKNOWN,
    CC,
    CV
}

sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data class Connecting(val address: String) : ConnectionState
    data class Connected(
        val deviceName: String,
        val address: String,
        val transportLabel: String
    ) : ConnectionState
}

data class BluetoothDeviceInfo(
    val name: String,
    val address: String,
    val isBle: Boolean,
    val rssi: Int? = null
)

data class TelemetryPacket(
    val currentVolt: Float,
    val currentAmp: Float,
    val currentEnergy: Float,
    val setVolt: Float,
    val setAmp: Float,
    val regulationMode: RegulationMode,
    val timestampMs: Long = System.currentTimeMillis()
) {
    val currentWatt: Float
        get() = currentVolt * currentAmp
}

sealed interface IncomingEsp32Packet {
    data class FullTelemetry(val packet: TelemetryPacket) : IncomingEsp32Packet
    data class SetPointUpdate(
        val setVolt: Float,
        val setAmp: Float,
        val timestampMs: Long = System.currentTimeMillis()
    ) : IncomingEsp32Packet
}

data class MemoryPreset(
    val index: Int,
    val name: String,
    val iconKey: String,
    val setVolt: Float,
    val setAmp: Float
)

data class ParameterConfig(
    val setVolt: Float = 12.0f,
    val setAmp: Float = 2.0f,
    val ampLimitMode: AmpLimitMode = AmpLimitMode.MAX_AMP,
    val ampLimitValue: Float = 5.0f,
    val protectionVoltage: Float = 32.0f,
    val shutdownOption: ShutdownOption = ShutdownOption.TIMER,
    val shutdownValue: Int = 60
)

data class GraphPoint(
    val timestampMs: Long,
    val volt: Float,
    val amp: Float,
    val watt: Float
)

enum class AppThemeStyle(
    val displayName: String,
    val shortTitle: String,
    val description: String
) {
    DEFAULT(
        displayName = "Theme 1 · Default",
        shortTitle = "Default",
        description = "Clean Swiss benchtop"
    ),
    SEMANTIC_UI(
        displayName = "Theme 2 · Semantic UI",
        shortTitle = "Semantic UI",
        description = "Crisp segments & classic colors"
    ),
    SOFT_GLASS(
        displayName = "Theme 3 · Soft Glass",
        shortTitle = "Soft Glass",
        description = "Frosted glass on pastel mesh"
    ),
    BOOTSTRAP(
        displayName = "Theme 4 · Bootstrap",
        shortTitle = "Bootstrap",
        description = "Bootstrap 5 cards & palette"
    );

    companion object {
        fun fromKey(key: String?): AppThemeStyle =
            entries.firstOrNull { it.name == key } ?: DEFAULT
    }
}

data class VoltifyUiState(
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val savedMacAddress: String = "",
    val soundFeedbackEnabled: Boolean = true,
    val selectedTheme: AppThemeStyle = AppThemeStyle.DEFAULT,
    val isDisplayOn: Boolean = true,
    val isOutputOn: Boolean = false,
    val regulationMode: RegulationMode = RegulationMode.UNKNOWN,
    val currentVolt: Float = 0.0f,
    val currentAmp: Float = 0.0f,
    val currentWatt: Float = 0.0f,
    val currentEnergy: Float = 0.0f,
    val telemetrySetVolt: Float = 0.0f,
    val telemetrySetAmp: Float = 0.0f,
    val parameterConfig: ParameterConfig = ParameterConfig(),
    val protectionVoltInput: String = "32.00",
    val shutdownValueInput: String = "60",
    val isCardFlippedToGraph: Boolean = false,
    val isWattGraphEnabled: Boolean = false,
    val graphPoints: List<GraphPoint> = emptyList(),
    val memoryPresets: List<MemoryPreset> = emptyList(),
    val activeMemoryPresetIndex: Int? = null,
    val pairedDevices: List<BluetoothDeviceInfo> = emptyList(),
    val bleDevices: List<BluetoothDeviceInfo> = emptyList(),
    val isScanningBle: Boolean = false,
    val lastCommandHex: String = ""
)
