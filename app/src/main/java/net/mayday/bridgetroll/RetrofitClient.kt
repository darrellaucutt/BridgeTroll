package net.mayday.bridgetroll

import kotlinx.serialization.json.Json
import net.mayday.bridgetroll.data.SeattleBridgeApiService
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://data.seattle.gov/"

    private val json = Json {
        ignoreUnknownKeys = true // Ignores unneeded fields from the Seattle API
    }

    val apiService: SeattleBridgeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(SeattleBridgeApiService::class.java)
    }
}