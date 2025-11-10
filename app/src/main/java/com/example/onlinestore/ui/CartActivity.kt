package com.example.onlinestore.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlinestore.adapter.CartAdapter
import com.example.onlinestore.data.StoreDbHelper
import com.example.onlinestore.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var db: StoreDbHelper
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        db = StoreDbHelper(this)

        binding.recyclerCart.layoutManager = LinearLayoutManager(this)
        adapter = CartAdapter(db.getCartItems())
        binding.recyclerCart.adapter = adapter

        updateTotal()

        binding.btnClearCart.setOnClickListener {
            if (db.getCartItems().isEmpty()) {
                Toast.makeText(this, "El carrito ya está vacío", Toast.LENGTH_SHORT).show()
            } else {
                db.clearCart()
                adapter.updateItems(db.getCartItems())
                updateTotal()
                Toast.makeText(this, "Carrito vaciado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateTotal() {
        val items = db.getCartItems()
        val total = items.sumOf { it.price * it.quantity }
        binding.tvTotal.text = "Total: $%.2f".format(total)

        binding.tvEmptyCart.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }
}
