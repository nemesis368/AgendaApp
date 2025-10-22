package com.example.agendaapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.agendaapp.model.Tarea

// Usa la interfaz OnItemClickListener de OnItemClickListener.kt

class TareaAdapter(
    private val tareas: List<Tarea>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<TareaAdapter.TareaViewHolder>() {
    // ... (Código completo y funcional de TareaAdapter.kt) ...
    class TareaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.tv_tarea_titulo)
        val descripcion: TextView = view.findViewById(R.id.tv_tarea_descripcion)
        val fecha: TextView = view.findViewById(R.id.tv_tarea_fecha)
        val btnEliminar: Button = view.findViewById(R.id.btn_eliminar_tarea)
        val btnCompletar: Button = view.findViewById(R.id.btn_completar_tarea)

    }



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tarea, parent, false)
        return TareaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = tareas[position]

        holder.titulo.text = tarea.titulo
        holder.descripcion.text = tarea.descripcion
        holder.fecha.text = "Fecha: ${tarea.fecha}"

        if (tarea.isCompleted) {
            holder.btnCompletar.text = "REANUDAR"
        } else {
            holder.btnCompletar.text = "COMPLETAR"
        }

        holder.btnCompletar.setOnClickListener { listener.onCompleteClick(tarea) }
        holder.btnEliminar.setOnClickListener { listener.onDeleteClick(tarea) }
        holder.itemView.setOnClickListener { listener.onEditClick(tarea) }
    }

    override fun getItemCount() = tareas.size
}