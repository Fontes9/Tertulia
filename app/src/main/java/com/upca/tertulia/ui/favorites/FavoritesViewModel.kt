package com.upca.tertulia.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upca.tertulia.local.FavoriteBookEntity
import com.upca.tertulia.repositories.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoritesViewState(
    val favorites: List<FavoriteBookEntity> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesViewState())
    val uiState: StateFlow<FavoritesViewState> = _uiState.asStateFlow()

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val list = favoriteRepository.getAllFavorites()
            _uiState.value = FavoritesViewState(
                favorites = list,
                isLoading = false
            )
        }
    }

    fun removeFavorite(bookId: String) {
        viewModelScope.launch {
            favoriteRepository.removeFavorite(bookId)
            val updated = favoriteRepository.getAllFavorites()
            _uiState.value = _uiState.value.copy(favorites = updated)
        }
    }
}
