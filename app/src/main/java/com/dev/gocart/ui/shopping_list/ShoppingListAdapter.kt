package com.dev.gocart.ui.shopping_list

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dev.gocart.databinding.ItemShoppingListBinding
import com.dev.gocart.model.ShoppingList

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

            // Mostrar placeholder sempre (imagem será carregada com Glide quando sincronizado)
            if (shoppingList.imageUrl.isNotEmpty()) {
                // Tentar carregar imagem da URL
                try {
                    // Usar Glide quando disponível
                    com.bumptech.glide.Glide.with(binding.root.context)
                        .load(shoppingList.imageUrl)
                        .centerCrop()
                        .into(binding.listImage)
                    binding.placeholderIcon.visibility = View.GONE
                } catch (_: Exception) {
                    binding.placeholderIcon.visibility = View.VISIBLE
                }
            } else {
                // Mostrar placeholder quando não há imagem
                binding.listImage.setImageDrawable(null)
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
