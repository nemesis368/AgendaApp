package com.example.agendaapp.dao // ¡Ahora ICrud está en este paquete!

import android.content.ContentValues
import com.example.agendaapp.db.AgendaDBHelper
import com.example.agendaapp.model.Evento

// El error de ICrud se resuelve porque ICrud está en el mismo paquete (dao)
class EventoDAO(private val dbHelper: AgendaDBHelper) : ICrud<Evento, Int> {

    companion object {
        private const val TABLE_NAME = "evento"
        private const val COL_ID = "id"
        private const val COL_TITULO = "titulo"
        private const val COL_DESCRIPCION = "descripcion"
        private const val COL_FECHA = "fecha"
        private const val COL_HORA = "hora"
        private val ALL_COLUMNS = arrayOf(COL_ID, COL_TITULO, COL_DESCRIPCION, COL_FECHA, COL_HORA)
    }

    override fun insertar(evento: Evento): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_TITULO, evento.titulo)
            put(COL_DESCRIPCION, evento.descripcion)
            put(COL_FECHA, evento.fecha)
            put(COL_HORA, evento.hora)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    override fun actualizar(evento: Evento): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_TITULO, evento.titulo)
            put(COL_DESCRIPCION, evento.descripcion)
            put(COL_FECHA, evento.fecha)
            put(COL_HORA, evento.hora)
        }
        return db.update(TABLE_NAME, values, "$COL_ID = ?", arrayOf(evento.id.toString()))
    }

    override fun eliminar(id: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id.toString()))
    }

    override fun consultar(id: Int): Evento? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(TABLE_NAME, ALL_COLUMNS, "$COL_ID = ?", arrayOf(id.toString()), null, null, null)

        val evento = if (cursor.moveToFirst()) {
            val idIndex = cursor.getColumnIndexOrThrow(COL_ID)
            val tituloIndex = cursor.getColumnIndexOrThrow(COL_TITULO)
            val descIndex = cursor.getColumnIndexOrThrow(COL_DESCRIPCION)
            val fechaIndex = cursor.getColumnIndexOrThrow(COL_FECHA)
            val horaIndex = cursor.getColumnIndexOrThrow(COL_HORA)

            Evento(
                cursor.getInt(idIndex),
                cursor.getString(tituloIndex),
                cursor.getString(descIndex),
                cursor.getString(fechaIndex),
                cursor.getString(horaIndex)
            )
        } else null
        cursor.close()
        return evento
    }

    override fun listar(): List<Evento> {
        val lista = mutableListOf<Evento>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(TABLE_NAME, ALL_COLUMNS, null, null, null, null, "$COL_FECHA ASC, $COL_HORA ASC")

        val idIndex = cursor.getColumnIndexOrThrow(COL_ID)
        val tituloIndex = cursor.getColumnIndexOrThrow(COL_TITULO)
        val descIndex = cursor.getColumnIndexOrThrow(COL_DESCRIPCION)
        val fechaIndex = cursor.getColumnIndexOrThrow(COL_FECHA)
        val horaIndex = cursor.getColumnIndexOrThrow(COL_HORA)

        while (cursor.moveToNext()) {
            val evento = Evento(
                cursor.getInt(idIndex),
                cursor.getString(tituloIndex),
                cursor.getString(descIndex),
                cursor.getString(fechaIndex),
                cursor.getString(horaIndex)
            )
            lista.add(evento)
        }
        cursor.close()
        return lista
    }
}