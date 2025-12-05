package com.dev.gocart.ui.shopping_item

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dev.gocart.R
import com.dev.gocart.databinding.ItemCategoryHeaderBinding
import com.dev.gocart.databinding.ItemShoppingItemBinding
import com.dev.gocart.model.ListItem
import com.dev.gocart.model.ShoppingItemDisplay
import java.util.Locale

class ShoppingItemAdapter(
    private var items: List<ShoppingItemDisplay>,
    private val onCheckedChanged: (ListItem, Boolean) -> Unit,
    private val onEditClick: (ListItem) -> Unit,
    private val onDeleteClick: (ListItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_ITEM = 1
    }

    inner class CategoryHeaderViewHolder(private val binding: ItemCategoryHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(categoryName: String) {
            binding.categoryName.text = categoryName
        }
    }

    inner class ItemViewHolder(private val binding: ItemShoppingItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ListItem) {
            binding.itemName.text = item.name

            // Formatar quantidade
            val quantityText = if (item.quantity % 1.0 == 0.0) {
                "${item.quantity.toInt()} ${item.unit}"
            } else {
                String.format(Locale.getDefault(), "%.2f %s", item.quantity, item.unit)
            }
            binding.itemQuantity.text = quantityText

            binding.itemCategory.text = item.category

            // Configurar checkbox
            binding.purchasedCheckbox.setOnCheckedChangeListener(null)
            binding.purchasedCheckbox.isChecked = item.isChecked

            // Aplicar estilo visual baseado no estado
            updateCheckedStyle(item.isChecked)

            binding.purchasedCheckbox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked != item.isChecked) {
                    onCheckedChanged(item, isChecked)
                }
            }

            binding.editButton.setOnClickListener { onEditClick(item) }
            binding.deleteButton.setOnClickListener { onDeleteClick(item) }
        }

        private fun updateCheckedStyle(isChecked: Boolean) {
            if (isChecked) {
                // Fundo verde claro no card
                binding.cardView.setCardBackgroundColor(
                    binding.root.context.getColor(R.color.colorCheckedBackground)
                )

                // Mostrar badge "COMPRADO"
                binding.purchasedBadge.visibility = View.VISIBLE

                // Texto riscado e com opacidade
                binding.itemName.paintFlags = binding.itemName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.itemName.alpha = 0.6f
                binding.itemQuantity.alpha = 0.6f
                binding.itemCategory.alpha = 0.6f

            } else {
                // Fundo branco normal
                binding.cardView.setCardBackgroundColor(
                    binding.root.context.getColor(R.color.colorSurface)
                )

                // Esconder badge "COMPRADO"
                binding.purchasedBadge.visibility = View.GONE

                // Texto normal sem riscar
                binding.itemName.paintFlags = binding.itemName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.itemName.alpha = 1.0f
                binding.itemQuantity.alpha = 1.0f
                binding.itemCategory.alpha = 1.0f
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is ShoppingItemDisplay.CategoryHeader -> VIEW_TYPE_HEADER
            is ShoppingItemDisplay.Item -> VIEW_TYPE_ITEM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val binding = ItemCategoryHeaderBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                CategoryHeaderViewHolder(binding)
            }
            else -> {
                val binding = ItemShoppingItemBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                ItemViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ShoppingItemDisplay.CategoryHeader -> {
                (holder as CategoryHeaderViewHolder).bind(item.categoryName)
            }
            is ShoppingItemDisplay.Item -> {
                (holder as ItemViewHolder).bind(item.item)
            }
        }
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<ShoppingItemDisplay>) {
        items = newItems
        notifyDataSetChanged()
    }
}
