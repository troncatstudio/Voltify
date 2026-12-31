package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppThemeStyle
import com.example.model.BluetoothDeviceInfo
import com.example.ui.theme.VoltifyThemeTokens
import com.example.ui.theme.VoltifyThemedBackdrop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    savedMacAddress: String,
    soundFeedbackEnabled: Boolean,
    selectedTheme: AppThemeStyle,
    pairedDevices: List<BluetoothDeviceInfo>,
    bleDevices: List<BluetoothDeviceInfo>,
    isScanningBle: Boolean,
    onBackClick: () -> Unit,
    onSaveMacAddress: (String) -> Boolean,
    onToggleSoundFeedback: (Boolean) -> Unit,
    onSelectTheme: (AppThemeStyle) -> Unit,
    onOpenDevicePicker: () -> Unit,
    onStartBleScan: () -> Unit,
    onStopBleScan: () -> Unit,
    onSelectDevice: (BluetoothDeviceInfo) -> Unit
) {
    BackHandler {
        onStopBleScan()
        onBackClick()
    }

    val context = LocalContext.current
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics

    var macInput by remember(savedMacAddress) { mutableStateOf(savedMacAddress) }
    var showDevicePickerDialog by remember { mutableStateOf(false) }

    VoltifyThemedBackdrop {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = Color.Transparent,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                onStopBleScan()
                                onBackClick()
                            },
                            modifier = Modifier.testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = style.headerBackground
                    )
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Bluetooth Direct Connect Section
                Card(
                    shape = RoundedCornerShape(style.largeCardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(style.cardBorderWidth, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = style.cardElevation)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(style.chipCornerRadius),
                                color = ext.voltContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bluetooth,
                                        contentDescription = null,
                                        tint = ext.voltAccent
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.settings_bluetooth_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        OutlinedTextField(
                            value = macInput,
                            onValueChange = { macInput = it.uppercase().take(17) },
                            label = { Text(stringResource(R.string.label_device_mac)) },
                            placeholder = { Text(stringResource(R.string.hint_device_mac)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = MaterialTheme.typography.labelSmall.fontFamily
                            ),
                            shape = RoundedCornerShape(style.inputCornerRadius),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mac_address_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onSaveMacAddress(macInput) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_mac_button"),
                                shape = RoundedCornerShape(style.chipCornerRadius)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_save_mac))
                            }

                            FilledTonalButton(
                                onClick = {
                                    onOpenDevicePicker()
                                    showDevicePickerDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pick_bluetooth_device_button"),
                                shape = RoundedCornerShape(style.chipCornerRadius)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BluetoothSearching,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Scan BLE",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 2. App Theme Selector Section (4 Themes)
                ThemeSelectorCard(
                    selectedTheme = selectedTheme,
                    onSelectTheme = onSelectTheme
                )

                // 3. Sound Feedback Toggle Section
                Card(
                    shape = RoundedCornerShape(style.largeCardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(style.cardBorderWidth, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = style.cardElevation)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(style.chipCornerRadius),
                            color = ext.ampContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = ext.ampAccent
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_sound_feedback),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.desc_sound_feedback),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedInk
                            )
                        }
                        Switch(
                            checked = soundFeedbackEnabled,
                            onCheckedChange = onToggleSoundFeedback,
                            modifier = Modifier.testTag("sound_feedback_switch")
                        )
                    }
                }

                // 4. About Section (App Name, Developer Name, Website, Phone Number with Icons)
                Card(
                    shape = RoundedCornerShape(style.largeCardCornerRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(style.cardBorderWidth, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = style.cardElevation)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_about_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // App Name Row with App Icon
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_voltify_logo),
                                contentDescription = stringResource(R.string.cd_app_icon),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(42.dp)
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.about_app_name_label),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        AboutInfoRow(
                            icon = Icons.Rounded.Person,
                            iconTint = ext.energyAccent,
                            iconBg = ext.energyContainer,
                            label = stringResource(R.string.about_developer_label),
                            value = stringResource(R.string.about_developer_value),
                            onClick = null
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        val websiteUrl = stringResource(R.string.about_website_value)
                        AboutInfoRow(
                            icon = Icons.Rounded.Language,
                            iconTint = ext.voltAccent,
                            iconBg = ext.voltContainer,
                            label = stringResource(R.string.about_website_label),
                            value = websiteUrl,
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl))
                                    )
                                }
                            }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        val phoneNumber = stringResource(R.string.about_phone_value)
                        AboutInfoRow(
                            icon = Icons.Rounded.Phone,
                            iconTint = ext.ampAccent,
                            iconBg = ext.ampContainer,
                            label = stringResource(R.string.about_phone_label),
                            value = phoneNumber,
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
                                    )
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
    }

    if (showDevicePickerDialog) {
        BluetoothDevicePickerDialog(
            pairedDevices = pairedDevices,
            bleDevices = bleDevices,
            isScanningBle = isScanningBle,
            onStartBleScan = onStartBleScan,
            onStopBleScan = onStopBleScan,
            onSelectDevice = { device ->
                macInput = device.address
                onSelectDevice(device)
                showDevicePickerDialog = false
            },
            onDismiss = {
                onStopBleScan()
                showDevicePickerDialog = false
            }
        )
    }
}

@Composable
private fun AboutInfoRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String,
    onClick: (() -> Unit)?
) {
    val ext = VoltifyThemeTokens.extendedColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = iconBg,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedInk
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BluetoothDevicePickerDialog(
    pairedDevices: List<BluetoothDeviceInfo>,
    bleDevices: List<BluetoothDeviceInfo>,
    isScanningBle: Boolean,
    onStartBleScan: () -> Unit,
    onStopBleScan: () -> Unit,
    onSelectDevice: (BluetoothDeviceInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = VoltifyThemeTokens.extendedColors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.dialog_pick_device_title),
                    style = MaterialTheme.typography.titleMedium
                )
                if (isScanningBle) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (isScanningBle) onStopBleScan() else onStartBleScan() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ble_scan_toggle_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BluetoothSearching,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isScanningBle) stringResource(R.string.action_stop_scan)
                        else stringResource(R.string.action_scan_ble)
                    )
                }

                if (pairedDevices.isEmpty() && bleDevices.isEmpty()) {
                    Text(
                        text = stringResource(R.string.msg_no_devices),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedInk,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        if (pairedDevices.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.label_paired_devices),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.voltAccent
                                )
                            }
                            items(pairedDevices, key = { "paired_${it.address}" }) { device ->
                                DeviceListRow(device = device, onClick = { onSelectDevice(device) })
                            }
                        }
                        if (bleDevices.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.label_ble_devices),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.ampAccent,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            items(bleDevices, key = { "ble_${it.address}" }) { device ->
                                DeviceListRow(device = device, onClick = { onSelectDevice(device) })
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun DeviceListRow(
    device: BluetoothDeviceInfo,
    onClick: () -> Unit
) {
    val ext = VoltifyThemeTokens.extendedColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = device.address,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedInk
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (device.isBle) ext.ampContainer else ext.voltContainer
            ) {
                Text(
                    text = if (device.rssi != null) "BLE ${device.rssi}dBm" else if (device.isBle) "BLE" else "SPP",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (device.isBle) ext.onAmpContainer else ext.onVoltContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
