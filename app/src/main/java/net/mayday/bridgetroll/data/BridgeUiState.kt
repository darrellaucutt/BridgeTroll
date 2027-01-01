package net.mayday.bridgetroll.data

enum class DataSourceOrigin {
    HISTORICAL,
    LIVE
}

sealed interface ApiSourceStatus {
    object Idle : ApiSourceStatus
    object Loading : ApiSourceStatus
    object Success : ApiSourceStatus
    data class Error(val errorMessage: String) : ApiSourceStatus
}

data class CombinedBridgeResult(
    val historicalOpenings: List<BridgeDetails> = emptyList(),
    val liveStatuses: List<SeattleWebBridgeDto> = emptyList(),
    val officialError: Throwable? = null,
    val liveError: Throwable? = null
)

data class BridgeUiState(
    val bridgeList: List<BridgeDetails> = emptyList(),
    val liveBridgeStatuses: List<SeattleWebBridgeDto> = emptyList(),
    val officialApiStatus: ApiSourceStatus = ApiSourceStatus.Idle,
    val liveApiStatus: ApiSourceStatus = ApiSourceStatus.Idle
)
