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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalChargeAccent
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.StatusWarning
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulationControlsCard(
    batteryPercent: Int,
    targetPercent: Int,
    isCharging: Boolean,
    isAutoSimulating: Boolean,
    useRealBattery: Boolean,
    onBatteryPercentChange: (Int) -> Unit,
    onToggleCharging: (Boolean) -> Unit,
    onToggleAutoSimulation: (Boolean) -> Unit,
    onToggleRealBattery: (Boolean) -> Unit,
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
            .testTag("simulation_controls_card")
    ) {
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
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = accent.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Charging Simulator",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "চার্জিং টেস্ট ও সিমুলেশন",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NotoSansBengaliFontFamily
                        ),
                        color = InkSecondary
                    )
                }
            }

            // Toggle between Interactive Simulator and Live Device Battery
            FilterChip(
                selected = useRealBattery,
                onClick = { onToggleRealBattery(!useRealBattery) },
                label = {
                    Text(
                        text = if (useRealBattery) "Live Device" else "Simulator",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Sensors,
                        contentDescription = "Toggle real device battery telemetry",
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent.primary.copy(alpha = 0.18f),
                    selectedLabelColor = accent.primary,
                    selectedLeadingIconColor = accent.primary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("device_mode_toggle_chip")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Charging On/Off + Auto-Tick Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Charging Power Toggle Pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isCharging) accent.primary.copy(alpha = 0.16f)
                        else StatusWarning.copy(alpha = 0.14f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isCharging) accent.primary.copy(alpha = 0.5f)
                        else StatusWarning.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(enabled = !useRealBattery) { onToggleCharging(!isCharging) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("charging_power_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isCharging) Icons.Rounded.Power else Icons.Rounded.PowerOff,
                            contentDescription = if (isCharging) "Charging active" else "Charger unplugged",
                            tint = if (isCharging) accent.primary else StatusWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = if (isCharging) "Charger ON" else "Charger OFF",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary
                            )
                            Text(
                                text = if (isCharging) "পাওয়ার সংযুক্ত" else "সংযোগ বিচ্ছিন্ন",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontSize = 10.sp
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                    Switch(
                        checked = isCharging,
                        onCheckedChange = { if (!useRealBattery) onToggleCharging(it) },
                        enabled = !useRealBattery,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBackground,
                            checkedTrackColor = accent.primary
                        ),
                        modifier = Modifier.testTag("charging_switch")
                    )
                }
            }

            // Auto-Tick Simulation Toggle Pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurfaceVariant)
                    .border(1.dp, ObsidianCardBorder, RoundedCornerShape(14.dp))
                    .clickable(enabled = !useRealBattery) {
                        onToggleAutoSimulation(!isAutoSimulating)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("auto_tick_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isAutoSimulating) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Auto-tick simulation",
                            tint = if (isAutoSimulating && !useRealBattery) accent.secondary else InkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = if (isAutoSimulating) "Auto Tick" else "Manual",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary
                            )
                            Text(
                                text = if (isAutoSimulating) "স্বয়ংক্রিয় বৃদ্ধি" else "ম্যানুয়াল মোড",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontSize = 10.sp
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                    Switch(
                        checked = isAutoSimulating,
                        onCheckedChange = { if (!useRealBattery) onToggleAutoSimulation(it) },
                        enabled = !useRealBattery,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBackground,
                            checkedTrackColor = accent.secondary
                        ),
                        modifier = Modifier.testTag("auto_tick_switch")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Battery Level Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (useRealBattery) "Hardware Battery Level" else "Test Battery Level • ব্যাটারি লেভেল",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = NotoSansBengaliFontFamily
                ),
                color = InkSecondary
            )
            Text(
                text = "$batteryPercent%",
                style = MaterialTheme.typography.labelLarge,
                color = accent.primary
            )
        }

        Slider(
            value = batteryPercent.toFloat(),
            onValueChange = { value ->
                if (!useRealBattery) {
                    onBatteryPercentChange(value.roundToInt())
                }
            },
            enabled = !useRealBattery,
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = accent.primary,
                activeTrackColor = accent.primary,
                inactiveTrackColor = ObsidianSurfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("battery_level_slider")
        )

        if (!useRealBattery) {
            // Quick test jump chips for effortless threshold testing
            val quickLevels = listOf(25, 64, (targetPercent - 2).coerceAtLeast(1), targetPercent, 100).distinct()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                quickLevels.forEach { level ->
                    val isSelected = batteryPercent == level
                    FilterChip(
                        selected = isSelected,
                        onClick = { onBatteryPercentChange(level) },
                        label = {
                            Text(
                                text = if (level == targetPercent) "$level% (Target)" else "$level%",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = if (level == targetPercent) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.primary.copy(alpha = 0.2f),
                            selectedLabelColor = accent.primary,
                            selectedLeadingIconColor = accent.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quick_level_$level")
                    )
                }
            }
        }
    }
}
