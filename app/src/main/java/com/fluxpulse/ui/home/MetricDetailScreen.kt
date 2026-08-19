package com.fluxpulse.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluxpulse.data.model.TelemetryData
import java.util.Locale

enum class TelemetryMetric {
    BATTERY, VOLTAGE, CURRENT, TEMPERATURE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricDetailScreen(
    metric: TelemetryMetric,
    data: TelemetryData,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(metric.name.lowercase().replaceFirstChar { it.uppercase() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            MetricHeader(metric, data)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            MetricStats(metric, data)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            AdditionalInformation(metric, data)
        }
    }
}

@Composable
private fun MetricHeader(metric: TelemetryMetric, data: TelemetryData) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        val valueText = when (metric) {
            TelemetryMetric.BATTERY -> if (data.batteryLevel != -1) "${data.batteryLevel}%" else "--"
            TelemetryMetric.VOLTAGE -> data.voltageVolts?.let { String.format(Locale.getDefault(), "%.2f V", it) } ?: "--"
            TelemetryMetric.CURRENT -> data.currentMilliamps?.let { "${it.toInt()} mA" } ?: "--"
            TelemetryMetric.TEMPERATURE -> data.temperatureCelsius?.let { String.format(Locale.getDefault(), "%.1f °C", it) } ?: "--"
        }
        
        Text(
            text = valueText,
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 56.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        
        when (metric) {
            TelemetryMetric.BATTERY -> {
                Text(
                    text = data.stateLabel.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 2.sp
                )
            }
            TelemetryMetric.CURRENT -> {
                data.currentMilliamps?.let {
                    Text(
                        text = String.format(Locale.getDefault(), "%.2f A", it / 1000f),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TelemetryMetric.TEMPERATURE -> {
                Text(
                    text = "NORMAL",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 2.sp
                )
            }
            else -> {}
        }
    }
}

@Composable
private fun MetricStats(metric: TelemetryMetric, data: TelemetryData) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (metric) {
            TelemetryMetric.BATTERY -> {
                StatRow("Current level", if (data.batteryLevel != -1) "${data.batteryLevel}%" else "--")
                StatRow("Status", data.stateLabel)
                StatRow("Health", data.health?.name ?: "--")
            }
            TelemetryMetric.VOLTAGE -> {
                StatRow("Voltage", data.voltageVolts?.let { String.format(Locale.getDefault(), "%.2f V", it) } ?: "--")
            }
            TelemetryMetric.CURRENT -> {
                StatRow("Current", data.currentMilliamps?.let { "${it.toInt()} mA" } ?: "--")
                StatRow("Power", data.powerWatts?.let { String.format(Locale.getDefault(), "%.2f W", it) } ?: "--")
            }
            TelemetryMetric.TEMPERATURE -> {
                StatRow("Temperature", data.temperatureCelsius?.let { String.format(Locale.getDefault(), "%.1f °C", it) } ?: "--")
            }
        }
    }
}

@Composable
private fun AdditionalInformation(metric: TelemetryMetric, data: TelemetryData) {
    val title = when (metric) {
        TelemetryMetric.BATTERY -> "Battery Information"
        TelemetryMetric.VOLTAGE -> "Voltage Information"
        TelemetryMetric.CURRENT -> "Current Information"
        TelemetryMetric.TEMPERATURE -> "Thermal Information"
    }

    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (metric) {
                    TelemetryMetric.BATTERY -> {
                        StatRow("Technology", data.technology ?: "--")
                        StatRow("Charge Counter", data.chargeCounterUah?.let { "$it µAh" } ?: "--")
                        StatRow("Cycle Count", data.cycleCount?.toString() ?: "--")
                    }
                    TelemetryMetric.VOLTAGE -> {
                        StatRow("Min (Snapshot)", "--")
                        StatRow("Max (Snapshot)", "--")
                    }
                    TelemetryMetric.CURRENT -> {
                        StatRow("Direction", if ((data.currentMilliamps ?: 0f) >= 0) "Charging" else "Discharging")
                        StatRow("Property", "CURRENT_NOW")
                    }
                    TelemetryMetric.TEMPERATURE -> {
                        StatRow("Sensor", "Battery")
                        StatRow("Health", data.health?.name ?: "--")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
    }
}
