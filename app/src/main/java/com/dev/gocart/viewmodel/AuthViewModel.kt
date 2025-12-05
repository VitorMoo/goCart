package com.dev.gocart.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gocart.repository.AuthRepository
import com.dev.gocart.repository.Result
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _loginState = MutableLiveData<UiState<FirebaseUser>>()
    val loginState: LiveData<UiState<FirebaseUser>> = _loginState

    private val _registerState = MutableLiveData<UiState<FirebaseUser>>()
    val registerState: LiveData<UiState<FirebaseUser>> = _registerState

    private val _resetPasswordState = MutableLiveData<UiState<Unit>>()
    val resetPasswordState: LiveData<UiState<Unit>> = _resetPasswordState

    /**
     * Realiza login do usuário
     */
    fun login(email: String, password: String) {
        _loginState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = authRepository.login(email, password)) {
                    is Result.Success -> {
                        _loginState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _loginState.value = UiState.Error(getFirebaseErrorMessage(result.exception))
                    }
                }
            } catch (e: Exception) {
                _loginState.value = UiState.Error(getFirebaseErrorMessage(e))
            }
        }
    }

    /**
     * Registra um novo usuário
     */
    fun register(email: String, password: String, name: String) {
        _registerState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = authRepository.register(email, password, name)) {
                    is Result.Success -> {
                        _registerState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _registerState.value = UiState.Error(getFirebaseErrorMessage(result.exception))
                    }
                }
            } catch (e: Exception) {
                _registerState.value = UiState.Error(getFirebaseErrorMessage(e))
            }
        }
    }

    /**
     * Envia email de recuperação de senha
     */
    fun resetPassword(email: String) {
        _resetPasswordState.value = UiState.Loading

        viewModelScope.launch {
            try {
                when (val result = authRepository.resetPassword(email)) {
                    is Result.Success -> {
                        _resetPasswordState.value = UiState.Success(Unit)
                    }
                    is Result.Error -> {
                        _resetPasswordState.value = UiState.Error(getFirebaseErrorMessage(result.exception))
                    }
                }
            } catch (e: Exception) {
                _resetPasswordState.value = UiState.Error(getFirebaseErrorMessage(e))
            }
        }
    }

    /**
     * Realiza logout do usuário
     */
    fun logout() {
        authRepository.logout()
    }

    /**
     * Retorna o usuário atual logado
     */
    fun getCurrentUser(): FirebaseUser? {
        return authRepository.getCurrentUser()
    }

    /**
     * Converte erros do Firebase em mensagens amigáveis
     */
    private fun getFirebaseErrorMessage(exception: Exception): String {
        return when {
            exception.message?.contains("INVALID_LOGIN_CREDENTIALS") == true ||
            exception.message?.contains("INVALID_EMAIL") == true ||
            exception.message?.contains("wrong-password") == true ->
                "E-mail ou senha inválidos"

            exception.message?.contains("USER_NOT_FOUND") == true ||
            exception.message?.contains("user-not-found") == true ->
                "Usuário não encontrado"

            exception.message?.contains("EMAIL_EXISTS") == true ||
            exception.message?.contains("email-already-in-use") == true ->
                "Este e-mail já está cadastrado"

            exception.message?.contains("WEAK_PASSWORD") == true ||
            exception.message?.contains("weak-password") == true ->
                "A senha deve ter pelo menos 6 caracteres"

            exception.message?.contains("INVALID_EMAIL") == true ||
            exception.message?.contains("invalid-email") == true ->
                "E-mail inválido"

            exception.message?.contains("TOO_MANY_REQUESTS") == true ||
            exception.message?.contains("too-many-requests") == true ->
                "Muitas tentativas. Tente novamente mais tarde"

            exception.message?.contains("NETWORK") == true ||
            exception.message?.contains("network") == true ->
                "Erro de conexão. Verifique sua internet"

            else -> exception.message ?: "Erro desconhecido"
        }
    }
}
