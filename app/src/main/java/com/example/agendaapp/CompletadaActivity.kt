package com.example.agendaapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide // Importación para el GIF
import com.example.agendaapp.dao.TareaDAO
import com.example.agendaapp.db.AgendaDBHelper
import com.example.agendaapp.model.Tarea

class CompletadaActivity : AppCompatActivity(), OnItemClickListener {

    private lateinit var tareaDao: TareaDAO
    private lateinit var recyclerView: RecyclerView
    private lateinit var ivFondoAnimado: ImageView // Variable para el fondo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_completada)

        // Enlazar vistas
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ivFondoAnimado = findViewById(R.id.ivFondoAnimado)
        recyclerView = findViewById(R.id.rv_items_list)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Inicializar DB
        val dbHelper = AgendaDBHelper(this)
        tareaDao = TareaDAO(dbHelper)

        // Cargar el fondo animado
        Glide.with(this)
            .load(R.drawable.lluvia_halloween)
            .into(ivFondoAnimado)
    }

    override fun onResume() {
        super.onResume()
        loadCompletadas()
    }

    private fun loadCompletadas() {
        val completadas = tareaDao.listar().filter { it.isCompleted }
        recyclerView.adapter = TareaAdapter(completadas, this)
    }

    // --- Resto del código (Menú y Clicks) ---
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_navegacion, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return when (item.itemId) {
            R.id.menu_tareas_activas -> {
                startActivity(Intent(this, MainActivity::class.java)); finish(); true
            }
            R.id.menu_checklist -> {
                startActivity(Intent(this, PendienteActivity::class.java)); finish(); true
            }
            R.id.menu_finalizadas -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onCompleteClick(tarea: Tarea) {
        tarea.id?.let {
            tareaDao.actualizar(Tarea(it, tarea.titulo, tarea.descripcion, tarea.fecha, false))
            loadCompletadas()
            Toast.makeText(this, "Tarea reactivada.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDeleteClick(tarea: Tarea) {
        tarea.id?.let {
            tareaDao.eliminar(it)
            loadCompletadas()
            Toast.makeText(this, "Tarea eliminada.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onEditClick(tarea: Tarea) {
        Toast.makeText(this, "No se pueden editar tareas finalizadas.", Toast.LENGTH_SHORT).show()
    }
}