package com.fluxpulse.ui.home

import androidx.lifecycle.ViewModel
import com.fluxpulse.data.model.TelemetryData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel : ViewModel() {
    private val _telemetryState = MutableStateFlow(TelemetryData())
    val telemetryState: StateFlow<TelemetryData> = _telemetryState.asStateFlow()

    // Mock power history data
    val powerHistory = listOf(4.2f, 5.1f, 6.8f, 8.4f, 7.9f, 9.1f, 8.4f)
}
