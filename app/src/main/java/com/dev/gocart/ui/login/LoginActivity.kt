package com.dev.gocart.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.dev.gocart.R
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityLoginBinding
import com.dev.gocart.ui.register.RegisterActivity
import com.dev.gocart.ui.shopping_list.ShoppingListActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginButton.setOnClickListener {
            handleLogin()
        }

        binding.registerButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun handleLogin() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()

        binding.emailInputLayout.error = null
        binding.passwordInputLayout.error = null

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

        val user = DataManager.users.find { it.email.equals(email, ignoreCase = true) && it.password == password }

        if (user != null) {
            DataManager.currentUser = user // Define o usuário logado
            Toast.makeText(this, getString(R.string.welcome_user, user.name), Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ShoppingListActivity::class.java))
            finish()
        } else {
            binding.emailInputLayout.error = " "
            binding.passwordInputLayout.error = getString(R.string.error_invalid_credentials)
            binding.passwordEditText.requestFocus()
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
