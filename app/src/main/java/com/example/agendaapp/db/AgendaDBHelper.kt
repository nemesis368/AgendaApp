package com.example.agendaapp.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AgendaDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE tarea (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT,
                descripcion TEXT,
                fecha TEXT,
                completado INTEGER DEFAULT 0
            )
            """
        )
        // ... (otros CREATE TABLE: pendiente, notificacion, evento) ...
        db.execSQL("""CREATE TABLE pendiente (id INTEGER PRIMARY KEY AUTOINCREMENT, descripcion TEXT, completado INTEGER)""")
        db.execSQL("""CREATE TABLE notificacion (id INTEGER PRIMARY KEY AUTOINCREMENT, mensaje TEXT, fecha TEXT, hora TEXT)""")
        db.execSQL("""CREATE TABLE evento (id INTEGER PRIMARY KEY AUTOINCREMENT, titulo TEXT, descripcion TEXT, fecha TEXT, hora TEXT)""")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS tarea")
        db.execSQL("DROP TABLE IF EXISTS pendiente")
        db.execSQL("DROP TABLE IF EXISTS notificacion")
        db.execSQL("DROP TABLE IF EXISTS evento")
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "agenda.db"
        private const val DATABASE_VERSION = 2
    }
}