package com.blockdenotas.notebites

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.preference.PreferenceManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder



class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var tvQuoteOfTheDay: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        setInitialTheme()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()

        // Si no hay usuario, volver al login
        if (auth.currentUser == null) {
            goToLogin()
            return
        }

        // Referencias a botones existentes
        val btnRecetas = findViewById<Button>(R.id.btnRecetas)
        val btnNotas = findViewById<Button>(R.id.btnNotas)
        val btnPreferencias = findViewById<Button>(R.id.btnPreferencias)

// Nuevo botón Sensores IoT
        val btnSensores = findViewById<Button>(R.id.btnSensoresIot)

        tvQuoteOfTheDay = findViewById(R.id.tvQuoteOfTheDay)


        // Navegación entre pantallas
        btnRecetas.setOnClickListener {
            startActivity(Intent(this, RecetasActivity::class.java))
        }

        btnNotas.setOnClickListener {
            startActivity(Intent(this, NotasActivity::class.java))
        }

        btnPreferencias.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnSensores.setOnClickListener {
            startActivity(Intent(this, SensorActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (::tvQuoteOfTheDay.isInitialized) {
            fetchRandomQuote()
        }
    }

    private fun setInitialTheme() {
        val sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this)
        val themeValue = sharedPrefs.getString("pref_theme", "system") ?: "system"

        when (themeValue) {
            "red" -> { setTheme(R.style.Theme_Red); return }
            "green" -> { setTheme(R.style.Theme_Green); return }
            "neon" -> { setTheme(R.style.Theme_Neon); return }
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

    private fun fetchRandomQuote() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = QuoteRetrofitClient.quoteService.getRandomQuote()
                val quote = response.firstOrNull()

                withContext(Dispatchers.Main) {
                    if (quote != null) {
                        lifecycleScope.launch(Dispatchers.IO) {
                            val translated = translateToSpanishSafe(quote.q)

                            // SOLUCIÓN -> Manejo seguro de nulls
                            val safeTranslated = translated ?: ""
                            val safeAuthor = quote.a ?: ""

                            val formatted = getString(
                                R.string.quote_format,
                                safeTranslated,
                                safeAuthor
                            )

                            withContext(Dispatchers.Main) {
                                tvQuoteOfTheDay.text = formatted
                            }
                        }
                    } else {
                        tvQuoteOfTheDay.text = getString(R.string.error_connection)
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    tvQuoteOfTheDay.text = getString(R.string.error_connection)
                }
            }
        }
    }

    private suspend fun translateToSpanishSafe(text: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val encoded = URLEncoder.encode(text, "UTF-8")
                val url = URL("https://api.mymemory.translated.net/get?q=$encoded&langpair=en|es")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 8000
                connection.readTimeout = 8000

                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val json = JSONObject(responseText)
                json.optJSONObject("responseData")?.optString("translatedText", null)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    private fun goToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
