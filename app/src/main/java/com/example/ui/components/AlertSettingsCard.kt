package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccentTheme
import com.example.model.AlertLanguageMode
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalChargeAccent
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.toPalette
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlertSettingsCard(
    targetPercent: Int,
    languageMode: AlertLanguageMode,
    alertMessage: String,
    soundEnabled: Boolean,
    voiceEnabled: Boolean,
    accentTheme: AccentTheme,
    ttsLocaleLabel: String,
    isSpeaking: Boolean,
    onTargetPercentChange: (Int) -> Unit,
    onLanguageModeSelected: (AlertLanguageMode) -> Unit,
    onAlertMessageChange: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVoice: (Boolean) -> Unit,
    onAccentThemeSelected: (AccentTheme) -> Unit,
    onTestVoiceAlert: () -> Unit,
    onResetAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalChargeAccent.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(ObsidianSurface.copy(alpha = 0.92f))
            .border(1.dp, ObsidianCardBorder, RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag("alert_settings_card")
    ) {
        // Header + TTS Status Pill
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
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = accent.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Voice & Target Alert",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "টার্গেট ও ভয়েস নোটিফিকেশন",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NotoSansBengaliFontFamily
                        ),
                        color = InkSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(ObsidianSurfaceVariant)
                    .border(1.dp, ObsidianCardBorder, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (isSpeaking) "Speaking..." else ttsLocaleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSpeaking) accent.primary else InkSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Target Charge Percentage Stepper + Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Target Charge • টার্গেট চার্জ",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = NotoSansBengaliFontFamily
                    ),
                    color = InkSecondary
                )
                Text(
                    text = "Alerts when charging reaches $targetPercent%",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { onTargetPercentChange((targetPercent - 1).coerceAtLeast(1)) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = ObsidianSurfaceVariant,
                        contentColor = InkPrimary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("target_decrement_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease target percentage"
                    )
                }

                Text(
                    text = "$targetPercent%",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = accent.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                FilledTonalIconButton(
                    onClick = { onTargetPercentChange((targetPercent + 1).coerceAtMost(100)) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = ObsidianSurfaceVariant,
                        contentColor = InkPrimary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("target_increment_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase target percentage"
                    )
                }
            }
        }

        Slider(
            value = targetPercent.toFloat(),
            onValueChange = { onTargetPercentChange(it.roundToInt().coerceIn(1, 100)) },
            valueRange = 1f..100f,
            colors = SliderDefaults.colors(
                thumbColor = accent.primary,
                activeTrackColor = accent.primary,
                inactiveTrackColor = ObsidianSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("target_percent_slider")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Voice Language Presets
        Text(
            text = "Alert Message Preset • অ্যালার্ট ভাষা",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = NotoSansBengaliFontFamily
            ),
            color = InkSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AlertLanguageMode.entries.forEach { mode ->
                val selected = languageMode == mode
                FilterChip(
                    selected = selected,
                    onClick = { onLanguageModeSelected(mode) },
                    label = {
                        Text(
                            text = mode.chipLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily
                            )
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.primary.copy(alpha = 0.2f),
                        selectedLabelColor = accent.primary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("language_mode_${mode.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = alertMessage,
            onValueChange = onAlertMessageChange,
            label = {
                Text(
                    text = "Custom Alert Message • কাস্টম বার্তা",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = NotoSansBengaliFontFamily
                    )
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = NotoSansBengaliFontFamily,
                color = InkPrimary
            ),
            singleLine = false,
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent.primary,
                unfocusedBorderColor = ObsidianCardBorder,
                focusedContainerColor = ObsidianBackground.copy(alpha = 0.55f),
                unfocusedContainerColor = ObsidianBackground.copy(alpha = 0.35f),
                cursorColor = accent.primary,
                focusedLabelColor = accent.primary,
                unfocusedLabelColor = InkSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("alert_message_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Sound & Voice Toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurfaceVariant)
                    .border(1.dp, ObsidianCardBorder, RoundedCornerShape(14.dp))
                    .clickable { onToggleSound(!soundEnabled) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("sound_toggle_row")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Chime Sound",
                        tint = if (soundEnabled) accent.primary else InkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Chime",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary
                    )
                }
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = onToggleSound,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBackground,
                        checkedTrackColor = accent.primary
                    ),
                    modifier = Modifier.testTag("sound_switch")
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurfaceVariant)
                    .border(1.dp, ObsidianCardBorder, RoundedCornerShape(14.dp))
                    .clickable { onToggleVoice(!voiceEnabled) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("voice_toggle_row")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = "Voice TTS",
                        tint = if (voiceEnabled) accent.secondary else InkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Voice",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary
                    )
                }
                Switch(
                    checked = voiceEnabled,
                    onCheckedChange = onToggleVoice,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBackground,
                        checkedTrackColor = accent.secondary
                    ),
                    modifier = Modifier.testTag("voice_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Accent Theme Color Picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = InkSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Accent Theme • থিম কালার",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = NotoSansBengaliFontFamily
                    ),
                    color = InkSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentTheme.entries.forEach { theme ->
                    val palette = theme.toPalette()
                    val isSelected = theme == accentTheme
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onAccentThemeSelected(theme) }
                            .testTag("accent_swatch_${theme.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 30.dp else 24.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) Color.White else ObsidianCardBorder,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons: Test Voice Alert & Reset Alert
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onTestVoiceAlert,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent.primary,
                    contentColor = ObsidianBackground
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.35f)
                    .heightIn(min = 50.dp)
                    .testTag("test_voice_alert_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Test Voice Alert",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            OutlinedButton(
                onClick = onResetAlert,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = InkPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("reset_alert_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Reset Alert",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}
