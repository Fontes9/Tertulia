package com.upca.tertulia.ui.home.clubdetail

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

data class AddBookViewState(
    val title: String = "",
    val author: String = "",
    val pagesText: String = "",
    val suggestedBy: String = "",
    val finished: Boolean = false,
    val error: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class AddBookViewModel @Inject constructor(
    private val clubRepository: ClubRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddBookViewState())
    val uiState: StateFlow<AddBookViewState> = _uiState.asStateFlow()

    fun editTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title, error = null)
    }

    fun editAuthor(author: String) {
        _uiState.value = _uiState.value.copy(author = author, error = null)
    }

    fun editPages(pagesText: String) {
        _uiState.value = _uiState.value.copy(pagesText = pagesText, error = null)
    }

    fun editSuggestedBy(suggestedBy: String) {
        _uiState.value = _uiState.value.copy(suggestedBy = suggestedBy, error = null)
    }

    fun fetchBook(clubId: String, bookId: String) {
        clubRepository.fetchBook(clubId, bookId).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    val book = result.data
                    _uiState.value = _uiState.value.copy(
                        title = book?.title ?: "",
                        author = book?.author ?: "",
                        pagesText = book?.pages?.toString() ?: "",
                        suggestedBy = book?.suggestedBy ?: "",
                        finished = book?.finished == true,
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

    fun saveBook(clubId: String, bookId: String?, onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.value = state.copy(error = "Indique o título do livro.")
            return
        }
        if (state.author.isBlank()) {
            _uiState.value = state.copy(error = "Indique o autor do livro.")
            return
        }
        val parsedPages = state.pagesText.trim().toIntOrNull()
        if (parsedPages == null || parsedPages <= 0) {
            _uiState.value = state.copy(error = "Indique um número de páginas válido.")
            return
        }

        clubRepository.saveBook(
            clubId = clubId,
            bookId = bookId,
            title = state.title,
            author = state.author,
            pages = parsedPages,
            suggestedBy = state.suggestedBy,
            finished = state.finished
        ).onEach { result ->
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
                        error = result.message ?: "Erro ao guardar livro."
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun deleteBook(clubId: String, bookId: String, onSuccess: () -> Unit) {
        clubRepository.deleteBook(clubId, bookId).onEach { result ->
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
                        error = result.message ?: "Erro ao remover livro."
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
