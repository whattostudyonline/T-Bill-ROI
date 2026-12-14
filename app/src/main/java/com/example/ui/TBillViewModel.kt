package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UserPreferencesRepository
import com.example.domain.TBillCalculationResult
import com.example.domain.TBillCalculator
import com.example.domain.TBillTenure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination {
    CALCULATOR,
    LADDER,
    GUIDE
}

data class TBillUiState(
    val amountInput: String = "100000",
    val selectedTenure: TBillTenure = TBillTenure.DAYS_91,
    val yieldInput: String = "5.19",
    val amountError: String? = null,
    val yieldError: String? = null,
    val result: TBillCalculationResult? = null,
    val allTenureResults: List<TBillCalculationResult> = emptyList(),
    val calculationCount: Int = 0,
    val isProInsightsUnlocked: Boolean = false,
    val isLadderUnlocked: Boolean = false,
    val showRewardedInterstitialPrompt: Boolean = false,
    val statusBannerMessage: String? = null,
    val currentDestination: AppDestination = AppDestination.CALCULATOR
)

class TBillViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesRepository = UserPreferencesRepository(application)

    val darkThemeOverride: StateFlow<Boolean?> = preferencesRepository.darkThemeOverride
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _uiState = MutableStateFlow(TBillUiState())
    val uiState: StateFlow<TBillUiState> = _uiState.asStateFlow()

    fun toggleTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkThemeOverride(!currentlyDark)
        }
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun onAmountChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        // Allow at most one decimal point
        val dotCount = filtered.count { it == '.' }
        val sanitized = if (dotCount > 1) _uiState.value.amountInput else filtered
        _uiState.update {
            it.copy(
                amountInput = sanitized,
                amountError = null
            )
        }
    }

    fun onQuickAmountSelected(amount: Long) {
        _uiState.update {
            it.copy(
                amountInput = amount.toString(),
                amountError = null
            )
        }
    }

    fun onTenureSelected(tenure: TBillTenure) {
        _uiState.update { state ->
            val updatedResult = state.result?.let {
                TBillCalculator.calculate(
                    principal = it.principal,
                    tenure = tenure,
                    yieldPercent = it.yieldPercent
                )
            }
            state.copy(
                selectedTenure = tenure,
                result = updatedResult
            )
        }
    }

    fun onYieldChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        val dotCount = filtered.count { it == '.' }
        val sanitized = if (dotCount > 1) _uiState.value.yieldInput else filtered
        _uiState.update {
            it.copy(
                yieldInput = sanitized,
                yieldError = null
            )
        }
    }

    fun onYieldSliderChange(sliderValue: Float) {
        val rounded = String.format(java.util.Locale.US, "%.2f", sliderValue)
        _uiState.update {
            it.copy(
                yieldInput = rounded,
                yieldError = null
            )
        }
    }

    fun calculate(): Boolean {
        val state = _uiState.value
        val amount = state.amountInput.toDoubleOrNull()
        val yieldRate = state.yieldInput.toDoubleOrNull()

        val amountErr = when {
            amount == null || amount.isNaN() -> "Enter an investment amount"
            amount < 1000.0 -> "Minimum investment is ₹1,000"
            else -> null
        }

        val yieldErr = when {
            yieldRate == null || yieldRate.isNaN() -> "Enter a valid T-Bill yield %"
            yieldRate <= 0.0 || yieldRate > 50.0 -> "Yield must be between 0.01% and 50%"
            else -> null
        }

        if (amountErr != null || yieldErr != null) {
            _uiState.update {
                it.copy(
                    amountError = amountErr,
                    yieldError = yieldErr
                )
            }
            return false
        }

        val principal = amount!!
        val rate = yieldRate!!
        val calculated = TBillCalculator.calculate(
            principal = principal,
            tenure = state.selectedTenure,
            yieldPercent = rate
        )
        val allTenures = TBillCalculator.calculateAllTenures(
            principal = principal,
            yieldPercent = rate
        )

        _uiState.update {
            it.copy(
                amountError = null,
                yieldError = null,
                result = calculated,
                allTenureResults = allTenures,
                calculationCount = it.calculationCount + 1
            )
        }
        return true
    }

    fun shouldShowInterstitialAfterCalculate(): Boolean {
        val count = _uiState.value.calculationCount
        return count > 0 && count % 2 == 0
    }

    fun reset() {
        _uiState.update {
            it.copy(
                amountInput = "",
                selectedTenure = TBillTenure.DAYS_91,
                yieldInput = "",
                amountError = null,
                yieldError = null,
                result = null,
                allTenureResults = emptyList()
            )
        }
    }

    fun unlockProInsights() {
        _uiState.update {
            it.copy(
                isProInsightsUnlocked = true,
                statusBannerMessage = "Pro T-Bill Yield Insights unlocked!"
            )
        }
    }

    fun requestLadderUnlockPrompt() {
        _uiState.update { it.copy(showRewardedInterstitialPrompt = true) }
    }

    fun dismissLadderUnlockPrompt() {
        _uiState.update { it.copy(showRewardedInterstitialPrompt = false) }
    }

    fun unlockLadderProjection() {
        _uiState.update {
            it.copy(
                isLadderUnlocked = true,
                showRewardedInterstitialPrompt = false,
                statusBannerMessage = "Multi-Tenure Rolling Ladder unlocked!"
            )
        }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusBannerMessage = message) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }
}
