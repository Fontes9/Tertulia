package com.upca.tertulia.ui.home.clubdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upca.tertulia.local.FavoriteBookEntity
import com.upca.tertulia.models.Book
import com.upca.tertulia.models.BookClub
import com.upca.tertulia.repositories.ClubRepository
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

data class ClubDetailViewState(
    val club: BookClub? = null,
    val books: List<Book> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val shareMessage: String? = null,
    val isShareError: Boolean = false
) {
    val totalBooks: Int
        get() = books.size

    val finishedBooks: Int
        get() = books.count { it.finished == true }

    val pagesRead: Int
        get() = books.filter { it.finished == true }.sumOf { it.pages ?: 0 }
}

@HiltViewModel
class ClubDetailViewModel @Inject constructor(
    private val clubRepository: ClubRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClubDetailViewState())
    val uiState: StateFlow<ClubDetailViewState> = _uiState.asStateFlow()

    private var currentClubId: String? = null
    private var clubJob: Job? = null
    private var booksJob: Job? = null

    fun fetchClub(clubId: String) {
        currentClubId = clubId
        clubJob?.cancel()
        booksJob?.cancel()

        favoriteRepository.fetchFavoriteIds().onEach { result ->
            if (result is ResultWrapper.Success) {
                _uiState.value = _uiState.value.copy(
                    favoriteIds = result.data ?: emptySet()
                )
            }
        }.launchIn(viewModelScope)

        clubJob = clubRepository.fetchClub(clubId).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        club = result.data,
                        isLoading = false,
                        error = null
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)

        booksJob = clubRepository.fetchBooks(clubId).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        books = result.data ?: emptyList(),
                        isLoading = false,
                        error = null
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun updateBookFinished(bookId: String, finished: Boolean) {
        val clubId = currentClubId ?: return
        clubRepository.updateBookFinished(clubId, bookId, finished).onEach { result ->
            if (result is ResultWrapper.Error) {
                _uiState.value = _uiState.value.copy(error = result.message)
            }
        }.launchIn(viewModelScope)
    }

    fun inviteMemberByEmail(email: String) {
        val clubId = currentClubId ?: return
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(
                shareMessage = "Indique o email do leitor.",
                isShareError = true
            )
            return
        }
        clubRepository.addOwnerByEmail(clubId, email).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        shareMessage = "A adicionar leitor...",
                        isShareError = false
                    )
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        shareMessage = "Leitor adicionado ao clube com sucesso.",
                        isShareError = false
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        shareMessage = result.message ?: "Erro ao convidar leitor.",
                        isShareError = true
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun clearShareMessage() {
        _uiState.value = _uiState.value.copy(shareMessage = null, isShareError = false)
    }

    fun toggleFavorite(book: Book) {
        val bookId = book.id ?: return
        val clubName = _uiState.value.club?.name ?: "Clube"
        favoriteRepository.toggleFavorite(
            FavoriteBookEntity(
                id = bookId,
                title = book.title ?: "Livro sem título",
                author = book.author ?: "",
                pages = book.pages ?: 0,
                source = clubName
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
