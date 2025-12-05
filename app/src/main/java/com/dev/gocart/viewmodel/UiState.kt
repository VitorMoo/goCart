package com.dev.gocart.viewmodel

/**
 * Sealed class para representar o estado da UI
 */
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<out T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

