package net.mayday.bridgetroll.data

import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

interface BridgeRepository {
    suspend fun getRecentBridgeOpenings(): Result<List<BridgeDetails>>
    suspend fun getLiveBridgeStatuses(): Result<List<SeattleWebBridgeDto>>
    suspend fun getCombinedBridgeData(): CombinedBridgeResult
}

class BridgeRepositoryImpl(
    private val officialApi: SeattleBridgeApiService = SeattleApiRetrofitClient.apiService,
    private val liveApi: SeattleWebApiService = SeattleWebRetrofitClient.apiService
) : BridgeRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getRecentBridgeOpenings(): Result<List<BridgeDetails>> {
        return runCatching {
            val responseDtos = officialApi.fetchBridgeOpenings(limit = 20)

            // Map raw DTOs into clean BridgeDetails domain models
            responseDtos.map { dto ->
                BridgeDetails(
                    name = dto.entityName ?: "Unknown Bridge",
                    openTime = parseIsoToEpochMillis(dto.openDateTime),
                    closedTime = parseIsoToEpochMillis(dto.closeDateTime),
                    minutesOpen = dto.minutesOpen?.toIntOrNull() ?: 0,
                    source = DataSourceOrigin.HISTORICAL
                )
            }
        }
    }

    override suspend fun getLiveBridgeStatuses(): Result<List<SeattleWebBridgeDto>> {
        return runCatching {
            val responseBody = liveApi.fetchBridgeOpeningsRaw().string()
            parseSeattleWebBridgeJson(responseBody)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getCombinedBridgeData(): CombinedBridgeResult {
        val officialResult = getRecentBridgeOpenings()
        val liveResult = getLiveBridgeStatuses()

        return CombinedBridgeResult(
            historicalOpenings = officialResult.getOrDefault(emptyList()),
            liveStatuses = liveResult.getOrDefault(emptyList()),
            officialError = officialResult.exceptionOrNull(),
            liveError = liveResult.exceptionOrNull()
        )
    }

    /**
     * Parses raw JSON response from web.seattle.gov, handling double-serialized JSON strings.
     */
    private fun parseSeattleWebBridgeJson(rawResponseBody: String): List<SeattleWebBridgeDto> {
        val trimmed = rawResponseBody.trim()
        val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }

        val jsonContent = if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            runCatching { json.decodeFromString<String>(trimmed) }.getOrDefault(trimmed)
        } else {
            trimmed
        }

        return json.decodeFromString(jsonContent)
    }

    /**
     * Parses ISO-8601 strings like "2026-12-20T23:42:00.000" into epoch milliseconds.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun parseIsoToEpochMillis(dateString: String?): Long {
        if (dateString.isNullOrBlank()) return 0L
        return runCatching {
            LocalDateTime.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                .atZone(ZoneId.of("America/Los_Angeles"))
                .toInstant()
                .toEpochMilli()
        }.getOrDefault(0L)
    }
}
