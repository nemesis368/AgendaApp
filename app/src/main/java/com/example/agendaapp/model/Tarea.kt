// Archivo: com.example.agendaapp.model/Tarea.kt
package com.example.agendaapp.model

data class Tarea(
    val id: Int? = null,
    val titulo: String,
    val descripcion: String,
    val fecha: String,
    val isCompleted: Boolean = false
)