package com.dev.gocart.ui.edit_item

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.dev.gocart.R
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityEditItemBinding
import com.dev.gocart.model.ShoppingItem

class EditItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditItemBinding
    private var listId: Int = -1
    private var itemId: Int? = null
    private var currentItem: ShoppingItem? = null

    private val units = arrayOf("un", "kg", "g", "L", "mL", "dz", "cx", "pct")
    private val categories = arrayOf(
        "Frutas", "Verduras", "Legumes", "Carnes", "Laticínios",
        "Padaria", "Grãos", "Bebidas", "Limpeza", "Higiene", "Outros"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listId = intent.getIntExtra("LIST_ID", -1)
        if (listId == -1) {
            finish()
            return
        }

        itemId = intent.getIntExtra("ITEM_ID", -1).takeIf { it != -1 }
        currentItem = itemId?.let { id -> DataManager.shoppingItems.find { it.id == id } }

        setupToolbar()
        setupDropdowns()
        loadItemData()
        setupButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = if (currentItem != null) "Editar Item" else "Novo Item"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun setupDropdowns() {
        val unitAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, units)
        binding.unitAutoComplete.setAdapter(unitAdapter)

        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.categoryAutoComplete.setAdapter(categoryAdapter)
    }

    private fun loadItemData() {
        currentItem?.let { item ->
            binding.nameEditText.setText(item.name)
            binding.quantityEditText.setText(item.quantity.toString())
            binding.unitAutoComplete.setText(item.unit, false)
            binding.categoryAutoComplete.setText(item.category, false)
        }
    }

    private fun setupButtons() {
        binding.saveButton.setOnClickListener {
            saveItem()
        }
    }

    private fun saveItem() {
        val name = binding.nameEditText.text.toString().trim()
        val quantityStr = binding.quantityEditText.text.toString().trim()
        val unit = binding.unitAutoComplete.text.toString().trim()
        val category = binding.categoryAutoComplete.text.toString().trim()

        binding.nameInputLayout.error = null
        binding.quantityInputLayout.error = null
        binding.unitInputLayout.error = null
        binding.categoryInputLayout.error = null

        var hasError = false

        if (name.isEmpty()) {
            binding.nameInputLayout.error = "O nome do item não pode estar vazio"
            binding.nameEditText.requestFocus()
            hasError = true
        }

        if (quantityStr.isEmpty()) {
            binding.quantityInputLayout.error = "A quantidade não pode estar vazia"
            if (!hasError) binding.quantityEditText.requestFocus()
            hasError = true
        }

        val quantity = quantityStr.toDoubleOrNull()
        if (quantity == null || quantity <= 0) {
            binding.quantityInputLayout.error = "Digite uma quantidade válida"
            if (!hasError) binding.quantityEditText.requestFocus()
            hasError = true
        }

        if (unit.isEmpty()) {
            binding.unitInputLayout.error = "Selecione uma unidade"
            hasError = true
        }

        if (category.isEmpty()) {
            binding.categoryInputLayout.error = "Selecione uma categoria"
            hasError = true
        }

        if (hasError) return

        if (currentItem != null) {
            currentItem?.let { item ->
                val updatedItem = item.copy(
                    name = name,
                    quantity = quantity!!,
                    unit = unit,
                    category = category
                )
                DataManager.updateShoppingItem(updatedItem)
            }
            Toast.makeText(this, "Item atualizado com sucesso!", Toast.LENGTH_SHORT).show()
        } else {
            val newId = (DataManager.shoppingItems.maxOfOrNull { it.id } ?: 0) + 1
            val newItem = ShoppingItem(
                id = newId,
                listId = listId,
                name = name,
                quantity = quantity!!,
                unit = unit,
                category = category,
                isPurchased = false
            )
            DataManager.addShoppingItem(newItem)
            Toast.makeText(this, "Item adicionado com sucesso!", Toast.LENGTH_SHORT).show()
        }

        finish()
    }
}
