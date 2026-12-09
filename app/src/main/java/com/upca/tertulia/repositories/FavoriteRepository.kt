package com.upca.tertulia.repositories

import com.upca.tertulia.local.BookDao
import com.upca.tertulia.local.FavoriteBookEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class FavoriteRepository @Inject constructor(
    private val bookDao: BookDao
) {
    fun fetchFavorites(): Flow<ResultWrapper<List<FavoriteBookEntity>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val favorites = bookDao.getAllFavorites()
            emit(ResultWrapper.Success(favorites))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao carregar favoritos locais."))
        }
    }.flowOn(Dispatchers.IO)

    fun fetchFavoriteIds(): Flow<ResultWrapper<Set<String>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val ids = bookDao.getAllFavoriteIds().toSet()
            emit(ResultWrapper.Success(ids))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao ler favoritos locais."))
        }
    }.flowOn(Dispatchers.IO)

    fun toggleFavorite(book: FavoriteBookEntity): Flow<ResultWrapper<Set<String>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            if (bookDao.isFavorite(book.id)) {
                bookDao.deleteFavoriteById(book.id)
            } else {
                bookDao.insertFavorite(book)
            }
            val updatedIds = bookDao.getAllFavoriteIds().toSet()
            emit(ResultWrapper.Success(updatedIds))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao atualizar favorito."))
        }
    }.flowOn(Dispatchers.IO)

    fun removeFavorite(bookId: String): Flow<ResultWrapper<List<FavoriteBookEntity>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            bookDao.deleteFavoriteById(bookId)
            val updatedFavorites = bookDao.getAllFavorites()
            emit(ResultWrapper.Success(updatedFavorites))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao remover favorito."))
        }
    }.flowOn(Dispatchers.IO)
}
