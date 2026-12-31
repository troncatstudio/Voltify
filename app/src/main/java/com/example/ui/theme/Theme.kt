package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeStyle

// ---------------------------------------------------------------------------
// 1. Default Theme (Swiss-Clean Benchtop)
// ---------------------------------------------------------------------------
private val DefaultLightColorScheme = lightColorScheme(
    primary = VoltBlue,
    onPrimary = Color.White,
    primaryContainer = VoltBlueContainer,
    onPrimaryContainer = OnVoltBlueContainer,
    secondary = AmpEmerald,
    onSecondary = Color.White,
    secondaryContainer = AmpEmeraldContainer,
    onSecondaryContainer = OnAmpEmeraldContainer,
    tertiary = WattAmber,
    onTertiary = Color.White,
    tertiaryContainer = WattAmberContainer,
    onTertiaryContainer = OnWattAmberContainer,
    error = PowerRed,
    onError = Color.White,
    errorContainer = PowerRedContainer,
    onErrorContainer = OnPowerRedContainer,
    background = CanvasBackground,
    onBackground = InkPrimary,
    surface = SurfacePure,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceVariantTint,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = SurfacePure,
    surfaceContainerLow = SurfaceTinted,
    surfaceContainer = SurfaceVariantTint,
    outline = OutlineStrong,
    outlineVariant = OutlineSubtle
)

// ---------------------------------------------------------------------------
// 2. Semantic UI Theme
// ---------------------------------------------------------------------------
private val SemanticUiColorScheme = lightColorScheme(
    primary = SemanticBlue,
    onPrimary = Color.White,
    primaryContainer = SemanticBlueContainer,
    onPrimaryContainer = SemanticOnBlueContainer,
    secondary = SemanticGreen,
    onSecondary = Color.White,
    secondaryContainer = SemanticGreenContainer,
    onSecondaryContainer = SemanticOnGreenContainer,
    tertiary = SemanticOrange,
    onTertiary = Color.White,
    tertiaryContainer = SemanticOrangeContainer,
    onTertiaryContainer = SemanticOnOrangeContainer,
    error = SemanticRed,
    onError = Color.White,
    errorContainer = SemanticRedContainer,
    onErrorContainer = SemanticOnRedContainer,
    background = SemanticCanvas,
    onBackground = SemanticInkPrimary,
    surface = SemanticSurface,
    onSurface = SemanticInkPrimary,
    surfaceVariant = SemanticSurfaceVariant,
    onSurfaceVariant = SemanticInkSecondary,
    surfaceContainerLowest = SemanticSurface,
    surfaceContainerLow = SemanticSurfaceTinted,
    surfaceContainer = SemanticSurfaceVariant,
    outline = SemanticOutlineStrong,
    outlineVariant = SemanticOutline
)

// ---------------------------------------------------------------------------
// 3. Soft Glass Theme (Frosted Glass on Pastel Mesh)
// ---------------------------------------------------------------------------
private val SoftGlassColorScheme = lightColorScheme(
    primary = GlassCobalt,
    onPrimary = Color.White,
    primaryContainer = GlassCobaltContainer,
    onPrimaryContainer = GlassOnCobaltContainer,
    secondary = GlassSage,
    onSecondary = Color.White,
    secondaryContainer = GlassSageContainer,
    onSecondaryContainer = GlassOnSageContainer,
    tertiary = GlassAmber,
    onTertiary = Color.White,
    tertiaryContainer = GlassAmberContainer,
    onTertiaryContainer = GlassOnAmberContainer,
    error = GlassCoralRed,
    onError = Color.White,
    errorContainer = GlassCoralRedContainer,
    onErrorContainer = GlassOnCoralRedContainer,
    background = GlassBackdropBase,
    onBackground = GlassInkPrimary,
    surface = GlassCardSurface,
    onSurface = GlassInkPrimary,
    surfaceVariant = GlassVariantSurface,
    onSurfaceVariant = GlassInkSecondary,
    surfaceContainerLowest = Color(0xB3FFFFFF),
    surfaceContainerLow = GlassInnerSurface,
    surfaceContainer = GlassVariantSurface,
    outline = GlassBorderInner,
    outlineVariant = GlassBorderRim
)

// ---------------------------------------------------------------------------
// 4. Bootstrap 5 Theme
// ---------------------------------------------------------------------------
private val BootstrapColorScheme = lightColorScheme(
    primary = BootstrapPrimary,
    onPrimary = Color.White,
    primaryContainer = BootstrapPrimaryContainer,
    onPrimaryContainer = BootstrapOnPrimaryContainer,
    secondary = BootstrapSuccess,
    onSecondary = Color.White,
    secondaryContainer = BootstrapSuccessContainer,
    onSecondaryContainer = BootstrapOnSuccessContainer,
    tertiary = BootstrapWarning,
    onTertiary = Color.White,
    tertiaryContainer = BootstrapWarningContainer,
    onTertiaryContainer = BootstrapOnWarningContainer,
    error = BootstrapDanger,
    onError = Color.White,
    errorContainer = BootstrapDangerContainer,
    onErrorContainer = BootstrapOnDangerContainer,
    background = BootstrapCanvas,
    onBackground = BootstrapInkPrimary,
    surface = BootstrapSurface,
    onSurface = BootstrapInkPrimary,
    surfaceVariant = BootstrapSurfaceVariant,
    onSurfaceVariant = BootstrapInkSecondary,
    surfaceContainerLowest = BootstrapSurface,
    surfaceContainerLow = BootstrapSurfaceTinted,
    surfaceContainer = BootstrapSurfaceVariant,
    outline = BootstrapOutlineStrong,
    outlineVariant = BootstrapOutline
)

@Immutable
data class VoltifyExtendedColors(
    val voltAccent: Color = VoltBlue,
    val voltContainer: Color = VoltBlueContainer,
    val voltBorder: Color = VoltBlueBorder,
    val onVoltContainer: Color = OnVoltBlueContainer,
    val tealAccent: Color = AmpTeal,
    val tealContainer: Color = AmpTealContainer,
    val onTealContainer: Color = OnAmpTealContainer,
    val ampAccent: Color = AmpEmerald,
    val ampContainer: Color = AmpEmeraldContainer,
    val ampBorder: Color = AmpEmeraldBorder,
    val onAmpContainer: Color = OnAmpEmeraldContainer,
    val wattAccent: Color = WattAmber,
    val wattContainer: Color = WattAmberContainer,
    val wattBorder: Color = WattAmberBorder,
    val onWattContainer: Color = OnWattAmberContainer,
    val energyAccent: Color = EnergyViolet,
    val energyContainer: Color = EnergyVioletContainer,
    val onEnergyContainer: Color = OnEnergyVioletContainer,
    val cyanAccent: Color = CyanPulse,
    val cyanContainer: Color = CyanPulseContainer,
    val mutedInk: Color = InkMuted,
    val secondaryInk: Color = InkSecondary,
    val liveVoltValueColor: Color = InkPrimary,
    val liveAmpValueColor: Color = InkPrimary,
    val liveEnergyValueColor: Color = InkPrimary,
    val liveEnergyIconTint: Color = AmpEmerald,
    val setVoltCardBg: Color = VoltBlueContainer,
    val setVoltCardBorder: Color = VoltBlueBorder,
    val setVoltCardText: Color = OnVoltBlueContainer,
    val setAmpCardBg: Color = SurfaceVariantTint,
    val setAmpCardBorder: Color = OutlineSubtle,
    val setAmpCardText: Color = InkSecondary
)

@Immutable
data class VoltifyStyleMetrics(
    val themeStyle: AppThemeStyle = AppThemeStyle.DEFAULT,
    val cardCornerRadius: Dp = 16.dp,
    val largeCardCornerRadius: Dp = 20.dp,
    val chipCornerRadius: Dp = 12.dp,
    val inputCornerRadius: Dp = 10.dp,
    val badgeCornerRadius: Dp = 10.dp,
    val cardBorderWidth: Dp = 1.dp,
    val cardElevation: Dp = 2.dp,
    val headerBackground: Color = SurfacePure,
    val isGlassStyle: Boolean = false
)

val LocalVoltifyColors = staticCompositionLocalOf { VoltifyExtendedColors() }
val LocalVoltifyStyle = staticCompositionLocalOf { VoltifyStyleMetrics() }

private fun extendedColorsFor(style: AppThemeStyle): VoltifyExtendedColors = when (style) {
    AppThemeStyle.DEFAULT -> VoltifyExtendedColors()
    AppThemeStyle.SEMANTIC_UI -> VoltifyExtendedColors(
        voltAccent = SemanticBlue,
        voltContainer = SemanticBlueContainer,
        voltBorder = SemanticBlueBorder,
        onVoltContainer = SemanticOnBlueContainer,
        tealAccent = SemanticTeal,
        tealContainer = SemanticTealContainer,
        onTealContainer = SemanticOnTealContainer,
        ampAccent = SemanticGreen,
        ampContainer = SemanticGreenContainer,
        ampBorder = SemanticGreenBorder,
        onAmpContainer = SemanticOnGreenContainer,
        wattAccent = SemanticOrange,
        wattContainer = SemanticOrangeContainer,
        wattBorder = SemanticOrangeBorder,
        onWattContainer = SemanticOnOrangeContainer,
        energyAccent = SemanticViolet,
        energyContainer = SemanticVioletContainer,
        onEnergyContainer = SemanticOnVioletContainer,
        cyanAccent = SemanticTeal,
        cyanContainer = SemanticTealContainer,
        mutedInk = SemanticInkMuted,
        secondaryInk = SemanticInkSecondary,
        liveVoltValueColor = SemanticInkPrimary,
        liveAmpValueColor = SemanticInkPrimary,
        liveEnergyValueColor = SemanticInkPrimary,
        liveEnergyIconTint = SemanticGreen,
        setVoltCardBg = SemanticBlueContainer,
        setVoltCardBorder = SemanticBlueBorder,
        setVoltCardText = SemanticOnBlueContainer,
        setAmpCardBg = SemanticSurfaceVariant,
        setAmpCardBorder = SemanticOutline,
        setAmpCardText = SemanticInkSecondary
    )
    AppThemeStyle.SOFT_GLASS -> VoltifyExtendedColors(
        voltAccent = GlassTelemetryVolt,
        voltContainer = GlassCobaltContainer,
        voltBorder = GlassCobaltBorder,
        onVoltContainer = GlassOnCobaltContainer,
        tealAccent = GlassAqua,
        tealContainer = GlassAquaContainer,
        onTealContainer = GlassOnAquaContainer,
        ampAccent = GlassTelemetryAmp,
        ampContainer = GlassSageContainer,
        ampBorder = GlassSageBorder,
        onAmpContainer = GlassOnSageContainer,
        wattAccent = GlassAmber,
        wattContainer = GlassAmberContainer,
        wattBorder = GlassAmberBorder,
        onWattContainer = GlassOnAmberContainer,
        energyAccent = GlassTelemetryEnergy,
        energyContainer = GlassLavenderContainer,
        onEnergyContainer = GlassOnLavenderContainer,
        cyanAccent = GlassAqua,
        cyanContainer = GlassAquaContainer,
        mutedInk = GlassInkMuted,
        secondaryInk = GlassInkSecondary,
        liveVoltValueColor = GlassTelemetryVolt,
        liveAmpValueColor = GlassTelemetryAmp,
        liveEnergyValueColor = GlassTelemetryEnergy,
        liveEnergyIconTint = GlassTelemetryEnergy,
        setVoltCardBg = GlassTelemetrySetVBg,
        setVoltCardBorder = GlassTelemetrySetVBorder,
        setVoltCardText = GlassTelemetrySetVText,
        setAmpCardBg = GlassTelemetrySetABg,
        setAmpCardBorder = GlassTelemetrySetABorder,
        setAmpCardText = GlassTelemetrySetAText
    )
    AppThemeStyle.BOOTSTRAP -> VoltifyExtendedColors(
        voltAccent = BootstrapPrimary,
        voltContainer = BootstrapPrimaryContainer,
        voltBorder = BootstrapPrimaryBorder,
        onVoltContainer = BootstrapOnPrimaryContainer,
        tealAccent = BootstrapInfo,
        tealContainer = BootstrapInfoContainer,
        onTealContainer = BootstrapOnInfoContainer,
        ampAccent = BootstrapSuccess,
        ampContainer = BootstrapSuccessContainer,
        ampBorder = BootstrapSuccessBorder,
        onAmpContainer = BootstrapOnSuccessContainer,
        wattAccent = BootstrapWarning,
        wattContainer = BootstrapWarningContainer,
        wattBorder = BootstrapWarningBorder,
        onWattContainer = BootstrapOnWarningContainer,
        energyAccent = BootstrapIndigo,
        energyContainer = BootstrapIndigoContainer,
        onEnergyContainer = BootstrapOnIndigoContainer,
        cyanAccent = BootstrapInfo,
        cyanContainer = BootstrapInfoContainer,
        mutedInk = BootstrapInkMuted,
        secondaryInk = BootstrapInkSecondary,
        liveVoltValueColor = BootstrapInkPrimary,
        liveAmpValueColor = BootstrapInkPrimary,
        liveEnergyValueColor = BootstrapInkPrimary,
        liveEnergyIconTint = BootstrapSuccess,
        setVoltCardBg = BootstrapPrimaryContainer,
        setVoltCardBorder = BootstrapPrimaryBorder,
        setVoltCardText = BootstrapOnPrimaryContainer,
        setAmpCardBg = BootstrapSurfaceVariant,
        setAmpCardBorder = BootstrapOutline,
        setAmpCardText = BootstrapInkSecondary
    )
}

private fun styleMetricsFor(style: AppThemeStyle): VoltifyStyleMetrics = when (style) {
    AppThemeStyle.DEFAULT -> VoltifyStyleMetrics(
        themeStyle = AppThemeStyle.DEFAULT,
        cardCornerRadius = 16.dp,
        largeCardCornerRadius = 20.dp,
        chipCornerRadius = 12.dp,
        inputCornerRadius = 10.dp,
        badgeCornerRadius = 10.dp,
        cardBorderWidth = 1.dp,
        cardElevation = 2.dp,
        headerBackground = SurfacePure,
        isGlassStyle = false
    )
    AppThemeStyle.SEMANTIC_UI -> VoltifyStyleMetrics(
        themeStyle = AppThemeStyle.SEMANTIC_UI,
        cardCornerRadius = 5.dp,
        largeCardCornerRadius = 6.dp,
        chipCornerRadius = 4.dp,
        inputCornerRadius = 4.dp,
        badgeCornerRadius = 4.dp,
        cardBorderWidth = 1.dp,
        cardElevation = 1.5.dp,
        headerBackground = SemanticSurface,
        isGlassStyle = false
    )
    AppThemeStyle.SOFT_GLASS -> VoltifyStyleMetrics(
        themeStyle = AppThemeStyle.SOFT_GLASS,
        cardCornerRadius = 22.dp,
        largeCardCornerRadius = 24.dp,
        chipCornerRadius = 16.dp,
        inputCornerRadius = 14.dp,
        badgeCornerRadius = 50.dp,
        cardBorderWidth = 1.25.dp,
        cardElevation = 0.dp,
        headerBackground = GlassHeaderSurface,
        isGlassStyle = true
    )
    AppThemeStyle.BOOTSTRAP -> VoltifyStyleMetrics(
        themeStyle = AppThemeStyle.BOOTSTRAP,
        cardCornerRadius = 8.dp,
        largeCardCornerRadius = 8.dp,
        chipCornerRadius = 6.dp,
        inputCornerRadius = 6.dp,
        badgeCornerRadius = 6.dp,
        cardBorderWidth = 1.dp,
        cardElevation = 0.dp,
        headerBackground = BootstrapSurface,
        isGlassStyle = false
    )
}

private fun colorSchemeFor(style: AppThemeStyle): ColorScheme = when (style) {
    AppThemeStyle.DEFAULT -> DefaultLightColorScheme
    AppThemeStyle.SEMANTIC_UI -> SemanticUiColorScheme
    AppThemeStyle.SOFT_GLASS -> SoftGlassColorScheme
    AppThemeStyle.BOOTSTRAP -> BootstrapColorScheme
}

private fun shapesFor(metrics: VoltifyStyleMetrics): Shapes = Shapes(
    extraSmall = RoundedCornerShape(metrics.inputCornerRadius),
    small = RoundedCornerShape(metrics.chipCornerRadius),
    medium = RoundedCornerShape(metrics.cardCornerRadius),
    large = RoundedCornerShape(metrics.largeCardCornerRadius),
    extraLarge = RoundedCornerShape(metrics.largeCardCornerRadius + 4.dp)
)

@Composable
fun VoltifyTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.DEFAULT,
    content: @Composable () -> Unit
) {
    val extendedColors = extendedColorsFor(themeStyle)
    val styleMetrics = styleMetricsFor(themeStyle)
    val colorScheme = colorSchemeFor(themeStyle)
    val shapes = shapesFor(styleMetrics)

    CompositionLocalProvider(
        LocalVoltifyColors provides extendedColors,
        LocalVoltifyStyle provides styleMetrics
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VoltifyTypography,
            shapes = shapes,
            content = content
        )
    }
}

/**
 * Renders the theme-appropriate full-bleed backdrop.
 * In Soft Glass mode, draws the pastel peach/lavender/glacier-mint atmospheric mesh behind translucent glass cards.
 */
@Composable
fun VoltifyThemedBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val style = VoltifyThemeTokens.styleMetrics
    val fallbackBg = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (style.isGlassStyle) {
                    Modifier.drawBehind {
                        val w = size.width
                        val h = size.height
                        // Base diagonal cool-warm pastel wash
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFEDE2D8),
                                    Color(0xFFE0E2EE),
                                    Color(0xFFD5E4E8)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h)
                            )
                        )
                        // Top-left warm cream-peach diffused bloom
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GlassMeshPeach.copy(alpha = 0.85f),
                                    GlassMeshPeach.copy(alpha = 0f)
                                ),
                                center = Offset(w * 0.12f, h * 0.10f),
                                radius = w * 0.80f
                            ),
                            center = Offset(w * 0.12f, h * 0.10f),
                            radius = w * 0.80f
                        )
                        // Top-right soft lilac-dove cloud
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GlassMeshLilac.copy(alpha = 0.72f),
                                    GlassMeshLilac.copy(alpha = 0f)
                                ),
                                center = Offset(w * 0.92f, h * 0.18f),
                                radius = w * 0.75f
                            ),
                            center = Offset(w * 0.92f, h * 0.18f),
                            radius = w * 0.75f
                        )
                        // Center-left dreamy lavender-periwinkle glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GlassMeshLavender.copy(alpha = 0.78f),
                                    GlassMeshLavender.copy(alpha = 0f)
                                ),
                                center = Offset(w * 0.22f, h * 0.56f),
                                radius = w * 0.85f
                            ),
                            center = Offset(w * 0.22f, h * 0.56f),
                            radius = w * 0.85f
                        )
                        // Bottom-right misty glacier-mint bloom
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GlassMeshMint.copy(alpha = 0.85f),
                                    GlassMeshMint.copy(alpha = 0f)
                                ),
                                center = Offset(w * 0.84f, h * 0.78f),
                                radius = w * 0.88f
                            ),
                            center = Offset(w * 0.84f, h * 0.78f),
                            radius = w * 0.88f
                        )
                        // Bottom-left soft periwinkle accent
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GlassMeshLavender.copy(alpha = 0.65f),
                                    GlassMeshLavender.copy(alpha = 0f)
                                ),
                                center = Offset(w * 0.10f, h * 0.94f),
                                radius = w * 0.65f
                            ),
                            center = Offset(w * 0.10f, h * 0.94f),
                            radius = w * 0.65f
                        )
                    }
                } else {
                    Modifier.background(fallbackBg)
                }
            )
    ) {
        content()
    }
}

object VoltifyThemeTokens {
    val extendedColors: VoltifyExtendedColors
        @Composable
        get() = LocalVoltifyColors.current

    val styleMetrics: VoltifyStyleMetrics
        @Composable
        get() = LocalVoltifyStyle.current
}
