package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.TBillCalculator
import com.example.domain.TBillTenure
import com.example.ui.TBillUiState
import com.example.ui.components.TenureComparisonBarChart
import com.example.ui.theme.LocalTBillExtendedColors
import com.example.ui.theme.TabularNumberStyle
import kotlin.math.pow

@Composable
fun TenureLadderScreen(
    uiState: TBillUiState,
    isRewardedInterstitialReady: Boolean,
    onRequestUnlockLadder: () -> Unit,
    onDismissUnlockPrompt: () -> Unit,
    onConfirmWatchRewardedInterstitial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePrincipal = uiState.amountInput.toDoubleOrNull()?.takeIf { it >= 1000.0 } ?: 100_000.0
    val activeYield = uiState.yieldInput.toDoubleOrNull()?.takeIf { it > 0.0 && it <= 50.0 } ?: 5.19
    val comparisonResults = TBillCalculator.calculateAllTenures(
        principal = activePrincipal,
        yieldPercent = activeYield
    )
    val extendedColors = LocalTBillExtendedColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Side-by-Side Tenure Comparison Card
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = "All-Tenure Comparison",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${TBillCalculator.formatInr(activePrincipal)} @ ${TBillCalculator.formatPercent(activeYield)} p.a.",
                            style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TenureComparisonBarChart(
                    results = comparisonResults,
                    selectedTenure = uiState.selectedTenure
                )
            }
        }

        // 1-Year Rolling Reinvestment Ladder (Rewarded Interstitial Ad Feature)
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(
                width = 1.dp,
                color = if (uiState.isLadderUnlocked) {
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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.isLadderUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = if (uiState.isLadderUnlocked) MaterialTheme.colorScheme.secondary else extendedColors.goldAccent
                    )
                    Text(
                        text = "1-Year Rolling Reinvestment Ladder",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (uiState.isLadderUnlocked) {
                    val rate91 = (activeYield / 100.0) * (91.0 / 365.0)
                    val fourCycles91 = activePrincipal * (1.0 + rate91).pow(4)
                    val rate182 = (activeYield / 100.0) * (182.0 / 365.0)
                    val twoCycles182 = activePrincipal * (1.0 + rate182).pow(2)
                    val single364 = TBillCalculator.calculate(activePrincipal, TBillTenure.DAYS_364, activeYield).totalMaturity

                    Text(
                        text = "Projected value after ~1 year if proceeds are reinvested at the same ${TBillCalculator.formatPercent(activeYield)} yield:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LadderCycleRow(
                        title = "4× 91-Day Quarterly Roll",
                        subtitle = "Compounds every 91 days (364d total)",
                        maturity = TBillCalculator.formatInr(fourCycles91),
                        gain = "+${TBillCalculator.formatInr(fourCycles91 - activePrincipal)}"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LadderCycleRow(
                        title = "2× 182-Day Semi-Annual Roll",
                        subtitle = "Compounds every 182 days (364d total)",
                        maturity = TBillCalculator.formatInr(twoCycles182),
                        gain = "+${TBillCalculator.formatInr(twoCycles182 - activePrincipal)}"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    LadderCycleRow(
                        title = "1× 364-Day Single Hold",
                        subtitle = "Locked for full 364-day maturity",
                        maturity = TBillCalculator.formatInr(single364),
                        gain = "+${TBillCalculator.formatInr(single364 - activePrincipal)}"
                    )
                } else {
                    Text(
                        text = "Simulate quarterly 91-day and semi-annual 182-day T-Bill reinvestment compounding across a full 364-day year.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRequestUnlockLadder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("unlock_ladder_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isRewardedInterstitialReady) {
                                "Simulate 1-Year Rolling Ladder"
                            } else {
                                "Simulate Ladder (Preparing Ad…)"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }

    if (uiState.showRewardedInterstitialPrompt) {
        AlertDialog(
            onDismissRequest = onDismissUnlockPrompt,
            title = {
                Text(
                    text = "Unlock 1-Year Rolling Ladder",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Watch a short sponsored ad to unlock the 4× 91-Day and 2× 182-Day reinvestment simulator.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmWatchRewardedInterstitial,
                    modifier = Modifier.testTag("confirm_rewarded_interstitial_button")
                ) {
                    Text("Watch Ad")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissUnlockPrompt,
                    modifier = Modifier.testTag("dismiss_rewarded_interstitial_button")
                ) {
                    Text("No Thanks")
                }
            }
        )
    }
}

@Composable
private fun LadderCycleRow(
    title: String,
    subtitle: String,
    maturity: String,
    gain: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = maturity,
                style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = gain,
                style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
fun TBillGuideScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GuideInfoCard(
            icon = Icons.Rounded.AccountBalanceWallet,
            title = "What are Treasury Bills (T-Bills)?",
            body = "Treasury Bills are short-term sovereign money-market instruments issued in standard tenures of 91 days, 182 days, and 364 days. They are issued at a discount and redeemed at face value on maturity."
        )

        GuideInfoCard(
            icon = Icons.Rounded.Schedule,
            title = "ROI Formula Used",
            body = "Interest Earned = Principal × (Annualized Yield ÷ 100) × (Tenure Days ÷ 365). Total Maturity Value equals Principal plus Interest Earned."
        )

        GuideInfoCard(
            icon = Icons.Rounded.Info,
            title = "Standard Tenures",
            body = "• 91 Days: Ideal for short-term quarterly liquidity.\n• 182 Days: Half-year treasury horizon.\n• 364 Days: Full-year short-term sovereign yield lock."
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.footer_copyright),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "This calculator provides illustrative mathematical estimates and is not financial or investment advice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun GuideInfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
