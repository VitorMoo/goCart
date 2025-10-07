package com.dev.gocart.ui.shopping_list

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.dev.gocart.R
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityShoppingListBinding
import com.dev.gocart.ui.edit_list.EditListActivity
import com.dev.gocart.ui.login.LoginActivity
import com.dev.gocart.ui.shopping_item.ShoppingItemActivity
import com.dev.gocart.ui.products.ProductListActivity

class ShoppingListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShoppingListBinding
    private lateinit var adapter: ShoppingListAdapter
    private var allLists: List<com.dev.gocart.model.ShoppingList> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShoppingListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.topAppBar)
        supportActionBar?.title = "Minhas Listas"

        setupRecyclerView()
        updateUI()

        binding.addListFab.setOnClickListener {
            startActivity(Intent(this, EditListActivity::class.java))
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_shopping_lists, menu)

        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView

        searchView?.queryHint = "Buscar listas..."
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterLists(newText ?: "")
                return true
            }
        })

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_products -> {
                startActivity(Intent(this, ProductListActivity::class.java))
                true
            }
            R.id.action_filter -> {
                showFilterDialog()
                true
            }
            R.id.action_logout -> {
                showLogoutConfirmation()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showFilterDialog() {
        val options = arrayOf("Todas", "Alfabética (A-Z)", "Alfabética (Z-A)", "Mais recentes", "Mais antigas")
        var selectedOption = 0

        AlertDialog.Builder(this)
            .setTitle("Ordenar listas")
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
        allLists = when (filterType) {
            1 -> DataManager.getCurrentUserShoppingLists().sortedBy { it.title.lowercase() }
            2 -> DataManager.getCurrentUserShoppingLists().sortedByDescending { it.title.lowercase() }
            3 -> DataManager.getCurrentUserShoppingLists().sortedByDescending { it.id }
            4 -> DataManager.getCurrentUserShoppingLists().sortedBy { it.id }
            else -> DataManager.getCurrentUserShoppingLists().sortedBy { it.title.lowercase() }
        }
        adapter.updateLists(allLists)
    }

    private fun filterLists(query: String) {
        val filteredLists = if (query.isEmpty()) {
            DataManager.getCurrentUserShoppingLists()
        } else {
            DataManager.getCurrentUserShoppingLists().filter {
                it.title.contains(query, ignoreCase = true)
            }
        }
        allLists = filteredLists.sortedBy { it.title.lowercase() }
        adapter.updateLists(allLists)
    }

    private fun setupRecyclerView() {
        adapter = ShoppingListAdapter(
            lists = mutableListOf(),
            onEditClick = { list ->
                val intent = Intent(this, EditListActivity::class.java)
                intent.putExtra("LIST_ID", list.id)
                startActivity(intent)
            },
            onDeleteClick = { list ->
                showDeleteConfirmation(list)
            },
            onItemClick = { list ->
                val intent = Intent(this, ShoppingItemActivity::class.java)
                intent.putExtra("LIST_ID", list.id)
                startActivity(intent)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun getSortedLists(): List<com.dev.gocart.model.ShoppingList> {
        return DataManager.getCurrentUserShoppingLists().sortedBy { it.title.lowercase() }
    }

    private fun showDeleteConfirmation(list: com.dev.gocart.model.ShoppingList) {
        val itemCount = DataManager.shoppingItems.count { it.listId == list.id }
        val message = if (itemCount > 0) {
            "Deseja realmente excluir a lista \"${list.title}\"?\n\n$itemCount ${if (itemCount == 1) "item será removido" else "itens serão removidos"} junto com a lista."
        } else {
            "Deseja realmente excluir a lista \"${list.title}\"?"
        }

        AlertDialog.Builder(this)
            .setTitle("Excluir Lista")
            .setMessage(message)
            .setPositiveButton("Excluir") { _, _ ->
                deleteList(list)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteList(list: com.dev.gocart.model.ShoppingList) {
        DataManager.deleteShoppingList(list)
        updateUI()
    }

    private fun updateUI() {
        allLists = getSortedLists()

        if (allLists.isEmpty()) {
            binding.emptyView.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.emptyView.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
            adapter.updateLists(allLists)
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.logout_confirmation_title))
            .setMessage(getString(R.string.logout_confirmation_message))
            .setPositiveButton(getString(R.string.logout)) { _, _ ->
                performLogout()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun performLogout() {
        // Limpar o usuário atual
        DataManager.currentUser = null

        // Limpar o carrinho
        DataManager.cart.clear()

        // Mostrar mensagem de sucesso
        Toast.makeText(this, getString(R.string.logout_success), Toast.LENGTH_SHORT).show()

        // Redirecionar para a tela de login
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}
