package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GraphPoint
import com.example.model.RegulationMode
import com.example.ui.theme.CalFontFamily
import com.example.ui.theme.VoltifyThemeTokens
import java.util.Locale
import kotlin.math.max

private val TelemetryCardHeight = 128.dp

/**
 * Section 1: LIVE TELEMETRY — Uniform-size 2x2 benchtop telemetry cards:
 * - Current Volt (with mini rectangular Set V cardview inside)
 * - Current Amp  (with mini rectangular Set A cardview inside)
 * - Current Watt (with small rounded dynamic-color CC/CV card: CV = light Green, CC = light Red + mini sparkline)
 * - Current Energy (Accumulated Wh)
 */
@Composable
fun TelemetrySectionGrid(
    currentVolt: Float,
    currentAmp: Float,
    currentWatt: Float,
    currentEnergy: Float,
    setVolt: Float,
    setAmp: Float,
    regulationMode: RegulationMode,
    graphPoints: List<GraphPoint> = emptyList(),
    modifier: Modifier = Modifier
) {
    val ext = VoltifyThemeTokens.extendedColors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonitorHeart,
                contentDescription = null,
                tint = ext.secondaryInk,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "LIVE READINGS",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = ext.secondaryInk
            )
        }

        // Row 1: Current Volt + Current Amp (identical height & width)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UniformTelemetryCard(
                title = stringResource(R.string.metric_current_volt).uppercase(),
                valueText = String.format(Locale.US, "%.3f", currentVolt),
                unit = stringResource(R.string.unit_volt),
                iconRes = R.drawable.ic_volt,
                iconTint = ext.voltAccent,
                valueColor = ext.liveVoltValueColor,
                modifier = Modifier
                    .weight(1f)
                    .height(TelemetryCardHeight)
                    .testTag("telemetry_volt_card")
            ) {
                SetValueMiniRectCard(
                    label = stringResource(R.string.label_set_v),
                    value = String.format(Locale.US, "%.2f V", setVolt),
                    bgColor = ext.setVoltCardBg,
                    borderColor = ext.setVoltCardBorder,
                    textColor = ext.setVoltCardText
                )
            }

            UniformTelemetryCard(
                title = stringResource(R.string.metric_current_amp).uppercase(),
                valueText = String.format(Locale.US, "%.3f", currentAmp),
                unit = stringResource(R.string.unit_amp),
                iconRes = R.drawable.ic_ampire,
                iconTint = ext.ampAccent,
                valueColor = ext.liveAmpValueColor,
                modifier = Modifier
                    .weight(1f)
                    .height(TelemetryCardHeight)
                    .testTag("telemetry_amp_card")
            ) {
                SetValueMiniRectCard(
                    label = stringResource(R.string.label_set_a),
                    value = String.format(Locale.US, "%.2f A", setAmp),
                    bgColor = ext.setAmpCardBg,
                    borderColor = ext.setAmpCardBorder,
                    textColor = ext.setAmpCardText
                )
            }
        }

        // Row 2: Current Watt (with dynamic CC/CV pill) + Current Energy (identical height & width)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UniformTelemetryCard(
                title = stringResource(R.string.metric_current_watt).uppercase(),
                valueText = String.format(Locale.US, "%.2f", currentWatt),
                unit = stringResource(R.string.unit_watt),
                iconRes = R.drawable.ic_watt,
                iconTint = ext.wattAccent,
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .height(TelemetryCardHeight)
                    .testTag("telemetry_watt_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CcCvDynamicMiniCard(regulationMode = regulationMode)
                    MiniPowerSparkline(
                        values = graphPoints.takeLast(14).map { it.watt },
                        strokeColor = ext.mutedInk,
                        modifier = Modifier
                            .width(46.dp)
                            .height(20.dp)
                    )
                }
            }

            UniformTelemetryCard(
                title = stringResource(R.string.metric_current_energy).uppercase(),
                valueText = String.format(Locale.US, "%.2f", currentEnergy),
                unit = stringResource(R.string.unit_wh),
                iconRes = R.drawable.ic_energy,
                iconTint = ext.liveEnergyIconTint,
                valueColor = ext.liveEnergyValueColor,
                modifier = Modifier
                    .weight(1f)
                    .height(TelemetryCardHeight)
                    .testTag("telemetry_energy_card")
            ) {
                Text(
                    text = "Accumulated",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedInk
                )
            }
        }
    }
}

@Composable
private fun UniformTelemetryCard(
    title: String,
    valueText: String,
    unit: String,
    @DrawableRes iconRes: Int,
    iconTint: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
    footerContent: @Composable () -> Unit
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(style.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(style.cardBorderWidth, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = style.cardElevation)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.5.sp,
                        letterSpacing = 0.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ext.secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val readoutSize = if (valueText.length + unit.length >= 8) 34.sp else 36.sp
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = valueText,
                    fontFamily = CalFontFamily,
                    fontSize = readoutSize,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.5.sp,
                    color = valueColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = valueColor,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            footerContent()
        }
    }
}

/**
 * Small rounded CC/CV card placed inside Current Watt card:
 * - CV = Light Green card
 * - CC = Light Red card
 * - Idle = Neutral soft slate card
 */
@Composable
private fun CcCvDynamicMiniCard(regulationMode: RegulationMode) {
    val ext = VoltifyThemeTokens.extendedColors

    val bgColor by animateColorAsState(
        targetValue = when (regulationMode) {
            RegulationMode.CV -> ext.ampContainer                       // Light Green
            RegulationMode.CC -> MaterialTheme.colorScheme.errorContainer // Light Red
            RegulationMode.UNKNOWN -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "cc_cv_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when (regulationMode) {
            RegulationMode.CV -> ext.ampBorder
            RegulationMode.CC -> MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            RegulationMode.UNKNOWN -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "cc_cv_border"
    )
    val textColor by animateColorAsState(
        targetValue = when (regulationMode) {
            RegulationMode.CV -> ext.onAmpContainer
            RegulationMode.CC -> MaterialTheme.colorScheme.onErrorContainer
            RegulationMode.UNKNOWN -> ext.mutedInk
        },
        label = "cc_cv_text"
    )
    val label = when (regulationMode) {
        RegulationMode.CV -> stringResource(R.string.mode_cv)
        RegulationMode.CC -> stringResource(R.string.mode_cc)
        RegulationMode.UNKNOWN -> stringResource(R.string.mode_idle)
    }

    val style = VoltifyThemeTokens.styleMetrics
    Surface(
        modifier = Modifier.testTag("cc_cv_indicator"),
        shape = RoundedCornerShape(if (style.isGlassStyle) 50.dp else style.inputCornerRadius - 2.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SetValueMiniRectCard(
    label: String,
    value: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color
) {
    val style = VoltifyThemeTokens.styleMetrics
    Surface(
        shape = RoundedCornerShape(if (style.isGlassStyle) 50.dp else (style.inputCornerRadius - 3.dp).coerceAtLeast(3.dp)),
        color = bgColor,
        border = BorderStroke(0.8.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = textColor.copy(alpha = 0.85f)
            )
            Text(
                text = "·",
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MiniPowerSparkline(
    values: List<Float>,
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padY = 2.dp.toPx()
        val chartH = (h - padY * 2).coerceAtLeast(1f)

        val points = if (values.size >= 2) values else listOf(0.25f, 0.25f)
        val maxVal = max(points.maxOrNull() ?: 1f, 0.5f)
        val stepX = w / (points.size - 1).toFloat()

        val linePath = Path()
        val fillPath = Path()
        points.forEachIndexed { idx, v ->
            val x = idx * stepX
            val norm = (v / maxVal).coerceIn(0f, 1f)
            val y = padY + chartH * (1f - norm)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    strokeColor.copy(alpha = 0.22f),
                    Color.Transparent
                )
            )
        )
        drawPath(
            path = linePath,
            color = strokeColor.copy(alpha = 0.8f),
            style = Stroke(
                width = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
