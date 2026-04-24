package com.blockdenotas.notebites

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.google.firebase.auth.FirebaseAuth

class SettingsFragment : PreferenceFragmentCompat() {

    private lateinit var auth: FirebaseAuth

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
        auth = FirebaseAuth.getInstance()

        // --- Tema visual ---
        val themePreference = findPreference<ListPreference>("pref_theme")
        themePreference?.setOnPreferenceChangeListener { _, newValue ->
            applyTheme(newValue.toString())
            true
        }

        // Mostrar info del usuario
        displayUserInfo()

        // Cambiar contraseña
        findPreference<Preference>("pref_change_password")?.setOnPreferenceClickListener {
            handleChangePassword()
            true
        }

        // Cerrar sesión
        findPreference<Preference>("pref_logout")?.setOnPreferenceClickListener {
            handleLogout()
            true
        }
    }

    private fun applyTheme(themeValue: String) {
        when (themeValue) {
            "light" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            "dark" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            "system" -> {
                val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                else
                    AppCompatDelegate.MODE_NIGHT_AUTO_BATTERY
                AppCompatDelegate.setDefaultNightMode(mode)
            }
            "red" -> activity?.setTheme(R.style.Theme_Red)
            "green" -> activity?.setTheme(R.style.Theme_Green)
            "neon" -> activity?.setTheme(R.style.Theme_Neon)
        }
        activity?.recreate() // Reinicia para aplicar el tema
    }

    private fun displayUserInfo() {
        val user = auth.currentUser
        val emailPreference = findPreference<Preference>("pref_user_email")

        if (user != null) {
            emailPreference?.summary = user.email ?: "No disponible"
        } else {
            emailPreference?.summary = "No hay sesión activa"
            findPreference<Preference>("pref_change_password")?.isEnabled = false
            findPreference<Preference>("pref_logout")?.isEnabled = false
        }
    }

    private fun handleChangePassword() {
        val email = auth.currentUser?.email
        if (email != null) {
            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(context,
                            "Se envió un enlace a tu correo para cambiar la contraseña.",
                            Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context,
                            "Error: ${task.exception?.message}",
                            Toast.LENGTH_LONG).show()
                    }
                }
        } else {
            Toast.makeText(context, "No hay usuario autenticado.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleLogout() {
        auth.signOut()
        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        activity?.finish()
    }
}
