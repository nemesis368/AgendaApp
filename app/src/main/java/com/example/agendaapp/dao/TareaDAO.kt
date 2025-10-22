package com.example.agendaapp.dao

import android.content.ContentValues
import com.example.agendaapp.db.AgendaDBHelper
import com.example.agendaapp.model.Tarea

class TareaDAO(private val dbHelper: AgendaDBHelper) : ICrud<Tarea, Int> {
    // ... (El código de TareaDAO.kt, que es funcional y completo) ...
    companion object {
        private const val TABLE_NAME = "tarea"
        private const val COL_ID = "id"
        private const val COL_TITULO = "titulo"
        private const val COL_DESCRIPCION = "descripcion"
        private const val COL_FECHA = "fecha"
        private const val COL_COMPLETADO = "completado"
        private val ALL_COLUMNS = arrayOf(COL_ID, COL_TITULO, COL_DESCRIPCION, COL_FECHA, COL_COMPLETADO)
    }

    override fun insertar(tarea: Tarea): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_TITULO, tarea.titulo)
            put(COL_DESCRIPCION, tarea.descripcion)
            put(COL_FECHA, tarea.fecha)
            put(COL_COMPLETADO, if (tarea.isCompleted) 1 else 0)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    override fun actualizar(tarea: Tarea): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_TITULO, tarea.titulo)
            put(COL_DESCRIPCION, tarea.descripcion)
            put(COL_FECHA, tarea.fecha)
            put(COL_COMPLETADO, if (tarea.isCompleted) 1 else 0)
        }
        return db.update(TABLE_NAME, values, "$COL_ID = ?", arrayOf(tarea.id.toString()))
    }

    // ... (Métodos eliminar, consultar, listar) ...
    override fun eliminar(id: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id.toString()))
    }

    override fun consultar(id: Int): Tarea? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            TABLE_NAME, ALL_COLUMNS, "$COL_ID = ?", arrayOf(id.toString()), null, null, null
        )
        return if (cursor.moveToFirst()) {
            val tarea = Tarea(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TITULO)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPCION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_COMPLETADO)) == 1
            )
            cursor.close()
            tarea
        } else { cursor.close(); null }
    }

    override fun listar(): List<Tarea> {
        val lista = mutableListOf<Tarea>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(TABLE_NAME, ALL_COLUMNS, null, null, null, null, null)

        while (cursor.moveToNext()) {
            lista.add(Tarea(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TITULO)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPCION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_COMPLETADO)) == 1
            ))
        }
        cursor.close()
        return lista
    }
}