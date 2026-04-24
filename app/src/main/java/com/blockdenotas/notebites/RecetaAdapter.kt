package com.blockdenotas.notebites

import android.content.Context
import android.content.Intent // Necesario para la Edición
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import com.blockdenotas.notebites.Receta


class RecetaAdapter(private val recetas: MutableList<Receta>) :
    RecyclerView.Adapter<RecetaAdapter.RecetaViewHolder>() {

    // Inicializar Firebase Database para usar en el borrado
    private val database = FirebaseDatabase.getInstance()

    inner class RecetaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Asume IDs de item_receta.xml
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTitulo)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        val btnEliminar: Button = itemView.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecetaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receta, parent, false)
        return RecetaViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecetaViewHolder, position: Int) {
        val receta = recetas[position]
        holder.tvTitulo.text = receta.titulo
        holder.tvDescripcion.text = receta.descripcion

        // 1. Lógica de Borrado (DELETE) con Firebase
        holder.btnEliminar.setOnClickListener {
            // Llama a la función para borrar la receta en Firebase
            deleteRecipe(receta.id, holder.itemView)
        }

        // 2. Lógica de Edición/Actualización (UPDATE) al hacer click en el ítem
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            // Lanza la Activity de Edición
            val intent = Intent(context, EditRecipeActivity::class.java)
            // Pasa el ID de la receta para que la Activity sepa qué cargar
            intent.putExtra("RECIPE_ID", receta.id)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = recetas.size

    // Función pública para actualizar toda la lista (usada al sincronizar desde Firebase)
    fun updateList(newList: List<Receta>) {
        recetas.clear()
        recetas.addAll(newList)
        notifyDataSetChanged()
    }

    // Función para borrar la receta de Firebase
    private fun deleteRecipe(recipeId: String, itemView: View) {
        // La referencia apunta a la receta específica por su ID bajo el nodo "recetas"
        database.getReference("recetas").child(recipeId).removeValue()
            .addOnSuccessListener {
                // El listener en RecetasActivity actualizará la lista local
                Toast.makeText(itemView.context, "Receta eliminada.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(itemView.context, "Error al eliminar: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}