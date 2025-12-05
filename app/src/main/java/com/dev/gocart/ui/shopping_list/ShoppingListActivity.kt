package com.dev.gocart.ui.shopping_list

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
import com.dev.gocart.databinding.ActivityShoppingListBinding
import com.dev.gocart.model.ShoppingList
import com.dev.gocart.ui.edit_list.EditListActivity
import com.dev.gocart.ui.login.LoginActivity
import com.dev.gocart.ui.shopping_item.ShoppingItemActivity
import com.dev.gocart.viewmodel.AuthViewModel
import com.dev.gocart.viewmodel.ShoppingViewModel
import com.dev.gocart.viewmodel.UiState

class ShoppingListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShoppingListBinding
    private lateinit var adapter: ShoppingListAdapter
    private var allLists: List<ShoppingList> = emptyList()
    private val authViewModel: AuthViewModel by viewModels()
    private val shoppingViewModel: ShoppingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShoppingListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Verifica se está logado
        if (authViewModel.getCurrentUser() == null) {
            navigateToLogin()
            return
        }

        setSupportActionBar(binding.topAppBar)
        supportActionBar?.title = "Minhas Listas"

        setupRecyclerView()
        observeViewModel()
        loadLists()

        binding.addListFab.setOnClickListener {
            startActivity(Intent(this, EditListActivity::class.java))
        }
    }

    private fun observeViewModel() {
        shoppingViewModel.listsState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is UiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    allLists = state.data
                    updateUI()
                }
                is UiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        shoppingViewModel.deleteListState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    // Mostrar loading se necessário
                }
                is UiState.Success -> {
                    Toast.makeText(this, "Lista excluída com sucesso", Toast.LENGTH_SHORT).show()
                    loadLists()
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun loadLists() {
        authViewModel.getCurrentUser()?.uid?.let { userId ->
            shoppingViewModel.loadLists(userId)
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
        val options = arrayOf("Alfabética (A-Z)", "Alfabética (Z-A)")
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
            0 -> allLists.sortedBy { it.title.lowercase() }
            1 -> allLists.sortedByDescending { it.title.lowercase() }
            else -> allLists.sortedBy { it.title.lowercase() }
        }
        adapter.updateLists(allLists)
    }

    private fun filterLists(query: String) {
        val filteredLists = if (query.isEmpty()) {
            allLists
        } else {
            allLists.filter {
                it.title.contains(query, ignoreCase = true)
            }
        }
        adapter.updateLists(filteredLists.sortedBy { it.title.lowercase() })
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
                intent.putExtra("LIST_TITLE", list.title)
                startActivity(intent)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun showDeleteConfirmation(list: ShoppingList) {
        AlertDialog.Builder(this)
            .setTitle("Excluir Lista")
            .setMessage("Deseja realmente excluir a lista \"${list.title}\"?\n\nTodos os itens serão removidos.")
            .setPositiveButton("Excluir") { _, _ ->
                // Deleta a lista e a imagem (se existir)
                shoppingViewModel.deleteList(list.id, list.imageUrl)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun updateUI() {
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
        authViewModel.logout()
        Toast.makeText(this, getString(R.string.logout_success), Toast.LENGTH_SHORT).show()
        navigateToLogin()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        if (authViewModel.getCurrentUser() == null) {
            navigateToLogin()
            return
        }
        loadLists()
    }
}
