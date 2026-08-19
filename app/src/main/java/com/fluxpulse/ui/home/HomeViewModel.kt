package com.fluxpulse.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fluxpulse.data.model.PowerReading
import com.fluxpulse.data.model.TelemetryData
import com.fluxpulse.data.repository.TelemetryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

enum class SamplingMode(val label: String, val intervalMs: Long) {
    REALTIME("Realtime", 1000L),
    NORMAL("Normal", 5000L),
    LOW("Low", 60000L)
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: TelemetryRepository) : ViewModel() {

    private val _samplingMode = MutableStateFlow(SamplingMode.REALTIME)
    val samplingMode: StateFlow<SamplingMode> = _samplingMode.asStateFlow()

    private val _powerHistory = MutableStateFlow<List<PowerReading>>(emptyList())
    val powerHistory: StateFlow<List<PowerReading>> = _powerHistory.asStateFlow()

    private val maxPoints = 120

    val telemetryState: StateFlow<TelemetryData> = _samplingMode
        .flatMapLatest { mode ->
            flow {
                while (true) {
                    val data = repository.getCurrentTelemetry()
                    emit(data)
                    delay(mode.intervalMs)
                }
            }
        }
        .onEach { newData ->
            updateHistory(newData)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = repository.getCurrentTelemetry()
        )

    fun setSamplingMode(mode: SamplingMode) {
        if (_samplingMode.value == mode) return
        _samplingMode.value = mode
    }

    private fun updateHistory(newData: TelemetryData) {
        val power = newData.powerWatts
        if (power != null) {
            val newReading = PowerReading(
                timestamp = System.currentTimeMillis(),
                powerWatts = power
            )

            _powerHistory.update { history ->
                val updated = history + newReading
                if (updated.size > maxPoints) {
                    updated.takeLast(maxPoints)
                } else {
                    updated
                }
            }
        }
    }

    class Factory(private val repository: TelemetryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: java.lang.Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
