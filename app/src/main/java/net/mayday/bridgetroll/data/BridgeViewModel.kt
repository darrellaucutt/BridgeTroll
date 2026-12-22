package net.mayday.bridgetroll.data

import android.app.Application
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import net.mayday.bridgetroll.RetrofitClient
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds


class BridgeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BridgeRepository = BridgeRepositoryImpl(RetrofitClient.apiService)

    val bridgeDetailsList: StateFlow<List<BridgeDetails>> = flow {
        val result = repository.getRecentBridgeOpenings()
        emit(result.getOrDefault(emptyList()))
    }.map { list ->
        list.filter { bridge ->
            bridge.name == "Ballard" || bridge.name == "Fremont"
        }
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    @RequiresApi(Build.VERSION_CODES.O)
    fun furtherProcessing(bridgeEvents : List<BridgeDetails>) : List<BridgeStatus> {
        //Returning list in case I add more bridges
        val ballardBridgeEvents =  bridgeEvents.filter { it.name == "Ballard" }
        val fremontBridgeEvents = bridgeEvents.filter { it.name == "Fremont" }
        fremontBridgeEvents.forEach { bridge ->
            Log.d(TAG,"after processing $bridge")
        }
        val statusList = mutableListOf<BridgeStatus>()
        val ballard = getState(ballardBridgeEvents)
        if( ballard!= null ){
            statusList.add( ballard)
        }
        val fremont = getState(fremontBridgeEvents)
        if( fremont!= null ){
            statusList.add( fremont)
        }
        return statusList
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getState(bridgeEvents: List<BridgeDetails>) : BridgeStatus? {
        bridgeEvents.forEach { event ->
            Log.d(TAG, "Bridge Event before sorting $event")
        }
        bridgeEvents.sortedBy { it.openTime } //this should be most recent, closedTime could be null
        bridgeEvents.forEach { event ->
            Log.d(TAG, "Bridge Event after sorting $event")
        }
        val theEvent = bridgeEvents.firstOrNull() ?: return null
        return BridgeStatus( theEvent.name,
            lastOpenedForBoats = theEvent.longToDate(theEvent.openTime),
            lastClosForBoats = theEvent.longToDate(theEvent.closedTime),
            timeOpened = theEvent.minutesOpen,
            state = computeState(theEvent)
            )
    }

    private fun computeState(bridgeEvent : BridgeDetails) : BridgeState {
        if( bridgeEvent.closedTime == null ){  //not sure what an empty state looks like
            return BridgeState.Opened
        }
        if( bridgeEvent.openTime > bridgeEvent.closedTime) {  //closed time is stale
            return BridgeState.OldStatus
        }
        if( bridgeEvent.closedTime - bridgeEvent.openTime < 10.milliseconds.inWholeMinutes) {
            //bridge recently closed backup
            return BridgeState.RecentlyClosed
        }
        return BridgeState.Closed
    }


    fun forceRefresh() {}

    companion object {
        val pattern = "MMM d, h:mm a"
        val TAG = "Bridge Troll"
    }

}

