package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ads.AdMobManager
import com.example.ads.BannerAdBar
import com.example.ui.components.CalculatorCard
import com.example.ui.components.ResultsSection
import com.example.ui.screens.TBillGuideScreen
import com.example.ui.screens.TenureLadderScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TBillApp(
    viewModel: TBillViewModel,
    isDarkTheme: Boolean
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isRewardedReady by AdMobManager.isRewardedReady.collectAsStateWithLifecycle()
    val isRewardedInterstitialReady by AdMobManager.isRewardedInterstitialReady.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        uiState.statusBannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = uiState.currentDestination != AppDestination.CALCULATOR) {
        viewModel.selectDestination(AppDestination.CALCULATOR)
    }

    val onCalculateAction = {
        val valid = viewModel.calculate()
        if (valid && viewModel.shouldShowInterstitialAfterCalculate() && activity != null) {
            AdMobManager.showInterstitialIfReady(activity)
        }
    }

    val onUnlockProInsightsAction = {
        if (activity != null) {
            AdMobManager.showRewardedAd(
                activity = activity,
                onRewardEarned = { viewModel.unlockProInsights() },
                onUnavailable = {
                    viewModel.showStatusMessage("Ad is still loading. Please try again in a moment.")
                }
            )
        }
    }

    val onConfirmRewardedInterstitialAction = {
        viewModel.dismissLadderUnlockPrompt()
        if (activity != null) {
            AdMobManager.showRewardedInterstitialAd(
                activity = activity,
                onRewardEarned = { viewModel.unlockLadderProjection() },
                onUnavailable = {
                    viewModel.showStatusMessage("Ad is still loading. Please try again shortly.")
                }
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• MoneyBank",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleTheme(isDarkTheme) },
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.cd_theme_toggle)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    BannerAdBar(
                        modifier = if (isExpandedScreen) {
                            Modifier.navigationBarsPadding()
                        } else {
                            Modifier
                        }
                    )
                    if (!isExpandedScreen) {
                        TBillBottomNavBar(
                            currentDestination = uiState.currentDestination,
                            onSelect = viewModel::selectDestination
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedScreen) {
                    TBillNavRail(
                        currentDestination = uiState.currentDestination,
                        onSelect = viewModel::selectDestination
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val scrollState = rememberScrollState()
                    val contentMaxWidth = if (isExpandedScreen) 1080.dp else 600.dp

                    Column(
                        modifier = Modifier
                            .widthIn(max = contentMaxWidth)
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (uiState.currentDestination) {
                            AppDestination.CALCULATOR -> {
                                if (isExpandedScreen) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        CalculatorCard(
                                            uiState = uiState,
                                            onAmountChange = viewModel::onAmountChange,
                                            onQuickAmountSelected = viewModel::onQuickAmountSelected,
                                            onTenureSelected = viewModel::onTenureSelected,
                                            onYieldChange = viewModel::onYieldChange,
                                            onYieldSliderChange = viewModel::onYieldSliderChange,
                                            onReset = viewModel::reset,
                                            onCalculate = onCalculateAction,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ResultsSection(
                                            result = uiState.result,
                                            isProInsightsUnlocked = uiState.isProInsightsUnlocked,
                                            isRewardedAdReady = isRewardedReady,
                                            onUnlockProInsightsClick = onUnlockProInsightsAction,
                                            onOpenLadderClick = {
                                                viewModel.selectDestination(AppDestination.LADDER)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    CalculatorCard(
                                        uiState = uiState,
                                        onAmountChange = viewModel::onAmountChange,
                                        onQuickAmountSelected = viewModel::onQuickAmountSelected,
                                        onTenureSelected = viewModel::onTenureSelected,
                                        onYieldChange = viewModel::onYieldChange,
                                        onYieldSliderChange = viewModel::onYieldSliderChange,
                                        onReset = viewModel::reset,
                                        onCalculate = onCalculateAction
                                    )
                                    ResultsSection(
                                        result = uiState.result,
                                        isProInsightsUnlocked = uiState.isProInsightsUnlocked,
                                        isRewardedAdReady = isRewardedReady,
                                        onUnlockProInsightsClick = onUnlockProInsightsAction,
                                        onOpenLadderClick = {
                                            viewModel.selectDestination(AppDestination.LADDER)
                                        }
                                    )
                                }
                            }

                            AppDestination.LADDER -> {
                                TenureLadderScreen(
                                    uiState = uiState,
                                    isRewardedInterstitialReady = isRewardedInterstitialReady,
                                    onRequestUnlockLadder = viewModel::requestLadderUnlockPrompt,
                                    onDismissUnlockPrompt = viewModel::dismissLadderUnlockPrompt,
                                    onConfirmWatchRewardedInterstitial = onConfirmRewardedInterstitialAction
                                )
                            }

                            AppDestination.GUIDE -> {
                                TBillGuideScreen()
                            }
                        }

                        // Footer text matching t-bill.php
                        Text(
                            text = stringResource(R.string.footer_copyright),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 4.dp, bottom = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TBillBottomNavBar(
    currentDestination: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        AppDestination.entries.forEach { dest ->
            val selected = currentDestination == dest
            val labelRes = when (dest) {
                AppDestination.CALCULATOR -> R.string.tab_calculator
                AppDestination.LADDER -> R.string.tab_ladder
                AppDestination.GUIDE -> R.string.tab_guide
            }
            val icon = when (dest) {
                AppDestination.CALCULATOR -> if (selected) Icons.Rounded.Calculate else Icons.Outlined.Calculate
                AppDestination.LADDER -> if (selected) Icons.Rounded.AutoGraph else Icons.Outlined.AutoGraph
                AppDestination.GUIDE -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(dest) },
                icon = { Icon(imageVector = icon, contentDescription = null) },
                label = { Text(text = stringResource(labelRes)) },
                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun TBillNavRail(
    currentDestination: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Spacer(modifier = Modifier.weight(0.1f))
        AppDestination.entries.forEach { dest ->
            val selected = currentDestination == dest
            val labelRes = when (dest) {
                AppDestination.CALCULATOR -> R.string.tab_calculator
                AppDestination.LADDER -> R.string.tab_ladder
                AppDestination.GUIDE -> R.string.tab_guide
            }
            val icon = when (dest) {
                AppDestination.CALCULATOR -> if (selected) Icons.Rounded.Calculate else Icons.Outlined.Calculate
                AppDestination.LADDER -> if (selected) Icons.Rounded.AutoGraph else Icons.Outlined.AutoGraph
                AppDestination.GUIDE -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(dest) },
                icon = { Icon(imageVector = icon, contentDescription = null) },
                label = { Text(text = stringResource(labelRes)) },
                modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
