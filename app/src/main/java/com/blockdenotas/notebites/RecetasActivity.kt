package com.blockdenotas.notebites

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import android.os.Build

class RecetasActivity : AppCompatActivity() {

    private lateinit var rvRecetas: RecyclerView
    private lateinit var adapter: RecetaAdapter
    private val listaRecetas = mutableListOf<Receta>()

    // Referencias de Firebase
    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        // 1. Aplicar el tema: DEBE ejecutarse antes de super.onCreate()
        setInitialTheme()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recetas)

        // 2. Inicializar Firebase
        auth = FirebaseAuth.getInstance()
        dbRef = FirebaseDatabase.getInstance().getReference("recetas")

        // 3. Obtener referencias de la UI
        rvRecetas = findViewById(R.id.rvRecetas)
        val btnAgregar = findViewById<Button>(R.id.btnAgregarReceta)
        val btnImportar = findViewById<Button>(R.id.btnImportarReceta)

        // 4. Configurar RecyclerView
        adapter = RecetaAdapter(listaRecetas)
        rvRecetas.layoutManager = LinearLayoutManager(this)
        rvRecetas.adapter = adapter

        // 5. Listener para Cargar/Leer (READ)
        loadRecipes()

        // 6. Listener para Agregar/Crear manualmente (CREATE)
        btnAgregar.setOnClickListener {
            startActivity(Intent(this, CreateRecipeActivity::class.java))
        }

        // 7. Listener para la API Externa (MANTENIDA ACTIVA)
        btnImportar.setOnClickListener {
            startActivity(Intent(this, ImportRecipeActivity::class.java))
        }
    }

    // Función para Cargar las recetas del usuario (READ y FILTRADO por Actividad)
    private fun loadRecipes() {
        val user = auth.currentUser
        if (user == null) return

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val fetchedRecipes = mutableListOf<Receta>()

                for (recipeSnapshot in snapshot.children) {

                    // SINTAXIS CORREGIDA: Obtener la receta
                    val receta = recipeSnapshot.getValue(Receta::class.java)

                    if (receta != null && receta.userId == user.uid) {

                        // FILTRO CLAVE: Solo añadir la receta si la propiedad 'activa' es TRUE
                        // Esto oculta las recetas que el usuario "eliminó" (desactivó).
                        if (receta.activa == true) {
                            fetchedRecipes.add(receta)
                        }
                    }
                }

                // Actualiza el listado visible
                adapter.updateList(fetchedRecipes)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@RecetasActivity, "Error al cargar datos: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    // FUNCIÓN PARA APLICAR EL TEMA (Copia de la lógica global)
    private fun setInitialTheme() {
        val sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this)
        val themeValue = sharedPrefs.getString("pref_theme", "system") ?: "system"

        // 1. Manejo de Temas Personalizados (Rojo, Verde, Neón)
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

        // 2. Manejo de Modos Estándar (Claro/Oscuro/Sistema)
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
}