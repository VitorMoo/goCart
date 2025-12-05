package com.dev.gocart.repository

import com.dev.gocart.model.ListItem
import com.dev.gocart.model.ShoppingList
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ShoppingRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val listsCollection = firestore.collection("shopping_lists")

    /**
     * Retorna todas as listas do usuário especificado
     */
    suspend fun getLists(userId: String): Result<List<ShoppingList>> {
        return try {
            val snapshot = listsCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val lists = snapshot.toObjects(ShoppingList::class.java)
            Result.Success(lists)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Cria uma nova lista de compras
     */
    suspend fun addList(list: ShoppingList): Result<String> {
        return try {
            val documentRef = listsCollection.add(list).await()
            Result.Success(documentRef.id)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Atualiza uma lista de compras existente
     */
    suspend fun updateList(list: ShoppingList): Result<Unit> {
        return try {
            listsCollection.document(list.id).set(list).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Apaga uma lista de compras e todos os seus itens
     */
    suspend fun deleteList(listId: String): Result<Unit> {
        return try {
            // Primeiro, deletar todos os itens da sub-coleção
            val itemsSnapshot = listsCollection
                .document(listId)
                .collection("items")
                .get()
                .await()

            for (document in itemsSnapshot.documents) {
                document.reference.delete().await()
            }

            // Depois, deletar a lista
            listsCollection.document(listId).delete().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Busca uma lista pelo ID
     */
    suspend fun getListById(listId: String): Result<ShoppingList?> {
        return try {
            val document = listsCollection.document(listId).get().await()
            val list = document.toObject(ShoppingList::class.java)
            Result.Success(list)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Retorna todos os itens de uma lista específica
     */
    suspend fun getItems(listId: String): Result<List<ListItem>> {
        return try {
            val snapshot = listsCollection
                .document(listId)
                .collection("items")
                .get()
                .await()

            val items = snapshot.toObjects(ListItem::class.java)
            Result.Success(items)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Adiciona um item na sub-coleção 'items' da lista
     */
    suspend fun addItem(listId: String, item: ListItem): Result<String> {
        return try {
            val documentRef = listsCollection
                .document(listId)
                .collection("items")
                .add(item)
                .await()

            Result.Success(documentRef.id)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Atualiza um item existente (ex: marcar checkbox)
     */
    suspend fun updateItem(listId: String, item: ListItem): Result<Unit> {
        return try {
            listsCollection
                .document(listId)
                .collection("items")
                .document(item.id)
                .set(item)
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Remove um item da lista
     */
    suspend fun deleteItem(listId: String, itemId: String): Result<Unit> {
        return try {
            listsCollection
                .document(listId)
                .collection("items")
                .document(itemId)
                .delete()
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // ==================== BUSCAS ====================

    /**
     * Busca listas do usuário por nome (filtragem local após busca)
     * Firestore não suporta busca "contains", então buscamos todas e filtramos
     */
    suspend fun searchLists(userId: String, query: String): Result<List<ShoppingList>> {
        return try {
            val snapshot = listsCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val allLists = snapshot.toObjects(ShoppingList::class.java)

            // Filtrar localmente por título (case-insensitive)
            val filteredLists = if (query.isBlank()) {
                allLists
            } else {
                allLists.filter { list ->
                    list.title.contains(query, ignoreCase = true)
                }
            }

            // Ordenar alfabeticamente
            val sortedLists = filteredLists.sortedBy { it.title.lowercase() }

            Result.Success(sortedLists)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Busca itens de uma lista por nome ou categoria (filtragem local)
     */
    suspend fun searchItems(listId: String, query: String): Result<List<ListItem>> {
        return try {
            val snapshot = listsCollection
                .document(listId)
                .collection("items")
                .get()
                .await()

            val allItems = snapshot.toObjects(ListItem::class.java)

            // Filtrar localmente por nome ou categoria (case-insensitive)
            val filteredItems = if (query.isBlank()) {
                allItems
            } else {
                allItems.filter { item ->
                    item.name.contains(query, ignoreCase = true) ||
                            item.category.contains(query, ignoreCase = true)
                }
            }

            // Ordenar alfabeticamente
            val sortedItems = filteredItems.sortedBy { it.name.lowercase() }

            Result.Success(sortedItems)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
