package com.fluxpulse.data.repository

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import com.fluxpulse.data.model.BatteryHealth
import com.fluxpulse.data.model.ChargingState
import com.fluxpulse.data.model.TelemetryData

interface TelemetryRepository {
    fun getCurrentTelemetry(): TelemetryData
}

class BatteryTelemetryRepository(private val context: Context) : TelemetryRepository {
    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager

    override fun getCurrentTelemetry(): TelemetryData {
        val intent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (e: SecurityException) {
            null
        }
        
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryLevel = if (level != -1 && scale != -1) (level * 100 / scale) else -1

        val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val voltageVolts = if (voltageMv != -1) voltageMv / 1000f else null

        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val temperatureCelsius = if (tempTenths != -1) tempTenths / 10f else null

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            ?: BatteryManager.BATTERY_STATUS_UNKNOWN
        val state = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> ChargingState.CHARGING
            BatteryManager.BATTERY_STATUS_DISCHARGING -> ChargingState.DISCHARGING
            BatteryManager.BATTERY_STATUS_FULL -> ChargingState.FULL
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> ChargingState.NOT_CHARGING
            else -> ChargingState.UNKNOWN
        }

        val healthInt = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val health = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> BatteryHealth.GOOD
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> BatteryHealth.OVERHEAT
            BatteryManager.BATTERY_HEALTH_DEAD -> BatteryHealth.DEAD
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> BatteryHealth.OVER_VOLTAGE
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> BatteryHealth.UNSPECIFIED_FAILURE
            BatteryManager.BATTERY_HEALTH_COLD -> BatteryHealth.COLD
            else -> BatteryHealth.UNKNOWN
        }

        val technology = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)

        val currentMicroAmps = try {
            batteryManager.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        } catch (e: SecurityException) {
            Long.MIN_VALUE
        }
        
        // BatteryManager.BATTERY_PROPERTY_CURRENT_NOW returns microamperes.
        // Convert: microamps / 1000 = milliamps.
        // Long.MIN_VALUE is returned if the property is not supported.
        val currentMilliamps = if (currentMicroAmps != Long.MIN_VALUE) {
            currentMicroAmps / 1000f
        } else null

        // Power = Voltage (V) * Current (A)
        // We use absolute current to show the magnitude of power being transferred.
        val powerWatts = if (voltageVolts != null && currentMilliamps != null) {
            voltageVolts * (kotlin.math.abs(currentMilliamps) / 1000f)
        } else null

        val chargeCounterUah = try {
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        } catch (e: SecurityException) {
            Int.MIN_VALUE
        }.let {
            if (it != Int.MIN_VALUE) it else null
        }

        val cycleCount = if (Build.VERSION.SDK_INT >= 34) {
            try {
                batteryManager.getIntProperty(8).let { // 8 is BATTERY_PROPERTY_CYCLE_COUNT
                    if (it != -1 && it != Int.MIN_VALUE) it else null
                }
            } catch (e: SecurityException) {
                null
            }
        } else null

        return TelemetryData(
            batteryLevel = batteryLevel,
            voltageVolts = voltageVolts,
            currentMilliamps = currentMilliamps,
            powerWatts = powerWatts,
            temperatureCelsius = temperatureCelsius,
            state = state,
            technology = technology,
            health = health,
            chargeCounterUah = chargeCounterUah,
            cycleCount = cycleCount
        )
    }
}

class MockTelemetryRepository : TelemetryRepository {
    override fun getCurrentTelemetry(): TelemetryData {
        return TelemetryData(
            batteryLevel = 81,
            voltageVolts = 4.21f,
            currentMilliamps = 2000f,
            powerWatts = 8.42f,
            temperatureCelsius = 31.4f,
            state = ChargingState.CHARGING,
            health = BatteryHealth.GOOD
        )
    }
}
