package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.TBillCalculationResult
import com.example.domain.TBillCalculator
import com.example.domain.TBillTenure
import com.example.ui.theme.LocalTBillExtendedColors
import com.example.ui.theme.TabularNumberStyle

@Composable
fun MaturityDonutChart(
    result: TBillCalculationResult,
    modifier: Modifier = Modifier
) {
    val extendedColors = LocalTBillExtendedColors.current
    val total = result.totalMaturity.coerceAtLeast(1.0)
    val rawInterestFraction = (result.interestEarned / total).toFloat().coerceIn(0.01f, 0.99f)

    val animatedInterestFraction by animateFloatAsState(
        targetValue = rawInterestFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "interest_arc"
    )

    val principalColor = extendedColors.chartPrincipal
    val interestColor = extendedColors.chartInterest
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(104.dp)) {
                val strokeWidth = 14.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                val interestSweep = (360f * animatedInterestFraction).coerceAtLeast(10f)
                val principalSweep = (360f - interestSweep - 6f).coerceAtLeast(0f)

                drawArc(
                    color = principalColor,
                    startAngle = -90f,
                    sweepAngle = principalSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                drawArc(
                    color = interestColor,
                    startAngle = -90f + principalSweep + 3f,
                    sweepAngle = interestSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "+${TBillCalculator.formatPercent(result.effectivePeriodReturnPercent)}",
                    style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle),
                    fontWeight = FontWeight.Bold,
                    color = interestColor
                )
                Text(
                    text = result.tenure.shortLabel + " ROI",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ChartLegendItem(
                color = principalColor,
                label = "Principal Invested",
                value = TBillCalculator.formatInr(result.principal)
            )
            ChartLegendItem(
                color = interestColor,
                label = "Interest Earned",
                value = TBillCalculator.formatInr(result.interestEarned, includeDecimals = true)
            )
        }
    }
}

@Composable
private fun ChartLegendItem(
    color: androidx.compose.ui.graphics.Color,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun TenureComparisonBarChart(
    results: List<TBillCalculationResult>,
    selectedTenure: TBillTenure,
    modifier: Modifier = Modifier
) {
    val maxInterest = results.maxOfOrNull { it.interestEarned }?.coerceAtLeast(1.0) ?: 1.0
    val extendedColors = LocalTBillExtendedColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        results.forEach { item ->
            val targetFraction = (item.interestEarned / maxInterest).toFloat().coerceIn(0.05f, 1f)
            val animatedFraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "bar_${item.tenure.days}"
            )
            val isHighlighted = item.tenure == selectedTenure
            val barColor = if (isHighlighted) {
                extendedColors.chartInterest
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.tenure.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isHighlighted) {
                            Text(
                                text = "Selected",
                                style = MaterialTheme.typography.labelSmall,
                                color = extendedColors.chartInterest,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(extendedColors.chartInterest.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "+${TBillCalculator.formatInr(item.interestEarned, includeDecimals = true)}",
                        style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle),
                        fontWeight = FontWeight.Bold,
                        color = if (isHighlighted) extendedColors.chartInterest else MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .height(12.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(barColor)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Maturity: ${TBillCalculator.formatInr(item.totalMaturity)}",
                        style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Period ROI: ${TBillCalculator.formatPercent(item.effectivePeriodReturnPercent)}",
                        style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(1.dp))
    }
}
