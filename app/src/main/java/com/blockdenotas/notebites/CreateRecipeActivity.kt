package com.blockdenotas.notebites

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class CreateRecipeActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnSave: Button

    private val dbRef = FirebaseDatabase.getInstance().getReference("recetas")
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_recipe)

        etTitle = findViewById(R.id.etNewRecipeTitle)
        etDescription = findViewById(R.id.etNewRecipeDescription)
        btnSave = findViewById(R.id.btnSaveNewRecipe)

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (title.isNotEmpty() && description.isNotEmpty()) {
                saveNewRecipe(title, description)
            } else {
                Toast.makeText(this, "Completa el título y la descripción.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveNewRecipe(title: String, description: String) {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Error: Inicia sesión para guardar.", Toast.LENGTH_SHORT).show()
            return
        }

        val recipeId = dbRef.push().key ?: return

        val receta = Receta(
            id = recipeId,
            titulo = title,
            descripcion = description,
            userId = user.uid
        )

        dbRef.child(recipeId).setValue(receta)
            .addOnSuccessListener {
                Toast.makeText(this, "Receta creada con éxito.", Toast.LENGTH_LONG).show()
                finish() // Vuelve a RecetasActivity
            }
            .addOnFailureListener {
                Toast.makeText(this, "Fallo al guardar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
}