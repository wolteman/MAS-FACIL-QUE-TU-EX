package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class DolarApiQuoteDto(
    val fuente: String? = null,
    val nombre: String? = null,
    val compra: Double? = null,
    val venta: Double? = null,
    val promedio: Double? = null,
    val fechaActualizacion: String? = null
)

@JsonClass(generateAdapter = true)
data class BinanceP2pRequest(
    val asset: String = "USDT",
    val fiat: String = "VES",
    val merchantCheck: Boolean = false,
    val page: Int = 1,
    val payTypes: List<String> = emptyList(),
    val publisherType: String? = null,
    val rows: Int = 10,
    val tradeType: String = "BUY"
)

@JsonClass(generateAdapter = true)
data class BinanceP2pResponse(
    val code: String? = null,
    val data: List<BinanceP2pItem>? = null,
    val success: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class BinanceP2pItem(
    val adv: BinanceAdvDto? = null
)

@JsonClass(generateAdapter = true)
data class BinanceAdvDto(
    val price: String? = null,
    val tradeType: String? = null
)

interface DolarApiService {
    @GET("v1/dolares")
    suspend fun getDollars(): List<DolarApiQuoteDto>

    @GET("v1/euros")
    suspend fun getEuros(): List<DolarApiQuoteDto>
}

interface BinanceP2pService {
    @Headers(
        "Accept: */*",
        "Content-Type: application/json",
        "User-Agent: Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36"
    )
    @POST("bapi/c2c/v2/friendly/c2c/adv/search")
    suspend fun searchAds(@Body request: BinanceP2pRequest): BinanceP2pResponse
}

object NetworkClientFactory {
    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    val dolarApiService: DolarApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://ve.dolarapi.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(DolarApiService::class.java)
    }

    val binanceP2pService: BinanceP2pService by lazy {
        Retrofit.Builder()
            .baseUrl("https://p2p.binance.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(BinanceP2pService::class.java)
    }
}
