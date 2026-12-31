package com.example

import com.example.model.AmpLimitMode
import com.example.model.IncomingEsp32Packet
import com.example.model.ParameterConfig
import com.example.model.RegulationMode
import com.example.model.ShutdownOption
import com.example.protocol.Esp32TelemetryStreamParser
import com.example.protocol.VoltifyProtocol
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoltifyProtocolTest {

    @Test
    fun displayOnAndOffCommandsMatchSpec() {
        assertArrayEquals(
            byteArrayOf(0x5A.toByte(), 0x3F.toByte(), 0x5B.toByte()),
            VoltifyProtocol.buildDisplayCommand(isOn = true)
        )
        assertArrayEquals(
            byteArrayOf(0x5A.toByte(), 0x4F.toByte(), 0x5B.toByte()),
            VoltifyProtocol.buildDisplayCommand(isOn = false)
        )
    }

    @Test
    fun outputOnAndOffCommandsMatchSpec() {
        assertArrayEquals(
            byteArrayOf(0x8A.toByte(), 0x3F.toByte(), 0x5B.toByte()),
            VoltifyProtocol.buildOutputCommand(isOn = true)
        )
        assertArrayEquals(
            byteArrayOf(0x5A.toByte(), 0x4F.toByte(), 0x5B.toByte()),
            VoltifyProtocol.buildOutputCommand(isOn = false)
        )
    }

    @Test
    fun memoryCommandPacksHeaderVoltAmpFooter() {
        // 12.34V -> 1234 = 0x04D2; 2.50A -> 250 = 0x00FA
        val bytes = VoltifyProtocol.buildMemoryCommand(setVolt = 12.34f, setAmp = 2.50f)
        assertArrayEquals(
            byteArrayOf(
                0x5F.toByte(),
                0x04.toByte(), 0xD2.toByte(),
                0x00.toByte(), 0xFA.toByte(),
                0x5B.toByte()
            ),
            bytes
        )
    }

    @Test
    fun sendParameterCommandPacksAllFieldsSequentially() {
        val config = ParameterConfig(
            setVolt = 12.00f,            // 1200 = 0x04B0
            setAmp = 3.50f,              // 350  = 0x015E
            ampLimitMode = AmpLimitMode.MIN_AMP, // 0x1B
            ampLimitValue = 0.50f,       // 50   = 0x0032
            protectionVoltage = 25.00f,  // 2500 = 0x09C4
            shutdownOption = ShutdownOption.ENERGY, // 0x3C
            shutdownValue = 300          // 300  = 0x012C
        )
        val packet = VoltifyProtocol.buildSendParameterCommand(config)
        assertArrayEquals(
            byteArrayOf(
                0x3F.toByte(),
                0x04.toByte(), 0xB0.toByte(),
                0x01.toByte(), 0x5E.toByte(),
                0x1B.toByte(),
                0x00.toByte(), 0x32.toByte(),
                0x09.toByte(), 0xC4.toByte(),
                0x3C.toByte(),
                0x01.toByte(), 0x2C.toByte(),
                0x5B.toByte()
            ),
            packet
        )
    }

    @Test
    fun telemetryStreamParserReassemblesFragmentedEsp32Frame() {
        val parser = Esp32TelemetryStreamParser()
        // Current Volt = 12.35V (0x04D3), Amp = 1.50A (0x0096), Energy = 4.25Wh (0x01A9)
        // Set Volt = 12.50V (0x04E2), Set Amp = 2.00A (0x00C8), Mode = CV (0x7B)
        val frame = byteArrayOf(
            0x5F.toByte(),
            0x04.toByte(), 0xD3.toByte(),
            0x00.toByte(), 0x96.toByte(),
            0x01.toByte(), 0xA9.toByte(),
            0x04.toByte(), 0xE2.toByte(),
            0x00.toByte(), 0xC8.toByte(),
            0x7B.toByte(),
            0x5B.toByte()
        )
        val part1 = byteArrayOf(0x00, 0x11) + frame.copyOfRange(0, 6)
        val part2 = frame.copyOfRange(6, frame.size)

        assertEquals(0, parser.appendAndParse(part1).size)
        val packets = parser.appendAndParse(part2)
        assertEquals(1, packets.size)
        assertTrue(packets.first() is IncomingEsp32Packet.FullTelemetry)
        val packet = (packets.first() as IncomingEsp32Packet.FullTelemetry).packet
        assertEquals(12.35f, packet.currentVolt, 0.001f)
        assertEquals(1.50f, packet.currentAmp, 0.001f)
        assertEquals(4.25f, packet.currentEnergy, 0.001f)
        assertEquals(12.50f, packet.setVolt, 0.001f)
        assertEquals(2.00f, packet.setAmp, 0.001f)
        assertEquals(RegulationMode.CV, packet.regulationMode)
        assertEquals(12.35f * 1.50f, packet.currentWatt, 0.01f)
    }

    @Test
    fun incomingSixByteSetPointFrameUpdatesSetVoltAndSetAmp() {
        val parser = Esp32TelemetryStreamParser()
        // 0x5F Header, SetV = 19.50V (1950 = 0x079E), SetA = 3.25A (325 = 0x0145), 0x5B Footer
        val frame = byteArrayOf(
            0x5F.toByte(),
            0x07.toByte(), 0x9E.toByte(),
            0x01.toByte(), 0x45.toByte(),
            0x5B.toByte()
        )
        val packets = parser.appendAndParse(frame)
        assertEquals(1, packets.size)
        assertTrue(packets.first() is IncomingEsp32Packet.SetPointUpdate)
        val update = packets.first() as IncomingEsp32Packet.SetPointUpdate
        assertEquals(19.50f, update.setVolt, 0.001f)
        assertEquals(3.25f, update.setAmp, 0.001f)
    }
}
