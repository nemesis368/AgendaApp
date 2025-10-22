package com.example.agendaapp.dao

import android.content.ContentValues
import com.example.agendaapp.db.AgendaDBHelper
import com.example.agendaapp.model.Pendiente

class PendienteDAO(private val dbHelper: AgendaDBHelper) : ICrud<Pendiente, Int> {

    // Constantes para la tabla
    companion object {
        private const val TABLE_NAME = "pendiente"
        private const val COL_ID = "id"
        private const val COL_DESCRIPCION = "descripcion"
        private const val COL_COMPLETADO = "completado"
        private val ALL_COLUMNS = arrayOf(COL_ID, COL_DESCRIPCION, COL_COMPLETADO)
    }

    override fun insertar(pendiente: Pendiente): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_DESCRIPCION, pendiente.descripcion)
            put(COL_COMPLETADO, if (pendiente.completado) 1 else 0)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    override fun actualizar(pendiente: Pendiente): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_DESCRIPCION, pendiente.descripcion)
            put(COL_COMPLETADO, if (pendiente.completado) 1 else 0)
        }
        return db.update(TABLE_NAME, values, "$COL_ID = ?", arrayOf(pendiente.id.toString()))
    }

    override fun eliminar(id: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id.toString()))
    }

    override fun consultar(id: Int): Pendiente? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            ALL_COLUMNS,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        val pendiente = if (cursor.moveToFirst()) {
            val idIndex = cursor.getColumnIndexOrThrow(COL_ID)
            val descIndex = cursor.getColumnIndexOrThrow(COL_DESCRIPCION)
            val compIndex = cursor.getColumnIndexOrThrow(COL_COMPLETADO)

            Pendiente(
                cursor.getInt(idIndex),
                cursor.getString(descIndex),
                cursor.getInt(compIndex) == 1
            )
        } else null
        cursor.close()
        return pendiente
    }

    override fun listar(): List<Pendiente> {
        val lista = mutableListOf<Pendiente>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(TABLE_NAME, ALL_COLUMNS, null, null, null, null, null)

        val idIndex = cursor.getColumnIndexOrThrow(COL_ID)
        val descIndex = cursor.getColumnIndexOrThrow(COL_DESCRIPCION)
        val compIndex = cursor.getColumnIndexOrThrow(COL_COMPLETADO)

        while (cursor.moveToNext()) {
            val pendiente = Pendiente(
                cursor.getInt(idIndex),
                cursor.getString(descIndex),
                cursor.getInt(compIndex) == 1
            )
            lista.add(pendiente)
        }
        cursor.close()
        return lista
    }
}