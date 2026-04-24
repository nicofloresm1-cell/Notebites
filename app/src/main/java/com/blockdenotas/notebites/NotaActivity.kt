package com.blockdenotas.notebites

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import android.os.Build
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError


class NotasActivity : AppCompatActivity() {

    private lateinit var rvNotas: RecyclerView
    private lateinit var adapter: NotaAdapter
    private val listaNotas = mutableListOf<Nota>()


    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {

        setInitialTheme()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notas)


        auth = FirebaseAuth.getInstance()
        dbRef = FirebaseDatabase.getInstance().getReference("notas")


        val etNota = findViewById<EditText>(R.id.etNota)
        val btnAgregar = findViewById<Button>(R.id.btnAgregarNota)
        rvNotas = findViewById(R.id.rvNotas)


        adapter = NotaAdapter(listaNotas)
        rvNotas.layoutManager = LinearLayoutManager(this)
        rvNotas.adapter = adapter


        loadNotes()


        btnAgregar.setOnClickListener {
            val texto = etNota.text.toString().trim()
            if (texto.isNotEmpty()) {
                saveNewNote(texto)
                etNota.text.clear()
            } else {
                Toast.makeText(this, "La nota no puede estar vacía.", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun setInitialTheme() {
        val sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this)
        val themeValue = sharedPrefs.getString("pref_theme", "system") ?: "system"


        when (themeValue) {
            "red" -> {
                setTheme(R.style.Theme_Red)
                return
            }
            "green" -> {
                setTheme(R.style.Theme_Green)
                return
            }
            "neon" -> {
                setTheme(R.style.Theme_Neon)
                return
            }
        }


        val mode = when (themeValue) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            "system" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                } else {
                    AppCompatDelegate.MODE_NIGHT_AUTO_BATTERY
                }
            }
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }

        AppCompatDelegate.setDefaultNightMode(mode)
    }


    private fun saveNewNote(content: String) {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Error: Debe haber una sesión activa.", Toast.LENGTH_SHORT).show()
            return
        }

        val noteId = dbRef.push().key ?: return

        val nota = Nota(
            id = noteId,
            titulo = content.substringBefore(" "),
            contenido = content,
            userId = user.uid
        )

        dbRef.child(noteId).setValue(nota)
            .addOnSuccessListener {
                Toast.makeText(this, "Nota guardada.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Fallo al guardar: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }


    private fun loadNotes() {
        val user = auth.currentUser
        if (user == null) return

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val fetchedNotes = mutableListOf<Nota>()

                for (noteSnapshot in snapshot.children) {
                    val nota = noteSnapshot.getValue(Nota::class.java)

                    if (nota != null && nota.userId == user.uid) {
                        fetchedNotes.add(nota)
                    }
                }

                adapter.updateList(fetchedNotes)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@NotasActivity, "Error al cargar datos: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}