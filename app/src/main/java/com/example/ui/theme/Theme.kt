package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AccentTheme

@Immutable
data class ChargeAccentPalette(
    val primary: Color = EmeraldPrimary,
    val secondary: Color = EmeraldSecondary,
    val glow: Color = EmeraldGlow
)

val LocalChargeAccent = staticCompositionLocalOf { ChargeAccentPalette() }

fun AccentTheme.toPalette(): ChargeAccentPalette = when (this) {
    AccentTheme.CYBER_EMERALD -> ChargeAccentPalette(EmeraldPrimary, EmeraldSecondary, EmeraldGlow)
    AccentTheme.ELECTRIC_CYAN -> ChargeAccentPalette(CyanPrimary, CyanSecondary, CyanGlow)
    AccentTheme.PLASMA_AMBER -> ChargeAccentPalette(AmberPrimary, AmberSecondary, AmberGlow)
    AccentTheme.ULTRAVIOLET -> ChargeAccentPalette(VioletPrimary, VioletSecondary, VioletGlow)
    AccentTheme.SOLAR_ROSE -> ChargeAccentPalette(RosePrimary, RoseSecondary, RoseGlow)
}

@Composable
fun ChargePulseTheme(
    accentTheme: AccentTheme = AccentTheme.CYBER_EMERALD,
    content: @Composable () -> Unit
) {
    val targetPalette = accentTheme.toPalette()
    val animatedPrimary by animateColorAsState(
        targetValue = targetPalette.primary,
        animationSpec = tween(350),
        label = "accent_primary"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = targetPalette.secondary,
        animationSpec = tween(350),
        label = "accent_secondary"
    )
    val animatedGlow by animateColorAsState(
        targetValue = targetPalette.glow,
        animationSpec = tween(350),
        label = "accent_glow"
    )

    val colorScheme = darkColorScheme(
        primary = animatedPrimary,
        onPrimary = ObsidianBackground,
        primaryContainer = animatedGlow.copy(alpha = 0.22f),
        onPrimaryContainer = animatedPrimary,
        secondary = animatedSecondary,
        onSecondary = ObsidianBackground,
        secondaryContainer = ObsidianSurfaceVariant,
        onSecondaryContainer = InkPrimary,
        tertiary = animatedSecondary,
        background = ObsidianBackground,
        onBackground = InkPrimary,
        surface = ObsidianSurface,
        onSurface = InkPrimary,
        surfaceVariant = ObsidianSurfaceVariant,
        onSurfaceVariant = InkSecondary,
        outline = ObsidianCardBorder,
        outlineVariant = ObsidianCardBorder.copy(alpha = 0.5f),
        error = StatusDanger,
        onError = InkPrimary
    )

    val palette = ChargeAccentPalette(
        primary = animatedPrimary,
        secondary = animatedSecondary,
        glow = animatedGlow
    )

    CompositionLocalProvider(LocalChargeAccent provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ChargePulseTypography,
            content = content
        )
    }
}
