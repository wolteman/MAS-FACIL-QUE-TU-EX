package com.example.domain.model

enum class RateKind {
    BCV,
    BINANCE,
    EURO,
    AVERAGE
}

enum class RateOrigin {
    LIVE,
    FALLBACK,
    CACHED,
    MANUAL
}

enum class ConversionDirection {
    VES_TO_FOREIGN,
    FOREIGN_TO_VES
}

data class RateQuote(
    val kind: RateKind,
    val rateInVes: Double?,
    val origin: RateOrigin,
    val updatedAtIso: String? = null
)

data class MarketRatesSnapshot(
    val bcv: RateQuote,
    val binance: RateQuote,
    val euro: RateQuote,
    val average: RateQuote,
    val includeEuroInAverage: Boolean,
    val lastSyncedEpochMillis: Long?
)
