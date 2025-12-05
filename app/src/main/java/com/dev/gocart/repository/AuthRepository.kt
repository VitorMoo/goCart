package com.dev.gocart.repository

import com.dev.gocart.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val usersCollection = firestore.collection("users")

    /**
     * Realiza login no Firebase Auth
     */
    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let {
                Result.Success(it)
            } ?: Result.Error(Exception("Usuário não encontrado"))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Cria usuário no Auth e salva os dados na coleção 'users' do Firestore
     */
    suspend fun register(email: String, password: String, name: String): Result<FirebaseUser> {
        return try {
            // Cria o usuário no Firebase Auth
            val result = auth.createUserWithEmailAndPassword(email, password).await()

            result.user?.let { firebaseUser ->
                // Cria o objeto User para salvar no Firestore
                val user = User(
                    id = firebaseUser.uid,
                    name = name,
                    email = email
                )

                // Salva os dados do usuário na coleção 'users' usando o UID como ID do documento
                usersCollection.document(firebaseUser.uid).set(user).await()

                Result.Success(firebaseUser)
            } ?: Result.Error(Exception("Erro ao criar usuário"))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Envia email de recuperação de senha
     */
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Realiza logout do Firebase Auth
     */
    fun logout() {
        auth.signOut()
    }

    /**
     * Retorna o usuário atual logado
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }
}
