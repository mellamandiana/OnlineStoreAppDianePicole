package com.example.onlinestore.ui

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlinestore.adapter.ProductAdapter
import com.example.onlinestore.data.StoreDbHelper
import com.example.onlinestore.databinding.ActivityProductListBinding
import com.example.onlinestore.model.Product
import com.google.android.material.snackbar.Snackbar

class ProductListActivity : AppCompatActivity(), ProductAdapter.ProductListener {

    private lateinit var binding: ActivityProductListBinding
    private lateinit var db: StoreDbHelper
    private lateinit var adapter: ProductAdapter
    private var products: MutableList<Product> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        db = StoreDbHelper(this)

        binding.recyclerProducts.layoutManager = LinearLayoutManager(this)
        adapter = ProductAdapter(products, this)
        binding.recyclerProducts.adapter = adapter

        binding.fabAddProduct.setOnClickListener {
            startActivity(Intent(this, ProductFormActivity::class.java))
        }

        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    private fun loadProducts() {
        products.clear()
        products.addAll(db.getAllProducts())
        adapter.notifyDataSetChanged()

        binding.tvEmpty.visibility = if (products.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    override fun onEdit(product: Product) {
        val intent = Intent(this, ProductFormActivity::class.java)
        intent.putExtra("product_id", product.id)
        intent.putExtra("product_name", product.name)
        intent.putExtra("product_desc", product.description)
        intent.putExtra("product_price", product.price)
        intent.putExtra("product_image_uri", product.imageUri)
        intent.putExtra("product_image_uri", product.imageUri)
        startActivity(intent)
    }

    override fun onDelete(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Seguro que deseas eliminar '${product.name}'?")
            .setPositiveButton("Eliminar") { _: DialogInterface, _: Int ->
                db.deleteProduct(product.id)
                loadProducts()
                Snackbar.make(binding.root, "Producto eliminado", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onAddToCart(product: Product) {
        db.addToCart(product, 1)
        Snackbar.make(binding.root, "Agregado al carrito: ${product.name}", Snackbar.LENGTH_SHORT).show()
    }
}
