package com.upca.tertulia.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_books")
data class FavoriteBookEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val author: String,
    val pages: Int,
    val source: String,
    val savedAt: Long = System.currentTimeMillis()
)
