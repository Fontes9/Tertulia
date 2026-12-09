package com.upca.tertulia.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.upca.tertulia.models.Book
import com.upca.tertulia.models.BookClub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ClubRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    fun fetchClubs(): Flow<ResultWrapper<List<BookClub>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = auth.currentUser?.uid
            if (uid == null) {
                emit(ResultWrapper.Error("Utilizador não autenticado."))
                return@flow
            }

            db.collection("clubs")
                .whereArrayContains("owners", uid)
                .snapshotFlow()
                .collect { snapshot ->
                    val clubs = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(BookClub::class.java)?.apply {
                            id = doc.id
                        }
                    }
                    emit(ResultWrapper.Success(clubs))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao carregar clubes."))
        }
    }.flowOn(Dispatchers.IO)

    fun addClub(name: String, description: String): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = auth.currentUser?.uid
            if (uid == null) {
                emit(ResultWrapper.Error("Utilizador não autenticado."))
                return@flow
            }
            val club = BookClub(
                name = name.trim(),
                description = description.trim(),
                owners = listOf(uid)
            )
            db.collection("clubs")
                .add(club)
                .await()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao criar clube."))
        }
    }.flowOn(Dispatchers.IO)

    fun addOwnerByEmail(clubId: String, email: String): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val trimmed = email.trim()
            val normalized = trimmed.lowercase()
            var snapshot = db.collection("users")
                .whereEqualTo("email", normalized)
                .limit(1)
                .get()
                .await()
            if (snapshot.isEmpty && trimmed != normalized) {
                snapshot = db.collection("users")
                    .whereEqualTo("email", trimmed)
                    .limit(1)
                    .get()
                    .await()
            }
            val memberDoc = snapshot.documents.firstOrNull()
            if (memberDoc == null) {
                emit(ResultWrapper.Error("Nenhum leitor encontrado com o email \"$normalized\". O leitor precisa de criar conta na app primeiro."))
                return@flow
            }
            db.collection("clubs")
                .document(clubId)
                .update("owners", FieldValue.arrayUnion(memberDoc.id))
                .await()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao convidar leitor."))
        }
    }.flowOn(Dispatchers.IO)

    fun fetchClub(clubId: String): Flow<ResultWrapper<BookClub>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("clubs")
                .document(clubId)
                .snapshotFlow()
                .collect { doc ->
                    val club = doc.toObject(BookClub::class.java)?.apply {
                        id = doc.id
                    }
                    if (club != null) {
                        emit(ResultWrapper.Success(club))
                    } else {
                        emit(ResultWrapper.Error("Clube não encontrado."))
                    }
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao carregar clube."))
        }
    }.flowOn(Dispatchers.IO)

    fun fetchBooks(clubId: String): Flow<ResultWrapper<List<Book>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("clubs")
                .document(clubId)
                .collection("books")
                .snapshotFlow()
                .collect { snapshot ->
                    val books = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Book::class.java)?.apply {
                            id = doc.id
                        }
                    }
                    emit(ResultWrapper.Success(books))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao carregar livros."))
        }
    }.flowOn(Dispatchers.IO)

    fun fetchBook(clubId: String, bookId: String): Flow<ResultWrapper<Book>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val doc = db.collection("clubs")
                .document(clubId)
                .collection("books")
                .document(bookId)
                .get()
                .await()
            val book = doc.toObject(Book::class.java)?.apply {
                id = doc.id
            }
            if (book != null) {
                emit(ResultWrapper.Success(book))
            } else {
                emit(ResultWrapper.Error("Livro não encontrado."))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao carregar livro."))
        }
    }.flowOn(Dispatchers.IO)

    fun saveBook(
        clubId: String,
        bookId: String?,
        title: String,
        author: String,
        pages: Int,
        suggestedBy: String,
        finished: Boolean
    ): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val defaultMember = suggestedBy.trim().ifEmpty {
                auth.currentUser?.email?.substringBefore("@") ?: "Eu"
            }
            val book = Book(
                title = title.trim(),
                author = author.trim(),
                pages = pages,
                suggestedBy = defaultMember,
                finished = finished
            )
            val booksRef = db.collection("clubs")
                .document(clubId)
                .collection("books")
            if (bookId.isNullOrEmpty()) {
                booksRef.add(book).await()
            } else {
                booksRef.document(bookId).set(book).await()
            }
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao guardar livro."))
        }
    }.flowOn(Dispatchers.IO)

    fun updateBookFinished(
        clubId: String,
        bookId: String,
        finished: Boolean
    ): Flow<ResultWrapper<Unit>> = flow {
        try {
            db.collection("clubs")
                .document(clubId)
                .collection("books")
                .document(bookId)
                .update("finished", finished)
                .await()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao atualizar estado de leitura."))
        }
    }.flowOn(Dispatchers.IO)

    fun deleteBook(clubId: String, bookId: String): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("clubs")
                .document(clubId)
                .collection("books")
                .document(bookId)
                .delete()
                .await()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao remover livro."))
        }
    }.flowOn(Dispatchers.IO)
}
