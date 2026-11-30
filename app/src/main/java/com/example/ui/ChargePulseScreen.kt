package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccentTheme
import com.example.model.AlertLanguageMode
import com.example.model.ChargeUiState
import com.example.model.ChargingEffect
import com.example.ui.components.AlertSettingsCard
import com.example.ui.components.ChargingVisualizer
import com.example.ui.components.SimulationControlsCard
import com.example.ui.components.TargetAlertBanner
import com.example.ui.components.TargetAlertModal
import com.example.ui.components.TelemetryStatsRow
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalChargeAccent
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant

@Composable
fun ChargePulseScreen(
    uiState: ChargeUiState,
    onSelectEffect: (ChargingEffect) -> Unit,
    onSelectAccentTheme: (AccentTheme) -> Unit,
    onBatteryPercentChange: (Int) -> Unit,
    onToggleCharging: (Boolean) -> Unit,
    onToggleAutoSimulation: (Boolean) -> Unit,
    onToggleRealBattery: (Boolean) -> Unit,
    onTargetPercentChange: (Int) -> Unit,
    onLanguageModeSelected: (AlertLanguageMode) -> Unit,
    onAlertMessageChange: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVoice: (Boolean) -> Unit,
    onTestVoiceAlert: () -> Unit,
    onResetAlert: () -> Unit,
    onDismissAlertModal: () -> Unit
) {
    val accent = LocalChargeAccent.current

    Scaffold(
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBackground,
                            accent.glow.copy(alpha = 0.08f),
                            ObsidianBackground
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 760.dp

                if (isWideScreen) {
                    // Two-pane tablet / foldable dashboard
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ChargePulseTopBar(
                                soundEnabled = uiState.soundEnabled,
                                voiceEnabled = uiState.voiceEnabled,
                                useRealBattery = uiState.useRealBattery,
                                onToggleSoundAndVoice = {
                                    val next = !(uiState.soundEnabled || uiState.voiceEnabled)
                                    onToggleSound(next)
                                    onToggleVoice(next)
                                }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            TargetAlertBanner(
                                visible = uiState.alertTriggered,
                                batteryPercent = uiState.batteryPercent,
                                targetPercent = uiState.targetPercent,
                                alertMessage = uiState.alertMessage,
                                onResetAlert = onResetAlert
                            )
                            if (uiState.alertTriggered) Spacer(modifier = Modifier.height(12.dp))

                            ChargingVisualizer(
                                batteryPercent = uiState.batteryPercent,
                                targetPercent = uiState.targetPercent,
                                status = uiState.status,
                                effect = uiState.selectedEffect
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            EffectSelectorBar(
                                selectedEffect = uiState.selectedEffect,
                                onSelectEffect = onSelectEffect
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            TelemetryStatsRow(
                                isCharging = uiState.isCharging,
                                watts = uiState.chargingSpeedWatts,
                                currentMa = uiState.currentMa,
                                temperatureC = uiState.temperatureC,
                                etaLabel = uiState.etaLabel
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1.08f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            SimulationControlsCard(
                                batteryPercent = uiState.batteryPercent,
                                targetPercent = uiState.targetPercent,
                                isCharging = uiState.isCharging,
                                isAutoSimulating = uiState.isAutoSimulating,
                                useRealBattery = uiState.useRealBattery,
                                onBatteryPercentChange = onBatteryPercentChange,
                                onToggleCharging = onToggleCharging,
                                onToggleAutoSimulation = onToggleAutoSimulation,
                                onToggleRealBattery = onToggleRealBattery
                            )
                            AlertSettingsCard(
                                targetPercent = uiState.targetPercent,
                                languageMode = uiState.languageMode,
                                alertMessage = uiState.alertMessage,
                                soundEnabled = uiState.soundEnabled,
                                voiceEnabled = uiState.voiceEnabled,
                                accentTheme = uiState.accentTheme,
                                ttsLocaleLabel = uiState.activeTtsLocaleLabel,
                                isSpeaking = uiState.isSpeaking,
                                onTargetPercentChange = onTargetPercentChange,
                                onLanguageModeSelected = onLanguageModeSelected,
                                onAlertMessageChange = onAlertMessageChange,
                                onToggleSound = onToggleSound,
                                onToggleVoice = onToggleVoice,
                                onAccentThemeSelected = onSelectAccentTheme,
                                onTestVoiceAlert = onTestVoiceAlert,
                                onResetAlert = onResetAlert
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                } else {
                    // Mobile-first sleek single column layout
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 580.dp)
                        ) {
                            ChargePulseTopBar(
                                soundEnabled = uiState.soundEnabled,
                                voiceEnabled = uiState.voiceEnabled,
                                useRealBattery = uiState.useRealBattery,
                                onToggleSoundAndVoice = {
                                    val next = !(uiState.soundEnabled || uiState.voiceEnabled)
                                    onToggleSound(next)
                                    onToggleVoice(next)
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            TargetAlertBanner(
                                visible = uiState.alertTriggered,
                                batteryPercent = uiState.batteryPercent,
                                targetPercent = uiState.targetPercent,
                                alertMessage = uiState.alertMessage,
                                onResetAlert = onResetAlert
                            )
                            if (uiState.alertTriggered) Spacer(modifier = Modifier.height(12.dp))

                            ChargingVisualizer(
                                batteryPercent = uiState.batteryPercent,
                                targetPercent = uiState.targetPercent,
                                status = uiState.status,
                                effect = uiState.selectedEffect
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            EffectSelectorBar(
                                selectedEffect = uiState.selectedEffect,
                                onSelectEffect = onSelectEffect
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            TelemetryStatsRow(
                                isCharging = uiState.isCharging,
                                watts = uiState.chargingSpeedWatts,
                                currentMa = uiState.currentMa,
                                temperatureC = uiState.temperatureC,
                                etaLabel = uiState.etaLabel
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            SimulationControlsCard(
                                batteryPercent = uiState.batteryPercent,
                                targetPercent = uiState.targetPercent,
                                isCharging = uiState.isCharging,
                                isAutoSimulating = uiState.isAutoSimulating,
                                useRealBattery = uiState.useRealBattery,
                                onBatteryPercentChange = onBatteryPercentChange,
                                onToggleCharging = onToggleCharging,
                                onToggleAutoSimulation = onToggleAutoSimulation,
                                onToggleRealBattery = onToggleRealBattery
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            AlertSettingsCard(
                                targetPercent = uiState.targetPercent,
                                languageMode = uiState.languageMode,
                                alertMessage = uiState.alertMessage,
                                soundEnabled = uiState.soundEnabled,
                                voiceEnabled = uiState.voiceEnabled,
                                accentTheme = uiState.accentTheme,
                                ttsLocaleLabel = uiState.activeTtsLocaleLabel,
                                isSpeaking = uiState.isSpeaking,
                                onTargetPercentChange = onTargetPercentChange,
                                onLanguageModeSelected = onLanguageModeSelected,
                                onAlertMessageChange = onAlertMessageChange,
                                onToggleSound = onToggleSound,
                                onToggleVoice = onToggleVoice,
                                onAccentThemeSelected = onSelectAccentTheme,
                                onTestVoiceAlert = onTestVoiceAlert,
                                onResetAlert = onResetAlert
                            )

                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }
            }

            TargetAlertModal(
                visible = uiState.showAlertModal,
                batteryPercent = uiState.batteryPercent,
                targetPercent = uiState.targetPercent,
                alertMessage = uiState.alertMessage,
                onDismiss = onDismissAlertModal,
                onResetAlert = onResetAlert
            )
        }
    }
}

@Composable
private fun ChargePulseTopBar(
    soundEnabled: Boolean,
    voiceEnabled: Boolean,
    useRealBattery: Boolean,
    onToggleSoundAndVoice: () -> Unit
) {
    val accent = LocalChargeAccent.current
    val audioActive = soundEnabled || voiceEnabled

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.primary.copy(alpha = 0.16f))
                    .border(1.5.dp, accent.primary.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "ChargePulse Logo",
                    tint = accent.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ChargePulse",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ObsidianSurfaceVariant)
                            .border(1.dp, ObsidianCardBorder, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (useRealBattery) "LIVE" else "SIM",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = accent.primary
                        )
                    }
                }
                Text(
                    text = "স্মার্ট চার্জিং মনিটর ও ভয়েস অ্যালার্ট",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = NotoSansBengaliFontFamily,
                        fontSize = 11.sp
                    ),
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onToggleSoundAndVoice,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(ObsidianSurface)
                .border(1.dp, ObsidianCardBorder, CircleShape)
                .testTag("topbar_audio_mute_button")
        ) {
            Icon(
                imageVector = if (audioActive) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = if (audioActive) "Mute alert sound and voice" else "Enable alert sound and voice",
                tint = if (audioActive) accent.primary else InkMuted
            )
        }
    }
}

@Composable
private fun EffectSelectorBar(
    selectedEffect: ChargingEffect,
    onSelectEffect: (ChargingEffect) -> Unit
) {
    val accent = LocalChargeAccent.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurface.copy(alpha = 0.92f))
            .border(1.dp, ObsidianCardBorder, RoundedCornerShape(18.dp))
            .padding(5.dp)
            .testTag("effect_selector_bar"),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        ChargingEffect.entries.forEach { effect ->
            val selected = effect == selectedEffect
            val icon = when (effect) {
                ChargingEffect.LIQUID_WAVE -> Icons.Rounded.WaterDrop
                ChargingEffect.NEON_RING -> Icons.Rounded.RadioButtonChecked
                ChargingEffect.PARTICLE_GLOW -> Icons.Rounded.AutoAwesome
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) accent.primary.copy(alpha = 0.18f)
                        else ObsidianSurface
                    )
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) accent.primary.copy(alpha = 0.6f) else ObsidianSurface,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelectEffect(effect) }
                    .padding(vertical = 8.dp, horizontal = 6.dp)
                    .testTag("effect_option_${effect.name.lowercase()}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = effect.title,
                        tint = if (selected) accent.primary else InkSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = effect.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) accent.primary else InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = effect.bengaliTitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = NotoSansBengaliFontFamily,
                        fontSize = 10.sp
                    ),
                    color = if (selected) accent.secondary else InkMuted,
                    maxLines = 1
                )
            }
        }
    }
}
