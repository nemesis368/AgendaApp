package com.example.agendaapp.dao

interface ICrud<T, ID> {
    fun insertar(obj: T): Long
    fun actualizar(obj: T): Int
    fun eliminar(id: ID): Int
    fun consultar(id: ID): T?
    fun listar(): List<T>
}