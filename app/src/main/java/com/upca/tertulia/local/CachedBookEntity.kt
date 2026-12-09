package com.upca.tertulia.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_books")
data class CachedBookEntity(
    @PrimaryKey
    val id: String,
    val queryKey: String,
    val title: String,
    val author: String,
    val pages: Int,
    val cachedAt: Long = System.currentTimeMillis()
)
