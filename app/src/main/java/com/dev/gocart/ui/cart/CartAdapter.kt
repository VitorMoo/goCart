package com.dev.gocart.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dev.gocart.databinding.ItemCartBinding
import com.dev.gocart.model.CartItem
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private val cartItems: List<CartItem>,
    private val onQuantityChanged: (Int, Double) -> Unit,
    private val onRemoveItem: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cartItem: CartItem) {
            binding.productName.text = cartItem.product.name
            binding.productPrice.text = formatPrice(cartItem.product.price)
            binding.productUnit.text = "por ${cartItem.product.unit}"
            binding.quantity.text = formatQuantity(cartItem.quantity)
            binding.totalPrice.text = formatPrice(cartItem.getTotalPrice())

            binding.decreaseButton.setOnClickListener {
                val newQuantity = cartItem.quantity - 1.0
                if (newQuantity > 0) {
                    onQuantityChanged(cartItem.productId, newQuantity)
                }
            }

            binding.increaseButton.setOnClickListener {
                val newQuantity = cartItem.quantity + 1.0
                onQuantityChanged(cartItem.productId, newQuantity)
            }

            binding.removeButton.setOnClickListener {
                onRemoveItem(cartItem.productId)
            }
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItems[position])
    }

    override fun getItemCount() = cartItems.size
}

