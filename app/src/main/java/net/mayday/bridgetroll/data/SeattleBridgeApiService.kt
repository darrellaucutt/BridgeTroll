package net.mayday.bridgetroll.data

import retrofit2.http.GET
import retrofit2.http.Query

interface SeattleBridgeApiService {

    @GET("resource/gm8h-9449.json")
    suspend fun fetchBridgeOpenings(
        @Query("\$limit") limit: Int = 60,
        @Query("\$order") order: String = "opendatetime DESC"
    ): List<BridgeOpeningDto>
}
