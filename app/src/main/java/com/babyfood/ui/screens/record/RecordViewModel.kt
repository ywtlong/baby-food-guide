package com.babyfood.ui.screens.record

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babyfood.data.model.BabyProfile
import com.babyfood.data.model.FeedingRecord
import com.babyfood.data.repository.BabyProfileRepository
import com.babyfood.data.repository.FeedingRecordRepository
import com.babyfood.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordViewModel @Inject constructor(
    private val feedingRecordRepository: FeedingRecordRepository,
    private val babyProfileRepository: BabyProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordUiState())
    val uiState: StateFlow<RecordUiState> = _uiState.asStateFlow()

    private var currentBabyId: Long = 0

    init {
        loadBabyProfile()
    }

    private fun loadBabyProfile() {
        viewModelScope.launch {
            val profile = babyProfileRepository.getFirstProfile()
            if (profile != null) {
                currentBabyId = profile.id
                _uiState.value = _uiState.value.copy(currentProfile = profile)
                loadRecords()
                loadSelectedDateRecords()
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun loadRecords() {
        if (currentBabyId == 0L) return

        viewModelScope.launch {
            feedingRecordRepository.getRecordsByBabyId(currentBabyId).collect { records ->
                _uiState.value = _uiState.value.copy(
                    records = records,
                    isLoading = false
                )
            }
        }
    }

    private fun loadSelectedDateRecords() {
        if (currentBabyId == 0L) return

        viewModelScope.launch {
            val date = _uiState.value.selectedDate
            val dateRecords = feedingRecordRepository.getRecordsByDate(currentBabyId, date).first()
            _uiState.value = _uiState.value.copy(selectedDateRecords = dateRecords)
        }
    }

    fun selectDate(date: String) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        if (currentBabyId == 0L) return

        viewModelScope.launch {
            val dateRecords = feedingRecordRepository.getRecordsByDate(currentBabyId, date).first()
            _uiState.value = _uiState.value.copy(selectedDateRecords = dateRecords)
        }
    }

    fun addRecord(record: FeedingRecord) {
        viewModelScope.launch {
            feedingRecordRepository.insertRecord(record)
            loadSelectedDateRecords()
        }
    }

    fun deleteRecord(record: FeedingRecord) {
        viewModelScope.launch {
            feedingRecordRepository.deleteRecord(record)
            loadSelectedDateRecords()
        }
    }

    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = true)
    }

    fun hideAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = false)
    }
}

data class RecordUiState(
    val records: List<FeedingRecord> = emptyList(),
    val selectedDate: String = DateUtils.getCurrentDate(),
    val selectedDateRecords: List<FeedingRecord> = emptyList(),
    val currentProfile: BabyProfile? = null,
    val showAddDialog: Boolean = false,
    val isLoading: Boolean = true
)
