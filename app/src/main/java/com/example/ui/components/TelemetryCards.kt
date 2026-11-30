package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalChargeAccent
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun TelemetryStatsRow(
    isCharging: Boolean,
    watts: Int,
    currentMa: Int,
    temperatureC: Float,
    etaLabel: String,
    modifier: Modifier = Modifier
) {
    val accent = LocalChargeAccent.current
    val speedPrimary = if (isCharging) "${watts}W Fast" else "Idle"
    val speedSub = "${if (currentMa > 0) "+" else ""}$currentMa mA"

    val tempColor = when {
        temperatureC >= 41f -> StatusDanger
        temperatureC >= 37.5f -> StatusWarning
        else -> StatusSuccess
    }
    val tempStatus = when {
        temperatureC >= 41f -> "Warm • গরম"
        temperatureC >= 37.5f -> "Active • উষ্ণ"
        else -> "Optimal • স্বাভাবিক"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("telemetry_stats_row"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TelemetryStatCard(
            icon = Icons.Rounded.Bolt,
            iconTint = if (isCharging) accent.primary else StatusWarning,
            labelEn = "Speed",
            labelBn = "স্পিড",
            value = speedPrimary,
            subValue = speedSub,
            modifier = Modifier.weight(1f)
        )
        TelemetryStatCard(
            icon = Icons.Rounded.DeviceThermostat,
            iconTint = tempColor,
            labelEn = "Temp",
            labelBn = "তাপমাত্রা",
            value = String.format("%.1f°C", temperatureC),
            subValue = tempStatus,
            modifier = Modifier.weight(1f)
        )
        TelemetryStatCard(
            icon = Icons.Rounded.Schedule,
            iconTint = accent.secondary,
            labelEn = "Est. Time",
            labelBn = "সময়",
            value = etaLabel,
            subValue = if (isCharging) "To Target" else "Drain Est.",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TelemetryStatCard(
    icon: ImageVector,
    iconTint: Color,
    labelEn: String,
    labelBn: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurface.copy(alpha = 0.88f))
            .border(1.dp, ObsidianCardBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = labelEn,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = labelEn,
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = labelBn,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = NotoSansBengaliFontFamily,
                fontSize = 10.sp
            ),
            color = InkMuted,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            ),
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subValue,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = NotoSansBengaliFontFamily,
                fontSize = 10.sp
            ),
            color = InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
