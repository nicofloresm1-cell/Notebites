package com.blockdenotas.notebites

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class EditRecipeActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button
    private lateinit var recipeId: String

    private val dbRef = FirebaseDatabase.getInstance().getReference("recetas")
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_recipe)

        etTitle = findViewById(R.id.etEditRecipeTitle)
        etDescription = findViewById(R.id.etEditRecipeDescription)
        btnSave = findViewById(R.id.btnSaveRecipeEdit)
        btnDelete = findViewById(R.id.btnDeleteRecipe)


        recipeId = intent.getStringExtra("RECIPE_ID") ?: run {
            Toast.makeText(this, "Error: ID de receta no encontrado.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        loadRecipeData(recipeId)

        btnSave.setOnClickListener {
            val newTitle = etTitle.text.toString().trim()
            val newDescription = etDescription.text.toString().trim()
            if (newTitle.isNotEmpty() && newDescription.isNotEmpty()) {
                saveUpdatedRecipe(recipeId, newTitle, newDescription)
            } else {
                Toast.makeText(this, "Título y contenido no pueden estar vacíos.", Toast.LENGTH_SHORT).show()
            }
        }

        btnDelete.setOnClickListener {
            deleteRecipe(recipeId)
        }
    }

    private fun loadRecipeData(id: String) {
        dbRef.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val receta = snapshot.getValue(Receta::class.java)
                if (receta != null) {
                    etTitle.setText(receta.titulo)
                    etDescription.setText(receta.descripcion)
                } else {
                    Toast.makeText(this@EditRecipeActivity, "Receta no encontrada.", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@EditRecipeActivity, "Fallo al cargar la receta.", Toast.LENGTH_SHORT).show()
            }
        })
    }


    private fun saveUpdatedRecipe(id: String, newTitle: String, newDescription: String) {
        val user = auth.currentUser ?: return

        val updatedRecipe = Receta(
            id = id,
            titulo = newTitle,
            descripcion = newDescription,
            userId = user.uid
        )

        dbRef.child(id).setValue(updatedRecipe)
            .addOnSuccessListener {
                Toast.makeText(this, "Receta actualizada.", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Fallo al actualizar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }


    private fun deleteRecipe(id: String) {
        dbRef.child(id).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Receta eliminada.", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Fallo al eliminar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
}