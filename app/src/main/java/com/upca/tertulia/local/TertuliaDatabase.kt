package com.upca.tertulia.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteBookEntity::class, CachedBookEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TertuliaDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao

    companion object {
        @Volatile
        private var INSTANCE: TertuliaDatabase? = null

        fun getInstance(context: Context): TertuliaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TertuliaDatabase::class.java,
                    "tertulia_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
