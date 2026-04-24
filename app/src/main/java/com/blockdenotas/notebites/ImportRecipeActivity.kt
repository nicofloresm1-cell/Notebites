package com.blockdenotas.notebites

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class ImportRecipeActivity : AppCompatActivity() {

    private lateinit var etUrl: EditText
    private lateinit var btnScrape: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: FirebaseDatabase

    // --- CLAVE CRUCIAL: REEMPLAZA CON TU CLAVE REAL ---
    private val API_KEY = "875c2764eaa4474cab39cd45f48de494"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_import_recipe)

        auth = FirebaseAuth.getInstance()
        dbRef = FirebaseDatabase.getInstance()

        etUrl = findViewById(R.id.etUrl)
        btnScrape = findViewById(R.id.btnScrape)
        progressBar = findViewById(R.id.progressBarImport)

        btnScrape.setOnClickListener {
            val url = etUrl.text.toString().trim()
            if (url.isNotEmpty() && (url.startsWith("http") || url.startsWith("https"))) {
                if (url.contains("youtube.com") || url.contains("youtu.be")) {
                    scrapeAndSaveRecipe(url)
                } else {
                    Toast.makeText(this, "Por favor, usa un enlace de YouTube válido.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Ingresa un enlace válido.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun scrapeAndSaveRecipe(url: String) {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Debes iniciar sesión para importar recetas.", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val jobRequest = TranscriptionRequest(audio_url = url)
                val job = RetrofitClient.recipeService.createTranscriptionJob(
                    API_KEY,
                    jobRequest
                )

                val finalTranscript = pollForTranscript(job.id)

                if (finalTranscript.isNotEmpty()) {
                    val (title, description) = processTranscriptionToRecipe(finalTranscript)

                    withContext(Dispatchers.Main) {
                        saveRecipeToFirebase(user.uid, title, description)

                        Toast.makeText(this@ImportRecipeActivity, "Video analizado e importado!", Toast.LENGTH_LONG).show()
                        finish()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@ImportRecipeActivity, "Transcripción fallida. Video inaccesible o sin audio.", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: HttpException) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ImportRecipeActivity, "Error HTTP: ${e.code()}. Verifica la clave API.", Toast.LENGTH_LONG).show()
                }
            } catch (e: IOException) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ImportRecipeActivity, "Error de red: Problema de conexión o URL base incorrecta.", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ImportRecipeActivity, "Error general: ${e.message}", Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                }
            } finally {
                withContext(Dispatchers.Main) { setLoading(false) }
            }
        }
    }


    private suspend fun pollForTranscript(jobId: String): String {
        var result: TranscriptionResult
        var attempts = 0
        val maxAttempts = 30

        delay(4000)

        do {
            result = RetrofitClient.recipeService.getTranscriptionResult(API_KEY, jobId) // <-- Pasamos la clave API pura
            attempts++

            if (result.status == "error") return ""

            delay(2000)

        } while (result.status != "completed" && attempts < maxAttempts)

        return result.text ?: ""
    }


    private fun processTranscriptionToRecipe(transcript: String): Pair<String, String> {

        var ingredients = "No se encontraron ingredientes."
        var instructions = "No se encontraron pasos."
        val title = transcript.substringBefore(".").take(40)
        val ingredientsStart = transcript.indexOf("ingredientes", ignoreCase = true)
        val instructionsStart = transcript.indexOf("pasos", ignoreCase = true)

        if (ingredientsStart != -1) {
            if (instructionsStart != -1 && instructionsStart > ingredientsStart) {
                ingredients = transcript.substring(ingredientsStart, instructionsStart)
            } else {
                ingredients = transcript.substring(ingredientsStart)
            }
        }
        if (instructionsStart != -1) {
            instructions = transcript.substring(instructionsStart)
        }

        val finalDescription = "Ingredientes:\n${ingredients.trim()}\n\nPasos:\n${instructions.trim()}"
        return Pair("Importada: $title...", finalDescription)
    }

    // Función para Guardar en Firebase
    private fun saveRecipeToFirebase(userId: String, title: String, description: String) {
        val recipeRef = dbRef.getReference("recetas")
        val recipeId = recipeRef.push().key ?: return

        val receta = Receta(
            id = recipeId,
            titulo = title,
            descripcion = description,
            userId = userId
        )
        recipeRef.child(recipeId).setValue(receta)
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnScrape.isEnabled = !isLoading
    }
}