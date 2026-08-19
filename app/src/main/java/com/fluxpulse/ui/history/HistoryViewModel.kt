package com.fluxpulse.ui.history

import androidx.lifecycle.ViewModel
import com.fluxpulse.data.model.ChargingSession
import com.fluxpulse.data.model.PowerReading
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class HistoryRange(val label: String) {
    ONE_HOUR("1 hour"),
    SIX_HOURS("6 hours"),
    TWENTY_FOUR_HOURS("24 hours")
}

data class HistoryState(
    val range: HistoryRange = HistoryRange.TWENTY_FOUR_HOURS,
    val powerReadings: List<PowerReading> = emptyList(),
    val averagePower: Float = 0f,
    val peakPower: Float = 0f,
    val minPower: Float = 0f,
    val chargingSessions: List<ChargingSession> = emptyList(),
    val startBatteryLevel: Int = 0,
    val endBatteryLevel: Int = 0,
    val batteryChange: Int = 0,
    val totalChargingDuration: String = ""
)

class HistoryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryState())
    val uiState: StateFlow<HistoryState> = _uiState.asStateFlow()

    init {
        updateRange(HistoryRange.TWENTY_FOUR_HOURS)
    }

    fun updateRange(range: HistoryRange) {
        val mockData = getMockDataForRange(range)
        _uiState.update { it.copy(
            range = range,
            powerReadings = mockData.powerReadings,
            averagePower = mockData.averagePower,
            peakPower = mockData.peakPower,
            minPower = mockData.minPower,
            chargingSessions = mockData.chargingSessions,
            startBatteryLevel = mockData.startBatteryLevel,
            endBatteryLevel = mockData.endBatteryLevel,
            batteryChange = mockData.batteryChange,
            totalChargingDuration = mockData.totalChargingDuration
        ) }
    }

    private fun getMockDataForRange(range: HistoryRange): HistoryState {
        // Mock data generation logic
        val now = System.currentTimeMillis()
        val readings = when (range) {
            HistoryRange.ONE_HOUR -> generateMockReadings(now, 1, 60)
            HistoryRange.SIX_HOURS -> generateMockReadings(now, 6, 60)
            HistoryRange.TWENTY_FOUR_HOURS -> generateMockReadings(now, 24, 24)
        }
        
        val avg = if (readings.isNotEmpty()) readings.map { it.powerWatts }.average().toFloat() else 0f
        val peak = if (readings.isNotEmpty()) readings.maxOf { it.powerWatts } else 0f
        val min = if (readings.isNotEmpty()) readings.minOf { it.powerWatts } else 0f

        val sessions = listOf(
            ChargingSession("1", now - 3600000 * 5, now - 3600000 * 4, 8.4f),
            ChargingSession("2", now - 3600000 * 10, now - 3600000 * 9, 9.1f),
            ChargingSession("3", now - 3600000 * 15, now - 3600000 * 14, 6.7f)
        ).filter { it.startTime > now - getRangeMs(range) }

        return HistoryState(
            range = range,
            powerReadings = readings,
            averagePower = avg,
            peakPower = peak,
            minPower = min,
            chargingSessions = sessions,
            startBatteryLevel = 42,
            endBatteryLevel = 81,
            batteryChange = 39,
            totalChargingDuration = "1h 16m"
        )
    }

    private fun getRangeMs(range: HistoryRange): Long = when (range) {
        HistoryRange.ONE_HOUR -> 3600000L
        HistoryRange.SIX_HOURS -> 6 * 3600000L
        HistoryRange.TWENTY_FOUR_HOURS -> 24 * 3600000L
    }

    private fun generateMockReadings(now: Long, hours: Int, points: Int): List<PowerReading> {
        val rangeMs = hours * 3600000L
        val interval = rangeMs / points
        return (0 until points).map { i ->
            val timestamp = now - rangeMs + (i * interval)
            val power = (2f + Math.random() * 10f).toFloat()
            PowerReading(timestamp, power)
        }
    }
}
