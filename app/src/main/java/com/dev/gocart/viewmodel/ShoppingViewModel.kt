package com.dev.gocart.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gocart.model.ListItem
import com.dev.gocart.model.ShoppingList
import com.dev.gocart.repository.Result
import com.dev.gocart.repository.ShoppingRepository
import com.dev.gocart.repository.StorageRepository
import kotlinx.coroutines.launch

class ShoppingViewModel(
    private val shoppingRepository: ShoppingRepository = ShoppingRepository(),
    private val storageRepository: StorageRepository = StorageRepository()
) : ViewModel() {

    private val _listsState = MutableLiveData<UiState<List<ShoppingList>>>()
    val listsState: LiveData<UiState<List<ShoppingList>>> = _listsState

    private val _itemsState = MutableLiveData<UiState<List<ListItem>>>()
    val itemsState: LiveData<UiState<List<ListItem>>> = _itemsState

    private val _addListState = MutableLiveData<UiState<String>>()
    val addListState: LiveData<UiState<String>> = _addListState

    private val _updateListState = MutableLiveData<UiState<Unit>>()
    val updateListState: LiveData<UiState<Unit>> = _updateListState

    private val _deleteListState = MutableLiveData<UiState<Unit>>()
    val deleteListState: LiveData<UiState<Unit>> = _deleteListState

    private val _addItemState = MutableLiveData<UiState<String>>()
    val addItemState: LiveData<UiState<String>> = _addItemState

    private val _updateItemState = MutableLiveData<UiState<Unit>>()
    val updateItemState: LiveData<UiState<Unit>> = _updateItemState

    private val _deleteItemState = MutableLiveData<UiState<Unit>>()
    val deleteItemState: LiveData<UiState<Unit>> = _deleteItemState

    private val _uploadImageState = MutableLiveData<UiState<String>>()
    val uploadImageState: LiveData<UiState<String>> = _uploadImageState

    private val _searchListsState = MutableLiveData<UiState<List<ShoppingList>>>()
    val searchListsState: LiveData<UiState<List<ShoppingList>>> = _searchListsState

    private val _searchItemsState = MutableLiveData<UiState<List<ListItem>>>()
    val searchItemsState: LiveData<UiState<List<ListItem>>> = _searchItemsState

    // ==================== LISTAS ====================

    /**
     * Carrega todas as listas do usuário
     */
    fun loadLists(userId: String) {
        _listsState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.getLists(userId)) {
                    is Result.Success -> {
                        // Ordenar alfabeticamente
                        val sortedLists = result.data.sortedBy { it.title.lowercase() }
                        _listsState.value = UiState.Success(sortedLists)
                    }
                    is Result.Error -> {
                        _listsState.value = UiState.Error(result.exception.message ?: "Erro ao carregar listas")
                    }
                }
            } catch (e: Exception) {
                _listsState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Adiciona uma nova lista de compras
     */
    fun addList(list: ShoppingList) {
        _addListState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.addList(list)) {
                    is Result.Success -> {
                        _addListState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _addListState.value = UiState.Error(result.exception.message ?: "Erro ao adicionar lista")
                    }
                }
            } catch (e: Exception) {
                _addListState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Adiciona uma nova lista com upload de imagem opcional
     */
    fun addListWithImage(list: ShoppingList, imageUri: Uri?, userId: String) {
        _addListState.value = UiState.Loading

        viewModelScope.launch {
            try {
                var imageUrl = ""

                // Se houver imagem, fazer upload primeiro
                if (imageUri != null) {
                    when (val uploadResult = storageRepository.uploadImage(imageUri, userId)) {
                        is Result.Success -> {
                            imageUrl = uploadResult.data
                        }
                        is Result.Error -> {
                            _addListState.value = UiState.Error("Erro ao enviar imagem: ${uploadResult.exception.message}")
                            return@launch
                        }
                    }
                }

                // Criar lista com a URL da imagem
                val listWithImage = list.copy(imageUrl = imageUrl)

                when (val result = shoppingRepository.addList(listWithImage)) {
                    is Result.Success -> {
                        _addListState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _addListState.value = UiState.Error(result.exception.message ?: "Erro ao adicionar lista")
                    }
                }
            } catch (e: Exception) {
                _addListState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Atualiza uma lista de compras existente
     */
    fun updateList(list: ShoppingList) {
        _updateListState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.updateList(list)) {
                    is Result.Success -> {
                        _updateListState.value = UiState.Success(Unit)
                    }
                    is Result.Error -> {
                        _updateListState.value = UiState.Error(result.exception.message ?: "Erro ao atualizar lista")
                    }
                }
            } catch (e: Exception) {
                _updateListState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Atualiza uma lista com upload de nova imagem opcional
     */
    fun updateListWithImage(list: ShoppingList, newImageUri: Uri?, userId: String, oldImageUrl: String) {
        _updateListState.value = UiState.Loading

        viewModelScope.launch {
            try {
                var imageUrl = list.imageUrl

                // Se houver nova imagem, fazer upload
                if (newImageUri != null) {
                    // Deletar imagem antiga se existir
                    if (oldImageUrl.isNotEmpty()) {
                        storageRepository.deleteImage(oldImageUrl)
                    }

                    when (val uploadResult = storageRepository.uploadImage(newImageUri, userId)) {
                        is Result.Success -> {
                            imageUrl = uploadResult.data
                        }
                        is Result.Error -> {
                            _updateListState.value = UiState.Error("Erro ao enviar imagem: ${uploadResult.exception.message}")
                            return@launch
                        }
                    }
                }

                // Atualizar lista com a nova URL da imagem
                val listWithImage = list.copy(imageUrl = imageUrl)

                when (val result = shoppingRepository.updateList(listWithImage)) {
                    is Result.Success -> {
                        _updateListState.value = UiState.Success(Unit)
                    }
                    is Result.Error -> {
                        _updateListState.value = UiState.Error(result.exception.message ?: "Erro ao atualizar lista")
                    }
                }
            } catch (e: Exception) {
                _updateListState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Deleta uma lista de compras e sua imagem (se existir)
     */
    fun deleteList(listId: String, imageUrl: String = "") {
        _deleteListState.value = UiState.Loading

        viewModelScope.launch {
            try {
                // Deletar imagem do Storage se existir
                if (imageUrl.isNotEmpty()) {
                    storageRepository.deleteImage(imageUrl)
                }

                when (val result = shoppingRepository.deleteList(listId)) {
                    is Result.Success -> {
                        _deleteListState.value = UiState.Success(Unit)
                    }
                    is Result.Error -> {
                        _deleteListState.value = UiState.Error(result.exception.message ?: "Erro ao deletar lista")
                    }
                }
            } catch (e: Exception) {
                _deleteListState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    // ==================== ITENS ====================

    /**
     * Carrega todos os itens de uma lista
     */
    fun loadItems(listId: String) {
        _itemsState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.getItems(listId)) {
                    is Result.Success -> {
                        _itemsState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _itemsState.value = UiState.Error(result.exception.message ?: "Erro ao carregar itens")
                    }
                }
            } catch (e: Exception) {
                _itemsState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Adiciona um item na lista
     */
    fun addItem(listId: String, item: ListItem) {
        _addItemState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.addItem(listId, item)) {
                    is Result.Success -> {
                        _addItemState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _addItemState.value = UiState.Error(result.exception.message ?: "Erro ao adicionar item")
                    }
                }
            } catch (e: Exception) {
                _addItemState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Atualiza um item (ex: marcar/desmarcar checkbox)
     */
    fun updateItem(listId: String, item: ListItem) {
        _updateItemState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.updateItem(listId, item)) {
                    is Result.Success -> {
                        _updateItemState.value = UiState.Success(Unit)
                    }
                    is Result.Error -> {
                        _updateItemState.value = UiState.Error(result.exception.message ?: "Erro ao atualizar item")
                    }
                }
            } catch (e: Exception) {
                _updateItemState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Marca/desmarca um item como comprado
     */
    fun toggleItemChecked(listId: String, item: ListItem) {
        val updatedItem = item.copy(isChecked = !item.isChecked)
        updateItem(listId, updatedItem)
    }

    /**
     * Deleta um item da lista
     */
    fun deleteItem(listId: String, itemId: String) {
        _deleteItemState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.deleteItem(listId, itemId)) {
                    is Result.Success -> {
                        _deleteItemState.value = UiState.Success(Unit)
                    }
                    is Result.Error -> {
                        _deleteItemState.value = UiState.Error(result.exception.message ?: "Erro ao deletar item")
                    }
                }
            } catch (e: Exception) {
                _deleteItemState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    // ==================== BUSCAS ====================

    /**
     * Busca listas por nome
     */
    fun searchLists(userId: String, query: String) {
        _searchListsState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.searchLists(userId, query)) {
                    is Result.Success -> {
                        _searchListsState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _searchListsState.value = UiState.Error(result.exception.message ?: "Erro na busca")
                    }
                }
            } catch (e: Exception) {
                _searchListsState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }

    /**
     * Busca itens por nome ou categoria
     */
    fun searchItems(listId: String, query: String) {
        _searchItemsState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = shoppingRepository.searchItems(listId, query)) {
                    is Result.Success -> {
                        _searchItemsState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _searchItemsState.value = UiState.Error(result.exception.message ?: "Erro na busca")
                    }
                }
            } catch (e: Exception) {
                _searchItemsState.value = UiState.Error(e.message ?: "Erro desconhecido")
            }
        }
    }
}
