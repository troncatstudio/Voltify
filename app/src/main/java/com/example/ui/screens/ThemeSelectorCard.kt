package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppThemeStyle
import com.example.ui.theme.AmpEmerald
import com.example.ui.theme.BootstrapCanvas
import com.example.ui.theme.BootstrapDanger
import com.example.ui.theme.BootstrapOutline
import com.example.ui.theme.BootstrapPrimary
import com.example.ui.theme.BootstrapSuccess
import com.example.ui.theme.BootstrapWarning
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.GlassAmber
import com.example.ui.theme.GlassCobalt
import com.example.ui.theme.GlassMeshLavender
import com.example.ui.theme.GlassMeshMint
import com.example.ui.theme.GlassMeshPeach
import com.example.ui.theme.GlassSage
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SemanticBlue
import com.example.ui.theme.SemanticCanvas
import com.example.ui.theme.SemanticGreen
import com.example.ui.theme.SemanticOrange
import com.example.ui.theme.SemanticOutline
import com.example.ui.theme.SemanticTeal
import com.example.ui.theme.VoltBlue
import com.example.ui.theme.VoltifyThemeTokens
import com.example.ui.theme.WattAmber

@Composable
fun ThemeSelectorCard(
    selectedTheme: AppThemeStyle,
    onSelectTheme: (AppThemeStyle) -> Unit
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics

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
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = ext.voltAccent
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_theme_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.settings_theme_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedInk
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppThemeStyle.entries.chunked(2).forEach { rowThemes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowThemes.forEach { theme ->
                            ThemeOptionPreviewTile(
                                theme = theme,
                                isSelected = theme == selectedTheme,
                                onClick = { onSelectTheme(theme) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionPreviewTile(
    theme: AppThemeStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = VoltifyThemeTokens.extendedColors
    val style = VoltifyThemeTokens.styleMetrics
    val tileShape = RoundedCornerShape(style.cardCornerRadius)

    Surface(
        onClick = onClick,
        shape = tileShape,
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else style.cardBorderWidth,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier.testTag("theme_option_${theme.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeMiniaturePreview(
                theme = theme,
                isSelected = isSelected
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = theme.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = theme.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = ext.mutedInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ThemeMiniaturePreview(
    theme: AppThemeStyle,
    isSelected: Boolean
) {
    val previewShape = when (theme) {
        AppThemeStyle.DEFAULT -> RoundedCornerShape(10.dp)
        AppThemeStyle.SEMANTIC_UI -> RoundedCornerShape(4.dp)
        AppThemeStyle.SOFT_GLASS -> RoundedCornerShape(14.dp)
        AppThemeStyle.BOOTSTRAP -> RoundedCornerShape(6.dp)
    }

    val backgroundModifier = when (theme) {
        AppThemeStyle.DEFAULT -> Modifier.background(CanvasBackground)
        AppThemeStyle.SEMANTIC_UI -> Modifier.background(SemanticCanvas)
        AppThemeStyle.SOFT_GLASS -> Modifier.background(
            Brush.linearGradient(
                colors = listOf(GlassMeshPeach, GlassMeshLavender, GlassMeshMint)
            )
        )
        AppThemeStyle.BOOTSTRAP -> Modifier.background(BootstrapCanvas)
    }

    val outerBorderColor = when (theme) {
        AppThemeStyle.DEFAULT -> OutlineSubtle
        AppThemeStyle.SEMANTIC_UI -> SemanticOutline
        AppThemeStyle.SOFT_GLASS -> Color.White.copy(alpha = 0.85f)
        AppThemeStyle.BOOTSTRAP -> BootstrapOutline
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(previewShape)
            .then(backgroundModifier)
            .border(1.dp, outerBorderColor, previewShape)
            .padding(7.dp)
    ) {
        when (theme) {
            AppThemeStyle.DEFAULT -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MiniCardSwatch(
                        cornerDp = 7,
                        fill = Color.White,
                        border = OutlineSubtle,
                        accent = VoltBlue,
                        secondaryAccent = AmpEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    MiniCardSwatch(
                        cornerDp = 7,
                        fill = Color.White,
                        border = OutlineSubtle,
                        accent = WattAmber,
                        secondaryAccent = VoltBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AppThemeStyle.SEMANTIC_UI -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White)
                        .border(1.dp, SemanticOutline, RoundedCornerShape(3.dp))
                ) {
                    // Classic Semantic UI colored top-attached segment bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(SemanticBlue)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SwatchDot(SemanticBlue)
                        SwatchDot(SemanticTeal)
                        SwatchDot(SemanticGreen)
                        SwatchDot(SemanticOrange)
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(SemanticBlue)
                        )
                    }
                }
            }

            AppThemeStyle.SOFT_GLASS -> {
                // Translucent milky frosted cards with luminous white rim & warm amber pill
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.62f))
                            .border(1.dp, Color.White.copy(alpha = 0.90f), RoundedCornerShape(10.dp))
                            .padding(6.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(GlassAmber)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                SwatchDot(GlassCobalt)
                                SwatchDot(GlassSage)
                                SwatchDot(GlassAmber)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.50f))
                            .border(1.dp, Color.White.copy(alpha = 0.88f), RoundedCornerShape(10.dp))
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(3.dp, GlassCobalt, CircleShape)
                                .background(Color.White.copy(alpha = 0.5f))
                        )
                    }
                }
            }

            AppThemeStyle.BOOTSTRAP -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.White)
                        .border(1.dp, BootstrapOutline, RoundedCornerShape(5.dp))
                ) {
                    // Bootstrap 5 subtle card header strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BootstrapCanvas)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(BootstrapPrimary)
                        )
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(BootstrapSuccess)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BootstrapOutline)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SwatchDot(BootstrapPrimary)
                        SwatchDot(BootstrapSuccess)
                        SwatchDot(BootstrapWarning)
                        SwatchDot(BootstrapDanger)
                    }
                }
            }
        }

        if (isSelected) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun MiniCardSwatch(
    cornerDp: Int,
    fill: Color,
    border: Color,
    accent: Color,
    secondaryAccent: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerDp.dp)
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(accent)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SwatchDot(accent)
            SwatchDot(secondaryAccent)
        }
    }
}

@Composable
private fun SwatchDot(color: Color) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}
