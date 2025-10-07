package com.dev.gocart.ui.shopping_item

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.dev.gocart.R
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityShoppingItemBinding
import com.dev.gocart.model.ShoppingItemDisplay
import com.dev.gocart.ui.edit_item.EditItemActivity

class ShoppingItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShoppingItemBinding
    private lateinit var adapter: ShoppingItemAdapter
    private var listId: Int = -1
    private var allItems: List<ShoppingItemDisplay> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShoppingItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listId = intent.getIntExtra("LIST_ID", -1)
        if (listId == -1) {
            finish()
            return
        }

        val list = DataManager.shoppingLists.find { it.id == listId }

        setupToolbar(list?.title ?: "Itens da Lista")
        setupRecyclerView()
        updateUI()

        binding.addItemFab.setOnClickListener {
            val intent = Intent(this, EditItemActivity::class.java)
            intent.putExtra("LIST_ID", listId)
            startActivity(intent)
        }
    }

    private fun setupToolbar(title: String) {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            this.title = title
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_items, menu)

        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView

        searchView?.queryHint = "Buscar itens..."
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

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
        val items = getListItems()
        val displayList = mutableListOf<ShoppingItemDisplay>()

        val sortedItems = when (filterType) {
            1 -> items.sortedBy { it.name.lowercase() }
            2 -> items.sortedByDescending { it.name.lowercase() }
            3 -> {
                val purchased = items.filter { it.isPurchased }.sortedBy { it.name.lowercase() }
                val notPurchased = items.filter { !it.isPurchased }.sortedBy { it.name.lowercase() }
                purchased + notPurchased
            }
            4 -> {
                val notPurchased = items.filter { !it.isPurchased }.sortedBy { it.name.lowercase() }
                val purchased = items.filter { it.isPurchased }.sortedBy { it.name.lowercase() }
                notPurchased + purchased
            }
            else -> {
                allItems = getSortedAndGroupedItems()
                adapter.updateItems(allItems)
                return
            }
        }

        sortedItems.forEach { item ->
            displayList.add(ShoppingItemDisplay.Item(item))
        }

        allItems = displayList
        adapter.updateItems(allItems)
    }

    private fun filterItems(query: String) {
        if (query.isEmpty()) {
            allItems = getSortedAndGroupedItems()
        } else {
            val items = getListItems()
            val filteredItems = items.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }

            // Converter para ShoppingItemDisplay
            allItems = filteredItems
                .sortedBy { it.name.lowercase() }
                .map { ShoppingItemDisplay.Item(it) }
        }

        adapter.updateItems(allItems)
    }

    private fun setupRecyclerView() {
        adapter = ShoppingItemAdapter(
            items = emptyList(),
            onPurchasedChanged = { item, isPurchased ->
                updateItemPurchased(item, isPurchased)
            },
            onEditClick = { item ->
                val intent = Intent(this, EditItemActivity::class.java)
                intent.putExtra("LIST_ID", listId)
                intent.putExtra("ITEM_ID", item.id)
                startActivity(intent)
            },
            onDeleteClick = { item ->
                showDeleteConfirmation(item)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun getListItems(): List<com.dev.gocart.model.ShoppingItem> {
        return DataManager.getCurrentUserShoppingItems(listId)
    }

    private fun getSortedAndGroupedItems(): List<ShoppingItemDisplay> {
        val items = getListItems()

        val notPurchased = items.filter { !it.isPurchased }
        val purchased = items.filter { it.isPurchased }

        val displayList = mutableListOf<ShoppingItemDisplay>()
        if (notPurchased.isNotEmpty()) {
            val groupedByCategory = notPurchased.groupBy { it.category }

            val sortedCategories = groupedByCategory.keys.sortedBy { it.lowercase() }

            sortedCategories.forEach { category ->
                displayList.add(ShoppingItemDisplay.CategoryHeader(category))

                groupedByCategory[category]
                    ?.sortedBy { it.name.lowercase() }
                    ?.forEach { item ->
                        displayList.add(ShoppingItemDisplay.Item(item))
                    }
            }
        }

        if (purchased.isNotEmpty()) {
            if (notPurchased.isNotEmpty()) {
                displayList.add(ShoppingItemDisplay.CategoryHeader("✓ Itens Comprados"))
            }

            purchased.sortedBy { it.name.lowercase() }
                .forEach { item ->
                    displayList.add(ShoppingItemDisplay.Item(item))
                }
        }

        return displayList
    }

    private fun updateItemPurchased(item: com.dev.gocart.model.ShoppingItem, isPurchased: Boolean) {
        val index = DataManager.shoppingItems.indexOfFirst { it.id == item.id }
        if (index != -1) {
            DataManager.shoppingItems[index] = item.copy(isPurchased = isPurchased)
            updateUI()
        }
    }

    private fun showDeleteConfirmation(item: com.dev.gocart.model.ShoppingItem) {
        AlertDialog.Builder(this)
            .setTitle("Excluir item")
            .setMessage("Tem certeza que deseja excluir \"${item.name}\"?")
            .setPositiveButton("Excluir") { _, _ ->
                DataManager.shoppingItems.remove(item)
                updateUI()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun updateUI() {
        allItems = getSortedAndGroupedItems()

        if (allItems.isEmpty()) {
            binding.emptyView.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.emptyView.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
            adapter.updateItems(allItems)
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}
