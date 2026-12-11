Tertulia — Collaborative Book Club & Offline Reading Android App
================================================================

Summary
-------

This repository contains **Tertulia**, a native Android application written in **Kotlin** with **Jetpack Compose**, **Hilt**, **Room**, **OkHttp**, and **Firebase (Authentication + Cloud Firestore)**. Its goal is to let reading groups create shared book clubs, invite members by email, track suggested and finished books in real time, explore external book catalogs via the Open Library Search API with offline SQLite caching, and bookmark favorite titles locally on the device.

Introduction
------------

**Tertulia** organizes group reading around two complementary flows: cloud-synchronized book clubs and local-first discovery/bookmarking.

1. **Authentication (`LoginView`)**: Users sign in or register with email and password through Firebase Authentication. Upon authentication, a profile document is written to the `users/{uid}` collection in Cloud Firestore so other club members can look up and invite the reader by email.
2. **Reading Clubs (`ClubView`, `AddClubView`, `ClubDetailView`, `AddBookView`)**: Authenticated users view all clubs where their UID appears in the `owners` array, synchronized in real time via Firestore snapshot listeners. Inside a club, members can view reading progress (finished books, total books, pages read, and member count), invite other registered users by email, add or edit books (title, author, page count, suggester, and finished status), delete books, and toggle finished state inline.
3. **Catalog Exploration (`ExploreBooksView`)**: Readers search books against the public **Open Library Search API** using **OkHttp**. Results are immediately persisted in a local **Room** cache (`cached_books`) keyed by normalized query; if the device is offline or the request fails, cached results are served automatically with an inline banner indicating offline fallback.
4. **Local Favorites (`FavoritesView`)**: Books from either a Firestore club or the Open Library explorer can be bookmarked into the local Room table (`favorite_books`), remaining accessible offline and manageable from the dedicated Favorites tab.

#### Firebase Authentication & Cloud Firestore

Club collaboration relies on Firebase Authentication (Email/Password) and three Cloud Firestore paths:

- `users/{uid}` — stores `id`, `name`, and lowercased `email` for member lookup.
- `clubs/{clubId}` — stores `name`, `description`, and `owners: List<String>` (UIDs with read/write access).
- `clubs/{clubId}/books/{bookId}` — stores `title`, `author`, `pages`, `suggestedBy`, and `finished`.

To run the app locally, register an Android app with package `com.upca.tertulia` in the Firebase Console and place `google-services.json` under `app/google-services.json`.

#### Open Library Search API

The Explore screen queries the public Open Library Search endpoint without requiring an API key:

```text
GET https://openlibrary.org/search.json?q={query}&limit=20&fields=key,title,author_name,number_of_pages_median
```

Each request includes a custom `User-Agent: TertuliaAndroidApp/1.0` header and parses the `docs` JSON array into `CachedBookEntity` rows.

Android Architecture
--------------------

Tertulia follows a layered **MVVM + Repository** architecture wired together with **Dagger Hilt** (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`). Remote cloud state (Firebase Auth & Firestore) and local SQLite state (Room) plus HTTP search (OkHttp) are isolated behind repositories that emit `Flow<ResultWrapper<T>>` on `Dispatchers.IO`. ViewModels collect those flows into immutable `StateFlow` UI state objects observed by Jetpack Compose screens.

From the bottom up, we now describe the implementation of each of the represented components:

### Domain Models & Local Persistence (Room)

Cloud Firestore documents are mapped to plain Kotlin data classes in `com.upca.tertulia.models` with default nullable values (required by Firestore's `toObject()` deserialization):

| `User` | |
|---|---|
| `id` | `String?` |
| `name` | `String?` |
| `email` | `String?` |

| `BookClub` | |
|---|---|
| `id` | `String?` |
| `name` | `String?` |
| `description` | `String?` |
| `owners` | `List<String>?` |

| `Book` | |
|---|---|
| `id` | `String?` |
| `title` | `String?` |
| `author` | `String?` |
| `pages` | `Int?` |
| `suggestedBy` | `String?` |
| `finished` | `Boolean?` |

Local persistence in `com.upca.tertulia.local` uses **Room 2.7.1** (`tertulia_local.db`) with two entities:

| `FavoriteBookEntity` (`favorite_books`) | |
|---|---|
| `id` (`@PrimaryKey`) | `String` |
| `title` | `String` |
| `author` | `String` |
| `pages` | `Int` |
| `source` | `String` |
| `savedAt` | `Long` |

| `CachedBookEntity` (`cached_books`) | |
|---|---|
| `id` (`@PrimaryKey`) | `String` |
| `queryKey` | `String` |
| `title` | `String` |
| `author` | `String` |
| `pages` | `Int` |
| `cachedAt` | `Long` |

`BookDao` exposes `suspend` queries for both tables, and `TertuliaDatabase` provides a double-checked thread-safe singleton (`@Volatile` + `synchronized`):

```kotlin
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
```

### Dependency Injection (Hilt)

`TertuliaApp` bootstraps Hilt at the application level, while `AppModule` installs singleton bindings in `SingletonComponent` for `FirebaseFirestore`, `FirebaseAuth`, `TertuliaDatabase`, `BookDao`, and `OkHttpClient`:

```kotlin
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
```

### Repositories & Reactive Data Sources

All repository operations in `com.upca.tertulia.repositories` return `Flow<ResultWrapper<T>>` (`Loading`, `Success`, `Error`) dispatched on `Dispatchers.IO`:

- **`RepositoryHelpers.kt`**: Converts Firestore `Query` and `DocumentReference` snapshot listeners into cold coroutine flows via `callbackFlow` and removes the `ListenerRegistration` inside `awaitClose`.
- **`AuthRepository`**: Handles `login`, `register`, and `logout`, syncing the `users/{uid}` document after authentication.
- **`ClubRepository`**: Streams clubs (`whereArrayContains("owners", uid)`) and club books in real time, creates clubs, invites members via `FieldValue.arrayUnion`, and performs CRUD operations on `clubs/{clubId}/books`.
- **`FavoriteRepository`**: Wraps `BookDao` operations (`fetchFavorites`, `fetchFavoriteIds`, `toggleFavorite`, `removeFavorite`).
- **`ExploreBookRepository`**: Implements a cache-first / network-refresh / offline-fallback strategy against Open Library with `OkHttpClient` and `BookDao`:

```kotlin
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
            emit(ResultWrapper.Success(ExploreSearchResult(books = initialCache, isFromCache = true)))
        }

        try {
            val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
            val url = "https://openlibrary.org/search.json?q=$encoded&limit=20&fields=key,title,author_name,number_of_pages_median"
            [...]
            okHttpClient.newCall(request).execute().use { response ->
                [...]
                bookDao.deleteCacheByQuery(queryKey)
                if (remoteBooks.isNotEmpty()) {
                    bookDao.insertCachedBooks(remoteBooks)
                }
                emit(ResultWrapper.Success(ExploreSearchResult(books = remoteBooks, isFromCache = false)))
            }
        } catch (e: Exception) {
            val cached = bookDao.getCachedBooksByQuery(queryKey).ifEmpty {
                bookDao.getRecentCachedBooks()
            }
            [...]
        }
    }.flowOn(Dispatchers.IO)
}
```

### ViewModels & Unidirectional State

Each feature screen owns a `@HiltViewModel` (`LoginViewModel`, `ClubViewModel`, `AddClubViewModel`, `ClubDetailViewModel`, `AddBookViewModel`, `ExploreBooksViewModel`, `FavoritesViewModel`) exposing an immutable `StateFlow` of its screen state. Active real-time subscriptions and search jobs are tracked via `Job?` references and cancelled before launching a new collection to avoid duplicate listeners.

For example, `ClubDetailViewState` derives aggregate metrics directly from the list of books:

```kotlin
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
```

### UI — Jetpack Compose & Navigation

`MainActivity` (`@AndroidEntryPoint`) hosts a single-activity Compose `Scaffold` with `MyTopBar`, `MyBottomBar` (3 tabs: `Clubes`, `Explorar`, `Favoritos`), and a `NavHost` driven by the sealed `Screen` hierarchy (`Login`, `Home`, `Explore`, `Favorites`, `AddClub`, `ClubDetail`, `AddBook`).

Every screen separates stateful ViewModel wiring (`hiltViewModel()`, `collectAsState()`, `LaunchedEffect`) from a stateless `*Content` composable (e.g., `ClubViewContent`, `ClubDetailViewContent`, `ExploreBooksViewContent`, `FavoritesViewContent`), enabling `@Preview` rendering without Firebase or Hilt runtime dependencies.

Discussion
----------

Tertulia demonstrates how to combine real-time cloud collaboration (Firestore `callbackFlow` listeners) with local-first persistence (Room + OkHttp offline cache) inside a clean Hilt-injected MVVM architecture. Splitting each screen into a thin ViewModel host and a stateless `*Content` composable keeps Compose previews fast and UI logic straightforward to test.

There are also clear architectural trade-offs and opportunities for future refinement:

- **Reactive Room queries**: `BookDao` currently exposes one-shot `suspend` methods, which requires `FavoritesViewModel`, `ExploreBooksViewModel`, and `ClubDetailViewModel` to manually re-fetch favorite IDs on screen entry. Returning `Flow<List<FavoriteBookEntity>>` directly from Room would keep favorite icons automatically synchronized across all tabs without explicit refresh calls.
- **Top bar / Scaffold state management**: `MainActivity` updates `title`, `isBaseScreen`, and `showBottomBar` via mutable `remember` variables mutated inside `NavHost` `composable` blocks. Deriving top-bar and bottom-bar chrome reactively from `navController.currentBackStackEntryAsState()` would avoid side effects during composition.
- **Caching and serialization**: `ExploreBookRepository` parses Open Library JSON manually with `org.json.JSONObject` and replaces cache entries per `queryKey`. Adopting `kotlinx.serialization` and adding a TTL or composite primary key `(id, queryKey)` would prevent a book matching two queries from overwriting its previous `queryKey`.

License & copyright
-------------------

Copyright 2026 Tiago Fontes

Licensed under [MIT License](LICENSE)
