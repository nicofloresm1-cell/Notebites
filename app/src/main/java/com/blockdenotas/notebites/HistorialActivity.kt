package com.blockdenotas.notebites

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistorialActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        val recycler = findViewById<RecyclerView>(R.id.recyclerHistorial)

        val historial = intent.getStringArrayListExtra("historial") ?: arrayListOf()

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = HistorialAdapter(historial)
    }
}
