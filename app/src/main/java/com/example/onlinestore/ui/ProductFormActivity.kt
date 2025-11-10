package com.example.onlinestore.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.onlinestore.data.StoreDbHelper
import com.example.onlinestore.databinding.ActivityProductFormBinding
import com.example.onlinestore.model.Product

class ProductFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductFormBinding
    private lateinit var db: StoreDbHelper
    private var productId: Long = -1
    private var selectedImageUri: Uri? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            binding.ivPreview.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        db = StoreDbHelper(this)

        // Check if editing
        productId = intent.getLongExtra("product_id", -1)
        if (productId != -1L) {
            binding.etName.setText(intent.getStringExtra("product_name") ?: "")
            binding.etDescription.setText(intent.getStringExtra("product_desc") ?: "")
            binding.etPrice.setText(intent.getDoubleExtra("product_price", 0.0).toString())
            val imageUriString = intent.getStringExtra("product_image_uri")
            if (!imageUriString.isNullOrEmpty()) {
                selectedImageUri = Uri.parse(imageUriString)
                binding.ivPreview.setImageURI(selectedImageUri)
            }
        }

        binding.btnSelectImage.setOnClickListener {
            // Use SAF to pick an image; no runtime storage permission needed
            imagePicker.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val desc = binding.etDescription.text.toString().trim()
            val priceText = binding.etPrice.text.toString().trim()

            if (name.isEmpty() || priceText.isEmpty()) {
                Toast.makeText(this, "Nombre y precio son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceText.toDoubleOrNull()
            if (price == null) {
                Toast.makeText(this, "Precio inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val product = Product(
                id = productId,
                name = name,
                description = desc,
                price = price,
                imageUri = selectedImageUri?.toString()
            )

            if (productId == -1L) {
                val id = db.insertProduct(product)
                if (id > 0) {
                    Toast.makeText(this, "Producto creado", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error al crear producto", Toast.LENGTH_SHORT).show()
                }
            } else {
                val rows = db.updateProduct(product)
                if (rows > 0) {
                    Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error al actualizar producto", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
