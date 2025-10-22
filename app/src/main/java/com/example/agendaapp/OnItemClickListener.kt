package com.example.agendaapp

import com.example.agendaapp.model.Tarea

interface OnItemClickListener {
    fun onEditClick(tarea: Tarea)
    fun onDeleteClick(tarea: Tarea)
    fun onCompleteClick(tarea: Tarea)
}