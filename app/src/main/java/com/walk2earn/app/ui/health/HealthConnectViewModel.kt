package com.walk2earn.app.ui.health

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.walk2earn.app.health.HealthConnectAvailability
import com.walk2earn.app.health.HealthConnectManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HealthConnectState {
    object Checking : HealthConnectState()
    object NotSupported : HealthConnectState()
    object InstallRequired : HealthConnectState()
    object PermissionsRequired : HealthConnectState()
    data class Connected(val todaySteps: Long) : HealthConnectState()
    data class Error(val message: String) : HealthConnectState()
}

class HealthConnectViewModel(
    private val healthConnectManager: HealthConnectManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<HealthConnectState>(HealthConnectState.Checking)
    val uiState: StateFlow<HealthConnectState> = _uiState.asStateFlow()

    init {
        checkHealthConnectState()
    }

    fun checkHealthConnectState() {
        viewModelScope.launch {
            _uiState.value = HealthConnectState.Checking
            try {
                val availability = healthConnectManager.checkAvailability()
                when (availability) {
                    HealthConnectAvailability.NOT_SUPPORTED -> {
                        _uiState.value = HealthConnectState.NotSupported
                    }
                    HealthConnectAvailability.INSTALL_REQUIRED -> {
                        _uiState.value = HealthConnectState.InstallRequired
                    }
                    HealthConnectAvailability.AVAILABLE -> {
                        if (healthConnectManager.hasAllPermissions()) {
                            loadSteps()
                        } else {
                            _uiState.value = HealthConnectState.PermissionsRequired
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = HealthConnectState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    fun loadSteps() {
        viewModelScope.launch {
            try {
                if (healthConnectManager.hasAllPermissions()) {
                    val steps = healthConnectManager.readTodaySteps()
                    _uiState.value = HealthConnectState.Connected(steps)
                } else {
                    _uiState.value = HealthConnectState.PermissionsRequired
                }
            } catch (e: Exception) {
                _uiState.value = HealthConnectState.Error(e.message ?: "Failed to load steps")
            }
        }
    }

    val permissionsContract = healthConnectManager.requestPermissionsActivityContract()
    val permissions = healthConnectManager.permissions

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HealthConnectViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return HealthConnectViewModel(HealthConnectManager(context)) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
