// RegisterActivity.kt

package com.blockdenotas.notebites

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.reg_etEmail)
        val etPassword = findViewById<EditText>(R.id.reg_etPassword)
        val btnConfirm = findViewById<Button>(R.id.btnConfirmRegister)

        btnConfirm.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty() || password.length < 6) {
                Toast.makeText(this, "El correo y contraseña (mín. 6) son obligatorios.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Llamada de Registro a Firebase
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Registro exitoso! Iniciando sesión...", Toast.LENGTH_SHORT).show()
                        // Navega a HomeActivity y cierra esta Activity
                        val intent = Intent(this, HomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}