package net.mayday.bridgetroll.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import net.mayday.bridgetroll.RetrofitClient
import kotlin.collections.emptyList

class BridgeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository : BridgeRepository = BridgeRepositoryImpl(RetrofitClient.apiService )

    val bridgeDetailsList: StateFlow<List<BridgeDetails>> = flow {
        val result = repository.getRecentBridgeOpenings()
        emit(result.getOrDefault(emptyList()))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    fun forceRefresh() {}

}