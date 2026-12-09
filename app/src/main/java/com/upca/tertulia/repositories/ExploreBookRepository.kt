package com.upca.tertulia.repositories

import com.upca.tertulia.local.BookDao
import com.upca.tertulia.local.CachedBookEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import javax.inject.Inject

data class ExploreSearchResult(
    val books: List<CachedBookEntity>,
    val isFromCache: Boolean,
    val infoMessage: String? = null
)

class ExploreBookRepository @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val bookDao: BookDao
) {
    fun searchBooks(query: String): Flow<ResultWrapper<ExploreSearchResult>> = flow {
        emit(ResultWrapper.Loading())
        val cleanQuery = query.trim().ifEmpty { "portugal" }
        val queryKey = cleanQuery.lowercase()

        val initialCache = bookDao.getCachedBooksByQuery(queryKey).ifEmpty {
            bookDao.getRecentCachedBooks()
        }
        if (initialCache.isNotEmpty()) {
            emit(
                ResultWrapper.Success(
                    ExploreSearchResult(
                        books = initialCache,
                        isFromCache = true
                    )
                )
            )
        }

        try {
            val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
            val url = "https://openlibrary.org/search.json?q=$encoded&limit=20&fields=key,title,author_name,number_of_pages_median"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "TertuliaAndroidApp/1.0")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code}")
                }
                val body = response.body?.string()
                    ?: throw IllegalStateException("Resposta vazia do servidor.")

                val docs = JSONObject(body).optJSONArray("docs")
                val remoteBooks = mutableListOf<CachedBookEntity>()

                if (docs != null) {
                    for (i in 0 until docs.length()) {
                        val item = docs.optJSONObject(i) ?: continue
                        val key = item.optString("key", "").ifBlank { "ol_$queryKey$i" }
                        val title = item.optString("title", "").trim()
                        if (title.isEmpty()) continue

                        val authorsArray = item.optJSONArray("author_name")
                        val author = if (authorsArray != null && authorsArray.length() > 0) {
                            authorsArray.optString(0, "Autor desconhecido")
                        } else {
                            "Autor desconhecido"
                        }
                        val pages = item.optInt("number_of_pages_median", 0)

                        remoteBooks.add(
                            CachedBookEntity(
                                id = key,
                                queryKey = queryKey,
                                title = title,
                                author = author,
                                pages = pages
                            )
                        )
                    }
                }

                bookDao.deleteCacheByQuery(queryKey)
                if (remoteBooks.isNotEmpty()) {
                    bookDao.insertCachedBooks(remoteBooks)
                }

                emit(
                    ResultWrapper.Success(
                        ExploreSearchResult(
                            books = remoteBooks,
                            isFromCache = false
                        )
                    )
                )
            }
        } catch (e: Exception) {
            val cached = bookDao.getCachedBooksByQuery(queryKey).ifEmpty {
                bookDao.getRecentCachedBooks()
            }
            if (cached.isNotEmpty()) {
                emit(
                    ResultWrapper.Success(
                        ExploreSearchResult(
                            books = cached,
                            isFromCache = true,
                            infoMessage = "Sem ligação à rede — a mostrar cache offline (Room)."
                        )
                    )
                )
            } else {
                emit(
                    ResultWrapper.Error(
                        "Sem ligação e sem dados em cache: ${e.localizedMessage ?: "erro de rede"}"
                    )
                )
            }
        }
    }.flowOn(Dispatchers.IO)
}
