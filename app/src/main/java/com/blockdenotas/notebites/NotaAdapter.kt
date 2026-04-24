package com.blockdenotas.notebites

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase



class NotaAdapter(private val notas: MutableList<Nota>) :
    RecyclerView.Adapter<NotaAdapter.NotaViewHolder>() {

    // Inicializar Firebase Database para usar en el borrado
    private val database = FirebaseDatabase.getInstance()

    inner class NotaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Asume IDs de item_nota.xml (tvNota, btnEliminarNota)
        val tvNota: TextView = itemView.findViewById(R.id.tvNota)
        val btnEliminar: Button = itemView.findViewById(R.id.btnEliminarNota)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_nota, parent, false)
        return NotaViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotaViewHolder, position: Int) {
        val nota = notas[position]

        holder.tvNota.text = nota.contenido

        // 1. Lógica de Borrado (DELETE) con Firebase
        holder.btnEliminar.setOnClickListener {
            val context = holder.itemView.context
            deleteNote(nota.id, context)
        }

        // 2. Lógica de Edición (UPDATE)
        holder.itemView.setOnClickListener {
            // Se asume que has creado la clase EditNoteActivity para editar
            val intent = Intent(holder.itemView.context, EditNoteActivity::class.java)
            intent.putExtra("NOTE_ID", nota.id) // Pasa el ID para que sepa qué nota buscar
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = notas.size

    /**
     * Función para actualizar toda la lista del RecyclerView.
     */
    fun updateList(newList: List<Nota>) {
        notas.clear()
        notas.addAll(newList)
        notifyDataSetChanged()
    }

    /**
     * Función para borrar la nota de Firebase.
     */
    private fun deleteNote(noteId: String, context: Context) {
        // Apunta al nodo de la nota específica y lo elimina
        database.getReference("notas").child(noteId).removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Nota eliminada.", Toast.LENGTH_SHORT).show()
                // La actividad (loadNotes) se encarga de actualizar la lista.
            }
            .addOnFailureListener {
                Toast.makeText(context, "Error al eliminar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
}