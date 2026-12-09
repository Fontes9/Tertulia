package com.upca.tertulia.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.upca.tertulia.models.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun login(email: String, password: String): Flow<ResultWrapper<User>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.signInWithEmailAndPassword(email.trim(), password.trim()).await()
            val firebaseUser = authResult.user
                ?: throw IllegalStateException("Utilizador não encontrado após autenticação.")
            val userDoc = User(
                id = firebaseUser.uid,
                name = firebaseUser.displayName ?: email.trim().substringBefore("@"),
                email = firebaseUser.email?.trim()?.lowercase()
            )
            db.collection("users")
                .document(firebaseUser.uid)
                .set(userDoc)
                .await()
            emit(ResultWrapper.Success(userDoc))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao iniciar sessão."))
        }
    }.flowOn(Dispatchers.IO)

    fun register(name: String, email: String, password: String): Flow<ResultWrapper<User>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.createUserWithEmailAndPassword(email.trim(), password.trim()).await()
            val firebaseUser = authResult.user
                ?: throw IllegalStateException("Não foi possível criar a conta.")
            val cleanName = name.trim().ifEmpty { email.trim().substringBefore("@") }
            val userDoc = User(
                id = firebaseUser.uid,
                name = cleanName,
                email = firebaseUser.email?.trim()?.lowercase()
            )
            db.collection("users")
                .document(firebaseUser.uid)
                .set(userDoc)
                .await()
            emit(ResultWrapper.Success(userDoc))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao criar conta."))
        }
    }.flowOn(Dispatchers.IO)

    fun logout() {
        auth.signOut()
    }
}
