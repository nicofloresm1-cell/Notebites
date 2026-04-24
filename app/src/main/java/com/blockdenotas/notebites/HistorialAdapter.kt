package com.blockdenotas.notebites

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistorialAdapter(private val datos: List<String>)
    : RecyclerView.Adapter<HistorialAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val txtItem: TextView = v.findViewById(R.id.txtItemHistorial)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_historial, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount(): Int = datos.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.txtItem.text = datos[position]
    }
}
