package net.mayday.bridgetroll.data

import android.app.Application
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class BridgeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BridgeRepository = BridgeRepositoryImpl(
        officialApi = SeattleApiRetrofitClient.apiService,
        liveApi = SeattleWebRetrofitClient.apiService
    )

    private val _uiState = MutableStateFlow(BridgeUiState(officialApiStatus = ApiSourceStatus.Loading, liveApiStatus = ApiSourceStatus.Loading))
    val uiState: StateFlow<BridgeUiState> = _uiState.asStateFlow()

    val bridgeDetailsList: StateFlow<List<BridgeDetails>> = flow {
        val result = repository.getRecentBridgeOpenings()
        emit(result.getOrDefault(emptyList()))
    }.map { list ->
        list.filter { bridge ->
            bridge.name == "Ballard" || bridge.name == "Fremont" || bridge.name == "Montlake"
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val combined = repository.getCombinedBridgeData()
                _uiState.value = BridgeUiState(
                    bridgeList = combined.historicalOpenings,
                    liveBridgeStatuses = combined.liveStatuses,
                    officialApiStatus = if (combined.officialError != null) {
                        ApiSourceStatus.Error(combined.officialError.localizedMessage ?: "Official API Error")
                    } else ApiSourceStatus.Success,
                    liveApiStatus = if (combined.liveError != null) {
                        Log.e(TAG, "Live error ${combined.liveError}")
                        ApiSourceStatus.Error(combined.liveError.localizedMessage ?: "Live API Error")
                    } else ApiSourceStatus.Success
                )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun furtherProcessing(
        bridgeEvents: List<BridgeDetails>,
        liveStatuses: List<SeattleWebBridgeDto> = emptyList()
    ): List<BridgeStatus> {
        val targetBridges = listOf("Ballard", "Fremont", "Montlake")
        val statusList = mutableListOf<BridgeStatus>()

        for (bridgeName in targetBridges) {
            val historicalForBridge = bridgeEvents.filter { it.name.equals(bridgeName, ignoreCase = true) }
            val liveDtoForBridge = liveStatuses.firstOrNull {
                it.displayName.equals(bridgeName, ignoreCase = true) ||
                        it.name?.contains(bridgeName, ignoreCase = true) == true
            }

            val status = getBridgeStatusWithPrecedence(bridgeName, historicalForBridge, liveDtoForBridge)
            if (status != null) {
                statusList.add(status)
            }
        }
        return statusList
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getBridgeStatusWithPrecedence(
        bridgeName: String,
        historicalEvents: List<BridgeDetails>,
        liveDto: SeattleWebBridgeDto?
    ): BridgeStatus? {
        val historicalStatus = getState(historicalEvents)

        // Live API Data takes precedence if available
        if (liveDto != null && !liveDto.status.isNullOrBlank()) {
            val isLiveOpen = liveDto.status.equals("Open", ignoreCase = true)
            val liveState = if (isLiveOpen) BridgeState.Opened else BridgeState.Closed

            return BridgeStatus(
                name = bridgeName,
                lastOpenedForBoats = historicalStatus?.lastOpenedForBoats ?: "N/A",
                lastClosForBoats = historicalStatus?.lastClosForBoats,
                timeOpened = historicalStatus?.timeOpened ?: 0,
                state = liveState,
                source = DataSourceOrigin.LIVE
            )
        }

        // Fallback to historical calculations if live data is not available
        return historicalStatus
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getState(bridgeEvents: List<BridgeDetails>): BridgeStatus? {
        bridgeEvents.forEach { event ->
            Log.d(TAG, "Bridge Event before sorting $event")
        }
        val sorted = bridgeEvents.sortedBy { it.openTime }
        sorted.forEach { event ->
            Log.d(TAG, "Bridge Event after sorting $event")
        }
        val theEvent = sorted.firstOrNull() ?: return null
        return BridgeStatus(
            name = theEvent.name,
            lastOpenedForBoats = theEvent.longToDate(theEvent.openTime),
            lastClosForBoats = theEvent.longToDate(theEvent.closedTime),
            timeOpened = theEvent.minutesOpen,
            state = computeState(theEvent),
            source = theEvent.source
        )
    }

    private fun computeState(bridgeEvent: BridgeDetails): BridgeState {
        if (bridgeEvent.closedTime == 0L) {
            return BridgeState.Opened
        }
        if (bridgeEvent.openTime > bridgeEvent.closedTime) {
            return BridgeState.OldStatus
        }
        if (bridgeEvent.closedTime - bridgeEvent.openTime < 10.milliseconds.inWholeMinutes) {
            return BridgeState.RecentlyClosed
        }
        return BridgeState.Closed
    }

    fun forceRefresh() {
        loadData()
    }

    companion object {
        val pattern = "MMM d, h:mm a"
        val TAG = "Bridge Troll"
    }
}
