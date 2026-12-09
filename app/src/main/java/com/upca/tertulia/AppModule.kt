package com.upca.tertulia

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.upca.tertulia.local.BookDao
import com.upca.tertulia.local.TertuliaDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun firestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun auth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): TertuliaDatabase =
        TertuliaDatabase.getInstance(context)

    @Provides
    @Singleton
    fun bookDao(database: TertuliaDatabase): BookDao = database.bookDao()

    @Provides
    @Singleton
    fun okHttpClient(): OkHttpClient = OkHttpClient()
}
