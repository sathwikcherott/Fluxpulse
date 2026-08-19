package com.fluxpulse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluxpulse.data.model.PowerReading
import com.fluxpulse.ui.home.SamplingMode
import java.util.Locale
import kotlin.math.ceil

enum class GraphScale(val label: String, val maxValue: Float?) {
    AUTO("Auto", null),
    W5("5 W", 5f),
    W10("10 W", 10f),
    W20("20 W", 20f),
    W50("50 W", 50f),
    W100("100 W", 100f)
}

@Composable
fun PowerHistoryCard(
    data: List<PowerReading>,
    currentMode: SamplingMode,
    onModeSelected: (SamplingMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedScale by remember { mutableStateOf(GraphScale.AUTO) }
    var autoScaleMax by remember { mutableStateOf(10f) }
    var stableCounter by remember { mutableStateOf(0) }

    // Stable auto-ranging logic
    LaunchedEffect(data) {
        if (selectedScale == GraphScale.AUTO && data.isNotEmpty()) {
            val currentMax = data.maxOf { it.powerWatts }
            if (currentMax > autoScaleMax) {
                // Expand immediately
                autoScaleMax = ceil(currentMax / 5f) * 5f
                stableCounter = 0
            } else if (currentMax < autoScaleMax * 0.6f) {
                // Potential shrink, wait for stability (hysteresis)
                stableCounter++
                if (stableCounter > 20) { // Shrink after ~20 samples of lower readings
                    autoScaleMax = (ceil(currentMax / 5f) * 5f).coerceAtLeast(5f)
                    stableCounter = 0
                }
            } else {
                stableCounter = 0
            }
        }
    }

    val currentMax = selectedScale.maxValue ?: autoScaleMax

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Power History",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SamplingModeSelector(
                            currentMode = currentMode,
                            onModeSelected = onModeSelected
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        ScaleSelector(
                            selectedScale = selectedScale,
                            onScaleSelected = { selectedScale = it }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            val powerValues = remember(data) { data.map { it.powerWatts } }
            
            PowerGraph(
                data = powerValues,
                maxVal = currentMax,
                samplingMode = currentMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
        }
    }
}

@Composable
private fun SamplingModeSelector(
    currentMode: SamplingMode,
    onModeSelected: (SamplingMode) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clickable { expanded = true }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentMode.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            SamplingMode.entries.forEach { mode ->
                DropdownMenuItem(
                    text = {
                        val description = when(mode) {
                            SamplingMode.REALTIME -> "Realtime"
                            SamplingMode.NORMAL -> "Normal · 5 sec"
                            SamplingMode.LOW -> "Low · 1 min"
                        }
                        Text(description, fontSize = 12.sp)
                    },
                    onClick = {
                        onModeSelected(mode)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ScaleSelector(
    selectedScale: GraphScale,
    onScaleSelected: (GraphScale) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clickable { expanded = true }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Scale: ${selectedScale.label}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            GraphScale.entries.forEach { scale ->
                DropdownMenuItem(
                    text = { Text(scale.label, fontSize = 12.sp) },
                    onClick = {
                        onScaleSelected(scale)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalTextApi::class)
@Composable
fun PowerGraph(
    data: List<Float>,
    maxVal: Float,
    samplingMode: SamplingMode,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        color = labelColor,
        fontWeight = FontWeight.Light
    )

    Canvas(modifier = modifier) {
        val labelWidth = 35.dp.toPx()
        val graphWidth = size.width - labelWidth
        val graphHeight = size.height - 24.dp.toPx() // Space for X-axis labels
        
        // Fixed max points for stable X-axis
        val maxPoints = 120 
        val spacing = graphWidth / (maxPoints - 1)
        
        // Draw Y-axis grid and labels
        val yTicks = 5
        for (i in 0..yTicks) {
            val yValue = maxVal * (i.toFloat() / yTicks)
            val yPos = graphHeight - (i.toFloat() / yTicks * graphHeight)
            
            drawLine(
                color = gridColor,
                start = Offset(labelWidth, yPos),
                end = Offset(size.width, yPos),
                strokeWidth = 1.dp.toPx()
            )
            
            val label = String.format(Locale.getDefault(), "%.0f W", yValue)
            drawText(
                textMeasurer = textMeasurer,
                text = label,
                style = labelStyle,
                topLeft = Offset(0f, yPos - 7.sp.toPx())
            )
        }

        // Draw X-axis time labels
        val timeLabelLeft = when(samplingMode) {
            SamplingMode.REALTIME -> "-2m"
            SamplingMode.NORMAL -> "-10m"
            SamplingMode.LOW -> "-2h"
        }
        
        // Left time label
        drawText(
            textMeasurer = textMeasurer,
            text = timeLabelLeft,
            style = labelStyle,
            topLeft = Offset(labelWidth, graphHeight + 4.dp.toPx())
        )
        
        // Middle time label (optional but good for clarity)
        val timeLabelMid = when(samplingMode) {
            SamplingMode.REALTIME -> "-1m"
            SamplingMode.NORMAL -> "-5m"
            SamplingMode.LOW -> "-1h"
        }
        drawText(
            textMeasurer = textMeasurer,
            text = timeLabelMid,
            style = labelStyle,
            topLeft = Offset(labelWidth + graphWidth / 2 - 10.dp.toPx(), graphHeight + 4.dp.toPx())
        )

        // Right time label
        drawText(
            textMeasurer = textMeasurer,
            text = "NOW",
            style = labelStyle.copy(fontWeight = FontWeight.Bold),
            topLeft = Offset(size.width - 28.dp.toPx(), graphHeight + 4.dp.toPx())
        )

        if (data.isEmpty()) return@Canvas

        // Draw the path
        val path = Path().apply {
            val startIndex = (maxPoints - data.size).coerceAtLeast(0)
            for (i in data.indices) {
                val x = (startIndex + i) * spacing + labelWidth
                val y = graphHeight - (data[i] / maxVal * graphHeight).coerceIn(0f, graphHeight)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = primaryColor,
            style = Stroke(width = 2.dp.toPx())
        )

        // Gradient fill
        val fillPath = Path().apply {
            val startIndex = (maxPoints - data.size).coerceAtLeast(0)
            moveTo((startIndex) * spacing + labelWidth, graphHeight)
            for (i in data.indices) {
                val x = (startIndex + i) * spacing + labelWidth
                val y = graphHeight - (data[i] / maxVal * graphHeight).coerceIn(0f, graphHeight)
                lineTo(x, y)
            }
            lineTo((startIndex + data.size - 1) * spacing + labelWidth, graphHeight)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = 0.2f), Color.Transparent),
                startY = 0f,
                endY = graphHeight
            )
        )
    }
}
