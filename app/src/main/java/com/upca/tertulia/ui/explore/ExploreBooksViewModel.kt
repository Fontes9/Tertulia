package com.upca.tertulia.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upca.tertulia.local.CachedBookEntity
import com.upca.tertulia.local.FavoriteBookEntity
import com.upca.tertulia.repositories.ExploreBookRepository
import com.upca.tertulia.repositories.FavoriteRepository
import com.upca.tertulia.repositories.ResultWrapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class ExploreBooksViewState(
    val query: String = "saramago",
    val books: List<CachedBookEntity> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val isFromCache: Boolean = false,
    val infoMessage: String? = null
)

@HiltViewModel
class ExploreBooksViewModel @Inject constructor(
    private val exploreBookRepository: ExploreBookRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreBooksViewState())
    val uiState: StateFlow<ExploreBooksViewState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun updateQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
    }

    fun refreshFavoriteIds() {
        favoriteRepository.fetchFavoriteIds().onEach { result ->
            if (result is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(
                    favoriteIds = result.data ?: emptySet()
                )
            }
        }.launchIn(viewModelScope)
    }

    fun searchBooks() {
        val currentQuery = _uiState.value.query.trim().ifEmpty { "saramago" }
        searchJob?.cancel()
        searchJob = exploreBookRepository.searchBooks(currentQuery).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        infoMessage = null
                    )
                }
                is ResultWrapper.Success -> {
                    val data = result.data
                    _uiState.value = _uiState.value.copy(
                        books = data?.books ?: emptyList(),
                        isLoading = false,
                        isFromCache = data?.isFromCache == true,
                        infoMessage = data?.infoMessage
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        infoMessage = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun toggleFavorite(book: CachedBookEntity) {
        favoriteRepository.toggleFavorite(
            FavoriteBookEntity(
                id = book.id,
                title = book.title,
                author = book.author,
                pages = book.pages,
                source = "Open Library"
            )
        ).onEach { result ->
            if (result is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(
                    favoriteIds = result.data ?: emptySet()
                )
            }
        }.launchIn(viewModelScope)
    }
}
