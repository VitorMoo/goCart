package com.dev.gocart.ui.shopping_item

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.dev.gocart.R
import com.dev.gocart.databinding.ActivityShoppingItemBinding
import com.dev.gocart.model.ListItem
import com.dev.gocart.model.ShoppingItemDisplay
import com.dev.gocart.viewmodel.ShoppingViewModel
import com.dev.gocart.viewmodel.UiState

class ShoppingItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShoppingItemBinding
    private lateinit var adapter: ShoppingItemAdapter
    private val shoppingViewModel: ShoppingViewModel by viewModels()

    private var listId: String = ""
    private var listTitle: String = ""
    private var allItems: List<ListItem> = emptyList()
    private var displayItems: List<ShoppingItemDisplay> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShoppingItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listId = intent.getStringExtra("LIST_ID") ?: ""
        listTitle = intent.getStringExtra("LIST_TITLE") ?: "Itens da Lista"

        if (listId.isEmpty()) {
            finish()
            return
        }

        setupToolbar()
        setupRecyclerView()
        observeViewModel()
        loadItems()

        binding.addItemFab.setOnClickListener {
            showAddItemDialog()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = listTitle
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun observeViewModel() {
        shoppingViewModel.itemsState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is UiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    allItems = state.data
                    updateUI()
                }
                is UiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        shoppingViewModel.addItemState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    Toast.makeText(this, "Item adicionado!", Toast.LENGTH_SHORT).show()
                    loadItems()
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }

        shoppingViewModel.updateItemState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    loadItems() // Recarregar para atualizar visual
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }

        shoppingViewModel.deleteItemState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    Toast.makeText(this, "Item excluído!", Toast.LENGTH_SHORT).show()
                    loadItems()
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }

    private fun loadItems() {
        shoppingViewModel.loadItems(listId)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_items, menu)

        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView

        searchView?.queryHint = "Buscar itens..."
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterItems(newText ?: "")
                return true
            }
        })

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter -> {
                showFilterDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showFilterDialog() {
        val options = arrayOf(
            "Padrão (Por categoria)",
            "Alfabética (A-Z)",
            "Alfabética (Z-A)",
            "Comprados primeiro",
            "Não comprados primeiro"
        )
        var selectedOption = 0

        AlertDialog.Builder(this)
            .setTitle("Ordenar itens")
            .setSingleChoiceItems(options, selectedOption) { _, which ->
                selectedOption = which
            }
            .setPositiveButton("Aplicar") { _, _ ->
                applyFilter(selectedOption)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun applyFilter(filterType: Int) {
        val sortedItems = when (filterType) {
            1 -> allItems.sortedBy { it.name.lowercase() }
            2 -> allItems.sortedByDescending { it.name.lowercase() }
            3 -> {
                val checked = allItems.filter { it.isChecked }.sortedBy { it.name.lowercase() }
                val notChecked = allItems.filter { !it.isChecked }.sortedBy { it.name.lowercase() }
                checked + notChecked
            }
            4 -> {
                val notChecked = allItems.filter { !it.isChecked }.sortedBy { it.name.lowercase() }
                val checked = allItems.filter { it.isChecked }.sortedBy { it.name.lowercase() }
                notChecked + checked
            }
            else -> {
                displayItems = getSortedAndGroupedItems(allItems)
                adapter.updateItems(displayItems)
                return
            }
        }

        displayItems = sortedItems.map { ShoppingItemDisplay.Item(it) }
        adapter.updateItems(displayItems)
    }

    private fun filterItems(query: String) {
        val filteredItems = if (query.isEmpty()) {
            allItems
        } else {
            allItems.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }

        displayItems = if (query.isEmpty()) {
            getSortedAndGroupedItems(filteredItems)
        } else {
            filteredItems.sortedBy { it.name.lowercase() }.map { ShoppingItemDisplay.Item(it) }
        }

        adapter.updateItems(displayItems)
    }

    private fun setupRecyclerView() {
        adapter = ShoppingItemAdapter(
            items = emptyList(),
            onCheckedChanged = { item, isChecked ->
                // Atualizar item no Firebase
                val updatedItem = item.copy(isChecked = isChecked)
                shoppingViewModel.updateItem(listId, updatedItem)
            },
            onEditClick = { item ->
                showEditItemDialog(item)
            },
            onDeleteClick = { item ->
                showDeleteConfirmation(item)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    /**
     * Agrupa itens por categoria e ordena alfabeticamente
     * Itens não comprados aparecem primeiro, depois os comprados
     */
    private fun getSortedAndGroupedItems(items: List<ListItem>): List<ShoppingItemDisplay> {
        val notChecked = items.filter { !it.isChecked }
        val checked = items.filter { it.isChecked }

        val displayList = mutableListOf<ShoppingItemDisplay>()

        // Itens não comprados agrupados por categoria
        if (notChecked.isNotEmpty()) {
            val groupedByCategory = notChecked.groupBy { it.category }
            val sortedCategories = groupedByCategory.keys.sortedBy { it.lowercase() }

            sortedCategories.forEach { category ->
                displayList.add(ShoppingItemDisplay.CategoryHeader(category.ifEmpty { "Sem categoria" }))

                groupedByCategory[category]
                    ?.sortedBy { it.name.lowercase() }
                    ?.forEach { item ->
                        displayList.add(ShoppingItemDisplay.Item(item))
                    }
            }
        }

        // Itens comprados em seção separada
        if (checked.isNotEmpty()) {
            displayList.add(ShoppingItemDisplay.CategoryHeader("✓ Itens Comprados"))

            checked.sortedBy { it.name.lowercase() }
                .forEach { item ->
                    displayList.add(ShoppingItemDisplay.Item(item))
                }
        }

        return displayList
    }

    private fun showAddItemDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_item, null)
        val nameInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.nameEditText)
        val quantityInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.quantityEditText)
        val unitInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.unitEditText)
        val categoryInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.categoryEditText)

        AlertDialog.Builder(this)
            .setTitle("Adicionar Item")
            .setView(dialogView)
            .setPositiveButton("Adicionar") { _, _ ->
                val name = nameInput?.text.toString().trim()
                val quantity = quantityInput?.text.toString().toDoubleOrNull() ?: 1.0
                val unit = unitInput?.text.toString().trim().ifEmpty { "un" }
                val category = categoryInput?.text.toString().trim().ifEmpty { "Geral" }

                if (name.isNotEmpty()) {
                    val newItem = ListItem(
                        name = name,
                        quantity = quantity,
                        unit = unit,
                        category = category,
                        isChecked = false
                    )
                    shoppingViewModel.addItem(listId, newItem)
                } else {
                    Toast.makeText(this, "Nome do item é obrigatório", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showEditItemDialog(item: ListItem) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_item, null)
        val nameInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.nameEditText)
        val quantityInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.quantityEditText)
        val unitInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.unitEditText)
        val categoryInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.categoryEditText)

        // Preencher com dados atuais
        nameInput?.setText(item.name)
        quantityInput?.setText(if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString())
        unitInput?.setText(item.unit)
        categoryInput?.setText(item.category)

        AlertDialog.Builder(this)
            .setTitle("Editar Item")
            .setView(dialogView)
            .setPositiveButton("Salvar") { _, _ ->
                val name = nameInput?.text.toString().trim()
                val quantity = quantityInput?.text.toString().toDoubleOrNull() ?: 1.0
                val unit = unitInput?.text.toString().trim().ifEmpty { "un" }
                val category = categoryInput?.text.toString().trim().ifEmpty { "Geral" }

                if (name.isNotEmpty()) {
                    val updatedItem = item.copy(
                        name = name,
                        quantity = quantity,
                        unit = unit,
                        category = category
                    )
                    shoppingViewModel.updateItem(listId, updatedItem)
                } else {
                    Toast.makeText(this, "Nome do item é obrigatório", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showDeleteConfirmation(item: ListItem) {
        AlertDialog.Builder(this)
            .setTitle("Excluir Item")
            .setMessage("Tem certeza que deseja excluir \"${item.name}\"?")
            .setPositiveButton("Excluir") { _, _ ->
                shoppingViewModel.deleteItem(listId, item.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun updateUI() {
        displayItems = getSortedAndGroupedItems(allItems)

        if (displayItems.isEmpty()) {
            binding.emptyView.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.emptyView.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
            adapter.updateItems(displayItems)
        }
    }

    override fun onResume() {
        super.onResume()
        loadItems()
    }
}
