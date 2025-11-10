package com.example.onlinestore.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.onlinestore.data.SessionManager
import com.example.onlinestore.data.StoreDbHelper
import com.example.onlinestore.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var db: StoreDbHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        db = StoreDbHelper(this)
        session = SessionManager(this)

        val userId = session.getUserId()
        val user = db.getUserById(userId)

        user?.let {
            binding.tvName.text = it.name
            binding.tvEmail.text = it.email
        }
    }
}
