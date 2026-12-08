package com.upca.tertulia.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upca.tertulia.repositories.ClubRepository
import com.upca.tertulia.repositories.ResultWrapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class AddClubViewState(
    val clubName: String = "",
    val description: String = "",
    val error: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class AddClubViewModel @Inject constructor(
    private val clubRepository: ClubRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddClubViewState())
    val uiState: StateFlow<AddClubViewState> = _uiState.asStateFlow()

    fun editClubName(name: String) {
        _uiState.value = _uiState.value.copy(clubName = name, error = null)
    }

    fun editDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description, error = null)
    }

    fun addClub(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.clubName.isBlank()) {
            _uiState.value = state.copy(error = "Indique o nome do clube.")
            return
        }

        clubRepository.addClub(state.clubName, state.description).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = null)
                    onSuccess()
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message ?: "Erro ao criar clube."
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
