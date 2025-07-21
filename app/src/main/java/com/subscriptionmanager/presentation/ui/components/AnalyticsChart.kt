package com.subscriptionmanager.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.subscriptionmanager.presentation.ui.theme.ChartColors
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Data class for chart data points
 */
data class ChartDataPoint(
    val label: String,
    val value: Double,
    val color: Color = ChartColors.first()
)

/**
 * A simple line chart component for analytics
 */
@Composable
fun LineChart(
    dataPoints: List<ChartDataPoint>,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            if (dataPoints.isNotEmpty()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    drawLineChart(dataPoints, size)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No data available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

/**
 * A simple pie chart component for category breakdown
 */
@Composable
fun PieChart(
    dataPoints: List<ChartDataPoint>,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            if (dataPoints.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Pie chart
                    Canvas(
                        modifier = Modifier.size(150.dp)
                    ) {
                        drawPieChart(dataPoints, size)
                    }
                    
                    // Legend
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        dataPoints.forEach { dataPoint ->
                            PieChartLegendItem(
                                color = dataPoint.color,
                                label = dataPoint.label,
                                value = String.format("$%.2f", dataPoint.value)
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No data available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PieChartLegendItem(
    color: Color,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

private fun DrawScope.drawLineChart(dataPoints: List<ChartDataPoint>, canvasSize: Size) {
    if (dataPoints.isEmpty()) return
    
    val maxValue = dataPoints.maxOfOrNull { it.value } ?: 0.0
    val minValue = dataPoints.minOfOrNull { it.value } ?: 0.0
    val valueRange = maxValue - minValue
    
    if (valueRange == 0.0) return
    
    val stepX = canvasSize.width / (dataPoints.size - 1).coerceAtLeast(1)
    val points = dataPoints.mapIndexed { index, dataPoint ->
        val x = index * stepX
        val y = canvasSize.height - ((dataPoint.value - minValue) / valueRange * canvasSize.height).toFloat()
        Offset(x, y)
    }
    
    // Draw line
    for (i in 0 until points.size - 1) {
        drawLine(
            color = ChartColors[0],
            start = points[i],
            end = points[i + 1],
            strokeWidth = 3.dp.toPx()
        )
    }
    
    // Draw points
    points.forEach { point ->
        drawCircle(
            color = ChartColors[0],
            radius = 4.dp.toPx(),
            center = point
        )
    }
}

private fun DrawScope.drawPieChart(dataPoints: List<ChartDataPoint>, canvasSize: Size) {
    val total = dataPoints.sumOf { it.value }
    if (total == 0.0) return
    
    val center = Offset(canvasSize.width / 2, canvasSize.height / 2)
    val radius = minOf(canvasSize.width, canvasSize.height) / 2 * 0.8f
    
    var startAngle = -90f
    
    dataPoints.forEachIndexed { _, dataPoint ->
        val sweepAngle = (dataPoint.value / total * 360).toFloat()
        
        drawArc(
            color = dataPoint.color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2)
        )
        
        startAngle += sweepAngle
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsChartPreview() {
    SubscriptionManagerTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LineChart(
                    title = "Monthly Spending Trend",
                    dataPoints = listOf(
                        ChartDataPoint("Jan", 120.0),
                        ChartDataPoint("Feb", 135.0),
                        ChartDataPoint("Mar", 110.0),
                        ChartDataPoint("Apr", 145.0),
                        ChartDataPoint("May", 130.0)
                    )
                )
                
                PieChart(
                    title = "Spending by Category",
                    dataPoints = listOf(
                        ChartDataPoint("Entertainment", 45.0, ChartColors[0]),
                        ChartDataPoint("Productivity", 25.0, ChartColors[1]),
                        ChartDataPoint("Music", 15.0, ChartColors[2]),
                        ChartDataPoint("Cloud Storage", 10.0, ChartColors[3]),
                        ChartDataPoint("Other", 5.0, ChartColors[4])
                    )
                )
            }
        }
    }
}