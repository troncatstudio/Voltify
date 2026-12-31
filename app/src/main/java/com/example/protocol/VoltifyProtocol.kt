package com.example.protocol

import com.example.model.IncomingEsp32Packet
import com.example.model.ParameterConfig
import com.example.model.RegulationMode
import com.example.model.TelemetryPacket
import kotlin.math.roundToInt

/**
 * Binary packet encoder & decoder for Voltify ESP32 Smart Power Supply communication.
 *
 * All multi-byte numeric fields are packed as big-endian unsigned 16-bit integers (0..65535),
 * with voltage, current, and energy values scaled by 100 (fixed-point 2 decimal places).
 */
object VoltifyProtocol {

    const val HEADER_DISPLAY_OR_OFF: Byte = 0x5A.toByte()
    const val HEADER_OUTPUT_ON: Byte = 0x8A.toByte()
    const val HEADER_PARAMETER: Byte = 0x3F.toByte()
    const val HEADER_MEMORY_OR_TELEMETRY: Byte = 0x5F.toByte()

    const val CMD_ON: Byte = 0x3F.toByte()
    const val CMD_OFF: Byte = 0x4F.toByte()

    const val MODE_CC_BYTE: Byte = 0x6B.toByte()
    const val MODE_CV_BYTE: Byte = 0x7B.toByte()

    const val FOOTER: Byte = 0x5B.toByte()

    const val SETPOINT_FRAME_SIZE = 6
    const val TELEMETRY_FRAME_SIZE = 13

    /**
     * Display push button command:
     * ON  -> 0x5A, 0x3F, 0x5B
     * OFF -> 0x5A, 0x4F, 0x5B
     */
    fun buildDisplayCommand(isOn: Boolean): ByteArray = byteArrayOf(
        HEADER_DISPLAY_OR_OFF,
        if (isOn) CMD_ON else CMD_OFF,
        FOOTER
    )

    /**
     * Output toggle button command:
     * ON  -> 0x8A, 0x3F, 0x5B
     * OFF -> 0x5A, 0x4F, 0x5B
     */
    fun buildOutputCommand(isOn: Boolean): ByteArray = if (isOn) {
        byteArrayOf(HEADER_OUTPUT_ON, CMD_ON, FOOTER)
    } else {
        byteArrayOf(HEADER_DISPLAY_OR_OFF, CMD_OFF, FOOTER)
    }

    /**
     * Send Button command (14 bytes sequential big-endian):
     * [0]      = 0x3F Header
     * [1..2]   = Set Volt x 100
     * [3..4]   = Set Amp x 100
     * [5]      = 0x1B if MinAmp selected else 0x2B (MaxAmp)
     * [6..7]   = Min/Max Amp x 100
     * [8..9]   = Protection Volt x 100
     * [10]     = Shutdown option (0x1C Timer, 0x2C Trigger Timer, 0x3C Energy/Watt)
     * [11..12] = Shutdown value (unsigned int)
     * [13]     = 0x5B Footer
     */
    fun buildSendParameterCommand(config: ParameterConfig): ByteArray {
        val setVoltScaled = toScaledUInt16(config.setVolt)
        val setAmpScaled = toScaledUInt16(config.setAmp)
        val limitAmpScaled = toScaledUInt16(config.ampLimitValue)
        val protVoltScaled = toScaledUInt16(config.protectionVoltage)
        val shutdownRaw = config.shutdownValue.coerceIn(0, 0xFFFF)

        return byteArrayOf(
            HEADER_PARAMETER,
            highByte(setVoltScaled),
            lowByte(setVoltScaled),
            highByte(setAmpScaled),
            lowByte(setAmpScaled),
            config.ampLimitMode.protocolByte,
            highByte(limitAmpScaled),
            lowByte(limitAmpScaled),
            highByte(protVoltScaled),
            lowByte(protVoltScaled),
            config.shutdownOption.protocolByte,
            highByte(shutdownRaw),
            lowByte(shutdownRaw),
            FOOTER
        )
    }

    /**
     * Memory button command (6 bytes):
     * [0]    = 0x5F Header
     * [1..2] = Set Volt x 100
     * [3..4] = Set Amp x 100
     * [5]    = 0x5B Footer
     */
    fun buildMemoryCommand(setVolt: Float, setAmp: Float): ByteArray {
        val voltScaled = toScaledUInt16(setVolt)
        val ampScaled = toScaledUInt16(setAmp)
        return byteArrayOf(
            HEADER_MEMORY_OR_TELEMETRY,
            highByte(voltScaled),
            lowByte(voltScaled),
            highByte(ampScaled),
            lowByte(ampScaled),
            FOOTER
        )
    }

    /**
     * Parses a 6-byte incoming SetPoint frame updating live telemetry SetV & SetA:
     * [0]    = 0x5F Header
     * [1..2] = Set Volt x 100
     * [3..4] = Set Amp x 100
     * [5]    = 0x5B Footer
     */
    fun parseSetPointFrame(frame: ByteArray): IncomingEsp32Packet.SetPointUpdate? {
        if (frame.size != SETPOINT_FRAME_SIZE) return null
        if (frame[0] != HEADER_MEMORY_OR_TELEMETRY || frame[SETPOINT_FRAME_SIZE - 1] != FOOTER) {
            return null
        }
        val setVolt = readUInt16(frame[1], frame[2]) / 100f
        val setAmp = readUInt16(frame[3], frame[4]) / 100f
        return IncomingEsp32Packet.SetPointUpdate(
            setVolt = setVolt,
            setAmp = setAmp
        )
    }

    /**
     * Parses a complete 13-byte ESP32 1-second telemetry frame:
     * [0]     = 0x5F Header
     * [1..2]  = Current Volt x 100
     * [3..4]  = Current Amp x 100
     * [5..6]  = Current Energy x 100
     * [7..8]  = Set Volt x 100
     * [9..10] = Set Amp x 100
     * [11]    = 0x6B if CC, 0x7B if CV
     * [12]    = 0x5B Footer
     */
    fun parseTelemetryFrame(frame: ByteArray): TelemetryPacket? {
        if (frame.size != TELEMETRY_FRAME_SIZE) return null
        if (frame[0] != HEADER_MEMORY_OR_TELEMETRY || frame[TELEMETRY_FRAME_SIZE - 1] != FOOTER) {
            return null
        }

        val currentVolt = readUInt16(frame[1], frame[2]) / 100f
        val currentAmp = readUInt16(frame[3], frame[4]) / 100f
        val currentEnergy = readUInt16(frame[5], frame[6]) / 100f
        val setVolt = readUInt16(frame[7], frame[8]) / 100f
        val setAmp = readUInt16(frame[9], frame[10]) / 100f
        val regMode = when (frame[11]) {
            MODE_CC_BYTE -> RegulationMode.CC
            MODE_CV_BYTE -> RegulationMode.CV
            else -> RegulationMode.UNKNOWN
        }

        return TelemetryPacket(
            currentVolt = currentVolt,
            currentAmp = currentAmp,
            currentEnergy = currentEnergy,
            setVolt = setVolt,
            setAmp = setAmp,
            regulationMode = regMode
        )
    }

    fun formatHex(bytes: ByteArray): String =
        bytes.joinToString(" ") { b -> "0x%02X".format(b.toInt() and 0xFF) }

    private fun toScaledUInt16(value: Float): Int =
        (value.coerceAtLeast(0f) * 100f).roundToInt().coerceIn(0, 0xFFFF)

    private fun highByte(value: Int): Byte = ((value ushr 8) and 0xFF).toByte()

    private fun lowByte(value: Int): Byte = (value and 0xFF).toByte()

    private fun readUInt16(high: Byte, low: Byte): Int =
        ((high.toInt() and 0xFF) shl 8) or (low.toInt() and 0xFF)
}

/**
 * Streaming byte frame reassembler for BLE GATT notifications.
 * Supports both:
 * - 13-byte Full Telemetry frames (0x5F ... 0x6B/0x7B 0x5B)
 * - 6-byte SetPoint frames (0x5F, SetV_H, SetV_L, SetA_H, SetA_L, 0x5B)
 */
class Esp32TelemetryStreamParser {
    private val buffer = ArrayList<Byte>(64)

    fun appendAndParse(chunk: ByteArray): List<IncomingEsp32Packet> {
        if (chunk.isEmpty()) return emptyList()
        for (b in chunk) {
            buffer.add(b)
        }

        val parsed = mutableListOf<IncomingEsp32Packet>()
        while (buffer.size >= VoltifyProtocol.SETPOINT_FRAME_SIZE) {
            val headerIdx = buffer.indexOf(VoltifyProtocol.HEADER_MEMORY_OR_TELEMETRY)
            if (headerIdx < 0) {
                buffer.clear()
                break
            }
            if (headerIdx > 0) {
                buffer.subList(0, headerIdx).clear()
            }
            if (buffer.size < VoltifyProtocol.SETPOINT_FRAME_SIZE) {
                break
            }

            val hasFullLength = buffer.size >= VoltifyProtocol.TELEMETRY_FRAME_SIZE
            val hasFullFooter =
                hasFullLength && buffer[VoltifyProtocol.TELEMETRY_FRAME_SIZE - 1] == VoltifyProtocol.FOOTER
            val hasValidModeByte = hasFullLength && (
                buffer[11] == VoltifyProtocol.MODE_CC_BYTE ||
                    buffer[11] == VoltifyProtocol.MODE_CV_BYTE
                )
            val hasShortFooter = buffer[VoltifyProtocol.SETPOINT_FRAME_SIZE - 1] == VoltifyProtocol.FOOTER

            when {
                // Full 13-byte telemetry frame takes priority when valid 13-byte framing is present
                hasFullFooter && (!hasShortFooter || hasValidModeByte) -> {
                    val frame = ByteArray(VoltifyProtocol.TELEMETRY_FRAME_SIZE) { buffer[it] }
                    VoltifyProtocol.parseTelemetryFrame(frame)?.let {
                        parsed.add(IncomingEsp32Packet.FullTelemetry(it))
                    }
                    buffer.subList(0, VoltifyProtocol.TELEMETRY_FRAME_SIZE).clear()
                }

                // 6-byte SetV/SetA update frame
                hasShortFooter -> {
                    val frame = ByteArray(VoltifyProtocol.SETPOINT_FRAME_SIZE) { buffer[it] }
                    VoltifyProtocol.parseSetPointFrame(frame)?.let { parsed.add(it) }
                    buffer.subList(0, VoltifyProtocol.SETPOINT_FRAME_SIZE).clear()
                }

                // Enough bytes for a full frame, yet neither footer matched: resync past false header
                hasFullLength -> {
                    buffer.removeAt(0)
                }

                // Waiting for remaining bytes of a fragmented 13-byte telemetry frame
                else -> {
                    break
                }
            }
        }

        if (buffer.size > 128) {
            buffer.subList(0, buffer.size - VoltifyProtocol.TELEMETRY_FRAME_SIZE).clear()
        }
        return parsed
    }

    fun reset() {
        buffer.clear()
    }
}
