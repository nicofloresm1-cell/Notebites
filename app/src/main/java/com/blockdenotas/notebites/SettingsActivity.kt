package com.blockdenotas.notebites

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceManager

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Aplica el tema guardado antes de crear la vista
        applySavedTheme()

        super.onCreate(savedInstanceState)

        // Carga el fragmento de ajustes
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(android.R.id.content, SettingsFragment())
                .commit()
        }

        // Configura la barra superior
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Ajustes de la Aplicación"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    /**
     * Lee el tema actual guardado en las preferencias y lo aplica
     * antes de inflar el contenido (para evitar parpadeos visuales)
     */
    private fun applySavedTheme() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        when (prefs.getString("pref_theme", "system")) {
            "red" -> setTheme(R.style.Theme_Red)
            "green" -> setTheme(R.style.Theme_Green)
            "neon" -> setTheme(R.style.Theme_Neon)
            // Los modos claro/oscuro los maneja AppCompatDelegate automáticamente
        }
    }
}
