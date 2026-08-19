package com.fluxpulse.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluxpulse.ui.theme.FluxpulseTheme
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fluxpulse.data.repository.BatteryTelemetryRepository
import com.fluxpulse.ui.components.*
import com.fluxpulse.ui.history.HistoryScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current.applicationContext
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(BatteryTelemetryRepository(context))
    )

    val telemetry by viewModel.telemetryState.collectAsStateWithLifecycle()
    val powerHistory by viewModel.powerHistory.collectAsStateWithLifecycle()
    val samplingMode by viewModel.samplingMode.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf("Live") }
    var selectedMetric by remember { mutableStateOf<TelemetryMetric?>(null) }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = selectedMetric == null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                BottomNavBar(
                    selectedDestination = selectedTab,
                    onDestinationSelected = { selectedTab = it }
                )
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = if (selectedMetric != null) "Detail" else selectedTab,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith
                        fadeOut(animationSpec = tween(300))
            },
            label = "ScreenTransition"
        ) { targetState ->
            when (targetState) {
                "Detail" -> {
                    selectedMetric?.let { metric ->
                        MetricDetailScreen(
                            metric = metric,
                            data = telemetry,
                            onBack = { selectedMetric = null }
                        )
                    }
                }
                "History" -> {
                    HistoryScreen()
                }
                "Live" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        HeaderSection()

                        Spacer(modifier = Modifier.height(24.dp))

                        PowerHeroCard(
                            power = telemetry.power,
                            state = telemetry.stateLabel
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Grid for telemetry
                        Row(modifier = Modifier.fillMaxWidth()) {
                            TelemetryGridCard(
                                label = "Battery",
                                value = if (telemetry.batteryLevel != -1) "${telemetry.batteryLevel}" else "--",
                                unit = "%",
                                icon = Icons.Rounded.BatteryFull,
                                onClick = { selectedMetric = TelemetryMetric.BATTERY },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            TelemetryGridCard(
                                label = "Voltage",
                                value = telemetry.voltageVolts?.let { String.format(Locale.getDefault(), "%.2f", it) } ?: "--",
                                unit = "V",
                                icon = Icons.Rounded.Timeline,
                                onClick = { selectedMetric = TelemetryMetric.VOLTAGE },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            TelemetryGridCard(
                                label = "Current",
                                value = telemetry.currentMilliamps?.let { "${it.toInt()}" } ?: "--",
                                unit = "mA",
                                icon = Icons.Rounded.FlashOn,
                                onClick = { selectedMetric = TelemetryMetric.CURRENT },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            TelemetryGridCard(
                                label = "Temp",
                                value = telemetry.temperatureCelsius?.let { String.format(Locale.getDefault(), "%.1f", it) } ?: "--",
                                unit = "°C",
                                icon = Icons.Rounded.Thermostat,
                                onClick = { selectedMetric = TelemetryMetric.TEMPERATURE },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        PowerHistoryCard(
                            data = powerHistory,
                            currentMode = samplingMode,
                            onModeSelected = { viewModel.setSamplingMode(it) }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "$targetState Screen Placeholder", color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
fun HomeScreenPreview() {
    FluxpulseTheme {
        HomeScreen()
    }
}

@Composable
fun HeaderSection() {
    Column {
        Text(
            text = "Fluxpulse",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "LIVE TELEMETRY",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.5.sp
        )
    }
}
