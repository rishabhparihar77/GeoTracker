package com.rishabh.geotracking.vm


import android.app.Application
import android.content.Context
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class UiState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val unsyncedCount: Int = 0,
    val lastSync: String? = null,
    val batteryPercent: Int = 100
)

@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application,
    private val repo: LocationRepository
) : AndroidViewModel(application) {

    private val _ui = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _ui.asStateFlow()

    init {
        repo.unsyncedCountFlow().onEach { cnt ->
            _ui.update { it.copy(unsyncedCount = cnt) }
        }.launchIn(viewModelScope)
        observeBattery(application)
        observeLocationStream()
    }

    private fun observeLocationStream() {
        viewModelScope.launch {
            repo.locationFlow.collect { (lat, lng) ->
                _ui.update { it.copy(latitude = lat, longitude = lng) }
            }
        }
    }

    fun onNewLocation(lat: Double, lng: Double) {
        _ui.update { it.copy(latitude = lat, longitude = lng) }
    }

    fun manualSync() {
        viewModelScope.launch {
            val success = repo.syncNow()
            if (success) {
                val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                _ui.update { it.copy(lastSync = ts) }
            }
        }
    }

    private fun observeBattery(context: Context) {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val percent = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        _ui.update { it.copy(batteryPercent = percent) }
    }
}
