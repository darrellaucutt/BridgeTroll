package net.mayday.bridgetroll.data

import okhttp3.ResponseBody
import retrofit2.http.GET

interface SeattleWebApiService {

    @GET("Travelers/api/Map/GetBridgeData")
    suspend fun fetchBridgeOpeningsRaw(): ResponseBody
}
