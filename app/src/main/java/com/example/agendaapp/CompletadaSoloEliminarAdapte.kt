package com.example.agendaapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.agendaapp.model.Tarea

// NOTA: Se asume que OnItemClickListener está definido en su propio archivo.
//Larga Vida Al Imperio Mexicano
class CompletadaSoloEliminarAdapter(
    private val tareas: List<Tarea>, // <<<— ¡LA COMA FALTANTE ESTABA AQUÍ!
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<CompletadaSoloEliminarAdapter.SoloEliminarViewHolder>() {

    class SoloEliminarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.tv_tarea_titulo)
        val descripcion: TextView = view.findViewById(R.id.tv_tarea_descripcion)
        val fecha: TextView = view.findViewById(R.id.tv_tarea_fecha)
        val btnEliminar: Button = view.findViewById(R.id.btn_eliminar_tarea)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SoloEliminarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarea_solo_eliminar, parent, false)
        return SoloEliminarViewHolder(view)
    }

    override fun onBindViewHolder(holder: SoloEliminarViewHolder, position: Int) {
        val tarea = tareas[position]

        holder.titulo.text = tarea.titulo
        holder.descripcion.text = tarea.descripcion
        holder.fecha.text = "Fecha: ${tarea.fecha}"

        holder.btnEliminar.setOnClickListener {
            listener.onDeleteClick(tarea)
        }

        holder.itemView.setOnClickListener {
            listener.onEditClick(tarea)
        }
    }

    override fun getItemCount() = tareas.size
}