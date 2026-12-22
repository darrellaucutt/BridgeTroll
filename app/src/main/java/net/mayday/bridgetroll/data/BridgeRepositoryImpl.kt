package net.mayday.bridgetroll.data

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

interface BridgeRepository {
    suspend fun getRecentBridgeOpenings(): Result<List<BridgeDetails>>
}

class BridgeRepositoryImpl(
    private val apiService: SeattleBridgeApiService
) : BridgeRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getRecentBridgeOpenings(): Result<List<BridgeDetails>> {
        return runCatching {
            val responseDtos = apiService.fetchBridgeOpenings(limit =20)

            // Map raw DTOs into clean BridgeDetails domain models
            responseDtos.map { dto ->
                BridgeDetails(
                    name = dto.entityName ?: "Unknown Bridge",
                    openTime = parseIsoToEpochMillis(dto.openDateTime),
                    closedTime = parseIsoToEpochMillis(dto.closeDateTime),
                    minutesOpen = dto.minutesOpen?.toIntOrNull() ?: 0
                )
            }.filter { it.name == "Fremont" || it.name == "Ballard" }

        }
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