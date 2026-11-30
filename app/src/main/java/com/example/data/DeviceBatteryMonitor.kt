package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.example.model.HardwareBatterySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs
import kotlin.math.roundToInt

class DeviceBatteryMonitor(private val context: Context) {

    fun observeHardwareBattery(): Flow<HardwareBatterySnapshot> = callbackFlow {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager

        fun readSnapshot(intent: Intent?): HardwareBatterySnapshot {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val percent = if (level >= 0 && scale > 0) {
                ((level * 100f) / scale).roundToInt().coerceIn(0, 100)
            } else {
                batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                    ?.takeIf { it in 0..100 } ?: 64
            }

            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL ||
                plugged != 0

            val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 345) ?: 345
            val tempC = (tempTenths / 10f).coerceIn(15f, 65f)

            val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4200)
                ?.takeIf { it > 0 } ?: 4200

            val rawCurrentUa = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
                ?: Int.MIN_VALUE
            val currentMa = when {
                rawCurrentUa == Int.MIN_VALUE || rawCurrentUa == 0 ->
                    if (isCharging) 1800 else -340
                abs(rawCurrentUa) > 10_000 -> rawCurrentUa / 1000
                else -> rawCurrentUa
            }.let { ma ->
                if (isCharging && ma < 0) abs(ma) else ma
            }

            val watts = if (isCharging) {
                ((abs(currentMa) * (voltageMv / 1000f)) / 1000f).roundToInt().coerceIn(5, 65)
            } else {
                0
            }

            return HardwareBatterySnapshot(
                levelPercent = percent,
                isCharging = isCharging,
                currentMa = currentMa,
                temperatureC = tempC,
                watts = watts
            )
        }

        val initialIntent = ContextCompat.registerReceiver(
            context,
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        trySend(readSnapshot(initialIntent))

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(readSnapshot(intent))
            }
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
}
