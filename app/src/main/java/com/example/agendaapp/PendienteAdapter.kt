package com.example.agendaapp

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.agendaapp.model.Pendiente

// NOTA: La interfaz OnPendienteActionListener DEBE estar definida en su propio archivo
// (OnPendienteActionListener.kt) para que este código compile correctamente.

class PendienteAdapter(
    private val pendientes: List<Pendiente>,
    private val listener: OnPendienteActionListener
) : RecyclerView.Adapter<PendienteAdapter.PendienteViewHolder>() {



    // ViewHolder: Mapea las vistas
    class PendienteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val checkbox: CheckBox = view.findViewById(R.id.cb_pendiente_completado)
        val descripcion: TextView = view.findViewById(R.id.tv_pendiente_descripcion)
        val btnEliminar: ImageButton = view.findViewById(R.id.btn_pendiente_eliminar)

        // Función para aplicar el estilo de completado (tachado)
        fun setCompletedStyle(isCompleted: Boolean) {
            if (isCompleted) {
                descripcion.paintFlags = descripcion.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                descripcion.alpha = 0.6f // Reduce opacidad
            } else {
                descripcion.paintFlags = descripcion.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                descripcion.alpha = 1.0f
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PendienteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pendiente, parent, false)
        return PendienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: PendienteViewHolder, position: Int) {
        val pendiente = pendientes[position]

        holder.descripcion.text = pendiente.descripcion
        holder.setCompletedStyle(pendiente.completado)

        // Lógica clave: Desactivar el listener temporalmente para evitar loops
        // de notificación al reciclar la vista.
        holder.checkbox.setOnCheckedChangeListener(null)
        holder.checkbox.isChecked = pendiente.completado

        // Reactivar el listener y delegar la acción
        holder.checkbox.setOnCheckedChangeListener { _, isChecked ->
            listener.onCompleteToggle(pendiente, isChecked)
        }

        // Listener para el botón eliminar
        holder.btnEliminar.setOnClickListener {
            listener.onDeletePendiente(pendiente)
        }
    }

    override fun getItemCount() = pendientes.size
}