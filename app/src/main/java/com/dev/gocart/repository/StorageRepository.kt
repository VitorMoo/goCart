package com.dev.gocart.repository

import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StorageRepository {

    private val storage = Firebase.storage
    private val storageRef = storage.reference

    /**
     * Faz upload de uma imagem para o Firebase Storage
     * @param uri URI local da imagem
     * @param userId ID do usuário (para organizar as pastas)
     * @return URL de download da imagem
     */
    suspend fun uploadImage(uri: Uri, userId: String): Result<String> {
        return try {
            val fileName = "list_${UUID.randomUUID()}.jpg"
            val imageRef = storageRef.child("users/$userId/lists/$fileName")

            // Upload da imagem
            imageRef.putFile(uri).await()

            // Obter URL de download
            val downloadUrl = imageRef.downloadUrl.await().toString()
            Result.Success(downloadUrl)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Deleta uma imagem do Firebase Storage a partir da URL
     * @param imageUrl URL da imagem a ser deletada
     */
    suspend fun deleteImage(imageUrl: String): Result<Unit> {
        return try {
            if (imageUrl.isNotEmpty() && imageUrl.contains("firebase")) {
                val imageRef = storage.getReferenceFromUrl(imageUrl)
                imageRef.delete().await()
            }
            Result.Success(Unit)
        } catch (_: Exception) {
            // Se a imagem não existir, não é um erro crítico
            Result.Success(Unit)
        }
    }
}
