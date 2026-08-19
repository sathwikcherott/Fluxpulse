package com.fluxpulse.data.model

enum class ChargingState {
    CHARGING,
    DISCHARGING,
    FULL,
    NOT_CHARGING,
    UNKNOWN
}

enum class BatteryHealth {
    GOOD,
    OVERHEAT,
    DEAD,
    OVER_VOLTAGE,
    UNSPECIFIED_FAILURE,
    COLD,
    UNKNOWN
}

data class TelemetryData(
    val batteryLevel: Int,
    val voltageVolts: Float?,
    val currentMilliamps: Float?,
    val powerWatts: Float?,
    val temperatureCelsius: Float?,
    val state: ChargingState,
    val technology: String? = null,
    val health: BatteryHealth? = null,
    val chargeCounterUah: Int? = null,
    val cycleCount: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    // Compatibility properties for existing UI
    val power: Float? get() = powerWatts
    val current: Float? get() = currentMilliamps
    val voltage: Float? get() = voltageVolts
    val temperature: Float? get() = temperatureCelsius
    val stateLabel: String get() = state.name.replace("_", " ")
}

data class PowerReading(
    val timestamp: Long,
    val powerWatts: Float
)

data class ChargingSession(
    val id: String,
    val startTime: Long,
    val endTime: Long,
    val averagePowerWatts: Float
)
