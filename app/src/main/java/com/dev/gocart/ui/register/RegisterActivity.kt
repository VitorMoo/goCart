package com.dev.gocart.ui.register

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import com.dev.gocart.R
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityRegisterBinding
import com.dev.gocart.model.User

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.registerButton.setOnClickListener {
            handleRegistration()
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

        val newUser = User(
            id = (DataManager.users.maxOfOrNull { it.id } ?: 0) + 1,
            name = name,
            email = email,
            password = password
        )

        DataManager.addUser(newUser)
        Toast.makeText(this, getString(R.string.success_registration), Toast.LENGTH_LONG).show()
        finish()
    }

    private fun validateInputs(name: String, email: String, pass: String, confirmPass: String): Boolean {
        binding.nameInputLayout.error = null
        binding.emailInputLayout.error = null
        binding.passwordInputLayout.error = null
        binding.confirmPasswordInputLayout.error = null

        if (name.isEmpty()) {
            binding.nameInputLayout.error = getString(R.string.error_name_empty)
            binding.nameEditText.requestFocus()
            return false
        }

        if (!isValidEmail(email)) {
            binding.emailInputLayout.error = getString(R.string.error_email_invalid)
            binding.emailEditText.requestFocus()
            return false
        }

        if (DataManager.users.any { it.email.equals(email, ignoreCase = true) }) {
            binding.emailInputLayout.error = getString(R.string.error_email_exists)
            binding.emailEditText.requestFocus()
            return false
        }

        val passwordError = getPasswordValidationError(pass)
        if (passwordError != null) {
            binding.passwordInputLayout.error = passwordError
            binding.passwordEditText.requestFocus()
            return false
        }

        if (pass != confirmPass) {
            binding.confirmPasswordInputLayout.error = getString(R.string.error_passwords_not_match)
            binding.confirmPasswordEditText.requestFocus()
            return false
        }

        return true
    }

    private fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun getPasswordValidationError(password: String): String? {
        if (password.length < 8) {
            return getString(R.string.error_password_too_short)
        }
        if (!password.any { it.isDigit() }) {
            return getString(R.string.error_password_no_digit)
        }
        if (!password.any { it.isUpperCase() }) {
            return getString(R.string.error_password_no_uppercase)
        }
        if (!password.any { it.isLowerCase() }) {
            return getString(R.string.error_password_no_lowercase)
        }
        if (!password.any { !it.isLetterOrDigit() }) {
            return getString(R.string.error_password_no_special)
        }
        return null
    }
}
