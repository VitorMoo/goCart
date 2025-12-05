package com.dev.gocart.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.dev.gocart.R
import com.dev.gocart.databinding.ActivityLoginBinding
import com.dev.gocart.ui.register.RegisterActivity
import com.dev.gocart.ui.shopping_list.ShoppingListActivity
import com.dev.gocart.viewmodel.AuthViewModel
import com.dev.gocart.viewmodel.UiState

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Verifica se já está logado
        if (authViewModel.getCurrentUser() != null) {
            navigateToShoppingList()
            return
        }

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.loginButton.setOnClickListener {
            handleLogin()
        }

        binding.registerButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.forgotPasswordButton.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun observeViewModel() {
        authViewModel.loginState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    showLoading(true)
                }
                is UiState.Success -> {
                    showLoading(false)
                    Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show()
                    navigateToShoppingList()
                }
                is UiState.Error -> {
                    showLoading(false)
                    binding.passwordInputLayout.error = state.message
                }
            }
        }

        authViewModel.resetPasswordState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    showLoading(true)
                }
                is UiState.Success -> {
                    showLoading(false)
                    Toast.makeText(this, getString(R.string.reset_password_email_sent), Toast.LENGTH_LONG).show()
                }
                is UiState.Error -> {
                    showLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun handleLogin() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()

        // Limpar erros anteriores
        binding.emailInputLayout.error = null
        binding.passwordInputLayout.error = null

        // Validações
        if (email.isEmpty()) {
            binding.emailInputLayout.error = getString(R.string.error_email_empty)
            binding.emailEditText.requestFocus()
            return
        }

        if (!isValidEmail(email)) {
            binding.emailInputLayout.error = getString(R.string.error_email_invalid)
            binding.emailEditText.requestFocus()
            return
        }

        if (password.isEmpty()) {
            binding.passwordInputLayout.error = getString(R.string.error_password_empty)
            binding.passwordEditText.requestFocus()
            return
        }

        // Realizar login via Firebase
        authViewModel.login(email, password)
    }

    private fun showForgotPasswordDialog() {
        val email = binding.emailEditText.text.toString().trim()

        if (email.isEmpty() || !isValidEmail(email)) {
            binding.emailInputLayout.error = getString(R.string.error_enter_email_for_reset)
            binding.emailEditText.requestFocus()
            return
        }

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.forgot_password_title)
            .setMessage(getString(R.string.forgot_password_message, email))
            .setPositiveButton(R.string.send) { _, _ ->
                authViewModel.resetPassword(email)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun navigateToShoppingList() {
        startActivity(Intent(this, ShoppingListActivity::class.java))
        finish()
    }

    private fun showLoading(show: Boolean) {
        binding.loginButton.isEnabled = !show
        binding.registerButton.isEnabled = !show
        binding.progressBar?.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
