package net.mayday.bridgetroll.data

enum class DataSourceOrigin {
    HISTORICAL,
    LIVE
}

data class CombinedBridgeResult(
    val historicalOpenings: List<BridgeDetails> = emptyList(),
    val liveStatuses: List<SeattleWebBridgeDto> = emptyList(),
    val officialError: Throwable? = null,
    val liveError: Throwable? = null
)
