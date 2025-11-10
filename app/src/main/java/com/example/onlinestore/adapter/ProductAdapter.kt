package com.example.onlinestore.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.onlinestore.R
import com.example.onlinestore.databinding.ItemProductBinding
import com.example.onlinestore.model.Product

class ProductAdapter(
    private val items: List<Product>,
    private val listener: ProductListener
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    interface ProductListener {
        fun onEdit(product: Product)
        fun onDelete(product: Product)
        fun onAddToCart(product: Product)
    }

    inner class ViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.tvName.text = product.name
            binding.tvDescription.text = product.description
            binding.tvPrice.text = "$${product.price}"

            // Si el producto tiene imagen personalizada, usarla
            if (!product.imageUri.isNullOrEmpty()) {
                binding.ivProduct.setImageURI(Uri.parse(product.imageUri))
            } else {
                // Si no, usar imagen según el tipo de joya
                if (product.imageUri != null && product.imageUri.isNotEmpty()) {
                binding.ivProduct.setImageURI(android.net.Uri.parse(product.imageUri))
            } else {
                binding.ivProduct.setImageResource(getImageForProduct(product))
            }
            }

            binding.btnEdit.setOnClickListener { listener.onEdit(product) }
            binding.btnDelete.setOnClickListener { listener.onDelete(product) }
            binding.btnAddToCart.setOnClickListener { listener.onAddToCart(product) }
        }
    }

    private fun getImageForProduct(product: Product): Int {
        val name = product.name.lowercase()
        return when {
            "cadena" in name -> R.drawable.ic_jewelry_chain
            "pulsera" in name && "cuero" in name -> R.drawable.ic_jewelry_leather
            "pulsera" in name -> R.drawable.ic_jewelry_bracelet
            "aretes" in name || "topos" in name -> R.drawable.ic_jewelry_earrings
            "anillo" in name -> R.drawable.ic_jewelry_ring
            "collar" in name || "choker" in name -> R.drawable.ic_jewelry_necklace
            else -> R.drawable.ic_jewelry_default
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }
}
