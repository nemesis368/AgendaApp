package com.example.agendaapp.dao

import android.content.ContentValues
import com.example.agendaapp.db.AgendaDBHelper
import com.example.agendaapp.model.Notificacion

class NotificacionDAO(private val dbHelper: AgendaDBHelper) : ICrud<Notificacion, Int> {

    // Constantes para la tabla
    companion object {
        private const val TABLE_NAME = "notificacion"
        private const val COL_ID = "id"
        private const val COL_MENSAJE = "mensaje"
        private const val COL_FECHA = "fecha"
        private const val COL_HORA = "hora"
        private val ALL_COLUMNS = arrayOf(COL_ID, COL_MENSAJE, COL_FECHA, COL_HORA)
    }

    override fun insertar(notificacion: Notificacion): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_MENSAJE, notificacion.mensaje)
            put(COL_FECHA, notificacion.fecha)
            put(COL_HORA, notificacion.hora)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    override fun actualizar(notificacion: Notificacion): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_MENSAJE, notificacion.mensaje)
            put(COL_FECHA, notificacion.fecha)
            put(COL_HORA, notificacion.hora)
        }
        return db.update(TABLE_NAME, values, "$COL_ID = ?", arrayOf(notificacion.id.toString()))
    }

    override fun eliminar(id: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id.toString()))
    }

    override fun consultar(id: Int): Notificacion? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            ALL_COLUMNS,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        val notif = if (cursor.moveToFirst()) {
            val idIndex = cursor.getColumnIndexOrThrow(COL_ID)
            val mensajeIndex = cursor.getColumnIndexOrThrow(COL_MENSAJE)
            val fechaIndex = cursor.getColumnIndexOrThrow(COL_FECHA)
            val horaIndex = cursor.getColumnIndexOrThrow(COL_HORA)

            Notificacion(
                cursor.getInt(idIndex),
                cursor.getString(mensajeIndex),
                cursor.getString(fechaIndex),
                cursor.getString(horaIndex)
            )
        } else null
        cursor.close()
        return notif
    }

    override fun listar(): List<Notificacion> {
        val lista = mutableListOf<Notificacion>()
        val db = dbHelper.readableDatabase
        // Usar la consulta de query en lugar de rawQuery cuando es posible
        val cursor = db.query(TABLE_NAME, ALL_COLUMNS, null, null, null, null, null)

        val idIndex = cursor.getColumnIndexOrThrow(COL_ID)
        val mensajeIndex = cursor.getColumnIndexOrThrow(COL_MENSAJE)
        val fechaIndex = cursor.getColumnIndexOrThrow(COL_FECHA)
        val horaIndex = cursor.getColumnIndexOrThrow(COL_HORA)

        while (cursor.moveToNext()) {
            val notif = Notificacion(
                cursor.getInt(idIndex),
                cursor.getString(mensajeIndex),
                cursor.getString(fechaIndex),
                cursor.getString(horaIndex)
            )
            lista.add(notif)
        }
        cursor.close()
        return lista
    }
}