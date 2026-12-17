package com.example.data.repository

import com.example.data.local.RatesPreferencesStore
import com.example.data.local.StoredRatesState
import com.example.data.remote.BinanceP2pRequest
import com.example.data.remote.BinanceP2pService
import com.example.data.remote.DolarApiQuoteDto
import com.example.data.remote.DolarApiService
import com.example.data.remote.NetworkClientFactory
import com.example.domain.model.MarketRatesSnapshot
import com.example.domain.model.RateKind
import com.example.domain.model.RateOrigin
import com.example.domain.model.RateQuote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

sealed interface RefreshOutcome {
    data object Success : RefreshOutcome
    data class Partial(val missingSources: List<RateKind>) : RefreshOutcome
    data object OfflineFallback : RefreshOutcome
}

class ExchangeRateRepository(
    private val store: RatesPreferencesStore,
    private val dolarApi: DolarApiService = NetworkClientFactory.dolarApiService,
    private val binanceApi: BinanceP2pService = NetworkClientFactory.binanceP2pService
) {
    private val liveSessionFlag = MutableStateFlow(false)

    val ratesSnapshotFlow: Flow<MarketRatesSnapshot> = combine(
        store.storedRatesFlow,
        liveSessionFlag
    ) { stored, hasLiveSession ->
        buildSnapshot(stored, hasLiveSession)
    }

    suspend fun refreshRates(): RefreshOutcome = withContext(Dispatchers.IO) {
        coroutineScope {
            val dollarsDeferred = async { runCatching { dolarApi.getDollars() }.getOrNull() }
            val eurosDeferred = async { runCatching { dolarApi.getEuros() }.getOrNull() }
            val binanceBuyDeferred = async {
                runCatching {
                    binanceApi.searchAds(
                        BinanceP2pRequest(
                            asset = "USDT",
                            fiat = "VES",
                            rows = 10,
                            tradeType = "BUY"
                        )
                    )
                }.getOrNull()
            }
            val binanceSellDeferred = async {
                runCatching {
                    binanceApi.searchAds(
                        BinanceP2pRequest(
                            asset = "USDT",
                            fiat = "VES",
                            rows = 10,
                            tradeType = "SELL"
                        )
                    )
                }.getOrNull()
            }

            val dollars = dollarsDeferred.await().orEmpty()
            val euros = eurosDeferred.await().orEmpty()
            val buyPrices = extractValidPrices(binanceBuyDeferred.await()?.data?.mapNotNull { it.adv?.price })
            val sellPrices = extractValidPrices(binanceSellDeferred.await()?.data?.mapNotNull { it.adv?.price })

            val bcvQuote = findQuote(dollars, "oficial")
            val paraleloQuote = findQuote(dollars, "paralelo")
            val euroQuote = findQuote(euros, "oficial")

            val bcvRate = bcvQuote?.promedio?.takeIf { it > 0.0 }
            val euroRate = euroQuote?.promedio?.takeIf { it > 0.0 }

            val binanceMedian = computeBinanceMedian(buyPrices, sellPrices)
            val paraleloRate = paraleloQuote?.promedio?.takeIf { it > 0.0 }

            val finalBinanceRate = binanceMedian ?: paraleloRate
            val binanceIsFallback = binanceMedian == null && paraleloRate != null

            if (bcvRate == null && finalBinanceRate == null && euroRate == null) {
                return@coroutineScope RefreshOutcome.OfflineFallback
            }

            store.saveFetchedRates(
                bcv = bcvRate,
                binance = finalBinanceRate,
                euro = euroRate,
                binanceIsFallback = binanceIsFallback,
                bcvUpdatedAt = bcvQuote?.fechaActualizacion,
                euroUpdatedAt = euroQuote?.fechaActualizacion,
                syncedAtMillis = System.currentTimeMillis()
            )
            liveSessionFlag.value = true

            val missing = buildList {
                if (bcvRate == null) add(RateKind.BCV)
                if (finalBinanceRate == null) add(RateKind.BINANCE)
                if (euroRate == null) add(RateKind.EURO)
            }

            if (missing.isEmpty() && !binanceIsFallback) {
                RefreshOutcome.Success
            } else {
                RefreshOutcome.Partial(missing)
            }
        }
    }

    suspend fun saveManualAdjustments(
        manualBcv: Double?,
        manualBinance: Double?,
        manualEuro: Double?,
        includeEuroInAverage: Boolean
    ) {
        store.saveManualOverrides(
            manualBcv = manualBcv,
            manualBinance = manualBinance,
            manualEuro = manualEuro,
            includeEuroInAverage = includeEuroInAverage
        )
    }

    suspend fun resetManualOverrides() {
        store.clearManualOverrides()
    }

    private fun buildSnapshot(
        stored: StoredRatesState,
        hasLiveSession: Boolean
    ): MarketRatesSnapshot {
        val defaultOrigin = if (hasLiveSession) RateOrigin.LIVE else RateOrigin.CACHED

        val bcv = if (stored.manualBcv != null && stored.manualBcv > 0.0) {
            RateQuote(RateKind.BCV, stored.manualBcv, RateOrigin.MANUAL, stored.bcvUpdatedAt)
        } else {
            RateQuote(RateKind.BCV, stored.cachedBcv, defaultOrigin, stored.bcvUpdatedAt)
        }

        val binance = if (stored.manualBinance != null && stored.manualBinance > 0.0) {
            RateQuote(RateKind.BINANCE, stored.manualBinance, RateOrigin.MANUAL)
        } else {
            val origin = when {
                stored.cachedBinance == null -> RateOrigin.CACHED
                stored.cachedBinanceIsFallback -> RateOrigin.FALLBACK
                else -> defaultOrigin
            }
            RateQuote(RateKind.BINANCE, stored.cachedBinance, origin)
        }

        val euro = if (stored.manualEuro != null && stored.manualEuro > 0.0) {
            RateQuote(RateKind.EURO, stored.manualEuro, RateOrigin.MANUAL, stored.euroUpdatedAt)
        } else {
            RateQuote(RateKind.EURO, stored.cachedEuro, defaultOrigin, stored.euroUpdatedAt)
        }

        val activeRatesForAverage = buildList {
            bcv.rateInVes?.takeIf { it > 0.0 }?.let { add(it) }
            binance.rateInVes?.takeIf { it > 0.0 }?.let { add(it) }
            if (stored.includeEuroInAverage) {
                euro.rateInVes?.takeIf { it > 0.0 }?.let { add(it) }
            }
        }
        val avgValue = if (activeRatesForAverage.isNotEmpty()) {
            activeRatesForAverage.average()
        } else {
            null
        }
        val avgOrigin = when {
            listOfNotNull(
                bcv.takeIf { it.rateInVes != null },
                binance.takeIf { it.rateInVes != null },
                euro.takeIf { stored.includeEuroInAverage && it.rateInVes != null }
            ).any { it.origin == RateOrigin.MANUAL } -> RateOrigin.MANUAL
            hasLiveSession -> RateOrigin.LIVE
            else -> RateOrigin.CACHED
        }

        return MarketRatesSnapshot(
            bcv = bcv,
            binance = binance,
            euro = euro,
            average = RateQuote(RateKind.AVERAGE, avgValue, avgOrigin),
            includeEuroInAverage = stored.includeEuroInAverage,
            lastSyncedEpochMillis = stored.lastSyncedEpochMillis
        )
    }

    private fun findQuote(quotes: List<DolarApiQuoteDto>, fuenteKey: String): DolarApiQuoteDto? {
        return quotes.firstOrNull {
            it.fuente.equals(fuenteKey, ignoreCase = true) ||
                it.nombre.equals(fuenteKey, ignoreCase = true)
        }
    }

    companion object {
        fun extractValidPrices(rawPrices: List<String>?): List<Double> {
            return rawPrices.orEmpty()
                .mapNotNull { it.toDoubleOrNull() }
                .filter { it > 0.0 }
        }

        fun computeBinanceMedian(buyPrices: List<Double>, sellPrices: List<Double>): Double? {
            val buyMedian = medianOf(buyPrices.drop(1).ifEmpty { buyPrices })
            val sellMedian = medianOf(sellPrices.drop(1).ifEmpty { sellPrices })
            return when {
                buyMedian != null && sellMedian != null -> (buyMedian + sellMedian) / 2.0
                buyMedian != null -> buyMedian
                sellMedian != null -> sellMedian
                else -> null
            }
        }

        private fun medianOf(values: List<Double>): Double? {
            if (values.isEmpty()) return null
            val sorted = values.sorted()
            val mid = sorted.size / 2
            return if (sorted.size % 2 == 0) {
                (sorted[mid - 1] + sorted[mid]) / 2.0
            } else {
                sorted[mid]
            }
        }
    }
}
