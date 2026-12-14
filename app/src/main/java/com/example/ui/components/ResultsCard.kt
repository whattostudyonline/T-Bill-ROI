package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.TBillCalculationResult
import com.example.domain.TBillCalculator
import com.example.ui.theme.LocalTBillExtendedColors
import com.example.ui.theme.TabularNumberStyle

@Composable
fun ResultsSection(
    result: TBillCalculationResult?,
    isProInsightsUnlocked: Boolean,
    isRewardedAdReady: Boolean,
    onUnlockProInsightsClick: () -> Unit,
    onOpenLadderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (result == null) {
            EmptyResultsPlaceholderCard()
        }

        AnimatedVisibility(
            visible = result != null,
            enter = fadeIn() + expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = fadeOut() + shrinkVertically()
        ) {
            result?.let { calc ->
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("results_card"),
                        shape = MaterialTheme.shapes.large,
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.TrendingUp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = stringResource(R.string.results_heading),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${calc.tenure.label} Sovereign Bill Estimate",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        val shareText = buildString {
                                            appendLine("T-Bill ROI Estimate (${calc.tenure.label})")
                                            appendLine("Investment: ${TBillCalculator.formatInr(calc.principal)}")
                                            appendLine("Yield Rate: ${TBillCalculator.formatPercent(calc.yieldPercent)}")
                                            appendLine("Interest Earned: ${TBillCalculator.formatInr(calc.interestEarned, true)}")
                                            append("Total Maturity: ${TBillCalculator.formatInr(calc.totalMaturity)}")
                                        }
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(sendIntent, "Share T-Bill Summary")
                                        )
                                    },
                                    modifier = Modifier.testTag("share_summary_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share T-Bill calculation summary",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // Donut Breakdown Chart
                            MaturityDonutChart(result = calc)

                            // Exact t-bill.php result rows
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                ResultRowItem(
                                    label = stringResource(R.string.res_investment),
                                    value = TBillCalculator.formatInr(calc.principal)
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                ResultRowItem(
                                    label = stringResource(R.string.res_tenure),
                                    value = calc.tenure.label
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                ResultRowItem(
                                    label = stringResource(R.string.res_rate),
                                    value = TBillCalculator.formatPercent(calc.yieldPercent),
                                    valueColor = MaterialTheme.colorScheme.secondary
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                ResultRowItem(
                                    label = stringResource(R.string.res_interest),
                                    value = TBillCalculator.formatInr(calc.interestEarned, includeDecimals = false),
                                    subValue = TBillCalculator.formatInr(calc.interestEarned, includeDecimals = true),
                                    valueColor = MaterialTheme.colorScheme.secondary
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Highlighted Maturity Value
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.res_total),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = TBillCalculator.formatInr(calc.totalMaturity),
                                            style = MaterialTheme.typography.headlineSmall.merge(TabularNumberStyle),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Pro Insights Card (Rewarded Ad Integration)
                    ProInsightsCard(
                        result = calc,
                        isUnlocked = isProInsightsUnlocked,
                        isRewardedAdReady = isRewardedAdReady,
                        onUnlockClick = onUnlockProInsightsClick,
                        onOpenLadderClick = onOpenLadderClick
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultRowItem(
    label: String,
    value: String,
    subValue: String? = null,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.merge(TabularNumberStyle),
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            if (subValue != null && subValue != value) {
                Text(
                    text = "Exact: $subValue",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyResultsPlaceholderCard() {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Insights,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column {
                Text(
                    text = "Ready to compute T-Bill ROI",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tap Calculate to view your interest earned, maturity value, and principal-to-yield chart.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProInsightsCard(
    result: TBillCalculationResult,
    isUnlocked: Boolean,
    isRewardedAdReady: Boolean,
    onUnlockClick: () -> Unit,
    onOpenLadderClick: () -> Unit
) {
    val extendedColors = LocalTBillExtendedColors.current

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUnlocked) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
            } else {
                extendedColors.goldAccent.copy(alpha = 0.5f)
            }
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (isUnlocked) MaterialTheme.colorScheme.secondary else extendedColors.goldAccent
                )
                Text(
                    text = if (isUnlocked) "Pro T-Bill Yield Insights" else "Unlock Pro Yield Metrics",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (isUnlocked) {
                ResultRowItem(
                    label = "Implied Issue Price (per ₹100)",
                    value = "₹${String.format(java.util.Locale.US, "%.2f", result.impliedDiscountPricePer100)}"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ResultRowItem(
                    label = "Compounded Annual Yield",
                    value = TBillCalculator.formatPercent(result.annualizedCompoundYield),
                    valueColor = MaterialTheme.colorScheme.secondary
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ResultRowItem(
                    label = "Daily Interest Accrual",
                    value = TBillCalculator.formatInr(result.dailyInterest, includeDecimals = true) + "/day"
                )

                Button(
                    onClick = onOpenLadderClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Text(
                        text = "Compare All Tenures in Ladder",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Text(
                    text = "Watch a short video ad to unlock discounted issue price per ₹100 face value, annualized compound yield, and daily interest accrual.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onUnlockClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("unlock_pro_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRewardedAdReady) {
                            "Watch Ad to Unlock Insights"
                        } else {
                            "Unlock Insights (Loading Ad…)"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
