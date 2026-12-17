package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ratesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cambio_ve_rates_prefs"
)

data class StoredRatesState(
    val cachedBcv: Double? = null,
    val cachedBinance: Double? = null,
    val cachedEuro: Double? = null,
    val cachedBinanceIsFallback: Boolean = false,
    val manualBcv: Double? = null,
    val manualBinance: Double? = null,
    val manualEuro: Double? = null,
    val includeEuroInAverage: Boolean = true,
    val lastSyncedEpochMillis: Long? = null,
    val bcvUpdatedAt: String? = null,
    val euroUpdatedAt: String? = null
)

class RatesPreferencesStore(private val context: Context) {

    private object Keys {
        val CACHED_BCV = doublePreferencesKey("cached_bcv")
        val CACHED_BINANCE = doublePreferencesKey("cached_binance")
        val CACHED_EURO = doublePreferencesKey("cached_euro")
        val CACHED_BINANCE_FALLBACK = booleanPreferencesKey("cached_binance_fallback")
        val MANUAL_BCV = doublePreferencesKey("manual_bcv")
        val MANUAL_BINANCE = doublePreferencesKey("manual_binance")
        val MANUAL_EURO = doublePreferencesKey("manual_euro")
        val INCLUDE_EURO_IN_AVG = booleanPreferencesKey("include_euro_in_avg")
        val LAST_SYNCED_MS = longPreferencesKey("last_synced_ms")
        val BCV_UPDATED_AT = stringPreferencesKey("bcv_updated_at")
        val EURO_UPDATED_AT = stringPreferencesKey("euro_updated_at")
    }

    val storedRatesFlow: Flow<StoredRatesState> = context.ratesDataStore.data.map { prefs ->
        StoredRatesState(
            cachedBcv = prefs[Keys.CACHED_BCV],
            cachedBinance = prefs[Keys.CACHED_BINANCE],
            cachedEuro = prefs[Keys.CACHED_EURO],
            cachedBinanceIsFallback = prefs[Keys.CACHED_BINANCE_FALLBACK] ?: false,
            manualBcv = prefs[Keys.MANUAL_BCV],
            manualBinance = prefs[Keys.MANUAL_BINANCE],
            manualEuro = prefs[Keys.MANUAL_EURO],
            includeEuroInAverage = prefs[Keys.INCLUDE_EURO_IN_AVG] ?: true,
            lastSyncedEpochMillis = prefs[Keys.LAST_SYNCED_MS],
            bcvUpdatedAt = prefs[Keys.BCV_UPDATED_AT],
            euroUpdatedAt = prefs[Keys.EURO_UPDATED_AT]
        )
    }

    suspend fun saveFetchedRates(
        bcv: Double?,
        binance: Double?,
        euro: Double?,
        binanceIsFallback: Boolean,
        bcvUpdatedAt: String?,
        euroUpdatedAt: String?,
        syncedAtMillis: Long
    ) {
        context.ratesDataStore.edit { prefs ->
            bcv?.let { prefs[Keys.CACHED_BCV] = it }
            binance?.let { prefs[Keys.CACHED_BINANCE] = it }
            euro?.let { prefs[Keys.CACHED_EURO] = it }
            prefs[Keys.CACHED_BINANCE_FALLBACK] = binanceIsFallback
            bcvUpdatedAt?.let { prefs[Keys.BCV_UPDATED_AT] = it }
            euroUpdatedAt?.let { prefs[Keys.EURO_UPDATED_AT] = it }
            prefs[Keys.LAST_SYNCED_MS] = syncedAtMillis
        }
    }

    suspend fun saveManualOverrides(
        manualBcv: Double?,
        manualBinance: Double?,
        manualEuro: Double?,
        includeEuroInAverage: Boolean
    ) {
        context.ratesDataStore.edit { prefs ->
            if (manualBcv != null && manualBcv > 0.0) {
                prefs[Keys.MANUAL_BCV] = manualBcv
            } else {
                prefs.remove(Keys.MANUAL_BCV)
            }
            if (manualBinance != null && manualBinance > 0.0) {
                prefs[Keys.MANUAL_BINANCE] = manualBinance
            } else {
                prefs.remove(Keys.MANUAL_BINANCE)
            }
            if (manualEuro != null && manualEuro > 0.0) {
                prefs[Keys.MANUAL_EURO] = manualEuro
            } else {
                prefs.remove(Keys.MANUAL_EURO)
            }
            prefs[Keys.INCLUDE_EURO_IN_AVG] = includeEuroInAverage
        }
    }

    suspend fun clearManualOverrides() {
        context.ratesDataStore.edit { prefs ->
            prefs.remove(Keys.MANUAL_BCV)
            prefs.remove(Keys.MANUAL_BINANCE)
            prefs.remove(Keys.MANUAL_EURO)
        }
    }
}
