package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.RatesPreferencesStore
import com.example.data.repository.ExchangeRateRepository
import com.example.data.repository.RefreshOutcome
import com.example.domain.calc.CalculatorEngine
import com.example.domain.calc.CurrencyFormatter
import com.example.domain.model.ConversionDirection
import com.example.domain.model.MarketRatesSnapshot
import com.example.domain.model.RateKind
import com.example.domain.model.RateOrigin
import com.example.domain.model.RateQuote
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ConvertedRateCardModel(
    val kind: RateKind,
    val rateInVes: Double?,
    val convertedAmount: Double?,
    val currencySymbol: String,
    val origin: RateOrigin
)

data class CalculatorUiState(
    val inputExpression: String = "100",
    val isPreviewValue: Boolean = true,
    val evaluatedInput: Double = 100.0,
    val hasOperator: Boolean = false,
    val direction: ConversionDirection = ConversionDirection.VES_TO_FOREIGN,
    val snapshot: MarketRatesSnapshot = MarketRatesSnapshot(
        bcv = RateQuote(RateKind.BCV, null, RateOrigin.CACHED),
        binance = RateQuote(RateKind.BINANCE, null, RateOrigin.CACHED),
        euro = RateQuote(RateKind.EURO, null, RateOrigin.CACHED),
        average = RateQuote(RateKind.AVERAGE, null, RateOrigin.CACHED),
        includeEuroInAverage = true,
        lastSyncedEpochMillis = null
    ),
    val rateCards: List<ConvertedRateCardModel> = emptyList(),
    val isRefreshing: Boolean = false,
    val isOfflineNotice: Boolean = false,
    val isPartialNotice: Boolean = false,
    val isAdjustSheetOpen: Boolean = false
)

sealed interface CalculatorUiEvent {
    data object RatesUpdated : CalculatorUiEvent
    data object InvalidPaste : CalculatorUiEvent
    data class Copied(val formattedText: String) : CalculatorUiEvent
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ExchangeRateRepository(RatesPreferencesStore(application))

    private val inputExpressionFlow = MutableStateFlow("100")
    private val isPreviewFlow = MutableStateFlow(true)
    private val directionFlow = MutableStateFlow(ConversionDirection.VES_TO_FOREIGN)
    private val refreshingFlow = MutableStateFlow(false)
    private val offlineNoticeFlow = MutableStateFlow(false)
    private val partialNoticeFlow = MutableStateFlow(false)
    private val adjustSheetFlow = MutableStateFlow(false)

    private val _events = MutableSharedFlow<CalculatorUiEvent>()
    val events: SharedFlow<CalculatorUiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<CalculatorUiState> = combine(
        inputExpressionFlow,
        isPreviewFlow,
        directionFlow,
        repository.ratesSnapshotFlow,
        refreshingFlow,
        offlineNoticeFlow,
        partialNoticeFlow,
        adjustSheetFlow
    ) { values ->
        val expression = values[0] as String
        val isPreview = values[1] as Boolean
        val direction = values[2] as ConversionDirection
        val snapshot = values[3] as MarketRatesSnapshot
        val isRefreshing = values[4] as Boolean
        val isOffline = values[5] as Boolean
        val isPartial = values[6] as Boolean
        val isAdjustOpen = values[7] as Boolean

        val evaluated = CalculatorEngine.evaluate(expression)
        val cards = buildCards(evaluated, direction, snapshot)

        CalculatorUiState(
            inputExpression = expression,
            isPreviewValue = isPreview,
            evaluatedInput = evaluated,
            hasOperator = CalculatorEngine.hasActiveOperator(expression),
            direction = direction,
            snapshot = snapshot,
            rateCards = cards,
            isRefreshing = isRefreshing,
            isOfflineNotice = isOffline,
            isPartialNotice = isPartial,
            isAdjustSheetOpen = isAdjustOpen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalculatorUiState()
    )

    init {
        refreshRates(showFeedback = false)
    }

    fun refreshRates(showFeedback: Boolean = true) {
        if (refreshingFlow.value) return
        viewModelScope.launch {
            refreshingFlow.value = true
            when (repository.refreshRates()) {
                RefreshOutcome.Success -> {
                    offlineNoticeFlow.value = false
                    partialNoticeFlow.value = false
                    if (showFeedback) _events.emit(CalculatorUiEvent.RatesUpdated)
                }
                is RefreshOutcome.Partial -> {
                    offlineNoticeFlow.value = false
                    partialNoticeFlow.value = true
                    if (showFeedback) _events.emit(CalculatorUiEvent.RatesUpdated)
                }
                RefreshOutcome.OfflineFallback -> {
                    offlineNoticeFlow.value = true
                    partialNoticeFlow.value = false
                }
            }
            refreshingFlow.value = false
        }
    }

    fun onDigitTap(digit: String) {
        val updated = CalculatorEngine.appendDigit(
            current = inputExpressionFlow.value,
            digit = digit,
            isPreviewValue = isPreviewFlow.value
        )
        inputExpressionFlow.value = updated
        isPreviewFlow.value = false
    }

    fun onDecimalTap() {
        val updated = CalculatorEngine.appendDecimal(
            current = inputExpressionFlow.value,
            isPreviewValue = isPreviewFlow.value
        )
        inputExpressionFlow.value = updated
        isPreviewFlow.value = false
    }

    fun onOperatorTap(op: Char) {
        val updated = CalculatorEngine.appendOperator(
            current = inputExpressionFlow.value,
            op = op
        )
        inputExpressionFlow.value = updated
        isPreviewFlow.value = false
    }

    fun onEqualsTap() {
        val result = CalculatorEngine.evaluate(inputExpressionFlow.value)
        inputExpressionFlow.value = CalculatorEngine.formatPlainNumber(result)
        isPreviewFlow.value = false
    }

    fun onBackspaceTap() {
        inputExpressionFlow.value = CalculatorEngine.backspace(
            current = inputExpressionFlow.value,
            isPreviewValue = isPreviewFlow.value
        )
        isPreviewFlow.value = false
    }

    fun onClearTap() {
        inputExpressionFlow.value = "0"
        isPreviewFlow.value = false
    }

    fun onQuickPresetTap(preset: String) {
        inputExpressionFlow.value = preset
        isPreviewFlow.value = false
    }

    fun onSwapDirection() {
        val current = directionFlow.value
        directionFlow.value = if (current == ConversionDirection.VES_TO_FOREIGN) {
            if (isPreviewFlow.value) {
                inputExpressionFlow.value = "10"
            }
            ConversionDirection.FOREIGN_TO_VES
        } else {
            if (isPreviewFlow.value) {
                inputExpressionFlow.value = "100"
            }
            ConversionDirection.VES_TO_FOREIGN
        }
    }

    fun onPasteText(raw: String?) {
        val parsed = raw?.let { CurrencyFormatter.parsePastedAmount(it) }
        if (parsed != null) {
            inputExpressionFlow.value = CalculatorEngine.formatPlainNumber(parsed)
            isPreviewFlow.value = false
        } else {
            viewModelScope.launch {
                _events.emit(CalculatorUiEvent.InvalidPaste)
            }
        }
    }

    fun onCopyCardResult(card: ConvertedRateCardModel) {
        val amount = card.convertedAmount ?: return
        val formatted = CurrencyFormatter.formatAmount(amount, card.currencySymbol)
        viewModelScope.launch {
            _events.emit(CalculatorUiEvent.Copied(formatted))
        }
    }

    fun openAdjustSheet() {
        adjustSheetFlow.value = true
    }

    fun closeAdjustSheet() {
        adjustSheetFlow.value = false
    }

    fun saveManualAdjustments(
        bcvText: String,
        binanceText: String,
        euroText: String,
        includeEuroInAverage: Boolean
    ) {
        val bcv = CurrencyFormatter.parsePastedAmount(bcvText)?.takeIf { it > 0.0 }
        val binance = CurrencyFormatter.parsePastedAmount(binanceText)?.takeIf { it > 0.0 }
        val euro = CurrencyFormatter.parsePastedAmount(euroText)?.takeIf { it > 0.0 }
        viewModelScope.launch {
            repository.saveManualAdjustments(
                manualBcv = bcv,
                manualBinance = binance,
                manualEuro = euro,
                includeEuroInAverage = includeEuroInAverage
            )
            adjustSheetFlow.value = false
        }
    }

    fun resetToLiveRates() {
        viewModelScope.launch {
            repository.resetManualOverrides()
            adjustSheetFlow.value = false
            refreshRates(showFeedback = true)
        }
    }

    private fun buildCards(
        amount: Double,
        direction: ConversionDirection,
        snapshot: MarketRatesSnapshot
    ): List<ConvertedRateCardModel> {
        val quotes = listOf(snapshot.bcv, snapshot.binance, snapshot.euro, snapshot.average)
        return quotes.map { quote ->
            val rate = quote.rateInVes?.takeIf { it > 0.0 }
            val converted = if (rate != null) {
                when (direction) {
                    ConversionDirection.VES_TO_FOREIGN -> amount / rate
                    ConversionDirection.FOREIGN_TO_VES -> amount * rate
                }
            } else {
                null
            }
            val symbol = when (direction) {
                ConversionDirection.VES_TO_FOREIGN -> if (quote.kind == RateKind.EURO) "€" else "$"
                ConversionDirection.FOREIGN_TO_VES -> "Bs."
            }
            ConvertedRateCardModel(
                kind = quote.kind,
                rateInVes = rate,
                convertedAmount = converted,
                currencySymbol = symbol,
                origin = quote.origin
            )
        }
    }
}
