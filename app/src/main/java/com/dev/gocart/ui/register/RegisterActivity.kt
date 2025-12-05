package com.dev.gocart.ui.register

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.dev.gocart.R
import com.dev.gocart.databinding.ActivityRegisterBinding
import com.dev.gocart.viewmodel.AuthViewModel
import com.dev.gocart.viewmodel.UiState

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.registerButton.setOnClickListener {
            handleRegistration()
        }

        binding.backButton.setOnClickListener {
            finish()
        }

        // Botão de voltar para login
        binding.loginButton.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        authViewModel.registerState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    showLoading(true)
                    clearErrors()
                }
                is UiState.Success -> {
                    showLoading(false)
                    Toast.makeText(this, getString(R.string.success_registration), Toast.LENGTH_LONG).show()
                    finish() // Volta para a tela de login
                }
                is UiState.Error -> {
                    showLoading(false)
                    handleFirebaseError(state.message)
                }
            }
        }
    }

    private fun handleRegistration() {
        val name = binding.nameEditText.text.toString().trim()
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()
        val confirmPassword = binding.confirmPasswordEditText.text.toString()

        if (!validateInputs(name, email, password, confirmPassword)) {
            return
        }

        // Registrar via Firebase
        authViewModel.register(email, password, name)
    }

    private fun validateInputs(name: String, email: String, pass: String, confirmPass: String): Boolean {
        // Limpar erros anteriores
        clearErrors()

        if (name.isEmpty()) {
            binding.nameInputLayout.error = getString(R.string.error_name_empty)
            binding.nameEditText.requestFocus()
            return false
        }

        if (name.length < 2) {
            binding.nameInputLayout.error = getString(R.string.error_name_too_short)
            binding.nameEditText.requestFocus()
            return false
        }

        if (email.isEmpty()) {
            binding.emailInputLayout.error = getString(R.string.error_email_empty)
            binding.emailEditText.requestFocus()
            return false
        }

        if (!isValidEmail(email)) {
            binding.emailInputLayout.error = getString(R.string.error_email_invalid)
            binding.emailEditText.requestFocus()
            return false
        }

        if (pass.isEmpty()) {
            binding.passwordInputLayout.error = getString(R.string.error_password_empty)
            binding.passwordEditText.requestFocus()
            return false
        }

        if (pass.length < 6) {
            binding.passwordInputLayout.error = getString(R.string.error_password_too_short)
            binding.passwordEditText.requestFocus()
            return false
        }

        if (confirmPass.isEmpty()) {
            binding.confirmPasswordInputLayout.error = getString(R.string.error_confirm_password_empty)
            binding.confirmPasswordEditText.requestFocus()
            return false
        }

        if (pass != confirmPass) {
            binding.confirmPasswordInputLayout.error = getString(R.string.error_passwords_not_match)
            binding.confirmPasswordEditText.requestFocus()
            return false
        }

        return true
    }

    private fun clearErrors() {
        binding.nameInputLayout.error = null
        binding.emailInputLayout.error = null
        binding.passwordInputLayout.error = null
        binding.confirmPasswordInputLayout.error = null
    }

    /**
     * Trata erros do Firebase e mostra no campo apropriado
     */
    private fun handleFirebaseError(errorMessage: String) {
        when {
            errorMessage.contains("e-mail", ignoreCase = true) ||
            errorMessage.contains("email", ignoreCase = true) ||
            errorMessage.contains("cadastrado", ignoreCase = true) -> {
                binding.emailInputLayout.error = errorMessage
                binding.emailEditText.requestFocus()
            }
            errorMessage.contains("senha", ignoreCase = true) ||
            errorMessage.contains("password", ignoreCase = true) -> {
                binding.passwordInputLayout.error = errorMessage
                binding.passwordEditText.requestFocus()
            }
            else -> {
                // Erro genérico - mostrar como Toast
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.registerButton.isEnabled = !show
        binding.nameEditText.isEnabled = !show
        binding.emailEditText.isEnabled = !show
        binding.passwordEditText.isEnabled = !show
        binding.confirmPasswordEditText.isEnabled = !show
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
