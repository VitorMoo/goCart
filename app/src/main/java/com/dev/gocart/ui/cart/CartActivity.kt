package com.dev.gocart.ui.cart

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.dev.gocart.R
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityCartBinding
import com.dev.gocart.ui.checkout.CheckoutActivity
import java.text.NumberFormat
import java.util.Locale

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        updateUI()

        binding.checkoutButton.setOnClickListener {
            startActivity(Intent(this, CheckoutActivity::class.java))
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Meu Carrinho"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(
            cartItems = DataManager.cart,
            onQuantityChanged = { productId, newQuantity ->
                DataManager.updateCartItemQuantity(productId, newQuantity)
                updateUI()
            },
            onRemoveItem = { productId ->
                DataManager.removeFromCart(productId)
                updateUI()
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun updateUI() {
        if (DataManager.cart.isEmpty()) {
            binding.emptyView.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
            binding.totalLayout.visibility = View.GONE
        } else {
            binding.emptyView.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
            binding.totalLayout.visibility = View.VISIBLE

            val total = DataManager.getCartTotal()
            val itemCount = DataManager.getCartItemCount()

            binding.totalPrice.text = formatPrice(total)
            binding.itemCountText.text = "$itemCount ${if (itemCount == 1) "item" else "itens"} no carrinho"

            adapter.notifyDataSetChanged()
        }
    }

    private fun formatPrice(price: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        return format.format(price)
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}
