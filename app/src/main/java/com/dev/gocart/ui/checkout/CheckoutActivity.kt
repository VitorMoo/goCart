package com.dev.gocart.ui.checkout

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.dev.gocart.R
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityCheckoutBinding
import com.dev.gocart.ui.products.ProductListActivity
import java.text.NumberFormat
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadCheckoutInfo()

        binding.confirmButton.setOnClickListener {
            processCheckout()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Finalizar Compra"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun loadCheckoutInfo() {
        val user = DataManager.currentUser
        binding.userName.text = user?.name ?: "Usuário"
        binding.userEmail.text = user?.email ?: ""

        val itemCount = DataManager.getCartItemCount()
        binding.itemCount.text = "$itemCount ${if (itemCount == 1) "item" else "itens"}"

        val productsList = DataManager.cart.joinToString("\n") { cartItem ->
            "• ${cartItem.product.name} (${formatQuantity(cartItem.quantity)} ${cartItem.product.unit}) - ${formatPrice(cartItem.getTotalPrice())}"
        }
        binding.productsList.text = productsList

        val total = DataManager.getCartTotal()
        binding.totalPrice.text = formatPrice(total)
    }

    private fun processCheckout() {
        if (!validateFields()) {
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirmar Pedido")
            .setMessage("Deseja finalizar a compra no valor de ${binding.totalPrice.text}?")
            .setPositiveButton("Confirmar") { _, _ ->
                completeCheckout()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun validateFields() : Boolean {
        val address = binding.addressEditText.text.toString().trim()
        val paymentMethod = when (binding.paymentMethodGroup.checkedRadioButtonId) {
            R.id.creditCardRadio -> "Cartão de Crédito"
            R.id.debitCardRadio -> "Cartão de Débito"
            R.id.pixRadio -> "PIX"
            R.id.cashRadio -> "Dinheiro"
            else -> null
        }

        binding.addressInputLayout.error = null

        if (address.isEmpty()) {
            binding.addressInputLayout.error = "Por favor, informe o endereço de entrega"
            binding.addressEditText.requestFocus()
            return false
        }

        if (paymentMethod == null) {
            Toast.makeText(this, "Por favor, selecione uma forma de pagamento", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun completeCheckout() {
        val total = DataManager.getCartTotal()
        DataManager.clearCart()

        AlertDialog.Builder(this)
            .setTitle("Pedido Realizado!")
            .setMessage("Seu pedido no valor de ${formatPrice(total)} foi realizado com sucesso!\n\nEm breve você receberá em seu endereço.")
            .setPositiveButton("OK") { _, _ ->
                val intent = Intent(this, ProductListActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun formatPrice(price: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        return format.format(price)
    }

    private fun formatQuantity(quantity: Double): String {
        return if (quantity % 1.0 == 0.0) {
            quantity.toInt().toString()
        } else {
            String.format(Locale.getDefault(), "%.2f", quantity)
        }
    }
}
