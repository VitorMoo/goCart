package com.dev.gocart.ui.edit_list

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.dev.gocart.data.DataManager
import com.dev.gocart.databinding.ActivityEditListBinding
import com.dev.gocart.model.ShoppingList
import java.io.File

class EditListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditListBinding
    private var listId: Int? = null
    private var currentList: ShoppingList? = null
    private var selectedImageUri: String? = null
    private var tempCameraUri: Uri? = null

    // Launchers para câmera e galeria
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            tempCameraUri?.let {
                selectedImageUri = it.toString()
                updateImagePreview(it)
            }
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                selectedImageUri = it.toString()
                updateImagePreview(it)
            } catch (e: SecurityException) {
                selectedImageUri = it.toString()
                updateImagePreview(it)
            }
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

        listId = intent.getIntExtra("LIST_ID", -1).takeIf { it != -1 }
        currentList = listId?.let { id -> DataManager.shoppingLists.find { it.id == id } }

        setupToolbar()
        loadListData()
        setupButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = if (currentList != null) "Editar Lista" else "Nova Lista"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun loadListData() {
        currentList?.let { list ->
            binding.titleEditText.setText(list.title)
            selectedImageUri = list.imageUri
            list.imageUri?.let { uri ->
                updateImagePreview(uri.toUri())
            }
        }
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
            binding.imagePreview.setImageURI(uri)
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

        val currentUserId = DataManager.currentUser?.id
        if (currentUserId == null) {
            Toast.makeText(this, "Erro: Usuário não autenticado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (currentList != null) {
            currentList?.let { list ->
                val updatedList = list.copy(
                    title = title,
                    imageUri = selectedImageUri
                )
                DataManager.updateShoppingList(updatedList)
            }
            Toast.makeText(this, "Lista atualizada com sucesso!", Toast.LENGTH_SHORT).show()
        } else {
            val newId = (DataManager.shoppingLists.maxOfOrNull { it.id } ?: 0) + 1
            val newList = ShoppingList(
                id = newId,
                title = title,
                imageUri = selectedImageUri,
                userId = currentUserId
            )
            DataManager.addShoppingList(newList)
            Toast.makeText(this, "Lista criada com sucesso!", Toast.LENGTH_SHORT).show()
        }

        finish()
    }
}
