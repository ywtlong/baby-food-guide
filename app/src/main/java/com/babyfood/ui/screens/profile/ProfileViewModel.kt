package com.babyfood.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babyfood.data.model.BabyProfile
import com.babyfood.data.repository.BabyProfileRepository
import com.babyfood.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val babyProfileRepository: BabyProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            babyProfileRepository.getFirstProfileFlow().collect { profile ->
                _uiState.value = _uiState.value.copy(
                    profile = profile,
                    babyMonths = profile?.let { DateUtils.calculateMonths(it.birthDate) } ?: 0,
                    isLoading = false
                )
            }
        }
    }

    fun saveProfile(name: String, birthDate: String, gender: Int) {
        viewModelScope.launch {
            val currentProfile = _uiState.value.profile
            val newProfile = BabyProfile(
                id = currentProfile?.id ?: 0,
                name = name,
                birthDate = birthDate,
                gender = gender,
                createdAt = currentProfile?.createdAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            if (currentProfile != null) {
                babyProfileRepository.updateProfile(newProfile)
            } else {
                babyProfileRepository.insertProfile(newProfile)
            }
        }
    }

    fun showEditDialog() {
        _uiState.value = _uiState.value.copy(showEditDialog = true)
    }

    fun hideEditDialog() {
        _uiState.value = _uiState.value.copy(showEditDialog = false)
    }
}

data class ProfileUiState(
    val profile: BabyProfile? = null,
    val babyMonths: Int = 0,
    val showEditDialog: Boolean = false,
    val isLoading: Boolean = true
)
