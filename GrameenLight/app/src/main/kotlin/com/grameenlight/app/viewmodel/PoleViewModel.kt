package com.grameenlight.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.app.data.ComplaintStore
import com.grameenlight.app.data.repository.PoleRepository
import com.grameenlight.app.model.Complaint
import com.grameenlight.app.model.Pole
import com.grameenlight.app.model.PoleStatus
import com.grameenlight.app.model.RepairStatus
import com.grameenlight.app.utils.ComplaintIdGenerator
import com.grameenlight.app.utils.EnergyCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PoleViewModel @Inject constructor(
    private val repository: PoleRepository
) : ViewModel() {

    private val _poles = MutableStateFlow<List<Pole>>(emptyList())
    val poles: StateFlow<List<Pole>> = _poles.asStateFlow()

    private val _selectedPole = MutableStateFlow<Pole?>(null)
    val selectedPole: StateFlow<Pole?> = _selectedPole.asStateFlow()

    private val _lastComplaintId = MutableStateFlow<String?>(null)
    val lastComplaintId: StateFlow<String?> = _lastComplaintId.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    val energyStats: StateFlow<EnergyStats> =
        _poles.map { poleList ->
            EnergyStats(
                burningInDay = EnergyCalculator.burningInDayCount(poleList),
                fixedCount = EnergyCalculator.fixedCount(poleList),
                monthlySavingsKwh = EnergyCalculator.monthlySavingsKwh(poleList),
                monthlySavingsInr = EnergyCalculator.monthlySavingsInr(poleList),
                efficiencyScore = EnergyCalculator.efficiencyScore(poleList)
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            EnergyStats()
        )

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.seedIfEmpty()
            _isLoading.value = false
        }

        viewModelScope.launch {
            repository.observePoles().collect {
                _poles.value = it
            }
        }
    }

    fun reportPole(pole: Pole, newStatus: PoleStatus) {
        viewModelScope.launch {

            val complaintId = ComplaintIdGenerator.generate()

            val complaint = Complaint(
                complaintId = complaintId,
                poleId = pole.id,
                streetName = pole.streetName,
                reportedStatus = newStatus,
                repairStatus = RepairStatus.PENDING,
                assignedTo = null,
                timestampMillis = System.currentTimeMillis()
            )

            try {
                repository.reportPoleStatus(
                    pole = pole,
                    newStatus = newStatus,
                    complaintId = complaintId
                )
            } catch (_: Exception) {
            }

            ComplaintStore.addComplaint(complaint)

            _lastComplaintId.value = complaintId
            _selectedPole.value = null
            showToast("Complaint submitted successfully")
        }
    }

    fun selectPole(pole: Pole?) {
        _selectedPole.value = pole
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun clearLastComplaintId() {
        _lastComplaintId.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}

data class EnergyStats(
    val burningInDay: Int = 0,
    val fixedCount: Int = 0,
    val monthlySavingsKwh: Double = 0.0,
    val monthlySavingsInr: Double = 0.0,
    val efficiencyScore: Int = 100
)