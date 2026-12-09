package com.upca.tertulia.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BookDao {

    @Query("SELECT * FROM favorite_books ORDER BY savedAt DESC")
    suspend fun getAllFavorites(): List<FavoriteBookEntity>

    @Query("SELECT id FROM favorite_books")
    suspend fun getAllFavoriteIds(): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_books WHERE id = :bookId)")
    suspend fun isFavorite(bookId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(book: FavoriteBookEntity)

    @Delete
    suspend fun deleteFavorite(book: FavoriteBookEntity)

    @Query("DELETE FROM favorite_books WHERE id = :bookId")
    suspend fun deleteFavoriteById(bookId: String)

    @Query("SELECT * FROM cached_books WHERE queryKey = :queryKey ORDER BY title ASC")
    suspend fun getCachedBooksByQuery(queryKey: String): List<CachedBookEntity>

    @Query("SELECT * FROM cached_books ORDER BY cachedAt DESC LIMIT 30")
    suspend fun getRecentCachedBooks(): List<CachedBookEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedBooks(books: List<CachedBookEntity>)

    @Query("DELETE FROM cached_books WHERE queryKey = :queryKey")
    suspend fun deleteCacheByQuery(queryKey: String)
}
