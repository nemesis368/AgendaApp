package com.example.agendaapp

import com.example.agendaapp.model.Pendiente

interface OnPendienteActionListener {
    fun onCompleteToggle(pendiente: Pendiente, isChecked: Boolean)
    fun onDeletePendiente(pendiente: Pendiente)
}