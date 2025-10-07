package com.dev.gocart.ui.products

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import com.dev.gocart.R
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityProductListBinding
import com.dev.gocart.ui.cart.CartActivity

class ProductListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductListBinding
    private lateinit var adapter: ProductAdapter
    private var allProducts = DataManager.products

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupFab()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Produtos"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_items, menu)

        // Configurar SearchView
        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView

        searchView?.queryHint = "Buscar produtos..."
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterProducts(newText ?: "")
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
            "Todos",
            "Frutas",
            "Verduras",
            "Legumes",
            "Carnes",
            "Laticínios",
            "Padaria",
            "Grãos",
            "Bebidas",
            "Limpeza",
            "Higiene",
            "Outros"
        )
        var selectedOption = 0

        AlertDialog.Builder(this)
            .setTitle("Filtrar por categoria")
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
        val filteredProducts = when (filterType) {
            0 -> allProducts // Todos
            1 -> allProducts.filter { it.category == "Frutas" }
            2 -> allProducts.filter { it.category == "Verduras" }
            3 -> allProducts.filter { it.category == "Legumes" }
            4 -> allProducts.filter { it.category == "Carnes" }
            5 -> allProducts.filter { it.category == "Laticínios" }
            6 -> allProducts.filter { it.category == "Padaria" }
            7 -> allProducts.filter { it.category == "Grãos" }
            8 -> allProducts.filter { it.category == "Bebidas" }
            9 -> allProducts.filter { it.category == "Limpeza" }
            10 -> allProducts.filter { it.category == "Higiene" }
            11 -> allProducts.filter { it.category == "Outros" }
            else -> allProducts
        }

        adapter.updateProducts(filteredProducts)
    }

    private fun filterProducts(query: String) {
        val filteredProducts = if (query.isEmpty()) {
            allProducts
        } else {
            allProducts.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
        adapter.updateProducts(filteredProducts)
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            products = allProducts,
            onAddToCart = { product ->
                DataManager.addToCart(product, 1.0)
                updateCartBadge()
            }
        )

        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.adapter = adapter
    }

    private fun setupFab() {
        updateCartBadge()

        binding.cartFab.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun updateCartBadge() {
        val count = DataManager.getCartItemCount()
        if (count > 0) {
            binding.cartFab.text = "Carrinho ($count)"
        } else {
            binding.cartFab.text = "Carrinho"
        }
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }
}
