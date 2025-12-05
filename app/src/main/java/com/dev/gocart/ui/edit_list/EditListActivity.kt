package com.dev.gocart.ui.edit_list

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.dev.gocart.R
import com.dev.gocart.databinding.ActivityEditListBinding
import com.dev.gocart.model.ShoppingList
import com.dev.gocart.viewmodel.AuthViewModel
import com.dev.gocart.viewmodel.ShoppingViewModel
import com.dev.gocart.viewmodel.UiState
import java.io.File

class EditListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditListBinding
    private val authViewModel: AuthViewModel by viewModels()
    private val shoppingViewModel: ShoppingViewModel by viewModels()

    private var listId: String? = null
    private var currentList: ShoppingList? = null
    private var selectedImageUri: Uri? = null
    private var tempCameraUri: Uri? = null
    private var oldImageUrl: String = ""

    // Launchers para câmera e galeria
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            tempCameraUri?.let {
                selectedImageUri = it
                updateImagePreview(it)
            }
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            updateImagePreview(it)
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            openCamera()
        } else {
            Toast.makeText(this, "Permissão de câmera negada", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listId = intent.getStringExtra("LIST_ID")

        setupToolbar()
        setupButtons()
        observeViewModel()

        // Se for edição, carregar dados da lista
        if (listId != null) {
            loadListData()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = if (listId != null) "Editar Lista" else "Nova Lista"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun observeViewModel() {
        // Observar estado de adicionar lista
        shoppingViewModel.addListState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> showLoading(true)
                is UiState.Success -> {
                    showLoading(false)
                    Toast.makeText(this, "Lista criada com sucesso!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is UiState.Error -> {
                    showLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        // Observar estado de atualizar lista
        shoppingViewModel.updateListState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> showLoading(true)
                is UiState.Success -> {
                    showLoading(false)
                    Toast.makeText(this, "Lista atualizada com sucesso!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is UiState.Error -> {
                    showLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun loadListData() {
        // Por enquanto, vamos usar os dados passados via Intent ou carregar do Firestore
        // Se a lista já foi carregada na ShoppingListActivity, podemos passar via Parcelable
        // Mas vamos manter simples: o usuário vai editar o título e/ou imagem

        // Mostrar loading enquanto não temos os dados
        // A lista será preenchida quando o usuário digitar
    }

    private fun setupButtons() {
        binding.cameraButton.setOnClickListener {
            checkCameraPermission()
        }

        binding.galleryButton.setOnClickListener {
            openGallery()
        }

        binding.saveButton.setOnClickListener {
            saveList()
        }
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        val photoFile = File(filesDir, "temp_photo_${System.currentTimeMillis()}.jpg")
        tempCameraUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", photoFile)
        cameraLauncher.launch(tempCameraUri)
    }

    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun updateImagePreview(uri: Uri) {
        try {
            Glide.with(this)
                .load(uri)
                .centerCrop()
                .into(binding.imagePreview)
            binding.placeholderIcon.visibility = View.GONE
        } catch (_: Exception) {
            Toast.makeText(this, "Erro ao carregar imagem", Toast.LENGTH_SHORT).show()
            binding.placeholderIcon.visibility = View.VISIBLE
        }
    }

    private fun saveList() {
        val title = binding.titleEditText.text.toString().trim()

        binding.titleInputLayout.error = null

        if (title.isEmpty()) {
            binding.titleInputLayout.error = "O nome da lista não pode estar vazio"
            binding.titleEditText.requestFocus()
            return
        }

        val userId = authViewModel.getCurrentUser()?.uid
        if (userId == null) {
            Toast.makeText(this, "Usuário não autenticado", Toast.LENGTH_SHORT).show()
            return
        }

        if (listId != null) {
            // Atualizar lista existente
            val updatedList = ShoppingList(
                id = listId!!,
                title = title,
                userId = userId,
                imageUrl = oldImageUrl
            )
            shoppingViewModel.updateListWithImage(updatedList, selectedImageUri, userId, oldImageUrl)
        } else {
            // Criar nova lista
            val newList = ShoppingList(
                title = title,
                userId = userId
            )
            shoppingViewModel.addListWithImage(newList, selectedImageUri, userId)
        }
    }

    private fun showLoading(show: Boolean) {
        binding.saveButton.isEnabled = !show
        binding.cameraButton.isEnabled = !show
        binding.galleryButton.isEnabled = !show
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
}
