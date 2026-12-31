package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.ElectricMeter
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.ui.graphics.vector.ImageVector

data class MemoryIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

object VoltifyMemoryIcons {
    val options: List<MemoryIconOption> = listOf(
        MemoryIconOption("bolt", "Volt", Icons.Rounded.Bolt),
        MemoryIconOption("usb", "USB", Icons.Rounded.Usb),
        MemoryIconOption("battery", "Battery", Icons.Rounded.BatteryChargingFull),
        MemoryIconOption("memory", "Logic", Icons.Rounded.Memory),
        MemoryIconOption("power", "Bench", Icons.Rounded.Power),
        MemoryIconOption("speed", "Motor", Icons.Rounded.Speed),
        MemoryIconOption("flash", "Boost", Icons.Rounded.FlashOn),
        MemoryIconOption("board", "Board", Icons.Rounded.DeveloperBoard),
        MemoryIconOption("meter", "Meter", Icons.Rounded.ElectricMeter),
        MemoryIconOption("lightbulb", "LED", Icons.Rounded.Lightbulb),
        MemoryIconOption("tune", "Custom", Icons.Rounded.Tune),
        MemoryIconOption("precision", "Lab", Icons.Rounded.PrecisionManufacturing),
        MemoryIconOption("thermostat", "Heater", Icons.Rounded.Thermostat)
    )

    fun resolve(key: String): ImageVector =
        options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.Bolt
}
