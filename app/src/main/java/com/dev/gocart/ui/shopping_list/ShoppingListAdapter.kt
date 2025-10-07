package com.dev.gocart.ui.shopping_list

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.dev.gocart.databinding.ItemShoppingListBinding
import com.dev.gocart.model.ShoppingList
import com.dev.gocart.data.DataManager

class ShoppingListAdapter(
    private var lists: List<ShoppingList>,
    private val onEditClick: (ShoppingList) -> Unit,
    private val onDeleteClick: (ShoppingList) -> Unit,
    private val onItemClick: (ShoppingList) -> Unit
) : RecyclerView.Adapter<ShoppingListAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemShoppingListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(shoppingList: ShoppingList) {
            binding.listTitle.text = shoppingList.title

            // Contar itens da lista
            val itemCount = DataManager.shoppingItems.count { it.listId == shoppingList.id }
            binding.itemCount.text = if (itemCount == 1) {
                "1 item"
            } else {
                "$itemCount itens"
            }

            // Carregar imagem se existir
            if (!shoppingList.imageUri.isNullOrEmpty()) {
                try {
                    binding.listImage.setImageURI(shoppingList.imageUri.toUri())
                    binding.placeholderIcon.visibility = View.GONE
                } catch (_: Exception) {
                    binding.placeholderIcon.visibility = View.VISIBLE
                }
            } else {
                binding.listImage.setImageResource(android.R.color.transparent)
                binding.placeholderIcon.visibility = View.VISIBLE
            }

            // Botões de ação
            binding.editButton.setOnClickListener { onEditClick(shoppingList) }
            binding.deleteButton.setOnClickListener { onDeleteClick(shoppingList) }
            binding.root.setOnClickListener { onItemClick(shoppingList) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemShoppingListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(lists[position])
    }

    override fun getItemCount() = lists.size

    fun updateLists(newLists: List<ShoppingList>) {
        lists = newLists
        notifyDataSetChanged()
    }
}
