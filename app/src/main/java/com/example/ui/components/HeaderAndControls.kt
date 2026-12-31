package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ConnectionState
import com.example.ui.theme.VoltifyThemeTokens

@Composable
fun VoltifyAppHeader(
    connectionState: ConnectionState,
    savedMacAddress: String,
    onConnectDisconnectClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics
    val isConnecting = connectionState is ConnectionState.Connecting

    val pulseTransition = rememberInfiniteTransition(label = "bt_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bt_dot_alpha"
    )

    val dotColor by animateColorAsState(
        targetValue = when (connectionState) {
            is ConnectionState.Connected -> ext.ampAccent
            is ConnectionState.Connecting -> ext.wattAccent
            is ConnectionState.Disconnected -> ext.voltAccent
        },
        label = "bt_dot_color"
    )

    val pillBg by animateColorAsState(
        targetValue = when (connectionState) {
            is ConnectionState.Connected -> ext.ampContainer
            is ConnectionState.Connecting -> ext.wattContainer
            is ConnectionState.Disconnected -> ext.voltContainer
        },
        label = "bt_pill_bg"
    )

    val pillBorder by animateColorAsState(
        targetValue = when (connectionState) {
            is ConnectionState.Connected -> ext.ampBorder
            is ConnectionState.Connecting -> ext.wattBorder
            is ConnectionState.Disconnected -> ext.voltBorder
        },
        label = "bt_pill_border"
    )

    val pillTextColor by animateColorAsState(
        targetValue = when (connectionState) {
            is ConnectionState.Connected -> ext.onAmpContainer
            is ConnectionState.Connecting -> ext.onWattContainer
            is ConnectionState.Disconnected -> ext.onVoltContainer
        },
        label = "bt_pill_text"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(style.headerBackground)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Compact Header Icon
            Image(
                painter = painterResource(id = R.drawable.ic_header_logo),
                contentDescription = stringResource(R.string.cd_app_icon),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(30.dp)
            )

            // Compact App Name
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            // Compact Mini CardView with Connect/Disconnect button & live indicator
            Surface(
                onClick = onConnectDisconnectClick,
                modifier = Modifier.testTag("connect_disconnect_button"),
                shape = RoundedCornerShape(50),
                color = pillBg,
                border = BorderStroke(1.dp, pillBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(if (isConnecting) pulseAlpha else 1f)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    val chipText = when (connectionState) {
                        is ConnectionState.Connected -> {
                            val shortName = connectionState.deviceName.take(9)
                            "Connected · $shortName"
                        }
                        is ConnectionState.Connecting -> stringResource(R.string.status_connecting)
                        is ConnectionState.Disconnected -> {
                            if (savedMacAddress.isNotBlank()) "Connect" else "Connect BLE"
                        }
                    }
                    Text(
                        text = chipText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = pillTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Compact Circular Outlined Settings Icon Button
            Surface(
                onClick = onSettingsClick,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("settings_button"),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = ext.secondaryInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

/**
 * Clean White Benchtop Rounded CardView:
 * - Left: Icon -> "DISPLAY" -> Round push button with On/Off icon (0x5A,0x3F/0x4F,0x5B)
 * - Right: Icon -> "OUTPUT" -> Toggle button with Power icon (0x8A,0x3F,0x5B / 0x5A,0x4F,0x5B)
 */
@Composable
fun QuickControlRoundedCard(
    isDisplayOn: Boolean,
    isOutputOn: Boolean,
    onToggleDisplay: () -> Unit,
    onToggleOutput: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics

    val displayBtnBg by animateColorAsState(
        targetValue = if (isDisplayOn) ext.voltAccent else MaterialTheme.colorScheme.surfaceVariant,
        label = "display_btn_bg"
    )
    val displayBtnFg by animateColorAsState(
        targetValue = if (isDisplayOn) Color.White else ext.mutedInk,
        label = "display_btn_fg"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(style.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(style.cardBorderWidth, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = style.cardElevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Icon -> "Display" -> Round Push Button with On/Off Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Monitor,
                    contentDescription = null,
                    tint = if (isDisplayOn) ext.voltAccent else ext.mutedInk,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.label_display).uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            letterSpacing = 0.6.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isDisplayOn) stringResource(R.string.state_on) else stringResource(R.string.state_off),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDisplayOn) ext.voltAccent else ext.mutedInk
                    )
                }

                FilledIconButton(
                    onClick = onToggleDisplay,
                    modifier = Modifier
                        .size(40.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("display_power_button"),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = displayBtnBg,
                        contentColor = displayBtnFg
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = stringResource(R.string.cd_display_toggle),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            VerticalDivider(
                modifier = Modifier.height(34.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Right: Icon -> "Output" -> Toggle Button with Power Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = null,
                    tint = if (isOutputOn) ext.ampAccent else ext.mutedInk,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.label_output).uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            letterSpacing = 0.6.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isOutputOn) "Active" else stringResource(R.string.state_off),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOutputOn) ext.ampAccent else ext.mutedInk
                    )
                }

                Switch(
                    checked = isOutputOn,
                    onCheckedChange = { onToggleOutput() },
                    modifier = Modifier.testTag("output_toggle_button"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ext.ampAccent,
                        checkedBorderColor = ext.ampAccent,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant,
                        uncheckedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }
    }
}
