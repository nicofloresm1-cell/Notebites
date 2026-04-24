package com.blockdenotas.notebites

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class IoTEventAdapter(private val lista: List<IoTEvent>) :
    RecyclerView.Adapter<IoTEventAdapter.EventViewHolder>() {

    class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTipo: TextView = view.findViewById(R.id.txtTipo)
        val txtDescripcion: TextView = view.findViewById(R.id.txtDescripcion)
        val txtFecha: TextView = view.findViewById(R.id.txtFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_evento_iot, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val ev = lista[position]

        holder.txtTipo.text = ev.tipo
        holder.txtDescripcion.text = ev.descripcion

        val sdf = SimpleDateFormat("HH:mm:ss dd/MM", Locale.getDefault())
        holder.txtFecha.text = sdf.format(Date(ev.timestamp))
    }

    override fun getItemCount(): Int = lista.size
}
