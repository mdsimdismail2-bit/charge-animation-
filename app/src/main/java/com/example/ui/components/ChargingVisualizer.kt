package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChargeStatus
import com.example.model.ChargingEffect
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LocalChargeAccent
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class EnergyParticle(
    val angleOffset: Float,
    val radiusSeed: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val alpha: Float
)

@Composable
fun ChargingVisualizer(
    batteryPercent: Int,
    targetPercent: Int,
    status: ChargeStatus,
    effect: ChargingEffect,
    modifier: Modifier = Modifier
) {
    val accent = LocalChargeAccent.current
    val animatedLevel by animateFloatAsState(
        targetValue = (batteryPercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 220f),
        label = "battery_level"
    )

    val statusColor by animateColorAsState(
        targetValue = when (status) {
            ChargeStatus.TARGET_REACHED -> StatusSuccess
            ChargeStatus.CHARGING -> accent.primary
            ChargeStatus.DISCHARGING -> StatusWarning
        },
        animationSpec = tween(400),
        label = "status_color"
    )

    val secondaryColor by animateColorAsState(
        targetValue = when (status) {
            ChargeStatus.TARGET_REACHED -> Color(0xFF34D399)
            ChargeStatus.CHARGING -> accent.secondary
            ChargeStatus.DISCHARGING -> Color(0xFFF97316)
        },
        animationSpec = tween(400),
        label = "secondary_color"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "charge_anim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (status == ChargeStatus.DISCHARGING) 3400 else 2100,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (status == ChargeStatus.CHARGING) 5200 else 9000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val particles = remember {
        List(28) { idx ->
            EnergyParticle(
                angleOffset = (idx * 137.5f) % 360f,
                radiusSeed = ((idx * 37) % 100) / 100f,
                speedFactor = 0.7f + ((idx % 5) * 0.18f),
                sizeDp = 2.2f + (idx % 4) * 1.1f,
                alpha = 0.45f + ((idx % 4) * 0.14f)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 310.dp)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = (size.minDimension / 2f) - 10.dp.toPx()

            // Ambient radial halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        statusColor.copy(alpha = if (status == ChargeStatus.DISCHARGING) 0.10f else 0.22f),
                        secondaryColor.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerRadius * pulseScale * 1.08f
                ),
                radius = outerRadius * 1.08f,
                center = center
            )

            when (effect) {
                ChargingEffect.LIQUID_WAVE -> drawLiquidWave(
                    center = center,
                    outerRadius = outerRadius,
                    level = animatedLevel,
                    targetLevel = targetPercent / 100f,
                    wavePhase = wavePhase,
                    primary = statusColor,
                    secondary = secondaryColor,
                    isCharging = status != ChargeStatus.DISCHARGING
                )

                ChargingEffect.NEON_RING -> drawNeonRing(
                    center = center,
                    outerRadius = outerRadius,
                    level = animatedLevel,
                    targetLevel = targetPercent / 100f,
                    rotation = rotationAngle,
                    pulse = pulseScale,
                    primary = statusColor,
                    secondary = secondaryColor,
                    isCharging = status != ChargeStatus.DISCHARGING
                )

                ChargingEffect.PARTICLE_GLOW -> drawParticleGlow(
                    center = center,
                    outerRadius = outerRadius,
                    level = animatedLevel,
                    targetLevel = targetPercent / 100f,
                    phase = wavePhase,
                    rotation = rotationAngle,
                    pulse = pulseScale,
                    particles = particles,
                    primary = statusColor,
                    secondary = secondaryColor,
                    isCharging = status != ChargeStatus.DISCHARGING
                )
            }
        }

        // Center Typography Readout Overlay
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(ObsidianBackground.copy(alpha = 0.72f))
                    .border(
                        width = 1.dp,
                        color = statusColor.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = when (status) {
                        ChargeStatus.TARGET_REACHED -> Icons.Rounded.CheckCircle
                        ChargeStatus.CHARGING -> Icons.Rounded.Bolt
                        ChargeStatus.DISCHARGING -> Icons.Rounded.PowerOff
                    },
                    contentDescription = status.englishLabel,
                    tint = statusColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = status.englishLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    ),
                    color = statusColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "$batteryPercent",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 66.sp,
                        lineHeight = 68.sp
                    ),
                    color = InkPrimary
                )
                Text(
                    text = "%",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp
                    ),
                    color = statusColor,
                    modifier = Modifier.padding(top = 10.dp, start = 2.dp)
                )
            }

            Text(
                text = status.bengaliLabel,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = NotoSansBengaliFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = InkPrimary.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = InkSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Target: $targetPercent%",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
            }
        }
    }
}

private fun DrawScope.drawLiquidWave(
    center: Offset,
    outerRadius: Float,
    level: Float,
    targetLevel: Float,
    wavePhase: Float,
    primary: Color,
    secondary: Color,
    isCharging: Boolean
) {
    val innerRadius = outerRadius - 14.dp.toPx()

    // Outer glass container
    drawCircle(
        color = ObsidianSurface.copy(alpha = 0.85f),
        radius = innerRadius,
        center = center
    )

    val circlePath = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - innerRadius,
                top = center.y - innerRadius,
                right = center.x + innerRadius,
                bottom = center.y + innerRadius
            )
        )
    }

    clipPath(circlePath) {
        val diameter = innerRadius * 2f
        val topY = center.y + innerRadius - (diameter * level)
        val waveAmp = if (level <= 0.02f || level >= 0.99f) 2.dp.toPx() else 9.dp.toPx()

        // Back wave layer
        val backPath = Path().apply {
            moveTo(center.x - innerRadius, center.y + innerRadius)
            val steps = 48
            for (i in 0..steps) {
                val fraction = i.toFloat() / steps
                val x = (center.x - innerRadius) + (diameter * fraction)
                val y = topY + sin((fraction * 2.2f * PI) + wavePhase + 1.4f).toFloat() * waveAmp * 0.85f
                lineTo(x, y)
            }
            lineTo(center.x + innerRadius, center.y + innerRadius)
            close()
        }
        drawPath(
            path = backPath,
            color = secondary.copy(alpha = 0.28f)
        )

        // Front wave layer
        val frontPath = Path().apply {
            moveTo(center.x - innerRadius, center.y + innerRadius)
            val steps = 48
            for (i in 0..steps) {
                val fraction = i.toFloat() / steps
                val x = (center.x - innerRadius) + (diameter * fraction)
                val y = topY + sin((fraction * 2.0f * PI) - wavePhase).toFloat() * waveAmp
                lineTo(x, y)
            }
            lineTo(center.x + innerRadius, center.y + innerRadius)
            close()
        }
        drawPath(
            path = frontPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    primary.copy(alpha = 0.52f),
                    secondary.copy(alpha = 0.28f),
                    ObsidianBackground.copy(alpha = 0.85f)
                ),
                startY = topY - waveAmp,
                endY = center.y + innerRadius
            )
        )

        // Rising bubbles while charging
        if (isCharging && level > 0.08f) {
            for (b in 0..6) {
                val progress = ((wavePhase / (2f * PI).toFloat()) + b * 0.14f) % 1f
                val bx = center.x + sin((b * 1.9f + wavePhase).toDouble()).toFloat() * (innerRadius * 0.55f)
                val by = (center.y + innerRadius) - progress * (diameter * level)
                if (by > topY + 6.dp.toPx()) {
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - progress) * 0.35f),
                        radius = (2.2f + (b % 3)).dp.toPx(),
                        center = Offset(bx, by)
                    )
                }
            }
        }
    }

    // Perimeter progress track + active arc + target tick
    drawProgressArcWithTarget(
        center = center,
        radius = outerRadius,
        strokeWidth = 7.dp.toPx(),
        level = level,
        targetLevel = targetLevel,
        primary = primary,
        secondary = secondary
    )
}

private fun DrawScope.drawNeonRing(
    center: Offset,
    outerRadius: Float,
    level: Float,
    targetLevel: Float,
    rotation: Float,
    pulse: Float,
    primary: Color,
    secondary: Color,
    isCharging: Boolean
) {
    val innerRadius = outerRadius - 22.dp.toPx()

    drawCircle(
        color = ObsidianSurface.copy(alpha = 0.78f),
        radius = innerRadius,
        center = center
    )

    // Segmented precision ticks
    val tickCount = 40
    for (i in 0 until tickCount) {
        val angleDeg = -90f + (i * (360f / tickCount))
        val rad = Math.toRadians(angleDeg.toDouble())
        val tickFraction = i.toFloat() / tickCount
        val isLit = tickFraction <= level
        val rStart = innerRadius - 8.dp.toPx()
        val rEnd = innerRadius - 2.dp.toPx()
        drawLine(
            color = if (isLit) primary.copy(alpha = 0.85f) else InkMuted.copy(alpha = 0.25f),
            start = Offset(
                center.x + cos(rad).toFloat() * rStart,
                center.y + sin(rad).toFloat() * rStart
            ),
            end = Offset(
                center.x + cos(rad).toFloat() * rEnd,
                center.y + sin(rad).toFloat() * rEnd
            ),
            strokeWidth = if (i % 5 == 0) 2.5.dp.toPx() else 1.3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Rotating orbital scanner arc
    val orbitRadius = outerRadius - 11.dp.toPx()
    drawArc(
        brush = Brush.sweepGradient(
            colors = listOf(Color.Transparent, secondary.copy(alpha = if (isCharging) 0.9f else 0.35f), Color.Transparent),
            center = center
        ),
        startAngle = rotation,
        sweepAngle = 120f,
        useCenter = false,
        topLeft = Offset(center.x - orbitRadius, center.y - orbitRadius),
        size = Size(orbitRadius * 2, orbitRadius * 2),
        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
    )

    // Pulsing inner neon ring
    drawCircle(
        color = primary.copy(alpha = 0.24f),
        radius = (innerRadius - 18.dp.toPx()) * (0.98f + (pulse - 1f) * 0.2f),
        center = center,
        style = Stroke(width = 1.5.dp.toPx())
    )

    drawProgressArcWithTarget(
        center = center,
        radius = outerRadius,
        strokeWidth = 8.dp.toPx(),
        level = level,
        targetLevel = targetLevel,
        primary = primary,
        secondary = secondary
    )
}

private fun DrawScope.drawParticleGlow(
    center: Offset,
    outerRadius: Float,
    level: Float,
    targetLevel: Float,
    phase: Float,
    rotation: Float,
    pulse: Float,
    particles: List<EnergyParticle>,
    primary: Color,
    secondary: Color,
    isCharging: Boolean
) {
    val innerRadius = outerRadius - 14.dp.toPx()

    // Layered core plasma glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                primary.copy(alpha = 0.28f * level + 0.08f),
                secondary.copy(alpha = 0.14f),
                ObsidianSurface.copy(alpha = 0.9f)
            ),
            center = center,
            radius = innerRadius * pulse
        ),
        radius = innerRadius,
        center = center
    )

    // Swirling energy particles
    val normalizedPhase = (phase / (2f * PI).toFloat())
    particles.forEach { p ->
        val travel = if (isCharging) {
            1f - ((normalizedPhase * p.speedFactor + p.radiusSeed) % 1f)
        } else {
            ((normalizedPhase * p.speedFactor + p.radiusSeed) % 1f)
        }
        val dist = (innerRadius * 0.30f) + travel * (innerRadius * 0.65f)
        val swirlAngle = Math.toRadians((p.angleOffset + rotation * p.speedFactor + travel * 90f).toDouble())
        val px = center.x + cos(swirlAngle).toFloat() * dist
        val py = center.y + sin(swirlAngle).toFloat() * dist
        val particleAlpha = p.alpha * sin(travel * PI).toFloat().coerceIn(0.15f, 1f)

        drawCircle(
            color = if (p.radiusSeed > 0.5f) primary.copy(alpha = particleAlpha) else secondary.copy(alpha = particleAlpha),
            radius = p.sizeDp.dp.toPx(),
            center = Offset(px, py)
        )
        // Subtle glow halo per particle
        drawCircle(
            color = primary.copy(alpha = particleAlpha * 0.25f),
            radius = p.sizeDp.dp.toPx() * 2.2f,
            center = Offset(px, py)
        )
    }

    drawProgressArcWithTarget(
        center = center,
        radius = outerRadius,
        strokeWidth = 7.dp.toPx(),
        level = level,
        targetLevel = targetLevel,
        primary = primary,
        secondary = secondary
    )
}

private fun DrawScope.drawProgressArcWithTarget(
    center: Offset,
    radius: Float,
    strokeWidth: Float,
    level: Float,
    targetLevel: Float,
    primary: Color,
    secondary: Color
) {
    val arcSize = Size(radius * 2f, radius * 2f)
    val topLeft = Offset(center.x - radius, center.y - radius)

    // Track
    drawArc(
        color = InkMuted.copy(alpha = 0.22f),
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )

    // Active charge arc
    if (level > 0.005f) {
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(secondary, primary, secondary),
                center = center
            ),
            startAngle = -90f,
            sweepAngle = 360f * level,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }

    // Target threshold indicator pin on ring
    val targetAngleRad = Math.toRadians((-90f + 360f * targetLevel).toDouble())
    val markerCenter = Offset(
        x = center.x + cos(targetAngleRad).toFloat() * radius,
        y = center.y + sin(targetAngleRad).toFloat() * radius
    )
    drawCircle(
        color = ObsidianBackground,
        radius = 7.dp.toPx(),
        center = markerCenter
    )
    drawCircle(
        color = Color.White,
        radius = 4.2.dp.toPx(),
        center = markerCenter
    )
}
