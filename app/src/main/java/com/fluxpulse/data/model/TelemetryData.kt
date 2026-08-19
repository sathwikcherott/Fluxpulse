package com.fluxpulse.data.model

data class TelemetryData(
    val batteryLevel: Int = 81,
    val voltage: Float = 4.21f,
    val current: Float = 2000f,
    val power: Float = 8.42f,
    val temperature: Float = 31.4f,
    val state: String = "Charging"
)
