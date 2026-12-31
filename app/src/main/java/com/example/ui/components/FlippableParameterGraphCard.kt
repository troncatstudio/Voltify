package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AmpLimitMode
import com.example.model.GraphPoint
import com.example.model.ParameterConfig
import com.example.model.ShutdownOption
import com.example.ui.theme.CalFontFamily
import com.example.ui.theme.VoltifyThemeTokens
import com.example.viewmodel.VoltifyViewModel
import java.util.Locale
import kotlin.math.max

/**
 * Flippable 3D CardView:
 * - Side A ("PARAMETER"): 3 slim seekbars with round thumbs & +/- steppers (Set Volt 1.5–40V, Set Amp, MinAmp/MaxAmp),
 *   Protection Voltage float input, Shutdown dropdown (Timer / Trigger Timer / Energy) + integer input + unit (Wh / S) + Send button.
 * - Side B ("LIVE GRAPH"): Live Volt + Live Amp realtime charts with "Watt" toggle replacing Live Amp with Live Watt.
 */
@Composable
fun FlippableParameterGraphCard(
    isFlippedToGraph: Boolean,
    parameterConfig: ParameterConfig,
    protectionVoltInput: String,
    shutdownValueInput: String,
    isWattGraphEnabled: Boolean,
    graphPoints: List<GraphPoint>,
    onFlipClick: () -> Unit,
    onSetVoltChange: (Float) -> Unit,
    onStepSetVolt: (Float) -> Unit,
    onSetAmpChange: (Float) -> Unit,
    onStepSetAmp: (Float) -> Unit,
    onAmpLimitModeChange: (AmpLimitMode) -> Unit,
    onAmpLimitValueChange: (Float) -> Unit,
    onStepAmpLimitValue: (Float) -> Unit,
    onProtectionVoltInputChange: (String) -> Unit,
    onShutdownOptionChange: (ShutdownOption) -> Unit,
    onShutdownValueInputChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onToggleWattGraph: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val rotationY by animateFloatAsState(
        targetValue = if (isFlippedToGraph) 180f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "card_flip_rotation"
    )

    val style = VoltifyThemeTokens.styleMetrics
    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.rotationY = rotationY
                cameraDistance = 14f * density
            },
        shape = RoundedCornerShape(style.largeCardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(style.cardBorderWidth, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = style.cardElevation)
    ) {
        if (rotationY <= 90f) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlippableCardHeader(
                    isGraphActive = false,
                    onFlipClick = onFlipClick
                )
                ParameterSideAContent(
                    config = parameterConfig,
                    protectionVoltInput = protectionVoltInput,
                    shutdownValueInput = shutdownValueInput,
                    onSetVoltChange = onSetVoltChange,
                    onStepSetVolt = onStepSetVolt,
                    onSetAmpChange = onSetAmpChange,
                    onStepSetAmp = onStepSetAmp,
                    onAmpLimitModeChange = onAmpLimitModeChange,
                    onAmpLimitValueChange = onAmpLimitValueChange,
                    onStepAmpLimitValue = onStepAmpLimitValue,
                    onProtectionVoltInputChange = onProtectionVoltInputChange,
                    onShutdownOptionChange = onShutdownOptionChange,
                    onShutdownValueInputChange = onShutdownValueInputChange,
                    onSendClick = onSendClick
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { this.rotationY = 180f }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlippableCardHeader(
                    isGraphActive = true,
                    onFlipClick = onFlipClick
                )
                LiveGraphSideBContent(
                    graphPoints = graphPoints,
                    isWattGraphEnabled = isWattGraphEnabled,
                    onToggleWattGraph = onToggleWattGraph
                )
            }
        }
    }
}

@Composable
private fun FlippableCardHeader(
    isGraphActive: Boolean,
    onFlipClick: () -> Unit
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(style.badgeCornerRadius),
            color = ext.voltAccent
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isGraphActive) Icons.Rounded.ShowChart else Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (isGraphActive) "LIVE GRAPH" else "PARAMETER",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        }

        IconButton(
            onClick = onFlipClick,
            modifier = Modifier
                .size(40.dp)
                .testTag("flip_card_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.FlipCameraAndroid,
                contentDescription = stringResource(R.string.cd_flip_card),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ParameterSideAContent(
    config: ParameterConfig,
    protectionVoltInput: String,
    shutdownValueInput: String,
    onSetVoltChange: (Float) -> Unit,
    onStepSetVolt: (Float) -> Unit,
    onSetAmpChange: (Float) -> Unit,
    onStepSetAmp: (Float) -> Unit,
    onAmpLimitModeChange: (AmpLimitMode) -> Unit,
    onAmpLimitValueChange: (Float) -> Unit,
    onStepAmpLimitValue: (Float) -> Unit,
    onProtectionVoltInputChange: (String) -> Unit,
    onShutdownOptionChange: (ShutdownOption) -> Unit,
    onShutdownValueInputChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics
    var ampDropdownExpanded by remember { mutableStateOf(false) }
    var shutdownDropdownExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // 1. Set Volt Seekbar Row (1.5V – 40.0V)
        InstrumentSliderRow(
            iconRes = R.drawable.ic_volt,
            iconTint = ext.voltAccent,
            title = stringResource(R.string.label_set_volt),
            rangeCaption = "1.5V – 40.0V",
            value = config.setVolt,
            valueRange = VoltifyViewModel.MIN_VOLT..VoltifyViewModel.MAX_VOLT,
            valueDisplay = String.format(Locale.US, "%.2f V", config.setVolt),
            accentColor = ext.voltAccent,
            onValueChange = onSetVoltChange,
            onDecrement = { onStepSetVolt(-0.10f) },
            onIncrement = { onStepSetVolt(0.10f) },
            sliderTestTag = "slider_set_volt"
        )

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.surfaceVariant)

        // 2. Set Amp Seekbar Row (0.0A – 20.0A)
        InstrumentSliderRow(
            iconRes = R.drawable.ic_ampire,
            iconTint = ext.tealAccent,
            title = stringResource(R.string.label_set_amp),
            rangeCaption = "0.0A – 20.0A",
            value = config.setAmp,
            valueRange = 0f..VoltifyViewModel.MAX_AMP,
            valueDisplay = String.format(Locale.US, "%.2f A", config.setAmp),
            accentColor = ext.tealAccent,
            onValueChange = onSetAmpChange,
            onDecrement = { onStepSetAmp(-0.10f) },
            onIncrement = { onStepSetAmp(0.10f) },
            sliderTestTag = "slider_set_amp"
        )

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.surfaceVariant)

        // 3. MinAmp / MaxAmp Dropdown + Slim Seekbar Row
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = ext.wattAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { ampDropdownExpanded = true }
                                    .padding(end = 2.dp)
                                    .testTag("amp_limit_mode_dropdown"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Set ${config.ampLimitMode.displayName}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = null,
                                    tint = ext.wattAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = ampDropdownExpanded,
                                onDismissRequest = { ampDropdownExpanded = false }
                            ) {
                                AmpLimitMode.entries.forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(mode.displayName) },
                                        onClick = {
                                            ampDropdownExpanded = false
                                            onAmpLimitModeChange(mode)
                                        }
                                    )
                                }
                            }
                        }
                        Text(
                            text = "0.0A – 20.0A",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = ext.mutedInk
                        )
                    }
                }

                NumericStepperBox(
                    valueText = String.format(Locale.US, "%.2f A", config.ampLimitValue),
                    onDecrement = { onStepAmpLimitValue(-0.10f) },
                    onIncrement = { onStepAmpLimitValue(0.10f) }
                )
            }

            SlimRoundSlider(
                value = config.ampLimitValue.coerceIn(0f, VoltifyViewModel.MAX_AMP),
                onValueChange = onAmpLimitValueChange,
                valueRange = 0f..VoltifyViewModel.MAX_AMP,
                accentColor = ext.wattAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slider_amp_limit")
            )
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.surfaceVariant)

        // 4. Protection Voltage Row (ic_protect with color overlay)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_protect),
                    contentDescription = null,
                    tint = ext.voltAccent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.label_protection_voltage),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            CompactNumericInputBox(
                value = protectionVoltInput,
                onValueChange = onProtectionVoltInputChange,
                unitSuffix = stringResource(R.string.unit_volt),
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier
                    .width(126.dp)
                    .testTag("input_protection_voltage")
            )
        }

        // 5. Shutdown Row (ic_shut with color overlay, no icon inside Timer dropdown)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_shut),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.label_shutdown),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1.25f)) {
                    Surface(
                        onClick = { shutdownDropdownExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("shutdown_option_dropdown"),
                        shape = RoundedCornerShape(style.inputCornerRadius),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = config.shutdownOption.displayName,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = null,
                                tint = ext.mutedInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = shutdownDropdownExpanded,
                        onDismissRequest = { shutdownDropdownExpanded = false }
                    ) {
                        ShutdownOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.displayName) },
                                onClick = {
                                    shutdownDropdownExpanded = false
                                    onShutdownOptionChange(option)
                                }
                            )
                        }
                    }
                }

                // Integer Input + Unit Text ("Wh" if Energy else "S")
                CompactNumericInputBox(
                    value = shutdownValueInput,
                    onValueChange = onShutdownValueInputChange,
                    unitSuffix = config.shutdownOption.unitLabel,
                    keyboardType = KeyboardType.Number,
                    unitTestTag = "shutdown_unit_text",
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("input_shutdown_value")
                )

                // Send Button with Icon
                Button(
                    onClick = onSendClick,
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("send_parameters_button"),
                    shape = RoundedCornerShape(style.inputCornerRadius),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.action_send),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InstrumentSliderRow(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    title: String,
    rangeCaption: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueDisplay: String,
    accentColor: Color,
    onValueChange: (Float) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    sliderTestTag: String
) {
    val ext = VoltifyThemeTokens.extendedColors

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = rangeCaption,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = ext.mutedInk
                    )
                }
            }

            NumericStepperBox(
                valueText = valueDisplay,
                onDecrement = onDecrement,
                onIncrement = onIncrement
            )
        }

        SlimRoundSlider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(sliderTestTag)
        )
    }
}

/**
 * Slim 5dp rounded-track seekbar with a crisp 18dp circular thumb and white border ring.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlimRoundSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant

    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier.height(30.dp),
        thumb = {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(accentColor)
                    .border(2.5.dp, Color.White, CircleShape)
            )
        },
        track = { sliderState: SliderState ->
            val span = (sliderState.valueRange.endInclusive - sliderState.valueRange.start)
                .takeIf { it > 0f } ?: 1f
            val fraction = ((sliderState.value - sliderState.valueRange.start) / span)
                .coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(inactiveTrackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accentColor)
                )
            }
        }
    )
}

@Composable
private fun NumericStepperBox(
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics

    Surface(
        shape = RoundedCornerShape(style.inputCornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            StepperMiniButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "Decrease",
                tint = ext.secondaryInk,
                onClick = onDecrement
            )

            StepperMiniButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Increase",
                tint = ext.secondaryInk,
                onClick = onIncrement
            )
        }
    }
}

@Composable
private fun StepperMiniButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.size(24.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun CompactNumericInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    unitSuffix: String,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
    unitTestTag: String? = null
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics

    Surface(
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(style.inputCornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                textStyle = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = unitSuffix,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = ext.mutedInk,
                modifier = if (unitTestTag != null) Modifier.testTag(unitTestTag) else Modifier
            )
        }
    }
}

@Composable
private fun LiveGraphSideBContent(
    graphPoints: List<GraphPoint>,
    isWattGraphEnabled: Boolean,
    onToggleWattGraph: (Boolean) -> Unit
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (graphPoints.isEmpty()) {
                    stringResource(R.string.graph_waiting_data)
                } else {
                    "1s Stream · ${graphPoints.size} samples"
                },
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Surface(
                onClick = { onToggleWattGraph(!isWattGraphEnabled) },
                modifier = Modifier
                    .height(34.dp)
                    .testTag("watt_graph_toggle"),
                shape = RoundedCornerShape(style.badgeCornerRadius),
                color = if (isWattGraphEnabled) ext.wattAccent else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isWattGraphEnabled) Color.White else ext.secondaryInk,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isWattGraphEnabled) ext.wattAccent else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.toggle_watt),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp)
                    )
                }
            }
        }

        RealtimeSignalGraphCard(
            title = stringResource(R.string.graph_live_volt),
            unit = stringResource(R.string.unit_volt),
            values = graphPoints.map { it.volt },
            lineColor = ext.voltAccent,
            pillBg = ext.voltContainer,
            pillText = ext.onVoltContainer,
            decimalPlaces = 3,
            modifier = Modifier.testTag("graph_live_volt")
        )

        if (isWattGraphEnabled) {
            RealtimeSignalGraphCard(
                title = stringResource(R.string.graph_live_watt),
                unit = stringResource(R.string.unit_watt),
                values = graphPoints.map { it.watt },
                lineColor = ext.wattAccent,
                pillBg = ext.wattContainer,
                pillText = ext.onWattContainer,
                decimalPlaces = 2,
                modifier = Modifier.testTag("graph_live_watt")
            )
        } else {
            RealtimeSignalGraphCard(
                title = stringResource(R.string.graph_live_amp),
                unit = stringResource(R.string.unit_amp),
                values = graphPoints.map { it.amp },
                lineColor = ext.tealAccent,
                pillBg = ext.tealContainer,
                pillText = ext.onTealContainer,
                decimalPlaces = 3,
                modifier = Modifier.testTag("graph_live_amp")
            )
        }
    }
}

@Composable
private fun RealtimeSignalGraphCard(
    title: String,
    unit: String,
    values: List<Float>,
    lineColor: Color,
    pillBg: Color,
    pillText: Color,
    decimalPlaces: Int = 2,
    modifier: Modifier = Modifier
) {
    val latest = values.lastOrNull() ?: 0f
    val maxVal = max(values.maxOrNull() ?: 10f, 1f) * 1.15f
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val style = VoltifyThemeTokens.styleMetrics

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(style.cardCornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(lineColor, RoundedCornerShape(3.dp))
                    )
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = pillBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.${decimalPlaces}f", latest),
                            fontFamily = CalFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = pillText
                        )
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = pillText
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val topPad = 8.dp.toPx()
                    val bottomPad = 8.dp.toPx()
                    val chartHeight = (h - topPad - bottomPad).coerceAtLeast(1f)

                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    for (i in 0..3) {
                        val y = topPad + chartHeight * (i / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    if (values.isNotEmpty()) {
                        val count = values.size
                        val stepX = if (count > 1) w / (count - 1).toFloat() else w
                        val linePath = Path()
                        val fillPath = Path()
                        var lastPoint = Offset(0f, topPad + chartHeight)

                        values.forEachIndexed { index, v ->
                            val x = if (count > 1) index * stepX else w / 2f
                            val normalized = (v / maxVal).coerceIn(0f, 1f)
                            val y = topPad + chartHeight * (1f - normalized)
                            lastPoint = Offset(x, y)
                            if (index == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, topPad + chartHeight)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }

                        if (count > 1) {
                            fillPath.lineTo(lastPoint.x, topPad + chartHeight)
                            fillPath.close()

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        lineColor.copy(alpha = 0.22f),
                                        lineColor.copy(alpha = 0.01f)
                                    ),
                                    startY = topPad,
                                    endY = topPad + chartHeight
                                )
                            )

                            drawPath(
                                path = linePath,
                                color = lineColor,
                                style = Stroke(
                                    width = 2.4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        drawCircle(
                            color = lineColor.copy(alpha = 0.22f),
                            radius = 6.dp.toPx(),
                            center = lastPoint
                        )
                        drawCircle(
                            color = lineColor,
                            radius = 3.5.dp.toPx(),
                            center = lastPoint
                        )
                    }
                }

                Text(
                    text = String.format(Locale.US, "%.1f%s", maxVal, unit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.TopEnd)
                )
                Text(
                    text = "0.0$unit",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}
