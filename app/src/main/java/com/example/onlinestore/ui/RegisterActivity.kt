package com.example.onlinestore.ui

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.onlinestore.data.StoreDbHelper
import com.example.onlinestore.databinding.ActivityRegisterBinding
import com.example.onlinestore.model.User

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: StoreDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        db = StoreDbHelper(this)

        binding.btnCreateAccount.setOnClickListener {
            if (validateForm()) {
                val name = binding.etName.text.toString().trim()
                val email = binding.etEmail.text.toString().trim()
                val password = binding.etPassword.text.toString().trim()

                val user = User(name = name, email = email, password = password)
                val id = db.insertUser(user)
                if (id > 0) {
                    Toast.makeText(this, "Registro exitoso. Ahora inicia sesión.", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error al registrar. Inténtalo de nuevo.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true

        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        // Nombre
        if (name.isEmpty()) {
            binding.etName.error = "Ingresa tu nombre"
            isValid = false
        } else {
            binding.etName.error = null
        }

        // Email
        if (email.isEmpty()) {
            binding.etEmail.error = "Ingresa tu correo"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Correo inválido"
            isValid = false
        } else {
            binding.etEmail.error = null
        }

        // Password
        if (password.length < 6) {
            binding.etPassword.error = "Mínimo 6 caracteres"
            isValid = false
        } else {
            binding.etPassword.error = null
        }

        // Confirmación
        if (confirmPassword != password) {
            binding.etConfirmPassword.error = "Las contraseñas no coinciden"
            isValid = false
        } else {
            binding.etConfirmPassword.error = null
        }

        return isValid
    }
}
