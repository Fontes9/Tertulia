package com.upca.tertulia.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upca.tertulia.local.CachedBookEntity
import com.upca.tertulia.local.FavoriteBookEntity
import com.upca.tertulia.repositories.ExploreBookRepository
import com.upca.tertulia.repositories.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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

    fun updateQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
    }

    fun refreshFavoriteIds() {
        viewModelScope.launch {
            val ids = favoriteRepository.getFavoriteIds()
            _uiState.value = _uiState.value.copy(favoriteIds = ids)
        }
    }

    fun searchBooks() {
        val currentQuery = _uiState.value.query.trim().ifEmpty { "saramago" }
        viewModelScope.launch {
            val cached = exploreBookRepository.getCachedBooks(currentQuery)
            val favIds = favoriteRepository.getFavoriteIds()
            _uiState.value = _uiState.value.copy(
                books = if (cached.isNotEmpty()) cached else _uiState.value.books,
                favoriteIds = favIds,
                isLoading = true,
                isFromCache = cached.isNotEmpty(),
                infoMessage = null
            )

            val result = exploreBookRepository.searchBooks(currentQuery)
            _uiState.value = _uiState.value.copy(
                books = result.books,
                isLoading = false,
                isFromCache = result.isFromCache,
                infoMessage = result.errorMessage
            )
        }
    }

    fun toggleFavorite(book: CachedBookEntity) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(
                FavoriteBookEntity(
                    id = book.id,
                    title = book.title,
                    author = book.author,
                    pages = book.pages,
                    source = "Open Library"
                )
            )
            val updatedIds = favoriteRepository.getFavoriteIds()
            _uiState.value = _uiState.value.copy(favoriteIds = updatedIds)
        }
    }
}
