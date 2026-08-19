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
import com.fluxpulse.ui.components.MockLineGraph
import java.util.Locale

enum class TelemetryMetric {
    BATTERY, VOLTAGE, CURRENT, TEMPERATURE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricDetailScreen(
    metric: TelemetryMetric,
    data: TelemetryData,
    onBack: () -> Unit,
    history: List<Float>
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
            
            Text(
                text = "${metric.name.lowercase().replaceFirstChar { it.uppercase() }} History",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                MockLineGraph(
                    data = history,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .padding(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            RecentReadingsSection()
        }
    }
}

@Composable
private fun MetricHeader(metric: TelemetryMetric, data: TelemetryData) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        val valueText = when (metric) {
            TelemetryMetric.BATTERY -> "${data.batteryLevel}%"
            TelemetryMetric.VOLTAGE -> String.format(Locale.getDefault(), "%.2f V", data.voltage)
            TelemetryMetric.CURRENT -> "${data.current.toInt()} mA"
            TelemetryMetric.TEMPERATURE -> String.format(Locale.getDefault(), "%.1f °C", data.temperature)
        }
        
        Text(
            text = valueText,
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 56.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        
        if (metric == TelemetryMetric.BATTERY) {
            Text(
                text = data.state.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp
            )
        }
        
        if (metric == TelemetryMetric.CURRENT) {
            Text(
                text = String.format(Locale.getDefault(), "%.2f A", data.current / 1000f),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricStats(metric: TelemetryMetric, data: TelemetryData) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        when (metric) {
            TelemetryMetric.BATTERY -> {
                StatRow("Current level", "${data.batteryLevel}%")
                StatRow("Today's range", "74% → 81%")
                StatRow("Charging time", "1h 24m")
            }
            TelemetryMetric.VOLTAGE -> {
                StatRow("Average", "4.18 V")
                StatRow("Range", "3.92 V → 4.24 V")
            }
            TelemetryMetric.CURRENT -> {
                StatRow("Average", "1840 mA")
                StatRow("Peak", "2410 mA")
            }
            TelemetryMetric.TEMPERATURE -> {
                StatRow("Average", "30.8 °C")
                StatRow("Range", "29.6 °C → 32.1 °C")
                StatRow("Status", "Normal")
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun RecentReadingsSection() {
    Column {
        Text(
            text = "Recent Readings",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))
        repeat(5) { i ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Reading ${i + 1}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "--", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
