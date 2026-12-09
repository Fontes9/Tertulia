package com.upca.tertulia.repositories

import com.upca.tertulia.local.BookDao
import com.upca.tertulia.local.FavoriteBookEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FavoriteRepository @Inject constructor(
    private val bookDao: BookDao
) {
    suspend fun getAllFavorites(): List<FavoriteBookEntity> = withContext(Dispatchers.IO) {
        bookDao.getAllFavorites()
    }

    suspend fun getFavoriteIds(): Set<String> = withContext(Dispatchers.IO) {
        bookDao.getAllFavoriteIds().toSet()
    }

    suspend fun toggleFavorite(book: FavoriteBookEntity): Boolean = withContext(Dispatchers.IO) {
        val exists = bookDao.isFavorite(book.id)
        if (exists) {
            bookDao.deleteFavoriteById(book.id)
            false
        } else {
            bookDao.insertFavorite(book)
            true
        }
    }

    suspend fun removeFavorite(bookId: String) = withContext(Dispatchers.IO) {
        bookDao.deleteFavoriteById(bookId)
    }
}
