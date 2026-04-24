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

class EditNoteActivity : AppCompatActivity() {

    private lateinit var etContent: EditText
    private lateinit var btnSave: Button
    private lateinit var noteId: String


    private val dbRef = FirebaseDatabase.getInstance().getReference("notas")
    private val auth = FirebaseAuth.getInstance()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_edit_note)

        etContent = findViewById(R.id.etEditNoteContent) // ID del EditText
        btnSave = findViewById(R.id.btnSaveEdit)

        // 1. Obtener el ID de la nota desde el Intent del Adapter
        noteId = intent.getStringExtra("NOTE_ID") ?: run {
            Toast.makeText(this, "Error: ID de nota no encontrado.", Toast.LENGTH_LONG).show()
            finish()
            return
        }


        loadNoteData(noteId)


        btnSave.setOnClickListener {
            val newContent = etContent.text.toString().trim()
            if (newContent.isNotEmpty()) {
                saveUpdatedNote(noteId, newContent)
            } else {
                Toast.makeText(this, "La nota no puede estar vacía.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadNoteData(id: String) {
        dbRef.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val nota = snapshot.getValue(Nota::class.java)
                if (nota != null) {
                    etContent.setText(nota.contenido)
                } else {
                    Toast.makeText(this@EditNoteActivity, "Nota no encontrada.", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@EditNoteActivity, "Fallo al cargar la nota.", Toast.LENGTH_SHORT).show()
            }
        })
    }


    private fun saveUpdatedNote(id: String, newContent: String) {
        val user = auth.currentUser ?: return

        val updatedNote = Nota(
            id = id,
            titulo = newContent.substringBefore(" "),
            contenido = newContent,
            userId = user.uid
        )


        dbRef.child(id).setValue(updatedNote)
            .addOnSuccessListener {
                Toast.makeText(this, "Nota actualizada.", Toast.LENGTH_SHORT).show()
                finish() // Cierra la Activity de Edición
            }
            .addOnFailureListener {
                Toast.makeText(this, "Fallo al actualizar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
}