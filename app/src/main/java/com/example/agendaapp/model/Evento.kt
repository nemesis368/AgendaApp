// com.example.agendaapp.model/Evento.kt
package com.example.agendaapp.model
class Evento(
    val id: Int? = null,
    val titulo: String,
    val descripcion: String,
    val fecha: String, // YYYY-MM-DD
    val hora: String // HH:MM
)